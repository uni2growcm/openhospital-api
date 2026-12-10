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
import org.isf.maternity.dto.PregnancyDTO;
import org.isf.maternity.dto.PregnancyStatsDTO;
import org.isf.maternity.manager.PregnancyBrowserManager;
import org.isf.maternity.mapper.PregnancyMapper;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyStatus;
import org.isf.maternity.model.RiskLevel;
import org.isf.utils.exception.OHServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@Tag(name = "Pregnancies")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping(value = "/pregnancies", produces = MediaType.APPLICATION_JSON_VALUE)
public class PregnancyController {

	private static final Logger LOGGER = LoggerFactory.getLogger(PregnancyController.class);

	private final PregnancyBrowserManager pregnancyManager;

	private final PregnancyMapper pregnancyMapper;

	public PregnancyController(PregnancyBrowserManager pregnancyManager, PregnancyMapper pregnancyMapper) {
		this.pregnancyManager = pregnancyManager;
		this.pregnancyMapper = pregnancyMapper;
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
		return pregnancies.map(pregnancyMapper::map2DTO);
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

		List<Pregnancy> filtered = pregnancyManager.findAllFiltered(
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

		LocalDate today = LocalDate.now();
		LocalDate in14Days = today.plusDays(14);
		LocalDate in7Days = today.plusDays(7);

		long ongoingCount = 0;
		long completedCount = 0;
		long terminatedCount = 0;
		long highRiskCount = 0;
		long dueIn14DaysCount = 0;
		long visitsThisWeekCount = 0;
		List<LocalDate> dueDates = new ArrayList<>();

		for (Pregnancy pregnancy : filtered) {
			PregnancyStatus st = pregnancy.getStatus();
			if (st == PregnancyStatus.ONGOING) {
				ongoingCount++;
				if (pregnancy.getRiskLevel() == RiskLevel.HIGH) {
					highRiskCount++;
				}
				LocalDateTime edd = pregnancy.getEddScan() != null ? pregnancy.getEddScan() : pregnancy.getEddLmp();
				if (edd != null) {
					LocalDate eddDate = edd.toLocalDate();
					if (!eddDate.isBefore(today) && !eddDate.isAfter(in14Days)) {
						dueIn14DaysCount++;
						dueDates.add(eddDate);
					}
				}
				LocalDate nextVisit = pregnancyMapper.resolveNextVisitDate(pregnancy.getId());
				if (nextVisit != null && !nextVisit.isBefore(today) && !nextVisit.isAfter(in7Days)) {
					visitsThisWeekCount++;
				}
			} else if (st == PregnancyStatus.COMPLETED) {
				completedCount++;
			} else if (st == PregnancyStatus.TERMINATED) {
				terminatedCount++;
			}
		}

		PregnancyStatsDTO stats = new PregnancyStatsDTO();
		stats.setTotalCount(filtered.size());
		stats.setOngoingCount(ongoingCount);
		stats.setCompletedCount(completedCount);
		stats.setTerminatedCount(terminatedCount);
		stats.setHighRiskCount(highRiskCount);
		stats.setDueIn14DaysCount(dueIn14DaysCount);
		stats.setDueIn14DaysDates(dueDates);
		stats.setVisitsThisWeekCount(visitsThisWeekCount);
		return stats;
	}
}
