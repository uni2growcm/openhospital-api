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
import org.isf.maternity.model.DeliveryMode;
import org.isf.maternity.model.PerinealIntegrity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "Class representing a pregnancy delivery record")
public class PregnancyDeliveryDTO {

	@Schema(description = "Delivery identifier", example = "55")
	private Integer id;

	@Schema(description = "Pregnancy identifier", example = "3021")
	private Integer pregnancyId;

	@Schema(description = "Delivery date and time")
	private LocalDateTime deliveryDate;

	@Schema(description = "Labor onset date and time")
	private LocalDateTime laborOnsetDateTime;

	@Schema(description = "Rupture of membranes date and time")
	private LocalDateTime ruptureMembranesDateTime;

	@Schema(description = "Delivery typology code")
	private String deliveryTypeCode;

	@Schema(description = "Delivery typology description")
	private String deliveryTypeDescription;

	@Schema(description = "Delivery mode")
	private DeliveryMode deliveryMode;

	@Schema(description = "Indication for assisted/cesarean delivery")
	private String indication;

	@Schema(description = "Anesthesia used")
	private String anesthesiaUsed;

	@Schema(description = "Perineal integrity")
	private PerinealIntegrity perinealIntegrity;

	@Schema(description = "Whether the placenta was complete")
	private Boolean placentaComplete;

	@Schema(description = "Placenta weight in grams")
	private Integer placentaWeight;

	@Schema(description = "Estimated blood loss in ml")
	private Integer estimatedBloodLoss;

	@Schema(description = "Attending clinician identifier")
	private String attendingClinicianId;

	@Schema(description = "Father name")
	private String fatherName;

	@Schema(description = "Father age in years")
	private Integer fatherAge;

	@Schema(description = "Father birthplace")
	private String fatherBirthplace;

	@Schema(description = "Father profession")
	private String fatherProfession;

	@Schema(description = "Father phone number")
	private String fatherPhone;

	@Schema(description = "Father address")
	private String fatherAddress;

	@Schema(description = "Whether the mother is alive")
	private Boolean motherAlive;

	@Schema(description = "Whether the father is alive")
	private Boolean fatherAlive;

	@Schema(description = "Feeding mode")
	private String feedingMode;

	@Schema(description = "Delivery clinical note")
	private String note;

	@Schema(description = "Lochia status")
	private String lochia;

	@Schema(description = "Newborns delivered")
	private List<NewbornDTO> newborns = new ArrayList<>();

	public PregnancyDeliveryDTO() {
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

	public LocalDateTime getDeliveryDate() {
		return deliveryDate;
	}

	public void setDeliveryDate(LocalDateTime deliveryDate) {
		this.deliveryDate = deliveryDate;
	}

	public String getDeliveryTypeCode() {
		return deliveryTypeCode;
	}

	public void setDeliveryTypeCode(String deliveryTypeCode) {
		this.deliveryTypeCode = deliveryTypeCode;
	}

	public String getDeliveryTypeDescription() {
		return deliveryTypeDescription;
	}

	public void setDeliveryTypeDescription(String deliveryTypeDescription) {
		this.deliveryTypeDescription = deliveryTypeDescription;
	}

	public DeliveryMode getDeliveryMode() {
		return deliveryMode;
	}

	public void setDeliveryMode(DeliveryMode deliveryMode) {
		this.deliveryMode = deliveryMode;
	}

	public String getIndication() {
		return indication;
	}

	public void setIndication(String indication) {
		this.indication = indication;
	}

	public String getAnesthesiaUsed() {
		return anesthesiaUsed;
	}

	public void setAnesthesiaUsed(String anesthesiaUsed) {
		this.anesthesiaUsed = anesthesiaUsed;
	}

	public PerinealIntegrity getPerinealIntegrity() {
		return perinealIntegrity;
	}

	public void setPerinealIntegrity(PerinealIntegrity perinealIntegrity) {
		this.perinealIntegrity = perinealIntegrity;
	}

	public Boolean getPlacentaComplete() {
		return placentaComplete;
	}

	public void setPlacentaComplete(Boolean placentaComplete) {
		this.placentaComplete = placentaComplete;
	}

	public Integer getPlacentaWeight() {
		return placentaWeight;
	}

	public void setPlacentaWeight(Integer placentaWeight) {
		this.placentaWeight = placentaWeight;
	}

	public Integer getEstimatedBloodLoss() {
		return estimatedBloodLoss;
	}

	public void setEstimatedBloodLoss(Integer estimatedBloodLoss) {
		this.estimatedBloodLoss = estimatedBloodLoss;
	}

	public String getAttendingClinicianId() {
		return attendingClinicianId;
	}

	public void setAttendingClinicianId(String attendingClinicianId) {
		this.attendingClinicianId = attendingClinicianId;
	}

	public String getFatherName() {
		return fatherName;
	}

	public void setFatherName(String fatherName) {
		this.fatherName = fatherName;
	}

	public String getFeedingMode() {
		return feedingMode;
	}

	public void setFeedingMode(String feedingMode) {
		this.feedingMode = feedingMode;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public String getLochia() {
		return lochia;
	}

	public void setLochia(String lochia) {
		this.lochia = lochia;
	}

	public List<NewbornDTO> getNewborns() {
		return newborns;
	}

	public void setNewborns(List<NewbornDTO> newborns) {
		this.newborns = newborns;
	}

	public LocalDateTime getLaborOnsetDateTime() {
		return laborOnsetDateTime;
	}

	public void setLaborOnsetDateTime(LocalDateTime laborOnsetDateTime) {
		this.laborOnsetDateTime = laborOnsetDateTime;
	}

	public LocalDateTime getRuptureMembranesDateTime() {
		return ruptureMembranesDateTime;
	}

	public void setRuptureMembranesDateTime(LocalDateTime ruptureMembranesDateTime) {
		this.ruptureMembranesDateTime = ruptureMembranesDateTime;
	}

	public Integer getFatherAge() {
		return fatherAge;
	}

	public void setFatherAge(Integer fatherAge) {
		this.fatherAge = fatherAge;
	}

	public String getFatherBirthplace() {
		return fatherBirthplace;
	}

	public void setFatherBirthplace(String fatherBirthplace) {
		this.fatherBirthplace = fatherBirthplace;
	}

	public String getFatherPhone() {
		return fatherPhone;
	}

	public void setFatherPhone(String fatherPhone) {
		this.fatherPhone = fatherPhone;
	}

	public String getFatherProfession() {
		return fatherProfession;
	}

	public void setFatherProfession(String fatherProfession) {
		this.fatherProfession = fatherProfession;
	}

	public String getFatherAddress() {
		return fatherAddress;
	}

	public void setFatherAddress(String fatherAddress) {
		this.fatherAddress = fatherAddress;
	}

	public Boolean getMotherAlive() {
		return motherAlive;
	}

	public void setMotherAlive(Boolean motherAlive) {
		this.motherAlive = motherAlive;
	}

	public Boolean getFatherAlive() {
		return fatherAlive;
	}

	public void setFatherAlive(Boolean fatherAlive) {
		this.fatherAlive = fatherAlive;
	}
}
