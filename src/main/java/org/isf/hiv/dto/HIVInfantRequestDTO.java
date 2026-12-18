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
package org.isf.hiv.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.isf.hiv.model.HIVInfant.FeedingType;
import org.isf.hiv.model.HIVInfant.HIVInfantStatus;

public class HIVInfantRequestDTO {

	@NotNull(message = "maternity.hiv.patient_required")
	private Integer patientCode;
	@NotNull(message = "maternity.hiv.parent_required")
	private Integer motherCode;
	private LocalDateTime registrationDate;
	private Double birthWeight;
	private Integer gestationalAge;
	private FeedingType feedingType;
	@NotNull(message = "maternity.hiv.status_required")
	private HIVInfantStatus status;
	private LocalDate followUpStartDate;
	private LocalDate followUpEndDate;
	private String notes;
	private Integer lock;
	@Valid
	private HIVVisitRequestDTO firstVisit;

	@NotNull
	public Integer getPatientCode() { return patientCode; }
	public void setPatientCode(Integer patientCode) { this.patientCode = patientCode; }
	public Integer getMotherCode() { return motherCode; }
	public void setMotherCode(Integer motherCode) { this.motherCode = motherCode; }
	@NotNull
	public LocalDateTime getRegistrationDate() { return registrationDate; }
	public void setRegistrationDate(LocalDateTime registrationDate) { this.registrationDate = registrationDate; }
	public Double getBirthWeight() { return birthWeight; }
	public void setBirthWeight(Double birthWeight) { this.birthWeight = birthWeight; }
	public Integer getGestationalAge() { return gestationalAge; }
	public void setGestationalAge(Integer gestationalAge) { this.gestationalAge = gestationalAge; }
	public FeedingType getFeedingType() { return feedingType; }
	public void setFeedingType(FeedingType feedingType) { this.feedingType = feedingType; }
	public HIVInfantStatus getStatus() { return status; }
	public void setStatus(HIVInfantStatus status) { this.status = status; }
	@NotNull
	public LocalDate getFollowUpStartDate() { return followUpStartDate; }
	public void setFollowUpStartDate(LocalDate followUpStartDate) { this.followUpStartDate = followUpStartDate; }
	public LocalDate getFollowUpEndDate() { return followUpEndDate; }
	public void setFollowUpEndDate(LocalDate followUpEndDate) { this.followUpEndDate = followUpEndDate; }
	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }
	public Integer getLock() { return lock; }
	public void setLock(Integer lock) { this.lock = lock; }
	public HIVVisitRequestDTO getFirstVisit() { return firstVisit; }
	public void setFirstVisit(HIVVisitRequestDTO firstVisit) { this.firstVisit = firstVisit; }
}
