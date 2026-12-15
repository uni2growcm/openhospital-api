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
import org.isf.maternity.dto.NewbornDTO;
import org.isf.maternity.dto.PregnancyDTO;
import org.isf.maternity.dto.PregnancyDeliveryDTO;
import org.isf.maternity.dto.PregnancyStatsDTO;
import org.isf.maternity.dto.PregnancyVisitDTO;
import org.isf.maternity.manager.NewBornBrowserManager;
import org.isf.maternity.manager.PregnancyBrowserManager;
import org.isf.maternity.manager.PregnancyDeliveryBrowserManager;
import org.isf.maternity.manager.PregnancyVisitBrowserManager;
import org.isf.maternity.mapper.PregnancyDeliveryMapper;
import org.isf.maternity.mapper.PregnancyMapper;
import org.isf.maternity.mapper.PregnancyVisitMapper;
import org.isf.maternity.model.Newborn;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyDelivery;
import org.isf.maternity.model.PregnancyStats;
import org.isf.maternity.model.PregnancyStatus;
import org.isf.maternity.model.PregnancyVisit;
import org.isf.maternity.model.RiskLevel;
import org.isf.maternity.service.PregnancyIoOperationRepository;
import org.isf.maternity.service.PregnancyVisitIoOperationRepository;
import org.isf.patient.manager.PatientBrowserManager;
import org.isf.patient.model.Patient;
import org.isf.shared.exceptions.OHAPIException;
import org.isf.typology.manager.TypologyBrowserManager;
import org.isf.typology.model.Family;
import org.isf.typology.model.Typology;
import org.isf.utils.exception.OHServiceException;
import org.isf.utils.exception.model.OHExceptionMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;

@RestController
@Tag(name = "Pregnancies")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping(value = "/pregnancies", produces = MediaType.APPLICATION_JSON_VALUE)
public class PregnancyController {

	private static final Logger LOGGER = LoggerFactory.getLogger(PregnancyController.class);

	private final PregnancyBrowserManager pregnancyManager;

	private final PregnancyIoOperationRepository pregnancyRepository;

	private final PregnancyVisitBrowserManager visitManager;

	private final PregnancyVisitIoOperationRepository visitRepository;

	private final PregnancyDeliveryBrowserManager deliveryManager;

	private final NewBornBrowserManager newbornManager;

	private final TypologyBrowserManager typologyManager;

	private final PatientBrowserManager patientManager;

	private final PregnancyMapper pregnancyMapper;

	private final PregnancyVisitMapper visitMapper;

	private final PregnancyDeliveryMapper deliveryMapper;

	public PregnancyController(
		PregnancyBrowserManager pregnancyManager,
		PregnancyIoOperationRepository pregnancyRepository,
		PregnancyVisitBrowserManager visitManager,
		PregnancyVisitIoOperationRepository visitRepository,
		PregnancyDeliveryBrowserManager deliveryManager,
		NewBornBrowserManager newbornManager,
		TypologyBrowserManager typologyManager,
		PatientBrowserManager patientManager,
		PregnancyMapper pregnancyMapper,
		PregnancyVisitMapper visitMapper,
		PregnancyDeliveryMapper deliveryMapper
	) {
		this.pregnancyManager = pregnancyManager;
		this.pregnancyRepository = pregnancyRepository;
		this.visitManager = visitManager;
		this.visitRepository = visitRepository;
		this.deliveryManager = deliveryManager;
		this.newbornManager = newbornManager;
		this.typologyManager = typologyManager;
		this.patientManager = patientManager;
		this.pregnancyMapper = pregnancyMapper;
		this.visitMapper = visitMapper;
		this.deliveryMapper = deliveryMapper;
	}

	@GetMapping
	public Page<PregnancyDTO> searchPregnancies(
		@RequestParam(value = "patientCode", required = false) Integer patientCode,
		@RequestParam(value = "patientSearch", required = false) String patientSearch,
		@RequestParam(value = "status", required = false) PregnancyStatus status,
		@RequestParam(value = "riskLevel", required = false) RiskLevel riskLevel,
		@RequestParam(value = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
		@RequestParam(value = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
		@RequestParam(value = "lmpDateFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate lmpDateFrom,
		@RequestParam(value = "lmpDateTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate lmpDateTo,
		@RequestParam(value = "ageFrom", required = false) Integer ageFrom,
		@RequestParam(value = "ageTo", required = false) Integer ageTo,
		@RequestParam(value = "page", defaultValue = "0") int page,
		@RequestParam(value = "size", defaultValue = "20") int size
	) throws OHServiceException {
		LOGGER.info("Search pregnancies - patientCode: {}, patientSearch: {}, status: {}, riskLevel: {}, page: {}, size: {}",
			patientCode, patientSearch, status, riskLevel, page, size);
		LocalDateTime fromDateTime = fromDate != null ? fromDate.atStartOfDay() : null;
		LocalDateTime toDateTime = toDate != null ? toDate.atTime(LocalTime.MAX) : null;
		LocalDateTime lmpFromDateTime = lmpDateFrom != null ? lmpDateFrom.atStartOfDay() : null;
		LocalDateTime lmpToDateTime = lmpDateTo != null ? lmpDateTo.atTime(LocalTime.MAX) : null;

		Page<Pregnancy> pregnancies = pregnancyManager.searchPregnancies(
			patientCode,
			patientSearch,
			status,
			riskLevel,
			fromDateTime,
			toDateTime,
			lmpFromDateTime,
			lmpToDateTime,
			ageFrom,
			ageTo,
			page,
			size
		);

		List<Integer> pregnancyIds = pregnancies.getContent().stream()
			.map(Pregnancy::getId)
			.filter(Objects::nonNull)
			.toList();

		Map<Integer, LocalDate> nextVisitDates = pregnancyManager.getNextVisitDatesByPregnancyIds(pregnancyIds);
		Map<Integer, LocalDateTime> deliveryDates = pregnancyManager.getDeliveryDatesByPregnancyIds(pregnancyIds);

		return pregnancies.map(pregnancy -> pregnancyMapper.map2DTO(
			pregnancy,
			nextVisitDates.get(pregnancy.getId()),
			resolveOutcomeDate(pregnancy, deliveryDates)
		));
	}

	@GetMapping("/stats")
	public PregnancyStatsDTO getPregnancyStats(
		@RequestParam(value = "patientCode", required = false) Integer patientCode,
		@RequestParam(value = "patientSearch", required = false) String patientSearch,
		@RequestParam(value = "riskLevel", required = false) RiskLevel riskLevel,
		@RequestParam(value = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
		@RequestParam(value = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
		@RequestParam(value = "lmpDateFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate lmpDateFrom,
		@RequestParam(value = "lmpDateTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate lmpDateTo,
		@RequestParam(value = "ageFrom", required = false) Integer ageFrom,
		@RequestParam(value = "ageTo", required = false) Integer ageTo
	) throws OHServiceException {
		LocalDateTime fromDateTime = fromDate != null ? fromDate.atStartOfDay() : null;
		LocalDateTime toDateTime = toDate != null ? toDate.atTime(LocalTime.MAX) : null;
		LocalDateTime lmpFromDateTime = lmpDateFrom != null ? lmpDateFrom.atStartOfDay() : null;
		LocalDateTime lmpToDateTime = lmpDateTo != null ? lmpDateTo.atTime(LocalTime.MAX) : null;

		PregnancyStats stats = pregnancyManager.getPregnancyStats(
			patientCode,
			patientSearch,
			riskLevel,
			fromDateTime,
			toDateTime,
			lmpFromDateTime,
			lmpToDateTime,
			ageFrom,
			ageTo
		);
		return pregnancyMapper.mapStats2DTO(stats);
	}

	@GetMapping("/{id}")
	public PregnancyDTO getPregnancy(@PathVariable("id") Integer id) throws OHServiceException {
		LOGGER.info("Get pregnancy by id: {}", id);
		Pregnancy pregnancy = findPregnancyOrThrow(id);
		List<Integer> ids = List.of(id);
		Map<Integer, LocalDate> nextVisitDates = pregnancyManager.getNextVisitDatesByPregnancyIds(ids);
		Map<Integer, LocalDateTime> deliveryDates = pregnancyManager.getDeliveryDatesByPregnancyIds(ids);
		return pregnancyMapper.map2DTO(
			pregnancy,
			nextVisitDates.get(id),
			resolveOutcomeDate(pregnancy, deliveryDates)
		);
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
		Pregnancy existing = findPregnancyOrThrow(id);
		Patient patient = resolveFemalePatient(pregnancyDTO.getPatientCode());
		pregnancyMapper.applyDtoToModel(pregnancyDTO, existing, patient);
		Pregnancy updated = pregnancyManager.updatePregnancy(existing);
		return pregnancyMapper.map2DTO(updated);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Boolean> deletePregnancy(@PathVariable("id") Integer id) throws OHServiceException {
		LOGGER.info("Delete pregnancy id: {}", id);
		Pregnancy existing = findPregnancyOrThrow(id);
		if (deliveryManager.hasDelivery(id)) {
			throw new OHAPIException(
				new OHExceptionMessage("Cannot delete a pregnancy that has a recorded delivery"),
				HttpStatus.BAD_REQUEST
			);
		}
		List<PregnancyVisit> visits = visitManager.getVisitsByPregnancy(id);
		if (visits != null && !visits.isEmpty()) {
			throw new OHAPIException(
				new OHExceptionMessage("Cannot delete a pregnancy that has recorded visits"),
				HttpStatus.BAD_REQUEST
			);
		}
		pregnancyManager.deletePregnancy(existing);
		return ResponseEntity.ok(true);
	}

	@GetMapping("/{id}/visits")
	public List<PregnancyVisitDTO> getPregnancyVisits(@PathVariable Integer id) throws OHServiceException {
		LOGGER.info("Get visits for pregnancy id: {}", id);
		findPregnancyOrThrow(id);
		List<PregnancyVisit> visits = visitManager.getVisitsByPregnancy(id);
		PregnancyDelivery delivery = deliveryManager.getDeliveryByPregnancy(id);
		LocalDateTime deliveryDate = delivery != null ? delivery.getDeliveryDate() : null;
		return visits.stream()
			.map(visit -> visitMapper.map2DTO(visit, deliveryDate))
			.toList();
	}

	@GetMapping("/{id}/visits/{visitId}")
	public PregnancyVisitDTO getPregnancyVisitById(
		@PathVariable Integer id,
		@PathVariable Integer visitId
	) throws OHServiceException {
		LOGGER.info("Get visit {} for pregnancy id: {}", visitId, id);
		findPregnancyOrThrow(id);
		PregnancyVisit visit = findVisitForPregnancyOrThrow(id, visitId);
		PregnancyDelivery delivery = deliveryManager.getDeliveryByPregnancy(id);
		LocalDateTime deliveryDate = delivery != null ? delivery.getDeliveryDate() : null;
		return visitMapper.map2DTO(visit, deliveryDate);
	}

	@PostMapping("/{id}/visits")
	@ResponseStatus(HttpStatus.CREATED)
	public PregnancyVisitDTO createPregnancyVisit(
		@PathVariable Integer id,
		@RequestBody PregnancyVisitDTO visitDTO
	) throws OHServiceException {
		LOGGER.info("Create visit for pregnancy id: {}", id);
		Pregnancy pregnancy = findPregnancyOrThrow(id);
		Typology visitType = validateAndResolveVisitInput(pregnancy, visitDTO);
		PregnancyVisit visit = new PregnancyVisit();
		visitMapper.applyDtoToEntity(visitDTO, visit, pregnancy, visitType);
		PregnancyVisit saved = visitManager.newVisit(visit);
		PregnancyDelivery delivery = deliveryManager.getDeliveryByPregnancy(id);
		LocalDateTime deliveryDate = delivery != null ? delivery.getDeliveryDate() : null;
		return visitMapper.map2DTO(saved, deliveryDate);
	}

	@PutMapping("/{id}/visits/{visitId}")
	public PregnancyVisitDTO updatePregnancyVisit(
		@PathVariable Integer id,
		@PathVariable Integer visitId,
		@RequestBody PregnancyVisitDTO visitDTO
	) throws OHServiceException {
		LOGGER.info("Update visit {} for pregnancy id: {}", visitId, id);
		Pregnancy pregnancy = findPregnancyOrThrow(id);
		PregnancyVisit existing = findVisitForPregnancyOrThrow(id, visitId);
		Typology visitType = validateAndResolveVisitInput(pregnancy, visitDTO);
		visitMapper.applyDtoToEntity(visitDTO, existing, pregnancy, visitType);
		PregnancyVisit updated = visitManager.updateVisit(existing);
		PregnancyDelivery delivery = deliveryManager.getDeliveryByPregnancy(id);
		LocalDateTime deliveryDate = delivery != null ? delivery.getDeliveryDate() : null;
		return visitMapper.map2DTO(updated, deliveryDate);
	}

	@DeleteMapping("/{id}/visits/{visitId}")
	public ResponseEntity<Boolean> deletePregnancyVisit(
		@PathVariable Integer id,
		@PathVariable Integer visitId
	) throws OHServiceException {
		LOGGER.info("Delete visit {} for pregnancy id: {}", visitId, id);
		findPregnancyOrThrow(id);
		PregnancyVisit existing = findVisitForPregnancyOrThrow(id, visitId);
		visitManager.deleteVisit(existing);
		return ResponseEntity.ok(true);
	}

	@GetMapping("/{id}/delivery")
	public ResponseEntity<PregnancyDeliveryDTO> getPregnancyDelivery(@PathVariable Integer id) throws OHServiceException {
		LOGGER.info("Get delivery for pregnancy id: {}", id);
		findPregnancyOrThrow(id);
		PregnancyDelivery delivery = deliveryManager.getDeliveryByPregnancy(id);
		if (delivery == null) {
			return ResponseEntity.noContent().build();
		}
		List<Newborn> newborns = newbornManager.getNewbornsByDelivery(delivery.getId());
		return ResponseEntity.ok(deliveryMapper.map2DTO(delivery, newborns));
	}

	@PostMapping("/{id}/delivery")
	@ResponseStatus(HttpStatus.CREATED)
	public PregnancyDeliveryDTO createPregnancyDelivery(
		@PathVariable Integer id,
		@RequestBody PregnancyDeliveryDTO deliveryDTO
	) throws OHServiceException {
		LOGGER.info("Create delivery for pregnancy id: {}", id);
		Pregnancy pregnancy = findPregnancyOrThrow(id);
		if (deliveryManager.getDeliveryByPregnancy(id) != null) {
			throw new OHAPIException(
				new OHExceptionMessage("Delivery already exists for pregnancy id: " + id),
				HttpStatus.CONFLICT
			);
		}
		Typology deliveryType = validateAndResolveDeliveryInput(deliveryDTO);
		PregnancyDelivery delivery = new PregnancyDelivery();
		deliveryMapper.applyDtoToEntity(deliveryDTO, delivery, pregnancy, deliveryType);
		PregnancyDelivery savedDelivery = deliveryManager.newDelivery(delivery);
		pregnancyManager.closePregnancy(pregnancy.getId(), PregnancyStatus.COMPLETED);

		List<Newborn> savedNewborns = new ArrayList<>();
		for (NewbornDTO nbDto : deliveryDTO.getNewborns()) {
			Newborn newborn = new Newborn();
			deliveryMapper.applyNewbornDtoToEntity(nbDto, newborn, savedDelivery, pregnancy, deliveryDTO);
			savedNewborns.add(newbornManager.newNewborn(newborn));
		}
		return deliveryMapper.map2DTO(savedDelivery, savedNewborns);
	}

	@PutMapping("/{id}/delivery")
	public PregnancyDeliveryDTO updatePregnancyDelivery(
		@PathVariable Integer id,
		@RequestBody PregnancyDeliveryDTO deliveryDTO
	) throws OHServiceException {
		LOGGER.info("Update delivery for pregnancy id: {}", id);
		Pregnancy pregnancy = findPregnancyOrThrow(id);
		PregnancyDelivery existing = deliveryManager.getDeliveryByPregnancy(id);
		if (existing == null) {
			throw new OHAPIException(
				new OHExceptionMessage("Delivery not found for pregnancy id: " + id),
				HttpStatus.NOT_FOUND
			);
		}
		Typology deliveryType = validateAndResolveDeliveryInput(deliveryDTO);
		deliveryMapper.applyDtoToEntity(deliveryDTO, existing, pregnancy, deliveryType);
		PregnancyDelivery updatedDelivery = deliveryManager.updateDelivery(existing);
		pregnancyManager.closePregnancy(pregnancy.getId(), PregnancyStatus.COMPLETED);

		List<Newborn> currentNewborns = newbornManager.getNewbornsByDelivery(updatedDelivery.getId());
		Map<Integer, Newborn> existingById = new HashMap<>();
		for (Newborn current : currentNewborns) {
			if (current.getId() != null) {
				existingById.put(current.getId(), current);
			}
		}

		Set<Integer> retainedIds = new HashSet<>();
		List<Newborn> savedNewborns = new ArrayList<>();
		for (NewbornDTO nbDto : deliveryDTO.getNewborns()) {
			Newborn existingNb = nbDto.getId() != null ? existingById.get(nbDto.getId()) : null;
			if (existingNb != null) {
				deliveryMapper.applyNewbornDtoToEntity(nbDto, existingNb, updatedDelivery, pregnancy, deliveryDTO);
				savedNewborns.add(newbornManager.updateNewborn(existingNb));
				retainedIds.add(existingNb.getId());
			} else {
				Newborn newborn = new Newborn();
				deliveryMapper.applyNewbornDtoToEntity(nbDto, newborn, updatedDelivery, pregnancy, deliveryDTO);
				savedNewborns.add(newbornManager.newNewborn(newborn));
			}
		}

		for (Newborn current : currentNewborns) {
			if (current.getId() != null && !retainedIds.contains(current.getId())) {
				newbornManager.deleteNewborn(current);
			}
		}

		return deliveryMapper.map2DTO(updatedDelivery, savedNewborns);
	}

	private Typology validateAndResolveDeliveryInput(PregnancyDeliveryDTO deliveryDTO) throws OHServiceException {
		if (deliveryDTO == null || deliveryDTO.getDeliveryDate() == null) {
			throw new OHAPIException(
				new OHExceptionMessage("Delivery date is required"),
				HttpStatus.BAD_REQUEST
			);
		}
		if (deliveryDTO.getDeliveryDate().isAfter(LocalDateTime.now())) {
			throw new OHAPIException(
				new OHExceptionMessage("Delivery date cannot be in the future"),
				HttpStatus.BAD_REQUEST
			);
		}
		if (deliveryDTO.getDeliveryTypeCode() == null || deliveryDTO.getDeliveryTypeCode().isBlank()) {
			throw new OHAPIException(
				new OHExceptionMessage("Delivery type is required"),
				HttpStatus.BAD_REQUEST
			);
		}
		if (deliveryDTO.getNewborns() == null || deliveryDTO.getNewborns().isEmpty()) {
			throw new OHAPIException(
				new OHExceptionMessage("At least one newborn is required"),
				HttpStatus.BAD_REQUEST
			);
		}
		for (NewbornDTO nb : deliveryDTO.getNewborns()) {
			if (nb.getFirstName() == null || nb.getFirstName().isBlank()) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn first name is required"),
					HttpStatus.BAD_REQUEST
				);
			}
			if (nb.getSecondName() == null || nb.getSecondName().isBlank()) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn last name is required"),
					HttpStatus.BAD_REQUEST
				);
			}
			if (nb.getBabySex() == null || nb.getBabySex().isBlank()) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn sex is required"),
					HttpStatus.BAD_REQUEST
				);
			}
			if (nb.getBirthDate() == null) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn birth date is required"),
					HttpStatus.BAD_REQUEST
				);
			}
			if (nb.getBirthWeight() == null) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn birth weight is required"),
					HttpStatus.BAD_REQUEST
				);
			}
		}
		List<Typology> deliveryTypes = typologyManager.getTypologies(Family.DELIVERYTYPE);
		return deliveryTypes.stream()
			.filter(type -> deliveryDTO.getDeliveryTypeCode().equals(type.getCode()))
			.findFirst()
			.orElseThrow(() -> new OHAPIException(
				new OHExceptionMessage("Invalid delivery type code: " + deliveryDTO.getDeliveryTypeCode()),
				HttpStatus.BAD_REQUEST
			));
	}

	private Pregnancy findPregnancyOrThrow(Integer id) throws OHServiceException {
		return pregnancyRepository.findById(id)
			.orElseThrow(() -> new OHAPIException(
				new OHExceptionMessage("Pregnancy not found with id: " + id),
				HttpStatus.NOT_FOUND
			));
	}

	private PregnancyVisit findVisitForPregnancyOrThrow(Integer pregnancyId, Integer visitId) throws OHServiceException {
		PregnancyVisit visit = visitRepository.findById(visitId)
			.orElseThrow(() -> new OHAPIException(
				new OHExceptionMessage("Pregnancy visit not found with id: " + visitId),
				HttpStatus.NOT_FOUND
			));
		if (visit.getPregnancy() == null || !Objects.equals(visit.getPregnancy().getId(), pregnancyId)) {
			throw new OHAPIException(
				new OHExceptionMessage("Visit " + visitId + " does not belong to pregnancy " + pregnancyId),
				HttpStatus.NOT_FOUND
			);
		}
		return visit;
	}

	private Typology validateAndResolveVisitInput(Pregnancy pregnancy, PregnancyVisitDTO visitDTO) throws OHServiceException {
		if (visitDTO == null || visitDTO.getVisitDate() == null) {
			throw new OHAPIException(
				new OHExceptionMessage("Visit date is required"),
				HttpStatus.BAD_REQUEST
			);
		}
		if (visitDTO.getVisitDate().isAfter(LocalDateTime.now())) {
			throw new OHAPIException(
				new OHExceptionMessage("Visit date cannot be in the future"),
				HttpStatus.BAD_REQUEST
			);
		}
		if (pregnancy.getDate() != null
			&& visitDTO.getVisitDate().toLocalDate().isBefore(pregnancy.getDate().toLocalDate())) {
			throw new OHAPIException(
				new OHExceptionMessage("Visit date cannot be before pregnancy registration date"),
				HttpStatus.BAD_REQUEST
			);
		}
		if (visitDTO.getVisitTypeCode() == null || visitDTO.getVisitTypeCode().isBlank()) {
			throw new OHAPIException(
				new OHExceptionMessage("Visit typology is required"),
				HttpStatus.BAD_REQUEST
			);
		}
		Typology visitType = typologyManager.getTypologyByCode(visitDTO.getVisitTypeCode().trim());
		if (visitType == null) {
			throw new OHAPIException(
				new OHExceptionMessage("Visit typology not found: " + visitDTO.getVisitTypeCode()),
				HttpStatus.BAD_REQUEST
			);
		}
		return visitType;
	}

	private LocalDateTime resolveOutcomeDate(Pregnancy pregnancy, Map<Integer, LocalDateTime> deliveryDates) {
		LocalDateTime deliveryDate = deliveryDates.get(pregnancy.getId());
		if (deliveryDate != null) {
			return deliveryDate;
		}
		if (pregnancy.getStatus() == PregnancyStatus.COMPLETED || pregnancy.getStatus() == PregnancyStatus.TERMINATED) {
			return pregnancy.getLastModifiedDate();
		}
		return null;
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
