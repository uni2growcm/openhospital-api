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
package org.isf.hiv.mapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.isf.hiv.dto.HIVInfantDTO;
import org.isf.hiv.dto.HIVVisitDTO;
import org.isf.hiv.model.HIVInfant;
import org.isf.hiv.model.HIVVisit;
import org.isf.patient.mapper.PatientMapper;
import org.springframework.stereotype.Component;

@Component
public class HIVInfantMapper {

	private final PatientMapper patientMapper;

	public HIVInfantMapper(PatientMapper patientMapper) {
		this.patientMapper = patientMapper;
	}

	public HIVInfantDTO mapSummary(HIVInfant infant, List<HIVVisit> visits) {
		HIVInfantDTO dto = mapInfant(infant);
		if (!visits.isEmpty()) {
			HIVVisit lastVisit = visits.get(0);
			dto.setLastVisitDate(lastVisit.getVisitDate());
			dto.setLastPCRResult(lastVisit.getPcrResult());
			dto.setNextAppointmentDate(lastVisit.getNextAppointmentDate());
		}
		return dto;
	}

	public HIVInfantDTO mapDetail(HIVInfant infant, List<HIVVisit> visits) {
		HIVInfantDTO dto = mapSummary(infant, visits);
		List<HIVVisitDTO> visitDTOs = new ArrayList<>();
		for (HIVVisit visit : visits) {
			visitDTOs.add(mapVisit(visit));
		}
		dto.setVisits(visitDTOs);
		return dto;
	}

	public HIVVisitDTO mapVisit(HIVVisit visit) {
		HIVVisitDTO dto = new HIVVisitDTO();
		dto.setId(visit.getId());
		dto.setInfantId(visit.getHivInfant().getId());
		dto.setVisitDate(visit.getVisitDate());
		dto.setAgeMonths(ageInMonths(visit.getHivInfant().getPatient().getBirthDate(), visit.getVisitDate().toLocalDate()));
		dto.setWeight(visit.getWeight());
		dto.setHeight(visit.getHeight());
		dto.setPcrResult(visit.getPcrResult());
		dto.setViralLoad(visit.getViralLoad());
		dto.setCd4Count(visit.getCd4Count());
		dto.setCd4Percent(visit.getCd4Percent());
		dto.setHemoglobin(visit.getHemoglobin());
		dto.setAdherence(visit.getAdherence());
		dto.setNextAppointmentDate(visit.getNextAppointmentDate());
		dto.setNotes(visit.getNotes());
		dto.setLock(visit.getLock());
		return dto;
	}

	private HIVInfantDTO mapInfant(HIVInfant infant) {
		HIVInfantDTO dto = new HIVInfantDTO();
		dto.setId(infant.getId());
		dto.setPatient(patientMapper.map2DTO(infant.getPatient()));
		if (infant.getMother() != null) {
			dto.setMother(patientMapper.map2DTO(infant.getMother()));
		}
		dto.setStatus(infant.getStatus());
		dto.setFeedingType(infant.getFeedingType());
		dto.setRegistrationDate(infant.getRegistrationDate());
		dto.setBirthWeight(infant.getBirthWeight());
		dto.setGestationalAge(infant.getGestationalAge());
		dto.setFollowUpStartDate(infant.getFollowUpStartDate());
		dto.setFollowUpEndDate(infant.getFollowUpEndDate());
		dto.setNotes(infant.getNotes());
		dto.setAgeMonths(ageInMonths(infant.getPatient().getBirthDate(), LocalDate.now()));
		dto.setLock(infant.getLock());
		return dto;
	}

	private Integer ageInMonths(LocalDate birthDate, LocalDate asOfDate) {
		if (birthDate == null || birthDate.isAfter(asOfDate)) {
			return null;
		}
		return Math.toIntExact(ChronoUnit.MONTHS.between(birthDate, asOfDate));
	}
}
