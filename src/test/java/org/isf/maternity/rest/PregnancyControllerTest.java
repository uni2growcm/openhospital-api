/*
 * Open Hospital (www.open-hospital.org)
 * Copyright © 2006-2026 Informatici Senza Frontiere (info@informaticisenzafrontiere.org)
 *
 * Open Hospital is a free and open source software for healthcare data management.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * https://www.gnu.org/licenses/gpl-3.0-standalone.html
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.isf.maternity.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.isf.maternity.dto.NewbornDTO;
import org.isf.maternity.dto.PregnancyDTO;
import org.isf.maternity.dto.PregnancyDeliveryDTO;
import org.isf.maternity.manager.NewBornBrowserManager;
import org.isf.maternity.manager.PregnancyBrowserManager;
import org.isf.maternity.manager.PregnancyDeliveryBrowserManager;
import org.isf.maternity.manager.PregnancyVisitBrowserManager;
import org.isf.maternity.mapper.PregnancyDeliveryMapper;
import org.isf.maternity.mapper.PregnancyMapper;
import org.isf.maternity.mapper.PregnancyVisitMapper;
import org.isf.maternity.model.CryTime;
import org.isf.maternity.model.DeliveryMode;
import org.isf.maternity.model.HivStatus;
import org.isf.maternity.model.NeonatalStatus;
import org.isf.maternity.model.Newborn;
import org.isf.maternity.model.PerinealIntegrity;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyDelivery;
import org.isf.maternity.model.PregnancyStats;
import org.isf.maternity.model.PregnancyStatus;
import org.isf.maternity.model.PregnancyVisit;
import org.isf.maternity.model.RiskLevel;
import org.isf.maternity.service.PregnancyDeliveryService;
import org.isf.maternity.service.PregnancyIoOperationRepository;
import org.isf.maternity.service.PregnancyVisitIoOperationRepository;
import org.isf.patient.manager.PatientBrowserManager;
import org.isf.patient.model.Patient;
import org.isf.shared.exceptions.OHResponseEntityExceptionHandler;
import org.isf.typology.manager.TypologyBrowserManager;
import org.isf.typology.model.Family;
import org.isf.typology.model.Typology;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class PregnancyControllerTest {

	private MockMvc mockMvc;

	private AutoCloseable closeable;

	private ObjectMapper objectMapper;

	@Mock
	private PregnancyBrowserManager pregnancyManager;

	@Mock
	private PregnancyIoOperationRepository pregnancyRepository;

	@Mock
	private PregnancyVisitBrowserManager visitManager;

	@Mock
	private PregnancyVisitIoOperationRepository visitRepository;

	@Mock
	private PregnancyDeliveryBrowserManager deliveryManager;

	@Mock
	private NewBornBrowserManager newbornManager;

	@Mock
	private TypologyBrowserManager typologyManager;

	@Mock
	private PatientBrowserManager patientManager;

	@BeforeEach
	void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
		PregnancyMapper mapper = new PregnancyMapper();
		PregnancyVisitMapper visitMapper = new PregnancyVisitMapper();
		PregnancyDeliveryMapper deliveryMapper = new PregnancyDeliveryMapper();
		PregnancyDeliveryService deliveryService = new PregnancyDeliveryService(
			pregnancyManager,
			deliveryManager,
			newbornManager,
			typologyManager,
			deliveryMapper
		);
		PregnancyController controller = new PregnancyController(
			pregnancyManager,
			pregnancyRepository,
			visitManager,
			visitRepository,
			deliveryManager,
			newbornManager,
			typologyManager,
			patientManager,
			mapper,
			visitMapper,
			deliveryMapper,
			deliveryService
		);
		this.mockMvc = MockMvcBuilders.standaloneSetup(controller)
			.setControllerAdvice(new OHResponseEntityExceptionHandler())
			.build();
	}

	@AfterEach
	void tearDown() throws Exception {
		closeable.close();
	}

	private Patient buildFemalePatient() {
		Patient patient = new Patient();
		patient.setCode(20455);
		patient.setFirstName("Mbida");
		patient.setSecondName("Christelle");
		patient.setAge(27);
		patient.setSex('F');
		return patient;
	}

	private Pregnancy buildSamplePregnancy() {
		Pregnancy pregnancy = buildPregnancy(buildFemalePatient());
		pregnancy.setRiskLevel(RiskLevel.HIGH);
		return pregnancy;
	}

	private Pregnancy buildPregnancy(Patient patient) {
		Pregnancy pregnancy = new Pregnancy(patient, LocalDateTime.of(2026, 4, 20, 9, 30), LocalDateTime.of(2026, 3, 2, 0, 0));
		pregnancy.setId(3021);
		pregnancy.setEddLmp(LocalDateTime.of(2026, 12, 7, 0, 0));
		pregnancy.setGravidity(3);
		pregnancy.setParity(2);
		pregnancy.setMiscarriages(0);
		pregnancy.setTermDeliveries(2);
		pregnancy.setPretermDeliveries(0);
		pregnancy.setStillbirths(0);
		pregnancy.setLivingChildren(2);
		pregnancy.setDeceasedChildren(0);
		pregnancy.setDesiredChildren(4);
		pregnancy.setBreastfeeding("N");
		pregnancy.setLastChildYears(3);
		pregnancy.setLastChildMonths(2);
		pregnancy.setLastChildWeeks(0);
		pregnancy.setLastChildDays(0);
		pregnancy.setRiskLevel(RiskLevel.MEDIUM);
		pregnancy.setStatus(PregnancyStatus.ONGOING);
		return pregnancy;
	}

	@Test
	void testSearchPregnanciesWithBatchedPreload() throws Exception {
		Patient patient = buildFemalePatient();
		Pregnancy pregnancy = buildPregnancy(patient);
		pregnancy.setRiskLevel(RiskLevel.HIGH);
		pregnancy.setStatus(PregnancyStatus.COMPLETED);

		Page<Pregnancy> page = new PageImpl<>(List.of(pregnancy), PageRequest.of(0, 20), 1);
		LocalDate nextVisit = LocalDate.of(2026, 10, 27);
		LocalDateTime deliveryDate = LocalDateTime.of(2026, 9, 24, 14, 0);

		when(pregnancyManager.searchPregnancies(
			isNull(),
			eq("mbida"),
			eq(PregnancyStatus.COMPLETED),
			eq(RiskLevel.HIGH),
			isNull(),
			isNull(),
			isNull(),
			isNull(),
			eq(20),
			eq(35),
			eq(0),
			eq(20)
		)).thenReturn(page);
		when(pregnancyManager.getNextVisitDatesByPregnancyIds(List.of(3021)))
			.thenReturn(Map.of(3021, nextVisit));
		when(pregnancyManager.getDeliveryDatesByPregnancyIds(List.of(3021)))
			.thenReturn(Map.of(3021, deliveryDate));

		mockMvc.perform(get("/pregnancies")
				.param("patientSearch", "mbida")
				.param("status", "COMPLETED")
				.param("riskLevel", "HIGH")
				.param("ageFrom", "20")
				.param("ageTo", "35"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content[0].id").value(3021))
			.andExpect(jsonPath("$.content[0].patientCode").value(20455))
			.andExpect(jsonPath("$.content[0].patientName").value("Mbida Christelle"))
			.andExpect(jsonPath("$.content[0].riskLevel").value("HIGH"))
			.andExpect(jsonPath("$.content[0].status").value("COMPLETED"));
	}

	@Test
	void testGetPregnancyStats() throws Exception {
		PregnancyStats stats = new PregnancyStats(8, 6, 1, 1, 2, 2, List.of(LocalDate.of(2026, 10, 17)), 3);
		when(pregnancyManager.getPregnancyStats(
			isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull()
		)).thenReturn(stats);

		mockMvc.perform(get("/pregnancies/stats"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.totalCount").value(8))
			.andExpect(jsonPath("$.ongoingCount").value(6))
			.andExpect(jsonPath("$.completedCount").value(1))
			.andExpect(jsonPath("$.terminatedCount").value(1))
			.andExpect(jsonPath("$.highRiskCount").value(2))
			.andExpect(jsonPath("$.dueIn14DaysCount").value(2))
			.andExpect(jsonPath("$.visitsThisWeekCount").value(3));
	}

	@Test
	void testGetPregnancyByIdFound() throws Exception {
		Pregnancy pregnancy = buildSamplePregnancy();
		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));
		when(pregnancyManager.getNextVisitDatesByPregnancyIds(List.of(3021)))
			.thenReturn(Map.of(3021, LocalDate.of(2026, 10, 27)));
		when(pregnancyManager.getDeliveryDatesByPregnancyIds(List.of(3021)))
			.thenReturn(Map.of());

		mockMvc.perform(get("/pregnancies/3021"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(3021))
			.andExpect(jsonPath("$.gravidity").value(3))
			.andExpect(jsonPath("$.parity").value(2))
			.andExpect(jsonPath("$.termDeliveries").value(2))
			.andExpect(jsonPath("$.desiredChildren").value(4))
			.andExpect(jsonPath("$.lastChildYears").value(3))
			.andExpect(jsonPath("$.lastChildMonths").value(2))
			.andExpect(jsonPath("$.breastfeeding").value("N"));
	}

	@Test
	void testGetPregnancyByIdNotFound() throws Exception {
		when(pregnancyRepository.findById(9999)).thenReturn(Optional.empty());

		mockMvc.perform(get("/pregnancies/9999"))
			.andExpect(status().isNotFound());
	}

	@Test
	void testGetPregnancyVisits() throws Exception {
		Pregnancy pregnancy = buildSamplePregnancy();
		Typology anc4 = new Typology("ANC4", "ANC 4", Family.VISITTYPE);
		PregnancyVisit visit = new PregnancyVisit(pregnancy, anc4, LocalDateTime.of(2026, 10, 13, 10, 0));
		visit.setId(501);
		visit.setMaternalWeight(70.5);
		visit.setSystolicBP(142);
		visit.setDiastolicBP(92);
		visit.setFundalHeight(31.0);
		visit.setFetalHeartRate(142);
		visit.setFetalPresentation("Cephalic");
		visit.setEdemaPresence("Mild");
		visit.setUrineProtein("+");
		visit.setUrineGlucose("Neg");
		visit.setNextAppointmentDate(LocalDate.of(2026, 10, 27));
		visit.setClinicalNotes("Raised BP with proteinuria and mild ankle oedema.");

		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));
		when(visitManager.getVisitsByPregnancy(3021)).thenReturn(List.of(visit));
		when(deliveryManager.getDeliveryByPregnancy(3021)).thenReturn(null);

		mockMvc.perform(get("/pregnancies/3021/visits"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(501))
			.andExpect(jsonPath("$[0].visitTypeCode").value("ANC4"))
			.andExpect(jsonPath("$[0].visitTypeDescription").value("ANC 4"))
			.andExpect(jsonPath("$[0].systolicBP").value(142))
			.andExpect(jsonPath("$[0].diastolicBP").value(92))
			.andExpect(jsonPath("$[0].fundalHeight").value(31.0))
			.andExpect(jsonPath("$[0].fetalHeartRate").value(142))
			.andExpect(jsonPath("$[0].urineProtein").value("+"))
			.andExpect(jsonPath("$[0].postnatal").value(false));
	}

	@Test
	void testGetPregnancyDeliveryWhenAbsentReturnsNoContent() throws Exception {
		Pregnancy pregnancy = buildSamplePregnancy();
		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));
		when(deliveryManager.getDeliveryByPregnancy(3021)).thenReturn(null);

		mockMvc.perform(get("/pregnancies/3021/delivery"))
			.andExpect(status().isNoContent());
	}

	@Test
	void testGetPregnancyDeliveryWhenPresent() throws Exception {
		Pregnancy pregnancy = buildSamplePregnancy();
		Typology deliveryType = new Typology("NORMAL", "Normal Delivery", Family.DELIVERYTYPE);
		PregnancyDelivery delivery = new PregnancyDelivery(pregnancy, deliveryType, LocalDateTime.of(2026, 12, 5, 11, 30));
		delivery.setId(88);
		delivery.setDeliveryMode(DeliveryMode.SVD);

		Patient baby = new Patient();
		baby.setCode(20999);
		baby.setFirstName("Mbida");
		baby.setSecondName("Baby");
		baby.setSex('F');

		Newborn newborn = new Newborn();
		newborn.setId(12);
		newborn.setDelivery(delivery);
		newborn.setBabyPatient(baby);
		newborn.setBirthWeight(3200.0);
		newborn.setNeonatalStatus(NeonatalStatus.ALIVE);
		newborn.setApgarScore1Min(9);
		newborn.setApgarScore5Min(10);

		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));
		when(deliveryManager.getDeliveryByPregnancy(3021)).thenReturn(delivery);
		when(newbornManager.getNewbornsByDelivery(88)).thenReturn(List.of(newborn));

		mockMvc.perform(get("/pregnancies/3021/delivery"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(88))
			.andExpect(jsonPath("$.deliveryMode").value("SVD"))
			.andExpect(jsonPath("$.newborns[0].id").value(12))
			.andExpect(jsonPath("$.newborns[0].birthWeight").value(3200.0))
			.andExpect(jsonPath("$.newborns[0].neonatalStatus").value("ALIVE"));
	}

	@Test
	void testCreatePregnancyVisit() throws Exception {
		Pregnancy pregnancy = buildSamplePregnancy();
		Typology anc4 = new Typology("ANC4", "ANC 4", Family.VISITTYPE);

		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));
		when(typologyManager.getTypologyByCode("ANC4")).thenReturn(anc4);
		when(deliveryManager.getDeliveryByPregnancy(3021)).thenReturn(null);
		when(visitManager.newVisit(any(PregnancyVisit.class))).thenAnswer(invocation -> {
			PregnancyVisit v = invocation.getArgument(0);
			v.setId(502);
			return v;
		});

		String payload = """
			{
			  "visitDate": "2026-10-13T10:15:00",
			  "visitTypeCode": "ANC4",
			  "maternalWeight": 70.5,
			  "systolicBP": 142,
			  "diastolicBP": 92,
			  "temperature": 37.0,
			  "fundalHeight": 31.0,
			  "abdominalCircumference": 96.0,
			  "fetalHeartRate": 142,
			  "fetalPresentation": "Cephalic",
			  "cephalicEngagement": "Not engaged",
			  "edemaPresence": "Mild",
			  "conjunctivaStatus": "Normal",
			  "lowerLimbs": "Mild ankle oedema",
			  "breasts": "Normal",
			  "vaginalExam": "Not performed",
			  "urineProtein": "+",
			  "urineGlucose": "-",
			  "nextAppointmentDate": "2026-10-27",
			  "clinicalNotes": "Raised BP with proteinuria"
			}
			""";

		mockMvc.perform(post("/pregnancies/3021/visits")
				.contentType(MediaType.APPLICATION_JSON)
				.content(payload))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(502))
			.andExpect(jsonPath("$.visitTypeCode").value("ANC4"))
			.andExpect(jsonPath("$.systolicBP").value(142))
			.andExpect(jsonPath("$.diastolicBP").value(92))
			.andExpect(jsonPath("$.fundalHeight").value(31.0))
			.andExpect(jsonPath("$.fetalHeartRate").value(142))
			.andExpect(jsonPath("$.urineProtein").value("+"));
	}

	@Test
	void testUpdatePregnancyVisit() throws Exception {
		Pregnancy pregnancy = buildSamplePregnancy();
		Typology anc4 = new Typology("ANC4", "ANC 4", Family.VISITTYPE);
		PregnancyVisit existing = new PregnancyVisit(pregnancy, anc4, LocalDateTime.of(2026, 10, 13, 10, 0));
		existing.setId(501);

		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));
		when(visitRepository.findById(501)).thenReturn(Optional.of(existing));
		when(typologyManager.getTypologyByCode("ANC4")).thenReturn(anc4);
		when(deliveryManager.getDeliveryByPregnancy(3021)).thenReturn(null);
		when(visitManager.updateVisit(any(PregnancyVisit.class))).thenAnswer(invocation -> invocation.getArgument(0));

		String payload = """
			{
			  "visitDate": "2026-10-13T11:30:00",
			  "visitTypeCode": "ANC4",
			  "maternalWeight": 71.0,
			  "systolicBP": 130,
			  "diastolicBP": 84,
			  "clinicalNotes": "BP improved on follow-up"
			}
			""";

		mockMvc.perform(put("/pregnancies/3021/visits/501")
				.contentType(MediaType.APPLICATION_JSON)
				.content(payload))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(501))
			.andExpect(jsonPath("$.systolicBP").value(130))
			.andExpect(jsonPath("$.clinicalNotes").value("BP improved on follow-up"));
	}

	@Test
	void testCreatePregnancyVisitRejectsFutureDate() throws Exception {
		Pregnancy pregnancy = buildSamplePregnancy();
		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));

		String futureDate = LocalDateTime.now().plusDays(2).withNano(0).toString();
		String payload = """
			{
			  "visitDate": "%s",
			  "visitTypeCode": "ANC4"
			}
			""".formatted(futureDate);

		mockMvc.perform(post("/pregnancies/3021/visits")
				.contentType(MediaType.APPLICATION_JSON)
				.content(payload))
			.andExpect(status().isBadRequest());
	}

	@Test
	void testGetPregnancyById() throws Exception {
		Patient patient = buildFemalePatient();
		Pregnancy pregnancy = buildPregnancy(patient);

		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));

		mockMvc.perform(get("/pregnancies/3021"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(3021))
			.andExpect(jsonPath("$.patientCode").value(20455))
			.andExpect(jsonPath("$.gravidity").value(3))
			.andExpect(jsonPath("$.parity").value(2))
			.andExpect(jsonPath("$.desiredChildren").value(4))
			.andExpect(jsonPath("$.breastfeeding").value("N"))
			.andExpect(jsonPath("$.lastChildYears").value(3))
			.andExpect(jsonPath("$.riskLevel").value("MEDIUM"))
			.andExpect(jsonPath("$.status").value("ONGOING"));
	}

	@Test
	void testHasActivePregnancy() throws Exception {
		when(pregnancyManager.hasActivePregnancy(20455)).thenReturn(false);

		mockMvc.perform(get("/pregnancies/patient/20455/active"))
			.andExpect(status().isOk())
			.andExpect(content().string("false"));
	}

	@Test
	void testCreatePregnancy() throws Exception {
		Patient patient = buildFemalePatient();
		Pregnancy created = buildPregnancy(patient);

		PregnancyDTO dto = new PregnancyDTO();
		dto.setPatientCode(20455);
		dto.setDate(LocalDateTime.of(2026, 4, 20, 9, 30));
		dto.setLmp(LocalDateTime.of(2026, 3, 2, 0, 0));
		dto.setGravidity(3);
		dto.setParity(2);
		dto.setMiscarriages(0);
		dto.setTermDeliveries(2);
		dto.setPretermDeliveries(0);
		dto.setStillbirths(0);
		dto.setLivingChildren(2);
		dto.setDeceasedChildren(0);
		dto.setDesiredChildren(4);
		dto.setBreastfeeding("N");
		dto.setLastChildYears(3);
		dto.setLastChildMonths(2);
		dto.setLastChildWeeks(0);
		dto.setLastChildDays(0);
		dto.setRiskLevel(RiskLevel.MEDIUM);
		dto.setStatus(PregnancyStatus.ONGOING);

		when(patientManager.getPatientById(20455)).thenReturn(patient);
		when(pregnancyManager.newPregnancy(any(Pregnancy.class))).thenReturn(created);

		mockMvc.perform(post("/pregnancies")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(dto)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(3021))
			.andExpect(jsonPath("$.riskLevel").value("MEDIUM"));
	}

	@Test
	void testUpdatePregnancy() throws Exception {
		Patient patient = buildFemalePatient();
		Pregnancy existing = buildPregnancy(patient);
		Pregnancy updated = buildPregnancy(patient);
		updated.setRiskLevel(RiskLevel.HIGH);

		PregnancyDTO dto = new PregnancyDTO();
		dto.setPatientCode(20455);
		dto.setDate(LocalDateTime.of(2026, 4, 20, 9, 30));
		dto.setLmp(LocalDateTime.of(2026, 3, 2, 0, 0));
		dto.setGravidity(3);
		dto.setParity(2);
		dto.setRiskLevel(RiskLevel.HIGH);
		dto.setStatus(PregnancyStatus.ONGOING);

		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(existing));
		when(patientManager.getPatientById(20455)).thenReturn(patient);
		when(pregnancyManager.updatePregnancy(any(Pregnancy.class))).thenReturn(updated);

		mockMvc.perform(put("/pregnancies/3021")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(dto)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(3021))
			.andExpect(jsonPath("$.riskLevel").value("HIGH"));
	}

	@Test
	void testRejectMalePatient() throws Exception {
		Patient male = new Patient();
		male.setCode(100);
		male.setSex('M');

		PregnancyDTO dto = new PregnancyDTO();
		dto.setPatientCode(100);

		when(patientManager.getPatientById(100)).thenReturn(male);

		mockMvc.perform(post("/pregnancies")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(dto)))
			.andExpect(status().isBadRequest());
	}

	@Test
	void testRejectFutureLmp() throws Exception {
		PregnancyDTO dto = new PregnancyDTO();
		dto.setPatientCode(20455);
		dto.setLmp(LocalDateTime.now().plusDays(5));

		mockMvc.perform(post("/pregnancies")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(dto)))
			.andExpect(status().isBadRequest());
	}

	@Test
	void testDeletePregnancySuccess() throws Exception {
		Patient patient = buildFemalePatient();
		Pregnancy existing = buildPregnancy(patient);
		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(existing));
		when(deliveryManager.hasDelivery(3021)).thenReturn(false);
		when(visitManager.getVisitsByPregnancy(3021)).thenReturn(List.of());

		mockMvc.perform(delete("/pregnancies/3021"))
			.andExpect(status().isOk())
			.andExpect(content().string("true"));

		verify(pregnancyManager).deletePregnancy(existing);
	}

	@Test
	void testDeletePregnancyVisitSuccess() throws Exception {
		Patient patient = buildFemalePatient();
		Pregnancy existing = buildPregnancy(patient);
		PregnancyVisit visit = new PregnancyVisit();
		visit.setId(101);
		visit.setPregnancy(existing);

		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(existing));
		when(visitRepository.findById(101)).thenReturn(Optional.of(visit));

		mockMvc.perform(delete("/pregnancies/3021/visits/101"))
			.andExpect(status().isOk())
			.andExpect(content().string("true"));

		verify(visitManager).deleteVisit(visit);
	}

	@Test
	void testCreatePregnancyDeliverySuccess() throws Exception {
		Patient mother = buildFemalePatient();
		Pregnancy pregnancy = buildPregnancy(mother);
		Typology deliveryType = new Typology("NORM", "Normal delivery", Family.DELIVERYTYPE);

		PregnancyDeliveryDTO request = new PregnancyDeliveryDTO();
		request.setDeliveryTypeCode("NORM");
		request.setDeliveryDate(LocalDateTime.of(2026, 10, 18, 7, 40));
		request.setLaborOnsetDateTime(LocalDateTime.of(2026, 10, 17, 22, 0));
		request.setRuptureMembranesDateTime(LocalDateTime.of(2026, 10, 18, 4, 30));
		request.setDeliveryMode(DeliveryMode.SVD);
		request.setPerinealIntegrity(PerinealIntegrity.FIRST_DEGREE);
		request.setEstimatedBloodLoss(160);
		request.setPlacentaComplete(true);
		request.setPlacentaWeight(520);
		request.setMotherAlive(true);
		request.setFatherAlive(true);
		request.setFatherName("Nyemb Jean-Pierre");
		request.setFatherAge(24);
		request.setFeedingMode("Exclusive breastfeeding");
		request.setLochia("Normal");

		NewbornDTO nbDto = new NewbornDTO();
		nbDto.setFirstName("Baby");
		nbDto.setSecondName("Ngo Nyemb");
		nbDto.setBabySex("F");
		nbDto.setBirthDate(LocalDateTime.of(2026, 10, 18, 7, 40));
		nbDto.setBirthWeight(3150.0);
		nbDto.setBirthLength(49.0);
		nbDto.setHeadCircumference(34.0);
		nbDto.setBirthOrder("1");
		nbDto.setApgarScore1Min(8);
		nbDto.setApgarScore5Min(9);
		nbDto.setCryTime(CryTime.IMMEDIATE);
		nbDto.setNeonatalStatus(NeonatalStatus.ALIVE);
		nbDto.setHivStatus(HivStatus.UNKNOWN);
		nbDto.setResuscitationRequired(false);
		request.setNewborns(List.of(nbDto));

		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));
		when(deliveryManager.getDeliveryByPregnancy(3021)).thenReturn(null);
		when(typologyManager.getTypologies(Family.DELIVERYTYPE)).thenReturn(List.of(deliveryType));
		when(deliveryManager.newDelivery(any(PregnancyDelivery.class))).thenAnswer(inv -> {
			PregnancyDelivery d = inv.getArgument(0);
			d.setId(55);
			return d;
		});
		when(newbornManager.newNewborn(any(Newborn.class))).thenAnswer(inv -> {
			Newborn nb = inv.getArgument(0);
			nb.setId(12);
			nb.getBabyPatient().setCode(20901);
			return nb;
		});

		mockMvc.perform(post("/pregnancies/3021/delivery")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(55))
			.andExpect(jsonPath("$.deliveryMode").value("SVD"))
			.andExpect(jsonPath("$.motherAlive").value(true))
			.andExpect(jsonPath("$.newborns[0].id").value(12))
			.andExpect(jsonPath("$.newborns[0].firstName").value("Baby"))
			.andExpect(jsonPath("$.newborns[0].cryTime").value("IMMEDIATE"));

		verify(pregnancyManager).closePregnancy(3021, PregnancyStatus.COMPLETED);
	}

	@Test
	void testCreatePregnancyDeliveryRejectsEmptyNewborns() throws Exception {
		Patient mother = buildFemalePatient();
		Pregnancy pregnancy = buildPregnancy(mother);
		PregnancyDeliveryDTO request = new PregnancyDeliveryDTO();
		request.setDeliveryTypeCode("NORM");
		request.setDeliveryDate(LocalDateTime.of(2026, 10, 18, 7, 40));
		request.setNewborns(List.of());

		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));
		when(deliveryManager.getDeliveryByPregnancy(3021)).thenReturn(null);

		mockMvc.perform(post("/pregnancies/3021/delivery")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isBadRequest());
	}

	@Test
	void testUpdatePregnancyDeliverySuccess() throws Exception {
		Patient mother = buildFemalePatient();
		Pregnancy pregnancy = buildPregnancy(mother);
		Typology deliveryType = new Typology("NORM", "Normal delivery", Family.DELIVERYTYPE);

		PregnancyDelivery existingDelivery = new PregnancyDelivery();
		existingDelivery.setId(55);
		existingDelivery.setPregnancy(pregnancy);
		existingDelivery.setDeliveryType(deliveryType);
		existingDelivery.setDeliveryDate(LocalDateTime.of(2026, 10, 18, 7, 40));

		Patient babyPatient = new Patient();
		babyPatient.setCode(20901);
		babyPatient.setFirstName("Baby");
		babyPatient.setSecondName("Ngo Nyemb");
		babyPatient.setSex('F');
		Newborn existingNb = new Newborn();
		existingNb.setId(12);
		existingNb.setBabyPatient(babyPatient);
		existingNb.setDelivery(existingDelivery);

		PregnancyDeliveryDTO request = new PregnancyDeliveryDTO();
		request.setDeliveryTypeCode("NORM");
		request.setDeliveryDate(LocalDateTime.of(2026, 10, 18, 7, 40));
		request.setDeliveryMode(DeliveryMode.VACUUM);
		request.setMotherAlive(true);
		request.setFatherAlive(true);

		NewbornDTO nbDto = new NewbornDTO();
		nbDto.setId(12);
		nbDto.setFirstName("Claire");
		nbDto.setSecondName("Ngo Nyemb");
		nbDto.setBabySex("F");
		nbDto.setBirthDate(LocalDateTime.of(2026, 10, 18, 7, 40));
		nbDto.setBirthWeight(3200.0);
		nbDto.setNeonatalStatus(NeonatalStatus.ALIVE);
		nbDto.setHivStatus(HivStatus.NEGATIVE);
		request.setNewborns(List.of(nbDto));

		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));
		when(deliveryManager.getDeliveryByPregnancy(3021)).thenReturn(existingDelivery);
		when(typologyManager.getTypologies(Family.DELIVERYTYPE)).thenReturn(List.of(deliveryType));
		when(deliveryManager.updateDelivery(any(PregnancyDelivery.class))).thenAnswer(inv -> inv.getArgument(0));
		when(newbornManager.getNewbornsByDelivery(55)).thenReturn(List.of(existingNb));
		when(newbornManager.updateNewborn(any(Newborn.class))).thenAnswer(inv -> inv.getArgument(0));

		mockMvc.perform(put("/pregnancies/3021/delivery")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.deliveryMode").value("VACUUM"))
			.andExpect(jsonPath("$.newborns[0].firstName").value("Claire"))
			.andExpect(jsonPath("$.newborns[0].hivStatus").value("NEGATIVE"));
	}

	@Test
	void testCreatePregnancyDeliveryRejectsInvalidNewbornSexAndWeightAndDates() throws Exception {
		Patient mother = buildFemalePatient();
		Pregnancy pregnancy = buildPregnancy(mother);
		pregnancy.setLmp(LocalDateTime.of(2026, 3, 2, 0, 0));

		when(pregnancyRepository.findById(3021)).thenReturn(Optional.of(pregnancy));
		when(deliveryManager.getDeliveryByPregnancy(3021)).thenReturn(null);

		// Invalid sex
		PregnancyDeliveryDTO badSex = new PregnancyDeliveryDTO();
		badSex.setDeliveryTypeCode("NORM");
		badSex.setDeliveryDate(LocalDateTime.of(2026, 10, 18, 7, 40));
		NewbornDTO nb = new NewbornDTO();
		nb.setFirstName("Baby");
		nb.setSecondName("Ngo");
		nb.setBabySex("X");
		nb.setBirthDate(LocalDateTime.of(2026, 10, 18, 7, 40));
		nb.setBirthWeight(3100.0);
		badSex.setNewborns(List.of(nb));

		mockMvc.perform(post("/pregnancies/3021/delivery")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(badSex)))
			.andExpect(status().isBadRequest());

		// Non-positive weight
		nb.setBabySex("F");
		nb.setBirthWeight(0.0);
		mockMvc.perform(post("/pregnancies/3021/delivery")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(badSex)))
			.andExpect(status().isBadRequest());

		// Newborn birthDate before deliveryDate
		nb.setBirthWeight(3100.0);
		nb.setBirthDate(LocalDateTime.of(2026, 10, 18, 7, 0));
		mockMvc.perform(post("/pregnancies/3021/delivery")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(badSex)))
			.andExpect(status().isBadRequest());

		// Delivery date before LMP
		nb.setBirthDate(LocalDateTime.of(2026, 2, 1, 7, 40));
		badSex.setDeliveryDate(LocalDateTime.of(2026, 2, 1, 7, 40));
		mockMvc.perform(post("/pregnancies/3021/delivery")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(badSex)))
			.andExpect(status().isBadRequest());

		// Duplicate birthOrder
		badSex.setDeliveryDate(LocalDateTime.of(2026, 10, 18, 7, 40));
		nb.setBirthDate(LocalDateTime.of(2026, 10, 18, 7, 40));
		nb.setBirthOrder("1");
		NewbornDTO nb2 = new NewbornDTO();
		nb2.setFirstName("Baby2");
		nb2.setSecondName("Ngo");
		nb2.setBabySex("M");
		nb2.setBirthDate(LocalDateTime.of(2026, 10, 18, 7, 45));
		nb2.setBirthWeight(2900.0);
		nb2.setBirthOrder("1");
		badSex.setNewborns(List.of(nb, nb2));
		mockMvc.perform(post("/pregnancies/3021/delivery")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(badSex)))
			.andExpect(status().isBadRequest());
	}
}
