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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.isf.maternity.manager.PregnancyBrowserManager;
import org.isf.maternity.mapper.PregnancyMapper;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyStatus;
import org.isf.maternity.model.RiskLevel;
import org.isf.maternity.service.PregnancyVisitIoOperationRepository;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

class PregnancyControllerTest {

	private MockMvc mockMvc;

	private AutoCloseable closeable;

	@Mock
	private PregnancyBrowserManager pregnancyManager;

	@Mock
	private PregnancyVisitIoOperationRepository visitRepository;

	@BeforeEach
	void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		PregnancyMapper mapper = new PregnancyMapper(visitRepository);
		PregnancyController controller = new PregnancyController(pregnancyManager, mapper);
		this.mockMvc = MockMvcBuilders.standaloneSetup(controller)
			.setControllerAdvice(new OHResponseEntityExceptionHandler())
			.build();
	}

	@AfterEach
	void tearDown() throws Exception {
		closeable.close();
	}

	@Test
	void testSearchPregnancies() throws Exception {
		Patient patient = new Patient();
		patient.setCode(20455);
		patient.setFirstName("Mbida");
		patient.setSecondName("Christelle");
		patient.setAge(27);

		Pregnancy pregnancy = new Pregnancy(patient, LocalDateTime.of(2026, 4, 10, 9, 0), LocalDateTime.of(2026, 3, 2, 0, 0));
		pregnancy.setId(3021);
		pregnancy.setRiskLevel(RiskLevel.HIGH);
		pregnancy.setStatus(PregnancyStatus.ONGOING);
		pregnancy.setGravidity(3);
		pregnancy.setParity(2);

		Page<Pregnancy> page = new PageImpl<>(List.of(pregnancy), PageRequest.of(0, 20), 1);

		when(pregnancyManager.searchPregnancies(
			isNull(),
			eq("mbida"),
			eq(PregnancyStatus.ONGOING),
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
		when(visitRepository.findTopByPregnancyIdOrderByVisitDateDesc(3021)).thenReturn(Optional.empty());

		mockMvc.perform(get("/pregnancies")
				.param("patientSearch", "mbida")
				.param("status", "ONGOING")
				.param("riskLevel", "HIGH")
				.param("ageFrom", "20")
				.param("ageTo", "35"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.totalElements").value(1))
			.andExpect(jsonPath("$.content[0].id").value(3021))
			.andExpect(jsonPath("$.content[0].patientCode").value(20455))
			.andExpect(jsonPath("$.content[0].patientAge").value(27))
			.andExpect(jsonPath("$.content[0].riskLevel").value("HIGH"))
			.andExpect(jsonPath("$.content[0].status").value("ONGOING"));
	}

	@Test
	void testGetPregnancyStats() throws Exception {
		Patient patient = new Patient();
		patient.setCode(20430);
		patient.setFirstName("Ngo Nyemb");
		patient.setSecondName("Pauline");
		patient.setAge(25);

		LocalDateTime now = LocalDateTime.now();

		Pregnancy ongoingHigh = new Pregnancy(patient, now.minusDays(30), now.minusDays(270));
		ongoingHigh.setId(1);
		ongoingHigh.setStatus(PregnancyStatus.ONGOING);
		ongoingHigh.setRiskLevel(RiskLevel.HIGH);
		ongoingHigh.setEddScan(now.plusDays(5));

		Pregnancy completed = new Pregnancy(patient, now.minusDays(200), now.minusDays(300));
		completed.setId(2);
		completed.setStatus(PregnancyStatus.COMPLETED);
		completed.setRiskLevel(RiskLevel.LOW);

		Pregnancy terminated = new Pregnancy(patient, now.minusDays(100), now.minusDays(150));
		terminated.setId(3);
		terminated.setStatus(PregnancyStatus.TERMINATED);
		terminated.setRiskLevel(RiskLevel.MEDIUM);

		when(pregnancyManager.findAllFiltered(
			isNull(), isNull(), isNull(),
			isNull(), isNull(), isNull(), isNull(),
			isNull(), isNull()
		)).thenReturn(List.of(ongoingHigh, completed, terminated));
		when(visitRepository.findTopByPregnancyIdOrderByVisitDateDesc(any())).thenReturn(Optional.empty());

		mockMvc.perform(get("/pregnancies/stats"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.totalCount").value(3))
			.andExpect(jsonPath("$.ongoingCount").value(1))
			.andExpect(jsonPath("$.completedCount").value(1))
			.andExpect(jsonPath("$.terminatedCount").value(1))
			.andExpect(jsonPath("$.highRiskCount").value(1))
			.andExpect(jsonPath("$.dueIn14DaysCount").value(1));
	}
}
