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
import org.isf.maternity.dto.PregnancyStatsDTO;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyStats;
import org.isf.maternity.model.PregnancyStatus;
import org.isf.maternity.model.RiskLevel;
import org.isf.patient.model.Patient;
import org.isf.shared.GenericMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class PregnancyMapper extends GenericMapper<Pregnancy, PregnancyDTO> {

	public PregnancyMapper() {
		super(Pregnancy.class, PregnancyDTO.class);
	}

	@Override
	public PregnancyDTO map2DTO(Pregnancy pregnancy) {
		return map2DTO(pregnancy, null, null);
	}

	public PregnancyDTO map2DTO(Pregnancy pregnancy, LocalDate nextVisitDate, LocalDateTime outcomeDate) {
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
			dto.setPatientSex(String.valueOf(patient.getSex()));
		}
		dto.setDate(pregnancy.getDate());
		dto.setLmp(pregnancy.getLmp());
		dto.setEddLmp(pregnancy.getEddLmp());
		dto.setEddScan(pregnancy.getEddScan());
		dto.setGravidity(pregnancy.getGravidity());
		dto.setParity(pregnancy.getParity());
		dto.setMiscarriages(pregnancy.getMiscarriages());
		dto.setTermDeliveries(pregnancy.getTermDeliveries());
		dto.setPretermDeliveries(pregnancy.getPretermDeliveries());
		dto.setStillbirths(pregnancy.getStillbirths());
		dto.setLivingChildren(pregnancy.getLivingChildren());
		dto.setDeceasedChildren(pregnancy.getDeceasedChildren());
		dto.setDesiredChildren(pregnancy.getDesiredChildren());
		dto.setBreastfeeding(pregnancy.getBreastfeeding());
		dto.setLastChildYears(pregnancy.getLastChildYears());
		dto.setLastChildMonths(pregnancy.getLastChildMonths());
		dto.setLastChildWeeks(pregnancy.getLastChildWeeks());
		dto.setLastChildDays(pregnancy.getLastChildDays());
		dto.setRiskLevel(pregnancy.getRiskLevel());
		dto.setStatus(pregnancy.getStatus());
		dto.setLock(pregnancy.getLock());
		dto.setNextVisitDate(nextVisitDate);
		dto.setOutcomeDate(outcomeDate);
		return dto;
	}

	public void applyDtoToModel(PregnancyDTO dto, Pregnancy target, Patient patient) {
		target.setPatient(patient);
		target.setDate(dto.getDate() != null ? dto.getDate() : LocalDateTime.now());
		target.setLmp(dto.getLmp());
		if (dto.getEddLmp() != null) {
			target.setEddLmp(dto.getEddLmp());
		} else if (dto.getLmp() != null) {
			target.setEddLmp(dto.getLmp().plusDays(280));
		} else {
			target.setEddLmp(null);
		}
		target.setEddScan(dto.getEddScan());
		target.setGravidity(dto.getGravidity());
		target.setParity(dto.getParity());
		target.setMiscarriages(dto.getMiscarriages());
		target.setTermDeliveries(dto.getTermDeliveries());
		target.setPretermDeliveries(dto.getPretermDeliveries());
		target.setStillbirths(dto.getStillbirths());
		target.setLivingChildren(dto.getLivingChildren());
		target.setDeceasedChildren(dto.getDeceasedChildren());
		target.setDesiredChildren(dto.getDesiredChildren());
		target.setBreastfeeding(dto.getBreastfeeding());
		target.setLastChildYears(dto.getLastChildYears());
		target.setLastChildMonths(dto.getLastChildMonths());
		target.setLastChildWeeks(dto.getLastChildWeeks());
		target.setLastChildDays(dto.getLastChildDays());
		target.setRiskLevel(dto.getRiskLevel() != null ? dto.getRiskLevel() : RiskLevel.LOW);
		target.setStatus(dto.getStatus() != null ? dto.getStatus() : PregnancyStatus.ONGOING);
	}

	public PregnancyStatsDTO mapStats2DTO(PregnancyStats stats) {
		if (stats == null) {
			return null;
		}
		PregnancyStatsDTO dto = new PregnancyStatsDTO();
		dto.setTotalCount(stats.getTotalCount());
		dto.setOngoingCount(stats.getOngoingCount());
		dto.setCompletedCount(stats.getCompletedCount());
		dto.setTerminatedCount(stats.getTerminatedCount());
		dto.setHighRiskCount(stats.getHighRiskCount());
		dto.setDueIn14DaysCount(stats.getDueIn14DaysCount());
		dto.setDueIn14DaysDates(stats.getDueIn14DaysDates());
		dto.setVisitsThisWeekCount(stats.getVisitsThisWeekCount());
		return dto;
	}
}
