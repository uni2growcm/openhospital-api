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
import org.isf.maternity.model.PregnancyStatus;
import org.isf.maternity.model.RiskLevel;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PregnancyDTO {

	@Schema(description = "Pregnancy identifier", example = "3021")
	private Integer id;

	@Schema(description = "Patient code", example = "20455")
	private Integer patientCode;

	@Schema(description = "Patient full name", example = "Mbida Christelle")
	private String patientName;

	@Schema(description = "Patient age in years", example = "27")
	private Integer patientAge;

	@Schema(description = "Pregnancy registration date")
	private LocalDateTime date;

	@Schema(description = "Last menstrual period (LMP) date")
	private LocalDateTime lmp;

	@Schema(description = "Estimated due date calculated from LMP")
	private LocalDateTime eddLmp;

	@Schema(description = "Estimated due date adjusted by ultrasound")
	private LocalDateTime eddScan;

	@Schema(description = "Gravidity (total number of pregnancies)", example = "3")
	private Integer gravidity;

	@Schema(description = "Parity (number of viable pregnancies)", example = "2")
	private Integer parity;

	@Schema(description = "Number of miscarriages", example = "0")
	private Integer miscarriages;

	@Schema(description = "Risk level", example = "HIGH")
	private RiskLevel riskLevel;

	@Schema(description = "Pregnancy status", example = "ONGOING")
	private PregnancyStatus status;

	@Schema(description = "Next scheduled antenatal visit date")
	private LocalDate nextVisitDate;

	@Schema(description = "Delivery or termination outcome date")
	private LocalDateTime outcomeDate;

	public PregnancyDTO() {
	}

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
