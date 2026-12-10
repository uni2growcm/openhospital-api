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

import org.isf.maternity.dto.PregnancyDTO;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyVisit;
import org.isf.maternity.service.PregnancyVisitIoOperationRepository;
import org.isf.patient.model.Patient;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class PregnancyMapper {

	private final PregnancyVisitIoOperationRepository visitRepository;

	public PregnancyMapper(PregnancyVisitIoOperationRepository visitRepository) {
		this.visitRepository = visitRepository;
	}

	public PregnancyDTO map2DTO(Pregnancy pregnancy) {
		if (pregnancy == null) {
			return null;
		}
		PregnancyDTO dto = new PregnancyDTO();
		dto.setId(pregnancy.getId());
		Patient patient = pregnancy.getPatient();
		if (patient != null) {
			dto.setPatientCode(patient.getCode());
			dto.setPatientName(patient.getName());
			dto.setPatientAge(patient.getAge());
		}
		dto.setDate(pregnancy.getDate());
		dto.setLmp(pregnancy.getLmp());
		dto.setEddLmp(pregnancy.getEddLmp());
		dto.setEddScan(pregnancy.getEddScan());
		dto.setGravidity(pregnancy.getGravidity());
		dto.setParity(pregnancy.getParity());
		dto.setMiscarriages(pregnancy.getMiscarriages());
		dto.setRiskLevel(pregnancy.getRiskLevel());
		dto.setStatus(pregnancy.getStatus());
		dto.setNextVisitDate(resolveNextVisitDate(pregnancy.getId()));
		return dto;
	}

	public LocalDate resolveNextVisitDate(Integer pregnancyId) {
		if (pregnancyId == null) {
			return null;
		}
		return visitRepository.findTopByPregnancyIdOrderByVisitDateDesc(pregnancyId)
			.map(PregnancyVisit::getNextAppointmentDate)
			.orElse(null);
	}
}
