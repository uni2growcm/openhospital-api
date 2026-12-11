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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.isf.maternity.dto.PregnancyDTO;
import org.isf.maternity.manager.PregnancyBrowserManager;
import org.isf.maternity.mapper.PregnancyMapper;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyStats;
import org.isf.maternity.model.PregnancyStatus;
import org.isf.maternity.model.RiskLevel;
import org.isf.maternity.service.PregnancyIoOperationRepository;
import org.isf.patient.manager.PatientBrowserManager;
import org.isf.patient.model.Patient;
import org.isf.shared.exceptions.OHResponseEntityExceptionHandler;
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
	private PatientBrowserManager patientManager;

	@BeforeEach
	void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
		PregnancyMapper mapper = new PregnancyMapper();
		PregnancyController controller = new PregnancyController(
			pregnancyManager,
			pregnancyRepository,
			patientManager,
			mapper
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
			.andExpect(jsonPath("$.totalElements").value(1))
			.andExpect(jsonPath("$.content[0].id").value(3021))
			.andExpect(jsonPath("$.content[0].patientCode").value(20455))
			.andExpect(jsonPath("$.content[0].patientAge").value(27))
			.andExpect(jsonPath("$.content[0].riskLevel").value("HIGH"))
			.andExpect(jsonPath("$.content[0].status").value("COMPLETED"))
			.andExpect(jsonPath("$.content[0].nextVisitDate").exists())
			.andExpect(jsonPath("$.content[0].outcomeDate").exists());
	}

	@Test
	void testGetPregnancyStats() throws Exception {
		PregnancyStats stats = new PregnancyStats(
			3,
			1,
			1,
			1,
			1,
			1,
			List.of(LocalDate.of(2026, 10, 17)),
			2
		);

		when(pregnancyManager.getPregnancyStats(
			isNull(), isNull(), isNull(),
			isNull(), isNull(), isNull(), isNull(),
			isNull(), isNull()
		)).thenReturn(stats);

		mockMvc.perform(get("/pregnancies/stats"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.totalCount").value(3))
			.andExpect(jsonPath("$.ongoingCount").value(1))
			.andExpect(jsonPath("$.completedCount").value(1))
			.andExpect(jsonPath("$.terminatedCount").value(1))
			.andExpect(jsonPath("$.highRiskCount").value(1))
			.andExpect(jsonPath("$.dueIn14DaysCount").value(1))
			.andExpect(jsonPath("$.visitsThisWeekCount").value(2));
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
}
