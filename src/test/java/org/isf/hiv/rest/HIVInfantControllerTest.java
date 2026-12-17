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
package org.isf.hiv.rest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.util.List;
import org.isf.generaldata.GeneralData;
import org.isf.hiv.manager.HIVInfantManager;
import org.isf.hiv.manager.HIVVisitManager;
import org.isf.hiv.mapper.HIVInfantMapper;
import org.isf.hiv.model.HIVInfant;
import org.isf.hiv.model.HIVVisit;
import org.isf.patient.manager.PatientBrowserManager;
import org.isf.patient.mapper.PatientMapper;
import org.isf.patient.model.Patient;
import org.isf.shared.exceptions.OHResponseEntityExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class HIVInfantControllerTest {

	private MockMvc mockMvc;
	private AutoCloseable closeable;
	private ObjectMapper objectMapper;

	@Mock
	private HIVInfantManager infantManager;

	@Mock
	private HIVVisitManager visitManager;

	@Mock
	private PatientBrowserManager patientManager;

	@Mock
	private HIVInfantMapper mapper;

	@Mock
	private PatientMapper patientMapper;

	@BeforeEach
	void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
		objectMapper = new ObjectMapper();
		objectMapper.registerModule(new JavaTimeModule());
		GeneralData.HIV_INFANT_MAX_AGE_MONTHS = 24;
		HIVInfantController controller = new HIVInfantController(
			infantManager,
			visitManager,
			patientManager,
			mapper,
			patientMapper);
		mockMvc = MockMvcBuilders.standaloneSetup(controller)
			.setControllerAdvice(new OHResponseEntityExceptionHandler())
			.build();
	}

	@AfterEach
	void tearDown() throws Exception {
		closeable.close();
	}

	@Test
	void getConfigurationReturnsConfiguredMaximumAge() throws Exception {
		mockMvc.perform(get("/hiv-infants/configuration"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.maxAgeMonths").value(24));
	}

	@Test
	void createInfantWithFirstVisitCreatesBothRecords() throws Exception {
		Patient patient = new Patient();
		patient.setCode(101);
		patient.setBirthDate(LocalDate.now().minusMonths(6));
		Patient mother = new Patient();
		mother.setCode(202);
		when(patientManager.getPatientById(101)).thenReturn(patient);
		when(patientManager.getPatientById(202)).thenReturn(mother);
		when(infantManager.getInfantsByPatientCode(101)).thenReturn(List.of());
		when(infantManager.newInfant(any(HIVInfant.class))).thenAnswer(invocation -> {
			HIVInfant infant = invocation.getArgument(0);
			infant.setId(9);
			return infant;
		});
		when(visitManager.newVisit(any(HIVVisit.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(visitManager.getVisitsByInfantId(9)).thenReturn(List.of());

		String request = """
			{
			  "patientCode": 101,
			  "motherCode": 202,
			  "registrationDate": "%s",
			  "status": "ACTIVE",
			  "followUpStartDate": "%s",
			  "firstVisit": {
			    "visitDate": "%s",
			    "weight": 4.2
			  }
			}
			""".formatted(
				LocalDate.now().atStartOfDay(),
				LocalDate.now(),
				LocalDate.now().atStartOfDay());

		mockMvc.perform(post("/hiv-infants")
				.contentType(MediaType.APPLICATION_JSON)
				.content(request))
			.andExpect(status().isCreated());

		verify(visitManager).newVisit(any(HIVVisit.class));
	}

	@Test
	void createInfantRejectsPatientOverConfiguredAge() throws Exception {
		GeneralData.HIV_INFANT_MAX_AGE_MONTHS = 12;
		Patient patient = new Patient();
		patient.setCode(101);
		patient.setBirthDate(LocalDate.now().minusMonths(13));
		when(patientManager.getPatientById(101)).thenReturn(patient);

		String request = """
			{
			  "patientCode": 101,
			  "registrationDate": "%s",
			  "followUpStartDate": "%s"
			}
			""".formatted(LocalDate.now().atStartOfDay(), LocalDate.now());

		mockMvc.perform(post("/hiv-infants")
				.contentType(MediaType.APPLICATION_JSON)
				.content(request))
			.andExpect(status().isBadRequest());
	}
}
