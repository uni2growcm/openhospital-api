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
package org.isf.maternity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import org.isf.maternity.model.PregnancyStatus;
import org.isf.maternity.model.RiskLevel;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Class representing a pregnancy")
public class PregnancyDTO {

	@Schema(description = "Pregnancy identifier", example = "3021")
	private Integer id;

	@NotNull
	@Schema(description = "Patient code", example = "20455")
	private Integer patientCode;

	@Schema(description = "Patient full name", example = "Mbida Christelle")
	private String patientName;

	@Schema(description = "Patient age in years", example = "27")
	private Integer patientAge;

	@Schema(description = "Patient sex", example = "F")
	private String patientSex;

	@Schema(description = "Pregnancy registration date and time")
	private LocalDateTime date;

	@Schema(description = "Last menstrual period (LMP) date")
	private LocalDateTime lmp;

	@Schema(description = "Estimated due date calculated from LMP")
	private LocalDateTime eddLmp;

	@Schema(description = "Estimated due date adjusted by ultrasound")
	private LocalDateTime eddScan;

	@Schema(description = "Total number of pregnancies (gravidity)", example = "3")
	private Integer gravidity;

	@Schema(description = "Number of viable deliveries (parity)", example = "2")
	private Integer parity;

	@Schema(description = "Number of miscarriages/abortions", example = "0")
	private Integer miscarriages;

	@Schema(description = "Number of term deliveries (>= 37 weeks)", example = "2")
	private Integer termDeliveries;

	@Schema(description = "Number of preterm deliveries (< 37 weeks)", example = "0")
	private Integer pretermDeliveries;

	@Schema(description = "Number of stillbirths", example = "0")
	private Integer stillbirths;

	@Schema(description = "Number of living children", example = "2")
	private Integer livingChildren;

	@Schema(description = "Number of deceased children", example = "0")
	private Integer deceasedChildren;

	@Schema(description = "Desired number of children", example = "4")
	private Integer desiredChildren;

	@Schema(description = "Currently breastfeeding (Y or N)", example = "N")
	private String breastfeeding;

	@Schema(description = "Age of last child - years", example = "3")
	private Integer lastChildYears;

	@Schema(description = "Age of last child - months", example = "2")
	private Integer lastChildMonths;

	@Schema(description = "Age of last child - weeks", example = "0")
	private Integer lastChildWeeks;

	@Schema(description = "Age of last child - days", example = "0")
	private Integer lastChildDays;

	@Schema(description = "Pregnancy risk level")
	private RiskLevel riskLevel;

	@Schema(description = "Pregnancy status")
	private PregnancyStatus status;

	@Schema(description = "Optimistic lock version")
	private Integer lock;

	@Schema(description = "Next scheduled antenatal visit date")
	private LocalDate nextVisitDate;

	@Schema(description = "Delivery or termination outcome date")
	private LocalDateTime outcomeDate;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getPatientCode() {
		return patientCode;
	}

	public void setPatientCode(Integer patientCode) {
		this.patientCode = patientCode;
	}

	public String getPatientName() {
		return patientName;
	}

	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}

	public Integer getPatientAge() {
		return patientAge;
	}

	public void setPatientAge(Integer patientAge) {
		this.patientAge = patientAge;
	}

	public String getPatientSex() {
		return patientSex;
	}

	public void setPatientSex(String patientSex) {
		this.patientSex = patientSex;
	}

	public LocalDateTime getDate() {
		return date;
	}

	public void setDate(LocalDateTime date) {
		this.date = date;
	}

	public LocalDateTime getLmp() {
		return lmp;
	}

	public void setLmp(LocalDateTime lmp) {
		this.lmp = lmp;
	}

	public LocalDateTime getEddLmp() {
		return eddLmp;
	}

	public void setEddLmp(LocalDateTime eddLmp) {
		this.eddLmp = eddLmp;
	}

	public LocalDateTime getEddScan() {
		return eddScan;
	}

	public void setEddScan(LocalDateTime eddScan) {
		this.eddScan = eddScan;
	}

	public Integer getGravidity() {
		return gravidity;
	}

	public void setGravidity(Integer gravidity) {
		this.gravidity = gravidity;
	}

	public Integer getParity() {
		return parity;
	}

	public void setParity(Integer parity) {
		this.parity = parity;
	}

	public Integer getMiscarriages() {
		return miscarriages;
	}

	public void setMiscarriages(Integer miscarriages) {
		this.miscarriages = miscarriages;
	}

	public Integer getTermDeliveries() {
		return termDeliveries;
	}

	public void setTermDeliveries(Integer termDeliveries) {
		this.termDeliveries = termDeliveries;
	}

	public Integer getPretermDeliveries() {
		return pretermDeliveries;
	}

	public void setPretermDeliveries(Integer pretermDeliveries) {
		this.pretermDeliveries = pretermDeliveries;
	}

	public Integer getStillbirths() {
		return stillbirths;
	}

	public void setStillbirths(Integer stillbirths) {
		this.stillbirths = stillbirths;
	}

	public Integer getLivingChildren() {
		return livingChildren;
	}

	public void setLivingChildren(Integer livingChildren) {
		this.livingChildren = livingChildren;
	}

	public Integer getDeceasedChildren() {
		return deceasedChildren;
	}

	public void setDeceasedChildren(Integer deceasedChildren) {
		this.deceasedChildren = deceasedChildren;
	}

	public Integer getDesiredChildren() {
		return desiredChildren;
	}

	public void setDesiredChildren(Integer desiredChildren) {
		this.desiredChildren = desiredChildren;
	}

	public String getBreastfeeding() {
		return breastfeeding;
	}

	public void setBreastfeeding(String breastfeeding) {
		this.breastfeeding = breastfeeding;
	}

	public Integer getLastChildYears() {
		return lastChildYears;
	}

	public void setLastChildYears(Integer lastChildYears) {
		this.lastChildYears = lastChildYears;
	}

	public Integer getLastChildMonths() {
		return lastChildMonths;
	}

	public void setLastChildMonths(Integer lastChildMonths) {
		this.lastChildMonths = lastChildMonths;
	}

	public Integer getLastChildWeeks() {
		return lastChildWeeks;
	}

	public void setLastChildWeeks(Integer lastChildWeeks) {
		this.lastChildWeeks = lastChildWeeks;
	}

	public Integer getLastChildDays() {
		return lastChildDays;
	}

	public void setLastChildDays(Integer lastChildDays) {
		this.lastChildDays = lastChildDays;
	}

	public RiskLevel getRiskLevel() {
		return riskLevel;
	}

	public void setRiskLevel(RiskLevel riskLevel) {
		this.riskLevel = riskLevel;
	}

	public PregnancyStatus getStatus() {
		return status;
	}

	public void setStatus(PregnancyStatus status) {
		this.status = status;
	}

	public Integer getLock() {
		return lock;
	}

	public void setLock(Integer lock) {
		this.lock = lock;
	}

	public LocalDate getNextVisitDate() {
		return nextVisitDate;
	}

	public void setNextVisitDate(LocalDate nextVisitDate) {
		this.nextVisitDate = nextVisitDate;
	}

	public LocalDateTime getOutcomeDate() {
		return outcomeDate;
	}

	public void setOutcomeDate(LocalDateTime outcomeDate) {
		this.outcomeDate = outcomeDate;
	}
}
