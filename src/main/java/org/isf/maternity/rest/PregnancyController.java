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

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.isf.maternity.dto.PregnancyDTO;
import org.isf.maternity.manager.PregnancyBrowserManager;
import org.isf.maternity.mapper.PregnancyMapper;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.service.PregnancyIoOperationRepository;
import org.isf.patient.manager.PatientBrowserManager;
import org.isf.patient.model.Patient;
import org.isf.shared.exceptions.OHAPIException;
import org.isf.utils.exception.OHServiceException;
import org.isf.utils.exception.model.OHExceptionMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@Tag(name = "Pregnancies")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping(value = "/pregnancies", produces = MediaType.APPLICATION_JSON_VALUE)
public class PregnancyController {

	private static final Logger LOGGER = LoggerFactory.getLogger(PregnancyController.class);

	private final PregnancyBrowserManager pregnancyManager;

	private final PregnancyIoOperationRepository pregnancyRepository;

	private final PatientBrowserManager patientManager;

	private final PregnancyMapper pregnancyMapper;

	public PregnancyController(
		PregnancyBrowserManager pregnancyManager,
		PregnancyIoOperationRepository pregnancyRepository,
		PatientBrowserManager patientManager,
		PregnancyMapper pregnancyMapper
	) {
		this.pregnancyManager = pregnancyManager;
		this.pregnancyRepository = pregnancyRepository;
		this.patientManager = patientManager;
		this.pregnancyMapper = pregnancyMapper;
	}

	@GetMapping("/{id}")
	public PregnancyDTO getPregnancy(@PathVariable("id") Integer id) throws OHServiceException {
		LOGGER.info("Get pregnancy by id: {}", id);
		Pregnancy pregnancy = pregnancyRepository.findById(id)
			.orElseThrow(() -> new OHAPIException(new OHExceptionMessage("Pregnancy not found."), HttpStatus.NOT_FOUND));
		return pregnancyMapper.map2DTO(pregnancy);
	}

	@GetMapping("/patient/{patientCode}/active")
	public Boolean hasActivePregnancy(@PathVariable("patientCode") Integer patientCode) throws OHServiceException {
		LOGGER.info("Check active pregnancy for patient: {}", patientCode);
		return pregnancyManager.hasActivePregnancy(patientCode);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PregnancyDTO newPregnancy(@Valid @RequestBody PregnancyDTO pregnancyDTO) throws OHServiceException {
		LOGGER.info("Create new pregnancy for patient: {}", pregnancyDTO.getPatientCode());
		validateLmpNotInFuture(pregnancyDTO);
		Patient patient = resolveFemalePatient(pregnancyDTO.getPatientCode());
		Pregnancy pregnancy = new Pregnancy();
		pregnancyMapper.applyDtoToModel(pregnancyDTO, pregnancy, patient);
		Pregnancy created = pregnancyManager.newPregnancy(pregnancy);
		return pregnancyMapper.map2DTO(created);
	}

	@PutMapping("/{id}")
	public PregnancyDTO updatePregnancy(
		@PathVariable("id") Integer id,
		@Valid @RequestBody PregnancyDTO pregnancyDTO
	) throws OHServiceException {
		LOGGER.info("Update pregnancy id: {}", id);
		validateLmpNotInFuture(pregnancyDTO);
		Pregnancy existing = pregnancyRepository.findById(id)
			.orElseThrow(() -> new OHAPIException(new OHExceptionMessage("Pregnancy not found."), HttpStatus.NOT_FOUND));
		Patient patient = resolveFemalePatient(pregnancyDTO.getPatientCode());
		pregnancyMapper.applyDtoToModel(pregnancyDTO, existing, patient);
		Pregnancy updated = pregnancyManager.updatePregnancy(existing);
		return pregnancyMapper.map2DTO(updated);
	}

	private void validateLmpNotInFuture(PregnancyDTO pregnancyDTO) throws OHAPIException {
		if (pregnancyDTO.getLmp() != null && pregnancyDTO.getLmp().toLocalDate().isAfter(LocalDate.now())) {
			throw new OHAPIException(new OHExceptionMessage("LMP date cannot be in the future."), HttpStatus.BAD_REQUEST);
		}
	}

	private Patient resolveFemalePatient(Integer patientCode) throws OHServiceException {
		if (patientCode == null) {
			throw new OHAPIException(new OHExceptionMessage("Patient is required."), HttpStatus.BAD_REQUEST);
		}
		Patient patient = patientManager.getPatientById(patientCode);
		if (patient == null) {
			throw new OHAPIException(new OHExceptionMessage("Patient not found."), HttpStatus.NOT_FOUND);
		}
		if (Character.toUpperCase(patient.getSex()) != 'F') {
			throw new OHAPIException(new OHExceptionMessage("Only female patients can have a pregnancy."), HttpStatus.BAD_REQUEST);
		}
		return patient;
	}
}
