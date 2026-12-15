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

import org.isf.hiv.model.HIVVisit.PCRResult;

public class HIVVisitDTO {

	private Integer id;
	private Integer infantId;
	private LocalDateTime visitDate;
	private Integer ageMonths;
	private Double weight;
	private Double height;
	private PCRResult pcrResult;
	private Double viralLoad;
	private Integer cd4Count;
	private Integer cd4Percent;
	private Double hemoglobin;
	private Integer adherence;
	private LocalDate nextAppointmentDate;
	private String notes;
	private Integer lock;

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }
	public Integer getInfantId() { return infantId; }
	public void setInfantId(Integer infantId) { this.infantId = infantId; }
	public LocalDateTime getVisitDate() { return visitDate; }
	public void setVisitDate(LocalDateTime visitDate) { this.visitDate = visitDate; }
	public Integer getAgeMonths() { return ageMonths; }
	public void setAgeMonths(Integer ageMonths) { this.ageMonths = ageMonths; }
	public Double getWeight() { return weight; }
	public void setWeight(Double weight) { this.weight = weight; }
	public Double getHeight() { return height; }
	public void setHeight(Double height) { this.height = height; }
	public PCRResult getPcrResult() { return pcrResult; }
	public void setPcrResult(PCRResult pcrResult) { this.pcrResult = pcrResult; }
	public Double getViralLoad() { return viralLoad; }
	public void setViralLoad(Double viralLoad) { this.viralLoad = viralLoad; }
	public Integer getCd4Count() { return cd4Count; }
	public void setCd4Count(Integer cd4Count) { this.cd4Count = cd4Count; }
	public Integer getCd4Percent() { return cd4Percent; }
	public void setCd4Percent(Integer cd4Percent) { this.cd4Percent = cd4Percent; }
	public Double getHemoglobin() { return hemoglobin; }
	public void setHemoglobin(Double hemoglobin) { this.hemoglobin = hemoglobin; }
	public Integer getAdherence() { return adherence; }
	public void setAdherence(Integer adherence) { this.adherence = adherence; }
	public LocalDate getNextAppointmentDate() { return nextAppointmentDate; }
	public void setNextAppointmentDate(LocalDate nextAppointmentDate) { this.nextAppointmentDate = nextAppointmentDate; }
	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }
	public Integer getLock() { return lock; }
	public void setLock(Integer lock) { this.lock = lock; }
}
