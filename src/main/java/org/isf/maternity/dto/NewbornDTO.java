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
import org.isf.maternity.model.CryTime;
import org.isf.maternity.model.HivStatus;
import org.isf.maternity.model.NeonatalStatus;

import java.time.LocalDateTime;

@Schema(description = "Class representing a newborn linked to a pregnancy delivery")
public class NewbornDTO {

	@Schema(description = "Newborn identifier", example = "12")
	private Integer id;

	@Schema(description = "Baby patient code", example = "20901")
	private Integer babyPatientCode;

	@Schema(description = "Baby full name")
	private String babyName;

	@Schema(description = "Baby first name")
	private String firstName;

	@Schema(description = "Baby last name")
	private String secondName;

	@Schema(description = "Baby sex", example = "F")
	private String babySex;

	@Schema(description = "Birth date and time")
	private LocalDateTime birthDate;

	@Schema(description = "Neonatal status")
	private NeonatalStatus neonatalStatus;

	@Schema(description = "Birth order", example = "1")
	private String birthOrder;

	@Schema(description = "Birth weight in grams", example = "3200")
	private Double birthWeight;

	@Schema(description = "Birth length in cm", example = "50.0")
	private Double birthLength;

	@Schema(description = "Head circumference in cm", example = "34.0")
	private Double headCircumference;

	@Schema(description = "APGAR score at 1 minute", example = "9")
	private Integer apgarScore1Min;

	@Schema(description = "APGAR score at 5 minutes", example = "10")
	private Integer apgarScore5Min;

	@Schema(description = "Whether resuscitation was required")
	private Boolean resuscitationRequired;

	@Schema(description = "Complication notes")
	private String complication;

	@Schema(description = "Cry time")
	private CryTime cryTime;

	@Schema(description = "Congenital anomalies")
	private String congenitalAnomalies;

	@Schema(description = "HIV status")
	private HivStatus hivStatus;

	public NewbornDTO() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getBabyPatientCode() {
		return babyPatientCode;
	}

	public void setBabyPatientCode(Integer babyPatientCode) {
		this.babyPatientCode = babyPatientCode;
	}

	public String getBabyName() {
		return babyName;
	}

	public void setBabyName(String babyName) {
		this.babyName = babyName;
	}

	public String getBabySex() {
		return babySex;
	}

	public void setBabySex(String babySex) {
		this.babySex = babySex;
	}

	public LocalDateTime getBirthDate() {
		return birthDate;
	}

	public void setBirthDate(LocalDateTime birthDate) {
		this.birthDate = birthDate;
	}

	public NeonatalStatus getNeonatalStatus() {
		return neonatalStatus;
	}

	public void setNeonatalStatus(NeonatalStatus neonatalStatus) {
		this.neonatalStatus = neonatalStatus;
	}

	public String getBirthOrder() {
		return birthOrder;
	}

	public void setBirthOrder(String birthOrder) {
		this.birthOrder = birthOrder;
	}

	public Double getBirthWeight() {
		return birthWeight;
	}

	public void setBirthWeight(Double birthWeight) {
		this.birthWeight = birthWeight;
	}

	public Double getBirthLength() {
		return birthLength;
	}

	public void setBirthLength(Double birthLength) {
		this.birthLength = birthLength;
	}

	public Double getHeadCircumference() {
		return headCircumference;
	}

	public void setHeadCircumference(Double headCircumference) {
		this.headCircumference = headCircumference;
	}

	public Integer getApgarScore1Min() {
		return apgarScore1Min;
	}

	public void setApgarScore1Min(Integer apgarScore1Min) {
		this.apgarScore1Min = apgarScore1Min;
	}

	public Integer getApgarScore5Min() {
		return apgarScore5Min;
	}

	public void setApgarScore5Min(Integer apgarScore5Min) {
		this.apgarScore5Min = apgarScore5Min;
	}

	public Boolean getResuscitationRequired() {
		return resuscitationRequired;
	}

	public void setResuscitationRequired(Boolean resuscitationRequired) {
		this.resuscitationRequired = resuscitationRequired;
	}

	public String getComplication() {
		return complication;
	}

	public void setComplication(String complication) {
		this.complication = complication;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getSecondName() {
		return secondName;
	}

	public void setSecondName(String secondName) {
		this.secondName = secondName;
	}

	public CryTime getCryTime() {
		return cryTime;
	}

	public void setCryTime(CryTime cryTime) {
		this.cryTime = cryTime;
	}

	public String getCongenitalAnomalies() {
		return congenitalAnomalies;
	}

	public void setCongenitalAnomalies(String congenitalAnomalies) {
		this.congenitalAnomalies = congenitalAnomalies;
	}

	public HivStatus getHivStatus() {
		return hivStatus;
	}

	public void setHivStatus(HivStatus hivStatus) {
		this.hivStatus = hivStatus;
	}
}
