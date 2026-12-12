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
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.isf.maternity.mapper;

import org.isf.maternity.dto.FamilyPlanningDTO;
import org.isf.maternity.dto.FamilyPlanningMethodHistoryDTO;
import org.isf.maternity.dto.FamilyPlanningVisitDTO;
import org.isf.maternity.model.FamilyPlanning;
import org.isf.maternity.model.FamilyPlanningMethodHistory;
import org.isf.maternity.model.FamilyPlanningVisit;
import org.isf.patient.mapper.PatientMapper;
import org.isf.typology.mapper.TypologyMapper;
import org.springframework.stereotype.Component;

@Component
public class FamilyPlanningMapper {

    private final PatientMapper patientMapper;
    private final TypologyMapper typologyMapper;

    public FamilyPlanningMapper(PatientMapper patientMapper, TypologyMapper typologyMapper) {
        this.patientMapper = patientMapper;
        this.typologyMapper = typologyMapper;
    }

    public FamilyPlanningDTO map2DTO(FamilyPlanning familyPlanning) {
        FamilyPlanningDTO dto = new FamilyPlanningDTO();
        dto.setId(familyPlanning.getId());
        dto.setPatient(patientMapper.map2DTO(familyPlanning.getPatient()));
        dto.setStatus(familyPlanning.getStatus());
        if (familyPlanning.getCurrentMethod() != null) {
            dto.setCurrentMethod(typologyMapper.map2DTO(familyPlanning.getCurrentMethod()));
        }
        dto.setRegistrationDate(familyPlanning.getRegistrationDate());
        dto.setNotes(familyPlanning.getNotes());
        dto.setLock(familyPlanning.getLock());
        return dto;
    }

    public FamilyPlanningMethodHistoryDTO map2DTO(FamilyPlanningMethodHistory history) {
        FamilyPlanningMethodHistoryDTO dto = new FamilyPlanningMethodHistoryDTO();
        dto.setId(history.getId());
        dto.setMethod(typologyMapper.map2DTO(history.getMethod()));
        dto.setStartDate(history.getStartDate());
        dto.setEndDate(history.getEndDate());
        dto.setStopReason(history.getStopReason());
        dto.setLock(history.getLock());
        return dto;
    }

    public FamilyPlanningVisitDTO map2DTO(FamilyPlanningVisit visit) {
        FamilyPlanningVisitDTO dto = new FamilyPlanningVisitDTO();
        dto.setId(visit.getId());
        dto.setVisitDate(visit.getVisitDate());
        dto.setVisitType(typologyMapper.map2DTO(visit.getVisitType()));
        dto.setNextAppointmentDate(visit.getNextAppointmentDate());
        dto.setNotes(visit.getNotes());
        dto.setLock(visit.getLock());
        return dto;
    }
}
