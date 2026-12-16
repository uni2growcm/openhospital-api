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

import org.isf.maternity.dto.NewbornDTO;
import org.isf.maternity.dto.PregnancyDeliveryDTO;
import org.isf.maternity.model.HivStatus;
import org.isf.maternity.model.Newborn;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyDelivery;
import org.isf.patient.model.Patient;
import org.isf.shared.GenericMapper;
import org.isf.typology.model.Typology;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class PregnancyDeliveryMapper extends GenericMapper<PregnancyDelivery, PregnancyDeliveryDTO> {

	public PregnancyDeliveryMapper() {
		super(PregnancyDelivery.class, PregnancyDeliveryDTO.class);
	}

	@Override
	public PregnancyDeliveryDTO map2DTO(PregnancyDelivery delivery) {
		return map2DTO(delivery, Collections.emptyList());
	}

	public PregnancyDeliveryDTO map2DTO(PregnancyDelivery delivery, List<Newborn> newborns) {
		if (delivery == null) {
			return null;
		}
		PregnancyDeliveryDTO dto = new PregnancyDeliveryDTO();
		dto.setId(delivery.getId());
		if (delivery.getPregnancy() != null) {
			dto.setPregnancyId(delivery.getPregnancy().getId());
		}
		dto.setDeliveryDate(delivery.getDeliveryDate());
		dto.setLaborOnsetDateTime(delivery.getLaborOnsetDateTime());
		dto.setRuptureMembranesDateTime(delivery.getRuptureMembranesDateTime());
		Typology deliveryType = delivery.getDeliveryType();
		if (deliveryType != null) {
			dto.setDeliveryTypeCode(deliveryType.getCode());
			dto.setDeliveryTypeDescription(deliveryType.getDescription());
		}
		dto.setDeliveryMode(delivery.getDeliveryMode());
		dto.setIndication(delivery.getIndication());
		dto.setAnesthesiaUsed(delivery.getAnesthesiaUsed());
		dto.setPerinealIntegrity(delivery.getPerinealIntegrity());
		dto.setPlacentaComplete(delivery.isPlacentaComplete());
		dto.setPlacentaWeight(delivery.getPlacentaWeight());
		dto.setEstimatedBloodLoss(delivery.getEstimatedBloodLoss());
		dto.setAttendingClinicianId(delivery.getAttendingClinicianId());
		dto.setFatherName(delivery.getFatherName());
		dto.setFatherAge(delivery.getFatherAge());
		dto.setFatherBirthplace(delivery.getFatherBirthplace());
		dto.setFatherProfession(delivery.getFatherProfession());
		dto.setFatherPhone(delivery.getFatherPhone());
		dto.setFatherAddress(delivery.getFatherAddress());
		dto.setFeedingMode(delivery.getFeedingMode());
		dto.setNote(delivery.getNote());
		dto.setLochia(delivery.getLochia());
		if (newborns != null) {
			dto.setNewborns(newborns.stream().map(this::mapNewborn2DTO).toList());
			if (!newborns.isEmpty() && newborns.get(0).getBabyPatient() != null) {
				Patient firstBaby = newborns.get(0).getBabyPatient();
				dto.setMotherAlive(firstBaby.getMother() != 'D');
				dto.setFatherAlive(firstBaby.getFather() != 'D');
			}
		}
		return dto;
	}

	public NewbornDTO mapNewborn2DTO(Newborn newborn) {
		if (newborn == null) {
			return null;
		}
		NewbornDTO dto = new NewbornDTO();
		dto.setId(newborn.getId());
		Patient baby = newborn.getBabyPatient();
		if (baby != null) {
			dto.setBabyPatientCode(baby.getCode());
			dto.setBabyName(baby.getName());
			dto.setFirstName(baby.getFirstName());
			dto.setSecondName(baby.getSecondName());
			dto.setBabySex(String.valueOf(baby.getSex()));
		}
		dto.setBirthDate(newborn.getBirthDate());
		dto.setNeonatalStatus(newborn.getNeonatalStatus());
		dto.setBirthOrder(newborn.getBirthOrder());
		dto.setBirthWeight(newborn.getBirthWeight());
		dto.setBirthLength(newborn.getBirthLength());
		dto.setHeadCircumference(newborn.getHeadCircumference());
		dto.setApgarScore1Min(newborn.getApgarScore1Min());
		dto.setApgarScore5Min(newborn.getApgarScore5Min());
		dto.setResuscitationRequired(newborn.getResuscitationRequired());
		dto.setComplication(newborn.getComplication());
		dto.setCryTime(newborn.getCryTime());
		dto.setCongenitalAnomalies(newborn.getCongenitalAnomalies());
		dto.setHivStatus(newborn.getHivStatus());
		return dto;
	}

	public void applyDtoToEntity(
		PregnancyDeliveryDTO dto,
		PregnancyDelivery delivery,
		Pregnancy pregnancy,
		Typology deliveryType
	) {
		delivery.setPregnancy(pregnancy);
		delivery.setDeliveryType(deliveryType);
		delivery.setDeliveryDate(dto.getDeliveryDate());
		delivery.setLaborOnsetDateTime(dto.getLaborOnsetDateTime());
		delivery.setRuptureMembranesDateTime(dto.getRuptureMembranesDateTime());
		delivery.setDeliveryMode(dto.getDeliveryMode());
		delivery.setIndication(dto.getIndication());
		delivery.setAnesthesiaUsed(dto.getAnesthesiaUsed());
		delivery.setPerinealIntegrity(dto.getPerinealIntegrity());
		delivery.setPlacentaComplete(dto.getPlacentaComplete());
		delivery.setPlacentaWeight(dto.getPlacentaWeight());
		delivery.setEstimatedBloodLoss(dto.getEstimatedBloodLoss());
		delivery.setAttendingClinicianId(dto.getAttendingClinicianId());
		delivery.setFatherName(dto.getFatherName());
		delivery.setFatherAge(dto.getFatherAge());
		delivery.setFatherBirthplace(dto.getFatherBirthplace());
		delivery.setFatherProfession(dto.getFatherProfession());
		delivery.setFatherPhone(dto.getFatherPhone());
		delivery.setFatherAddress(dto.getFatherAddress());
		delivery.setFeedingMode(dto.getFeedingMode());
		delivery.setNote(dto.getNote());
		delivery.setLochia(dto.getLochia());
	}

	public void applyNewbornDtoToEntity(
		NewbornDTO dto,
		Newborn newborn,
		PregnancyDelivery delivery,
		Pregnancy pregnancy,
		PregnancyDeliveryDTO deliveryDto
	) {
		Patient baby = newborn.getBabyPatient() != null ? newborn.getBabyPatient() : new Patient();
		String firstName = dto.getFirstName() != null ? dto.getFirstName().trim() : "";
		String secondName = dto.getSecondName() != null ? dto.getSecondName().trim() : "";
		baby.setFirstName(firstName);
		baby.setSecondName(secondName);
		baby.setName((firstName + " " + secondName).trim());
		baby.setSex("M".equalsIgnoreCase(dto.getBabySex()) ? 'M' : 'F');
		if (dto.getBirthDate() != null) {
			baby.setBirthDate(dto.getBirthDate().toLocalDate());
		}
		Patient mother = pregnancy.getPatient();
		if (mother != null) {
			baby.setAddress(mother.getAddress());
			baby.setCity(mother.getCity());
			baby.setMotherName(mother.getName());
		}
		String fatherName = deliveryDto.getFatherName() != null ? deliveryDto.getFatherName().trim() : "";
		baby.setFatherName(fatherName);
		baby.setMother(Boolean.FALSE.equals(deliveryDto.getMotherAlive()) ? 'D' : 'A');
		baby.setFather(Boolean.FALSE.equals(deliveryDto.getFatherAlive()) ? 'D' : 'A');

		newborn.setBabyPatient(baby);
		newborn.setDelivery(delivery);
		newborn.setBirthDate(dto.getBirthDate());
		newborn.setNeonatalStatus(dto.getNeonatalStatus());
		newborn.setBirthOrder(dto.getBirthOrder());
		newborn.setBirthWeight(dto.getBirthWeight());
		newborn.setBirthLength(dto.getBirthLength());
		newborn.setHeadCircumference(dto.getHeadCircumference());
		newborn.setApgarScore1Min(dto.getApgarScore1Min());
		newborn.setApgarScore5Min(dto.getApgarScore5Min());
		newborn.setResuscitationRequired(dto.getResuscitationRequired());
		newborn.setComplication(dto.getComplication());
		newborn.setCryTime(dto.getCryTime());
		newborn.setCongenitalAnomalies(dto.getCongenitalAnomalies());
		newborn.setHivStatus(dto.getHivStatus() != null ? dto.getHivStatus() : HivStatus.UNKNOWN);
	}
}
