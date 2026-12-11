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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.isf.maternity.manager.NewBornBrowserManager;
import org.isf.maternity.manager.PregnancyBrowserManager;
import org.isf.maternity.manager.PregnancyDeliveryBrowserManager;
import org.isf.maternity.manager.PregnancyVisitBrowserManager;
import org.isf.maternity.mapper.PregnancyDeliveryMapper;
import org.isf.maternity.mapper.PregnancyMapper;
import org.isf.maternity.mapper.PregnancyVisitMapper;
import org.isf.maternity.model.DeliveryMode;
import org.isf.maternity.model.NeonatalStatus;
import org.isf.maternity.model.Newborn;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyDelivery;
import org.isf.maternity.model.PregnancyStats;
import org.isf.maternity.model.PregnancyStatus;
import org.isf.maternity.model.PregnancyVisit;
import org.isf.maternity.model.RiskLevel;
import org.isf.maternity.service.PregnancyIoOperationRepository;
import org.isf.maternity.service.PregnancyVisitIoOperationRepository;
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

	@BeforeEach
	void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		PregnancyMapper mapper = new PregnancyMapper();
		PregnancyVisitMapper visitMapper = new PregnancyVisitMapper();
		PregnancyDeliveryMapper deliveryMapper = new PregnancyDeliveryMapper();
		PregnancyController controller = new PregnancyController(
			pregnancyManager,
			pregnancyRepository,
			visitManager,
			visitRepository,
			deliveryManager,
			newbornManager,
			typologyManager,
			mapper,
			visitMapper,
			deliveryMapper
		);
		this.mockMvc = MockMvcBuilders.standaloneSetup(controller)
			.setControllerAdvice(new OHResponseEntityExceptionHandler())
			.build();
	}

	@AfterEach
	void tearDown() throws Exception {
		closeable.close();
	}

	private Pregnancy buildSamplePregnancy() {
		Patient patient = new Patient();
		patient.setCode(20455);
		patient.setFirstName("Mbida");
		patient.setSecondName("Christelle");
		patient.setAge(27);
		patient.setSex('F');

		Pregnancy pregnancy = new Pregnancy(patient, LocalDateTime.of(2026, 4, 10, 9, 0), LocalDateTime.of(2026, 3, 2, 0, 0));
		pregnancy.setId(3021);
		pregnancy.setRiskLevel(RiskLevel.HIGH);
		pregnancy.setStatus(PregnancyStatus.ONGOING);
		pregnancy.setGravidity(3);
		pregnancy.setParity(2);
		pregnancy.setTermDeliveries(2);
		pregnancy.setPretermDeliveries(0);
		pregnancy.setMiscarriages(0);
		pregnancy.setStillbirths(0);
		pregnancy.setLivingChildren(2);
		pregnancy.setDeceasedChildren(0);
		pregnancy.setDesiredChildren(4);
		pregnancy.setBreastfeeding("N");
		pregnancy.setLastChildYears(3);
		pregnancy.setLastChildMonths(2);
		return pregnancy;
	}

	@Test
	void testSearchPregnanciesWithBatchedPreload() throws Exception {
		Pregnancy pregnancy = buildSamplePregnancy();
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
}
