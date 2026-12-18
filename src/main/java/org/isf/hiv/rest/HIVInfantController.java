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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import org.isf.generaldata.GeneralData;
import org.isf.hiv.dto.HIVInfantCandidateDTO;
import org.isf.hiv.dto.HIVInfantConfigurationDTO;
import org.isf.hiv.dto.HIVInfantDTO;
import org.isf.hiv.dto.HIVInfantRequestDTO;
import org.isf.hiv.dto.HIVInfantSearchResponseDTO;
import org.isf.hiv.dto.HIVVisitDTO;
import org.isf.hiv.dto.HIVVisitRequestDTO;
import org.isf.hiv.dto.HIVVisitSearchResponseDTO;
import org.isf.hiv.manager.HIVInfantManager;
import org.isf.hiv.manager.HIVVisitManager;
import org.isf.hiv.mapper.HIVInfantMapper;
import org.isf.hiv.model.HIVInfant;
import org.isf.hiv.model.HIVInfant.FeedingType;
import org.isf.hiv.model.HIVInfant.HIVInfantStatus;
import org.isf.hiv.model.HIVVisit;
import org.isf.hiv.model.HIVVisit.PCRResult;
import org.isf.patient.dto.PatientDTO;
import org.isf.patient.manager.PatientBrowserManager;
import org.isf.patient.model.Patient;
import org.isf.shared.exceptions.OHAPIException;
import org.isf.utils.exception.OHServiceException;
import org.isf.utils.exception.model.OHExceptionMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "HIV Infant Follow-up")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping(value = "/hiv-infants", produces = MediaType.APPLICATION_JSON_VALUE)
public class HIVInfantController {

	private static final Logger LOGGER = LoggerFactory.getLogger(HIVInfantController.class);
	private static final int MAX_PAGE_SIZE = 200;

	private final HIVInfantManager infantManager;
	private final HIVVisitManager visitManager;
	private final PatientBrowserManager patientManager;
	private final HIVInfantMapper mapper;
	private final org.isf.patient.mapper.PatientMapper patientMapper;

	public HIVInfantController(
		HIVInfantManager infantManager,
		HIVVisitManager visitManager,
		PatientBrowserManager patientManager,
		HIVInfantMapper mapper,
		org.isf.patient.mapper.PatientMapper patientMapper
	) {
		this.infantManager = infantManager;
		this.visitManager = visitManager;
		this.patientManager = patientManager;
		this.mapper = mapper;
		this.patientMapper = patientMapper;
	}

	@GetMapping("/configuration")
	public HIVInfantConfigurationDTO getConfiguration() {
		return new HIVInfantConfigurationDTO(GeneralData.HIV_INFANT_MAX_AGE_MONTHS);
	}

	@GetMapping("/patient-candidates")
	public List<HIVInfantCandidateDTO> getPatientCandidates(@RequestParam String search) throws OHServiceException {
		String normalizedSearch = normalize(search);
		if (normalizedSearch == null) {
			return List.of();
		}

		List<Patient> candidates;
		Integer patientCode = parsePatientCode(normalizedSearch);
		if (patientCode != null) {
			Patient patient = patientManager.getPatientById(patientCode);
			candidates = patient == null ? List.of() : List.of(patient);
		} else {
			Map<String, Object> parameters = new HashMap<>();
			parameters.put("name", normalizedSearch);
			candidates = patientManager.getPatients(parameters);
		}

		List<HIVInfantCandidateDTO> result = new ArrayList<>();
		for (Patient patient : candidates) {
			Integer ageMonths = ageInMonths(patient.getBirthDate(), LocalDate.now());
			if (ageMonths == null || ageMonths > GeneralData.HIV_INFANT_MAX_AGE_MONTHS) {
				continue;
			}
			if (!infantManager.getInfantsByPatientCode(patient.getCode()).isEmpty()) {
				continue;
			}

			HIVInfantCandidateDTO candidate = new HIVInfantCandidateDTO();
			candidate.setPatient(patientMapper.map2DTO(patient));
			candidate.setAgeMonths(ageMonths);
			result.add(candidate);
		}
		return result;
	}

	@GetMapping
	public HIVInfantSearchResponseDTO search(
		@RequestParam(required = false) String patient,
		@RequestParam(required = false) HIVInfantStatus status,
		@RequestParam(required = false) FeedingType feedingType,
		@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationFrom,
		@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationTo,
		@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate followUpFrom,
		@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate followUpTo,
		@RequestParam(required = false) Integer ageFromMonths,
		@RequestParam(required = false) Integer ageToMonths,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "20") int size
	) throws OHAPIException, OHServiceException {
		validateRange(registrationFrom, registrationTo, "registration");
		validateRange(followUpFrom, followUpTo, "follow-up");
		validateRange(ageFromMonths, ageToMonths, "age");
		validatePage(page, size);

		LocalDate today = LocalDate.now();
		LocalDate oldestBirthDate = ageFromMonths == null ? null : today.minusMonths(ageFromMonths);
		LocalDate newestBirthDate = ageToMonths == null ? null : today.minusMonths((long) ageToMonths + 1);
		Page<HIVInfant> result = infantManager.searchInfantsByFilters(
			normalize(patient),
			status,
			feedingType,
			registrationFrom,
			registrationTo,
			followUpFrom,
			followUpTo,
			oldestBirthDate,
			newestBirthDate,
			PageRequest.of(page, size));

		List<HIVInfantDTO> data = new ArrayList<>();
		for (HIVInfant infant : result.getContent()) {
			data.add(mapper.mapSummary(infant, visitManager.getVisitsByInfantId(infant.getId())));
		}

		HIVInfantSearchResponseDTO response = new HIVInfantSearchResponseDTO();
		response.setData(data);
		response.setTotalElements(result.getTotalElements());
		response.setPage(page);
		response.setSize(size);
		return response;
	}

	@GetMapping("/{id}")
	public HIVInfantDTO getInfant(@PathVariable int id) throws OHServiceException {
		HIVInfant infant = requireInfant(id);
		return mapper.mapDetail(infant, visitManager.getVisitsByInfantId(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Transactional(rollbackFor = Exception.class)
	public HIVInfantDTO createInfant(@Valid @RequestBody HIVInfantRequestDTO request) throws OHAPIException, OHServiceException {
		Patient patient = requireEligiblePatient(request.getPatientCode());
		validateInfantRequest(request, patient);
		if (!infantManager.getInfantsByPatientCode(patient.getCode()).isEmpty()) {
			throw apiError("This patient is already enrolled in HIV infant follow-up.", HttpStatus.CONFLICT);
		}

		HIVInfant infant = new HIVInfant();
		applyInfantRequest(infant, request, patient);
		HIVInfant created = infantManager.newInfant(infant);
		if (request.getFirstVisit() != null) {
			visitManager.newVisit(toVisit(created, request.getFirstVisit()));
		}
		return mapper.mapDetail(created, visitManager.getVisitsByInfantId(created.getId()));
	}

	@PutMapping("/{id}")
	@Transactional(rollbackFor = Exception.class)
	public HIVInfantDTO updateInfant(
		@PathVariable int id,
		@Valid @RequestBody HIVInfantRequestDTO request
	) throws OHAPIException, OHServiceException {
		HIVInfant infant = requireInfant(id);
		Patient patient = requireEligiblePatient(request.getPatientCode());
		validateInfantRequest(request, patient);
		if (!patient.getCode().equals(infant.getPatient().getCode())
			&& !infantManager.getInfantsByPatientCode(patient.getCode()).isEmpty()) {
			throw apiError("This patient is already enrolled in HIV infant follow-up.", HttpStatus.CONFLICT);
		}
		applyInfantRequest(infant, request, patient);
		infant.setLock(request.getLock());
		return mapper.mapDetail(infantManager.updateInfant(infant), visitManager.getVisitsByInfantId(id));
	}

	@DeleteMapping("/{id}")
	@Transactional(rollbackFor = Exception.class)
	public boolean deleteInfant(@PathVariable int id) throws OHServiceException {
		infantManager.deleteInfant(requireInfant(id));
		return true;
	}

	@GetMapping("/{id}/visits")
	public HIVVisitSearchResponseDTO searchVisits(
		@PathVariable int id,
		@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
		@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
		@RequestParam(required = false) PCRResult pcrResult,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "20") int size
	) throws OHAPIException, OHServiceException {
		requireInfant(id);
		validateRange(dateFrom, dateTo, "visit");
		validatePage(page, size);
		Page<HIVVisit> result = visitManager.searchVisitsByFilters(
			id,
			startOfDay(dateFrom),
			endOfDay(dateTo),
			pcrResult,
			PageRequest.of(page, size));
		return visitResponse(result, page, size);
	}

	@PostMapping("/{id}/visits")
	@ResponseStatus(HttpStatus.CREATED)
	@Transactional(rollbackFor = Exception.class)
	public HIVVisitDTO createVisit(
		@PathVariable int id,
		@Valid @RequestBody HIVVisitRequestDTO request
	) throws OHAPIException, OHServiceException {
		validateVisitRequest(request);
		return mapper.mapVisit(visitManager.newVisit(toVisit(requireInfant(id), request)));
	}

	@PutMapping("/{id}/visits/{visitId}")
	@Transactional(rollbackFor = Exception.class)
	public HIVVisitDTO updateVisit(
		@PathVariable int id,
		@PathVariable int visitId,
		@Valid @RequestBody HIVVisitRequestDTO request
	) throws OHServiceException {
		validateVisitRequest(request);
		HIVVisit visit = requireVisit(id, visitId);
		applyVisitRequest(visit, request);
		visit.setLock(request.getLock());
		return mapper.mapVisit(visitManager.updateVisit(visit));
	}

	@DeleteMapping("/{id}/visits/{visitId}")
	@Transactional(rollbackFor = Exception.class)
	public boolean deleteVisit(@PathVariable int id, @PathVariable int visitId) throws OHServiceException {
		visitManager.deleteVisit(requireVisit(id, visitId));
		return true;
	}

	private HIVVisitSearchResponseDTO visitResponse(Page<HIVVisit> result, int page, int size) {
		HIVVisitSearchResponseDTO response = new HIVVisitSearchResponseDTO();
		response.setData(result.getContent().stream().map(mapper::mapVisit).toList());
		response.setTotalElements(result.getTotalElements());
		response.setPage(page);
		response.setSize(size);
		return response;
	}

	private HIVInfant requireInfant(int id) throws OHServiceException {
		HIVInfant infant = infantManager.getInfantById(id);
		if (infant == null) {
			throw apiError("HIV infant not found.", HttpStatus.NOT_FOUND);
		}
		return infant;
	}

	private HIVVisit requireVisit(int infantId, int visitId) throws OHServiceException {
		requireInfant(infantId);
		HIVVisit visit = visitManager.getVisitById(visitId);
		if (visit == null || !visit.getHivInfant().getId().equals(infantId)) {
			throw apiError("HIV visit not found.", HttpStatus.NOT_FOUND);
		}
		return visit;
	}

	private Patient requireEligiblePatient(int code) throws OHServiceException {
		Patient patient = patientManager.getPatientById(code);
		if (patient == null) {
			throw apiError("Patient not found.", HttpStatus.NOT_FOUND);
		}
		Integer ageMonths = ageInMonths(patient.getBirthDate(), LocalDate.now());
		if (patient.getBirthDate() != null && patient.getBirthDate().isAfter(LocalDate.now())) {
			throw apiError("maternity.hiv.patient_birth_future_error", HttpStatus.BAD_REQUEST);
		}
		if (ageMonths == null || ageMonths > GeneralData.HIV_INFANT_MAX_AGE_MONTHS) {
			throw apiError(
				"maternity.hiv.patient_age_exceeded",
				HttpStatus.BAD_REQUEST);
		}
		return patient;
	}

	private void applyInfantRequest(HIVInfant infant, HIVInfantRequestDTO request, Patient patient) throws OHServiceException {
		infant.setPatient(patient);
		infant.setMother(request.getMotherCode() == null ? null : requirePatient(request.getMotherCode()));
		infant.setRegistrationDate(request.getRegistrationDate());
		infant.setBirthWeight(request.getBirthWeight());
		infant.setGestationalAge(request.getGestationalAge());
		infant.setFeedingType(request.getFeedingType());
		infant.setStatus(request.getStatus() == null ? HIVInfantStatus.ACTIVE : request.getStatus());
		infant.setFollowUpStartDate(request.getFollowUpStartDate());
		infant.setFollowUpEndDate(request.getFollowUpEndDate());
		infant.setNotes(request.getNotes());
	}

	private void validateInfantRequest(HIVInfantRequestDTO request, Patient patient) throws OHAPIException, OHServiceException {
		if (request.getMotherCode() == null) {
			throw apiError("maternity.hiv.parent_required", HttpStatus.BAD_REQUEST);
		}
		if (request.getMotherCode().equals(patient.getCode())) {
			throw apiError("maternity.hiv.parent_same_as_patient", HttpStatus.BAD_REQUEST);
		}
		if (request.getStatus() == null) {
			throw apiError("maternity.hiv.status_required", HttpStatus.BAD_REQUEST);
		}
		if (request.getRegistrationDate() != null && request.getRegistrationDate().isAfter(LocalDateTime.now())) {
			throw apiError("maternity.hiv.registration_future_error", HttpStatus.BAD_REQUEST);
		}
		if (request.getGestationalAge() != null && (request.getGestationalAge() < 0 || request.getGestationalAge() > 42)) {
			throw apiError("maternity.hiv.gestational_age_error", HttpStatus.BAD_REQUEST);
		}
		if (request.getFollowUpStartDate() != null && request.getFollowUpEndDate() != null
			&& request.getFollowUpEndDate().isBefore(request.getFollowUpStartDate())) {
			throw apiError("maternity.hiv.follow_up_dates_error", HttpStatus.BAD_REQUEST);
		}
		if (request.getFirstVisit() != null) {
			validateVisitRequest(request.getFirstVisit());
		}
	}

	private void validateVisitRequest(HIVVisitRequestDTO request) throws OHAPIException {
		if (request.getVisitDate() == null) {
			throw apiError("maternity.hiv.visit_date_required", HttpStatus.BAD_REQUEST);
		}
		if (request.getNextAppointmentDate() != null
			&& !request.getNextAppointmentDate().isAfter(request.getVisitDate().toLocalDate())) {
			throw apiError("maternity.hiv.next_visit_after_visit_error", HttpStatus.BAD_REQUEST);
		}
	}

	private Patient requirePatient(int code) throws OHServiceException {
		Patient patient = patientManager.getPatientById(code);
		if (patient == null) {
			throw apiError("Patient not found.", HttpStatus.NOT_FOUND);
		}
		return patient;
	}

	private HIVVisit toVisit(HIVInfant infant, HIVVisitRequestDTO request) {
		HIVVisit visit = new HIVVisit(infant, request.getVisitDate());
		applyVisitRequest(visit, request);
		return visit;
	}

	private void applyVisitRequest(HIVVisit visit, HIVVisitRequestDTO request) {
		visit.setVisitDate(request.getVisitDate());
		visit.setWeight(request.getWeight());
		visit.setHeight(request.getHeight());
		visit.setPcrResult(request.getPcrResult());
		visit.setViralLoad(request.getViralLoad());
		visit.setCd4Count(request.getCd4Count());
		visit.setCd4Percent(request.getCd4Percent());
		visit.setHemoglobin(request.getHemoglobin());
		visit.setAdherence(request.getAdherence());
		visit.setSideEffects(request.getSideEffects());
		visit.setNextAppointmentDate(request.getNextAppointmentDate());
		visit.setNotes(request.getNotes());
	}

	private Integer ageInMonths(LocalDate birthDate, LocalDate asOfDate) {
		if (birthDate == null || birthDate.isAfter(asOfDate)) {
			return null;
		}
		return Math.toIntExact(ChronoUnit.MONTHS.between(birthDate, asOfDate));
	}

	private Integer parsePatientCode(String value) {
		try {
			return Integer.valueOf(value);
		} catch (NumberFormatException ignored) {
			return null;
		}
	}

	private String normalize(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}

	private void validatePage(int page, int size) throws OHAPIException {
		if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
			throw apiError("Invalid page or size.", HttpStatus.BAD_REQUEST);
		}
	}

	private void validateRange(LocalDate from, LocalDate to, String label) throws OHAPIException {
		if (from != null && to != null && from.isAfter(to)) {
			throw apiError("Invalid " + label + " date range.", HttpStatus.BAD_REQUEST);
		}
	}

	private void validateRange(Integer from, Integer to, String label) throws OHAPIException {
		if ((from != null && from < 0) || (to != null && to < 0) || (from != null && to != null && from > to)) {
			throw apiError("Invalid " + label + " range.", HttpStatus.BAD_REQUEST);
		}
	}

	private LocalDateTime startOfDay(LocalDate date) {
		return date == null ? null : date.atStartOfDay();
	}

	private LocalDateTime endOfDay(LocalDate date) {
		return date == null ? null : date.atTime(LocalTime.MAX);
	}

	private OHAPIException apiError(String message, HttpStatus status) {
		return new OHAPIException(new OHExceptionMessage(message), status);
	}
}
