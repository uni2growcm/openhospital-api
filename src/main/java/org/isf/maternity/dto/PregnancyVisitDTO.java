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

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Class representing a pregnancy consultation visit (prenatal or postnatal)")
public class PregnancyVisitDTO {

	@Schema(description = "Visit identifier", example = "101")
	private Integer id;

	@Schema(description = "Pregnancy identifier", example = "3021")
	private Integer pregnancyId;

	@Schema(description = "Visit date and time")
	private LocalDateTime visitDate;

	@Schema(description = "Visit typology code", example = "ANC4")
	private String visitTypeCode;

	@Schema(description = "Visit typology description", example = "ANC 4")
	private String visitTypeDescription;

	@Schema(description = "Gestational age at visit (weeks+days)", example = "32+1")
	private String gestationalAge;

	@Schema(description = "Maternal weight in kg", example = "70.5")
	private Double maternalWeight;

	@Schema(description = "Systolic blood pressure (mmHg)", example = "142")
	private Integer systolicBP;

	@Schema(description = "Diastolic blood pressure (mmHg)", example = "92")
	private Integer diastolicBP;

	@Schema(description = "Body temperature in Celsius", example = "36.8")
	private Double temperature;

	@Schema(description = "Fundal height in cm", example = "31.0")
	private Double fundalHeight;

	@Schema(description = "Abdominal circumference in cm", example = "95.0")
	private Double abdominalCircumference;

	@Schema(description = "Fetal heart rate in bpm", example = "142")
	private Integer fetalHeartRate;

	@Schema(description = "Fetal presentation", example = "Cephalic")
	private String fetalPresentation;

	@Schema(description = "Cephalic engagement")
	private String cephalicEngagement;

	@Schema(description = "Edema presence", example = "Mild")
	private String edemaPresence;

	@Schema(description = "Conjunctiva status")
	private String conjunctivaStatus;

	@Schema(description = "Lower limbs examination")
	private String lowerLimbs;

	@Schema(description = "Breasts examination")
	private String breasts;

	@Schema(description = "Vaginal examination")
	private String vaginalExam;

	@Schema(description = "Urine protein result", example = "+")
	private String urineProtein;

	@Schema(description = "Urine glucose result", example = "Neg")
	private String urineGlucose;

	@Schema(description = "Next scheduled appointment date")
	private LocalDate nextAppointmentDate;

	@Schema(description = "Clinical notes and observations")
	private String clinicalNotes;

	@Schema(description = "Whether the visit occurred after delivery (postnatal)")
	private Boolean postnatal;

	@Schema(description = "Optimistic lock version")
	private Integer lock;

	public PregnancyVisitDTO() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getPregnancyId() {
		return pregnancyId;
	}

	public void setPregnancyId(Integer pregnancyId) {
		this.pregnancyId = pregnancyId;
	}

	public LocalDateTime getVisitDate() {
		return visitDate;
	}

	public void setVisitDate(LocalDateTime visitDate) {
		this.visitDate = visitDate;
	}

	public String getVisitTypeCode() {
		return visitTypeCode;
	}

	public void setVisitTypeCode(String visitTypeCode) {
		this.visitTypeCode = visitTypeCode;
	}

	public String getVisitTypeDescription() {
		return visitTypeDescription;
	}

	public void setVisitTypeDescription(String visitTypeDescription) {
		this.visitTypeDescription = visitTypeDescription;
	}

	public String getGestationalAge() {
		return gestationalAge;
	}

	public void setGestationalAge(String gestationalAge) {
		this.gestationalAge = gestationalAge;
	}

	public Double getMaternalWeight() {
		return maternalWeight;
	}

	public void setMaternalWeight(Double maternalWeight) {
		this.maternalWeight = maternalWeight;
	}

	public Integer getSystolicBP() {
		return systolicBP;
	}

	public void setSystolicBP(Integer systolicBP) {
		this.systolicBP = systolicBP;
	}

	public Integer getDiastolicBP() {
		return diastolicBP;
	}

	public void setDiastolicBP(Integer diastolicBP) {
		this.diastolicBP = diastolicBP;
	}

	public Double getTemperature() {
		return temperature;
	}

	public void setTemperature(Double temperature) {
		this.temperature = temperature;
	}

	public Double getFundalHeight() {
		return fundalHeight;
	}

	public void setFundalHeight(Double fundalHeight) {
		this.fundalHeight = fundalHeight;
	}

	public Double getAbdominalCircumference() {
		return abdominalCircumference;
	}

	public void setAbdominalCircumference(Double abdominalCircumference) {
		this.abdominalCircumference = abdominalCircumference;
	}

	public Integer getFetalHeartRate() {
		return fetalHeartRate;
	}

	public void setFetalHeartRate(Integer fetalHeartRate) {
		this.fetalHeartRate = fetalHeartRate;
	}

	public String getFetalPresentation() {
		return fetalPresentation;
	}

	public void setFetalPresentation(String fetalPresentation) {
		this.fetalPresentation = fetalPresentation;
	}

	public String getCephalicEngagement() {
		return cephalicEngagement;
	}

	public void setCephalicEngagement(String cephalicEngagement) {
		this.cephalicEngagement = cephalicEngagement;
	}

	public String getEdemaPresence() {
		return edemaPresence;
	}

	public void setEdemaPresence(String edemaPresence) {
		this.edemaPresence = edemaPresence;
	}

	public String getConjunctivaStatus() {
		return conjunctivaStatus;
	}

	public void setConjunctivaStatus(String conjunctivaStatus) {
		this.conjunctivaStatus = conjunctivaStatus;
	}

	public String getLowerLimbs() {
		return lowerLimbs;
	}

	public void setLowerLimbs(String lowerLimbs) {
		this.lowerLimbs = lowerLimbs;
	}

	public String getBreasts() {
		return breasts;
	}

	public void setBreasts(String breasts) {
		this.breasts = breasts;
	}

	public String getVaginalExam() {
		return vaginalExam;
	}

	public void setVaginalExam(String vaginalExam) {
		this.vaginalExam = vaginalExam;
	}

	public String getUrineProtein() {
		return urineProtein;
	}

	public void setUrineProtein(String urineProtein) {
		this.urineProtein = urineProtein;
	}

	public String getUrineGlucose() {
		return urineGlucose;
	}

	public void setUrineGlucose(String urineGlucose) {
		this.urineGlucose = urineGlucose;
	}

	public LocalDate getNextAppointmentDate() {
		return nextAppointmentDate;
	}

	public void setNextAppointmentDate(LocalDate nextAppointmentDate) {
		this.nextAppointmentDate = nextAppointmentDate;
	}

	public String getClinicalNotes() {
		return clinicalNotes;
	}

	public void setClinicalNotes(String clinicalNotes) {
		this.clinicalNotes = clinicalNotes;
	}

	public Boolean getPostnatal() {
		return postnatal;
	}

	public void setPostnatal(Boolean postnatal) {
		this.postnatal = postnatal;
	}

	public Integer getLock() {
		return lock;
	}

	public void setLock(Integer lock) {
		this.lock = lock;
	}
}
