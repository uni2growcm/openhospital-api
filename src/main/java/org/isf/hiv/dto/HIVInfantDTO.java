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
import java.util.List;

import org.isf.hiv.model.HIVInfant.FeedingType;
import org.isf.hiv.model.HIVInfant.HIVInfantStatus;
import org.isf.hiv.model.HIVVisit;
import org.isf.patient.dto.PatientDTO;

public class HIVInfantDTO {

	private Integer id;
	private PatientDTO patient;
	private PatientDTO mother;
	private HIVInfantStatus status;
	private FeedingType feedingType;
	private LocalDateTime registrationDate;
	private Double birthWeight;
	private Integer gestationalAge;
	private LocalDate followUpStartDate;
	private LocalDate followUpEndDate;
	private String notes;
	private Integer ageMonths;
	private LocalDateTime lastVisitDate;
	private HIVVisit.PCRResult lastPCRResult;
	private LocalDate nextAppointmentDate;
	private List<HIVVisitDTO> visits;
	private Integer lock;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public PatientDTO getPatient() {
		return patient;
	}

	public void setPatient(PatientDTO patient) {
		this.patient = patient;
	}

	public PatientDTO getMother() {
		return mother;
	}

	public void setMother(PatientDTO mother) {
		this.mother = mother;
	}

	public HIVInfantStatus getStatus() {
		return status;
	}

	public void setStatus(HIVInfantStatus status) {
		this.status = status;
	}

	public FeedingType getFeedingType() {
		return feedingType;
	}

	public void setFeedingType(FeedingType feedingType) {
		this.feedingType = feedingType;
	}

	public LocalDateTime getRegistrationDate() {
		return registrationDate;
	}

	public void setRegistrationDate(LocalDateTime registrationDate) {
		this.registrationDate = registrationDate;
	}

	public Double getBirthWeight() {
		return birthWeight;
	}

	public void setBirthWeight(Double birthWeight) {
		this.birthWeight = birthWeight;
	}

	public Integer getGestationalAge() {
		return gestationalAge;
	}

	public void setGestationalAge(Integer gestationalAge) {
		this.gestationalAge = gestationalAge;
	}

	public LocalDate getFollowUpStartDate() {
		return followUpStartDate;
	}

	public void setFollowUpStartDate(LocalDate followUpStartDate) {
		this.followUpStartDate = followUpStartDate;
	}

	public LocalDate getFollowUpEndDate() {
		return followUpEndDate;
	}

	public void setFollowUpEndDate(LocalDate followUpEndDate) {
		this.followUpEndDate = followUpEndDate;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public Integer getAgeMonths() {
		return ageMonths;
	}

	public void setAgeMonths(Integer ageMonths) {
		this.ageMonths = ageMonths;
	}

	public LocalDateTime getLastVisitDate() {
		return lastVisitDate;
	}

	public void setLastVisitDate(LocalDateTime lastVisitDate) {
		this.lastVisitDate = lastVisitDate;
	}

	public HIVVisit.PCRResult getLastPCRResult() {
		return lastPCRResult;
	}

	public void setLastPCRResult(HIVVisit.PCRResult lastPCRResult) {
		this.lastPCRResult = lastPCRResult;
	}

	public LocalDate getNextAppointmentDate() {
		return nextAppointmentDate;
	}

	public void setNextAppointmentDate(LocalDate nextAppointmentDate) {
		this.nextAppointmentDate = nextAppointmentDate;
	}

	public List<HIVVisitDTO> getVisits() {
		return visits;
	}

	public void setVisits(List<HIVVisitDTO> visits) {
		this.visits = visits;
	}

	public Integer getLock() {
		return lock;
	}

	public void setLock(Integer lock) {
		this.lock = lock;
	}
}
