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
package org.isf.maternity.mapper;

import org.isf.maternity.dto.PregnancyVisitDTO;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyVisit;
import org.isf.shared.GenericMapper;
import org.isf.typology.model.Typology;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class PregnancyVisitMapper extends GenericMapper<PregnancyVisit, PregnancyVisitDTO> {

	public PregnancyVisitMapper() {
		super(PregnancyVisit.class, PregnancyVisitDTO.class);
	}

	@Override
	public PregnancyVisitDTO map2DTO(PregnancyVisit visit) {
		return map2DTO(visit, null);
	}

	public PregnancyVisitDTO map2DTO(PregnancyVisit visit, LocalDateTime deliveryDate) {
		if (visit == null) {
			return null;
		}
		PregnancyVisitDTO dto = new PregnancyVisitDTO();
		dto.setId(visit.getId());
		if (visit.getPregnancy() != null) {
			dto.setPregnancyId(visit.getPregnancy().getId());
		}
		dto.setVisitDate(visit.getVisitDate());
		Typology visitType = visit.getVisitType();
		if (visitType != null) {
			dto.setVisitTypeCode(visitType.getCode());
			dto.setVisitTypeDescription(visitType.getDescription());
		}
		dto.setGestationalAge(visit.getGestationalAge());
		dto.setMaternalWeight(visit.getMaternalWeight());
		dto.setSystolicBP(visit.getSystolicBP());
		dto.setDiastolicBP(visit.getDiastolicBP());
		dto.setTemperature(visit.getTemperature());
		dto.setFundalHeight(visit.getFundalHeight());
		dto.setAbdominalCircumference(visit.getAbdominalCircumference());
		dto.setFetalHeartRate(visit.getFetalHeartRate());
		dto.setFetalPresentation(visit.getFetalPresentation());
		dto.setCephalicEngagement(visit.getCephalicEngagement());
		dto.setEdemaPresence(visit.getEdemaPresence());
		dto.setConjunctivaStatus(visit.getConjunctivaStatus());
		dto.setLowerLimbs(visit.getLowerLimbs());
		dto.setBreasts(visit.getBreasts());
		dto.setVaginalExam(visit.getVaginalExam());
		dto.setUrineProtein(visit.getUrineProtein());
		dto.setUrineGlucose(visit.getUrineGlucose());
		dto.setNextAppointmentDate(visit.getNextAppointmentDate());
		dto.setClinicalNotes(visit.getClinicalNotes());
		boolean isPostnatal = deliveryDate != null
			&& visit.getVisitDate() != null
			&& visit.getVisitDate().isAfter(deliveryDate);
		dto.setPostnatal(isPostnatal);
		dto.setLock(visit.getLock());
		return dto;
	}

	public void applyDtoToEntity(
		PregnancyVisitDTO dto,
		PregnancyVisit visit,
		Pregnancy pregnancy,
		Typology visitType
	) {
		visit.setPregnancy(pregnancy);
		visit.setVisitType(visitType);
		visit.setVisitDate(dto.getVisitDate());
		visit.setMaternalWeight(dto.getMaternalWeight());
		visit.setSystolicBP(dto.getSystolicBP());
		visit.setDiastolicBP(dto.getDiastolicBP());
		visit.setTemperature(dto.getTemperature());
		visit.setFundalHeight(dto.getFundalHeight());
		visit.setAbdominalCircumference(dto.getAbdominalCircumference());
		visit.setFetalHeartRate(dto.getFetalHeartRate());
		visit.setFetalPresentation(trimToNull(dto.getFetalPresentation()));
		visit.setCephalicEngagement(trimToNull(dto.getCephalicEngagement()));
		visit.setEdemaPresence(trimToNull(dto.getEdemaPresence()));
		visit.setConjunctivaStatus(trimToNull(dto.getConjunctivaStatus()));
		visit.setLowerLimbs(trimToNull(dto.getLowerLimbs()));
		visit.setBreasts(trimToNull(dto.getBreasts()));
		visit.setVaginalExam(trimToNull(dto.getVaginalExam()));
		visit.setUrineProtein(trimToNull(dto.getUrineProtein()));
		visit.setUrineGlucose(trimToNull(dto.getUrineGlucose()));
		visit.setNextAppointmentDate(dto.getNextAppointmentDate());
		visit.setClinicalNotes(trimToNull(dto.getClinicalNotes()));
	}

	private String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}
