/*
 * Open Hospital (www.open-hospital.org)
 * Copyright © 2006-2026 Informatici Senza Frontiere (info@informaticisenzafrontiere.org)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * https://www.gnu.org/licenses/gpl-3.0-standalone.html
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.isf.maternity.rest;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.isf.maternity.dto.*;
import org.isf.maternity.manager.FamilyPlanningBrowserManager;
import org.isf.maternity.manager.FamilyPlanningMethodHistoryBrowserManager;
import org.isf.maternity.manager.FamilyPlanningVisitBrowserManager;
import org.isf.maternity.model.*;
import org.isf.maternity.mapper.FamilyPlanningMapper;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "Family Planning")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping(value = "/familyplannings", produces = MediaType.APPLICATION_JSON_VALUE)
public class FamilyPlanningController {

    private static final Logger LOGGER = LoggerFactory.getLogger(FamilyPlanningController.class);
    private static final int MAX_PAGE_SIZE = 200;

    private final FamilyPlanningBrowserManager familyPlanningManager;
    private final FamilyPlanningVisitBrowserManager visitManager;
    private final FamilyPlanningMethodHistoryBrowserManager methodHistoryManager;
    private final PatientBrowserManager patientManager;
    private final TypologyBrowserManager typologyManager;
    private final FamilyPlanningMapper mapper;

    public FamilyPlanningController(
        FamilyPlanningBrowserManager familyPlanningManager,
        FamilyPlanningVisitBrowserManager visitManager,
        FamilyPlanningMethodHistoryBrowserManager methodHistoryManager,
        PatientBrowserManager patientManager,
        TypologyBrowserManager typologyManager,
        FamilyPlanningMapper mapper
    ) {
        this.familyPlanningManager = familyPlanningManager;
        this.visitManager = visitManager;
        this.methodHistoryManager = methodHistoryManager;
        this.patientManager = patientManager;
        this.typologyManager = typologyManager;
        this.mapper = mapper;
    }

    @GetMapping
    public FamilyPlanningSearchResponseDTO search(
        @RequestParam(required = false) String patient,
        @RequestParam(required = false) String methodCode,
        @RequestParam(required = false) FPStatus status,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationFrom,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registrationTo,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitFrom,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitTo,
        @RequestParam(required = false) String visitTypeCode,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "100") int size
    ) throws OHServiceException {
        validateSearchRange(registrationFrom, registrationTo, "registration");
        validateSearchRange(visitFrom, visitTo, "visit");
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new OHAPIException(new OHExceptionMessage("Invalid page or size."), HttpStatus.BAD_REQUEST);
        }

        String patientSearch = normalize(patient);
        Integer patientCode = parsePatientCode(patientSearch);
        String normalizedMethodCode = normalize(methodCode);
        String normalizedVisitTypeCode = normalize(visitTypeCode);
        LocalDateTime registrationStart = startOfDay(registrationFrom);
        LocalDateTime registrationEnd = endOfDay(registrationTo);
        LocalDateTime visitStart = startOfDay(visitFrom);
        LocalDateTime visitEnd = endOfDay(visitTo);

        Page<FamilyPlanning> result = searchPage(
            patientCode,
            patientSearch,
            normalizedMethodCode,
            status,
            registrationStart,
            registrationEnd,
            visitStart,
            visitEnd,
            normalizedVisitTypeCode,
            page,
            size
        );

        Map<FPStatus, Long> counts = new EnumMap<>(FPStatus.class);

        FamilyPlanningSearchResponseDTO response = new FamilyPlanningSearchResponseDTO();
        List<FamilyPlanningDTO> familyPlannings = new ArrayList<>();
        for (FamilyPlanning familyPlanning : result.getContent()) {
            familyPlannings.add(mapSummary(familyPlanning));
        }
        response.setData(familyPlannings);
        response.setCounts(counts);
        response.setTotalElements(result.getTotalElements());
        response.setPage(page);
        response.setSize(size);
        return response;
    }

    @GetMapping("/{id}")
    public FamilyPlanningDTO getFamilyPlanning(@PathVariable int id) throws OHServiceException {
        return mapDetail(requireFamilyPlanning(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional(rollbackFor = Exception.class)
    public FamilyPlanningDTO createFamilyPlanning(
        @Valid @RequestBody FamilyPlanningRequestDTO request
    ) throws OHServiceException {
        Patient patient = requirePatient(request.getPatientCode());
        Typology method = requireTypology(request.getMethodCode(), Family.FAMILYPLANNINGMETHODTYPE);
        FamilyPlanning familyPlanning = new FamilyPlanning(patient, request.getRegistrationDate());
        if (request.getStatus() == FPStatus.STOPPED) {
            throw new OHAPIException(
                new OHExceptionMessage("Use the stop action to set status to STOPPED."),
                HttpStatus.BAD_REQUEST
            );
        }
        familyPlanning.setStatus(request.getStatus() != null ? request.getStatus() : FPStatus.ACTIVE);
        familyPlanning.setCurrentMethod(method);
        familyPlanning.setNotes(request.getNotes());

        FamilyPlanning created = familyPlanningManager.newFamilyPlanning(familyPlanning);
        FamilyPlanningMethodHistory initialHistory = new FamilyPlanningMethodHistory(
            created,
            method,
            request.getRegistrationDate().toLocalDate()
        );
        methodHistoryManager.newMethodHistory(initialHistory);
        return mapDetail(created);
    }

    @PutMapping("/{id}")
    @Transactional(rollbackFor = Exception.class)
    public FamilyPlanningDTO updateFamilyPlanning(
        @PathVariable int id,
        @Valid @RequestBody FamilyPlanningRequestDTO request
    ) throws OHServiceException {
        FamilyPlanning familyPlanning = requireFamilyPlanning(id);
        Patient patient = requirePatient(request.getPatientCode());
        Typology method = requireTypology(request.getMethodCode(), Family.FAMILYPLANNINGMETHODTYPE);
        familyPlanning.setPatient(patient);
        familyPlanning.setCurrentMethod(method);
        if (request.getStatus() != null) {
            if (request.getStatus() == FPStatus.STOPPED && familyPlanning.getStatus() != FPStatus.STOPPED) {
                throw new OHAPIException(
                    new OHExceptionMessage("Use the stop action to set status to STOPPED."),
                    HttpStatus.BAD_REQUEST
                );
            }
            familyPlanning.setStatus(request.getStatus());
        }
        familyPlanning.setRegistrationDate(request.getRegistrationDate());
        familyPlanning.setNotes(request.getNotes());
        familyPlanning.setLock(request.getLock());
        familyPlanningManager.updateFamilyPlanning(familyPlanning);
        return mapDetail(familyPlanning);
    }

    @DeleteMapping("/{id}")
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteFamilyPlanning(@PathVariable int id) throws OHServiceException {
        FamilyPlanning familyPlanning = requireFamilyPlanning(id);
        for (FamilyPlanningVisit visit : visitManager.getVisitsByFamilyPlanning(id)) {
            visitManager.deleteVisit(visit);
        }
        familyPlanningManager.deleteFamilyPlanning(familyPlanning);
        return true;
    }

    @PostMapping("/{id}/stop")
    @Transactional(rollbackFor = Exception.class)
    public FamilyPlanningDTO stopFamilyPlanning(
        @PathVariable int id,
        @Valid @RequestBody FamilyPlanningStatusChangeDTO request
    ) throws OHServiceException {
        FamilyPlanning familyPlanning = requireFamilyPlanning(id);
        closeCurrentMethod(familyPlanning, request.getDate(), request.getReason());
        familyPlanningManager.stopFamilyPlanning(
            id,
            request.getDate().atStartOfDay(),
            request.getReason()
        );
        return mapDetail(requireFamilyPlanning(id));
    }

    @PostMapping("/{id}/change-method")
    @Transactional(rollbackFor = Exception.class)
    public FamilyPlanningDTO changeMethod(
        @PathVariable int id,
        @Valid @RequestBody FamilyPlanningMethodChangeDTO request
    ) throws OHServiceException {
        FamilyPlanning familyPlanning = requireFamilyPlanning(id);
        Typology newMethod = requireTypology(request.getMethodCode(), Family.FAMILYPLANNINGMETHODTYPE);
        if (familyPlanning.getCurrentMethod() != null &&
            familyPlanning.getCurrentMethod().getCode().equals(newMethod.getCode())) {
            throw new OHAPIException(new OHExceptionMessage("The method is already selected."), HttpStatus.BAD_REQUEST);
        }

        closeCurrentMethod(familyPlanning, request.getDate(), request.getReason());
        familyPlanning.setCurrentMethod(newMethod);
        familyPlanning.setStatus(FPStatus.CHANGED);
        familyPlanningManager.updateFamilyPlanning(familyPlanning);
        methodHistoryManager.newMethodHistory(
            new FamilyPlanningMethodHistory(familyPlanning, newMethod, request.getDate())
        );
        return mapDetail(requireFamilyPlanning(id));
    }

    @PostMapping("/{id}/visits")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional(rollbackFor = Exception.class)
    public FamilyPlanningVisitDTO createVisit(
        @PathVariable int id,
        @Valid @RequestBody FamilyPlanningVisitRequestDTO request
    ) throws OHServiceException {
        FamilyPlanning familyPlanning = requireFamilyPlanning(id);
        validateVisitDates(request);
        Typology visitType = requireTypology(request.getVisitTypeCode(), Family.FAMILYPLANNINGVISITTYPE);
        FamilyPlanningVisit visit = new FamilyPlanningVisit(familyPlanning, request.getVisitDate(), visitType);
        visit.setNextAppointmentDate(request.getNextAppointmentDate());
        visit.setNotes(request.getNotes());
        return mapper.map2DTO(visitManager.newVisit(visit));
    }

    @PutMapping("/{id}/visits/{visitId}")
    @Operation(operationId = "updateFamilyPlanningVisit")
    @Transactional(rollbackFor = Exception.class)
    public FamilyPlanningVisitDTO updateVisit(
        @PathVariable int id,
        @PathVariable int visitId,
        @Valid @RequestBody FamilyPlanningVisitRequestDTO request
    ) throws OHServiceException {
        FamilyPlanningVisit visit = requireVisit(id, visitId);
        validateVisitDates(request);
        visit.setVisitDate(request.getVisitDate());
        visit.setVisitType(requireTypology(request.getVisitTypeCode(), Family.FAMILYPLANNINGVISITTYPE));
        visit.setNextAppointmentDate(request.getNextAppointmentDate());
        visit.setNotes(request.getNotes());
        visit.setLock(request.getLock());
        return mapper.map2DTO(visitManager.updateVisit(visit));
    }

    private void validateVisitDates(FamilyPlanningVisitRequestDTO request) throws OHAPIException {
        if (request.getNextAppointmentDate() != null
            && request.getVisitDate() != null
            && request.getNextAppointmentDate().isBefore(request.getVisitDate().toLocalDate())) {
            throw new OHAPIException(
                new OHExceptionMessage("Next appointment date cannot be before visit date."),
                HttpStatus.BAD_REQUEST
            );
        }
    }

    @DeleteMapping("/{id}/visits/{visitId}")
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteVisit(@PathVariable int id, @PathVariable int visitId) throws OHServiceException {
        visitManager.deleteVisit(requireVisit(id, visitId));
        return true;
    }

    private Page<FamilyPlanning> searchPage(
        Integer patientCode,
        String patientSearch,
        String methodCode,
        FPStatus status,
        LocalDateTime registrationFrom,
        LocalDateTime registrationTo,
        LocalDateTime visitFrom,
        LocalDateTime visitTo,
        String visitTypeCode,
        int page,
        int size
    ) throws OHServiceException {
        return familyPlanningManager.searchFamilyPlanningsByFilters(
            patientCode,
            patientSearch,
            methodCode,
            status,
            registrationFrom,
            registrationTo,
            visitFrom,
            visitTo,
            visitTypeCode,
            page,
            size
        );
    }

    private FamilyPlanningDTO mapSummary(FamilyPlanning familyPlanning) throws OHServiceException {
        FamilyPlanningDTO dto = mapper.map2DTO(familyPlanning);
                  dto.setVisitsCount(visitManager.countVisits(familyPlanning.getId()));
        FamilyPlanningVisit lastVisit = visitManager.getLastVisit(familyPlanning.getId());
        if (lastVisit != null) {
            dto.setNextAppointmentDate(lastVisit.getNextAppointmentDate());
        }
        return dto;
    }

    private FamilyPlanningDTO mapDetail(FamilyPlanning familyPlanning) throws OHServiceException {
        FamilyPlanningDTO dto = mapSummary(familyPlanning);
        dto.setMethodHistory(
            methodHistoryManager.getMethodHistoryByFamilyPlanning(familyPlanning.getId())
                .stream()
                .sorted(Comparator.comparing(FamilyPlanningMethodHistory::getStartDate))
                .map(mapper::map2DTO)
                .toList()
        );
        dto.setVisits(
            visitManager.getVisitsByFamilyPlanning(familyPlanning.getId())
                .stream()
                .map(mapper::map2DTO)
                .toList()
        );
        return dto;
    }

    private FamilyPlanning requireFamilyPlanning(int id) throws OHServiceException {
        FamilyPlanning familyPlanning = familyPlanningManager.getFamilyPlanningById(id);
        if (familyPlanning == null) {
            throw new OHAPIException(new OHExceptionMessage("Family Planning not found."), HttpStatus.NOT_FOUND);
        }
        return familyPlanning;
    }

    private FamilyPlanningVisit requireVisit(int familyPlanningId, int visitId) throws OHServiceException {
        return visitManager.getVisitsByFamilyPlanning(familyPlanningId)
            .stream()
            .filter(visit -> visit.getId().equals(visitId))
            .findFirst()
            .orElseThrow(() ->
                new OHAPIException(new OHExceptionMessage("Family Planning visit not found."), HttpStatus.NOT_FOUND)
            );
    }

    private Patient requirePatient(Integer patientCode) throws OHServiceException {
        Patient patient = patientManager.getPatientById(patientCode);
        if (patient == null) {
            throw new OHAPIException(new OHExceptionMessage("Patient not found."), HttpStatus.NOT_FOUND);
        }
        return patient;
    }

    private Typology requireTypology(String code, Family expectedFamily) throws OHServiceException {
        Typology typology = typologyManager.getTypologyByCode(code);
        if (typology == null || typology.getFamily() != expectedFamily) {
            throw new OHAPIException(
                new OHExceptionMessage("Typology not found for family " + expectedFamily + "."),
                HttpStatus.BAD_REQUEST
            );
        }
        return typology;
    }

    private void closeCurrentMethod(FamilyPlanning familyPlanning, LocalDate date, String reason)
        throws OHServiceException {
        List<FamilyPlanningMethodHistory> histories =
            methodHistoryManager.getMethodHistoryByFamilyPlanning(familyPlanning.getId());
        FamilyPlanningMethodHistory currentHistory = histories.stream()
            .max(Comparator.comparing(FamilyPlanningMethodHistory::getStartDate))
            .orElse(null);
        if (currentHistory != null) {
            currentHistory.setEndDate(date);
            currentHistory.setStopReason(reason);
            methodHistoryManager.updateMethodHistory(currentHistory);
        }
    }

    private void validateSearchRange(LocalDate from, LocalDate to, String name) throws OHServiceException {
        if (from != null && to != null && from.isAfter(to)) {
            throw new OHAPIException(
                new OHExceptionMessage("The " + name + " start date must not be after its end date."),
                HttpStatus.BAD_REQUEST
            );
        }
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static Integer parsePatientCode(String patient) {
        if (patient == null) {
            return null;
        }
        try {
            return Integer.valueOf(patient);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static LocalDateTime startOfDay(LocalDate date) {
        return date == null ? null : date.atStartOfDay();
    }

    private static LocalDateTime endOfDay(LocalDate date) {
        return date == null ? null : date.atTime(LocalTime.MAX);
    }

}
