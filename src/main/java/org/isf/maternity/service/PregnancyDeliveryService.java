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
package org.isf.maternity.service;

import org.isf.maternity.dto.NewbornDTO;
import org.isf.maternity.dto.PregnancyDeliveryDTO;
import org.isf.maternity.manager.NewBornBrowserManager;
import org.isf.maternity.manager.PregnancyBrowserManager;
import org.isf.maternity.manager.PregnancyDeliveryBrowserManager;
import org.isf.maternity.mapper.PregnancyDeliveryMapper;
import org.isf.maternity.model.Newborn;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyDelivery;
import org.isf.maternity.model.PregnancyStatus;
import org.isf.shared.exceptions.OHAPIException;
import org.isf.typology.manager.TypologyBrowserManager;
import org.isf.typology.model.Family;
import org.isf.typology.model.Typology;
import org.isf.utils.exception.OHServiceException;
import org.isf.utils.exception.model.OHExceptionMessage;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class PregnancyDeliveryService {

	private final PregnancyBrowserManager pregnancyManager;

	private final PregnancyDeliveryBrowserManager deliveryManager;

	private final NewBornBrowserManager newbornManager;

	private final TypologyBrowserManager typologyManager;

	private final PregnancyDeliveryMapper deliveryMapper;

	public PregnancyDeliveryService(
		PregnancyBrowserManager pregnancyManager,
		PregnancyDeliveryBrowserManager deliveryManager,
		NewBornBrowserManager newbornManager,
		TypologyBrowserManager typologyManager,
		PregnancyDeliveryMapper deliveryMapper
	) {
		this.pregnancyManager = pregnancyManager;
		this.deliveryManager = deliveryManager;
		this.newbornManager = newbornManager;
		this.typologyManager = typologyManager;
		this.deliveryMapper = deliveryMapper;
	}

	@Transactional(rollbackFor = Exception.class)
	public PregnancyDeliveryDTO createDelivery(Pregnancy pregnancy, PregnancyDeliveryDTO deliveryDTO) throws OHServiceException {
		if (deliveryManager.getDeliveryByPregnancy(pregnancy.getId()) != null) {
			throw new OHAPIException(
				new OHExceptionMessage("Delivery already exists for pregnancy id: " + pregnancy.getId()),
				HttpStatus.CONFLICT
			);
		}
		Typology deliveryType = validateAndResolveDeliveryInput(pregnancy, deliveryDTO);
		PregnancyDelivery delivery = new PregnancyDelivery();
		deliveryMapper.applyDtoToEntity(deliveryDTO, delivery, pregnancy, deliveryType);
		PregnancyDelivery savedDelivery = deliveryManager.newDelivery(delivery);
		pregnancyManager.closePregnancy(pregnancy.getId(), PregnancyStatus.COMPLETED);

		List<Newborn> savedNewborns = new ArrayList<>();
		for (NewbornDTO nbDto : deliveryDTO.getNewborns()) {
			Newborn newborn = new Newborn();
			deliveryMapper.applyNewbornDtoToEntity(nbDto, newborn, savedDelivery, pregnancy, deliveryDTO);
			savedNewborns.add(newbornManager.newNewborn(newborn));
		}
		return deliveryMapper.map2DTO(savedDelivery, savedNewborns);
	}

	@Transactional(rollbackFor = Exception.class)
	public PregnancyDeliveryDTO updateDelivery(Pregnancy pregnancy, PregnancyDeliveryDTO deliveryDTO) throws OHServiceException {
		PregnancyDelivery existing = deliveryManager.getDeliveryByPregnancy(pregnancy.getId());
		if (existing == null) {
			throw new OHAPIException(
				new OHExceptionMessage("Delivery not found for pregnancy id: " + pregnancy.getId()),
				HttpStatus.NOT_FOUND
			);
		}
		Typology deliveryType = validateAndResolveDeliveryInput(pregnancy, deliveryDTO);
		deliveryMapper.applyDtoToEntity(deliveryDTO, existing, pregnancy, deliveryType);
		PregnancyDelivery updatedDelivery = deliveryManager.updateDelivery(existing);
		pregnancyManager.closePregnancy(pregnancy.getId(), PregnancyStatus.COMPLETED);

		List<Newborn> currentNewborns = newbornManager.getNewbornsByDelivery(updatedDelivery.getId());
		Map<Integer, Newborn> existingById = new HashMap<>();
		for (Newborn current : currentNewborns) {
			if (current.getId() != null) {
				existingById.put(current.getId(), current);
			}
		}

		Set<Integer> retainedIds = new HashSet<>();
		List<Newborn> savedNewborns = new ArrayList<>();
		for (NewbornDTO nbDto : deliveryDTO.getNewborns()) {
			Newborn existingNb = nbDto.getId() != null ? existingById.get(nbDto.getId()) : null;
			if (existingNb != null) {
				deliveryMapper.applyNewbornDtoToEntity(nbDto, existingNb, updatedDelivery, pregnancy, deliveryDTO);
				savedNewborns.add(newbornManager.updateNewborn(existingNb));
				retainedIds.add(existingNb.getId());
			} else {
				Newborn newborn = new Newborn();
				deliveryMapper.applyNewbornDtoToEntity(nbDto, newborn, updatedDelivery, pregnancy, deliveryDTO);
				savedNewborns.add(newbornManager.newNewborn(newborn));
			}
		}

		for (Newborn current : currentNewborns) {
			if (current.getId() != null && !retainedIds.contains(current.getId())) {
				newbornManager.deleteNewborn(current);
			}
		}

		return deliveryMapper.map2DTO(updatedDelivery, savedNewborns);
	}

	private Typology validateAndResolveDeliveryInput(Pregnancy pregnancy, PregnancyDeliveryDTO deliveryDTO) throws OHServiceException {
		if (deliveryDTO == null || deliveryDTO.getDeliveryDate() == null) {
			throw new OHAPIException(
				new OHExceptionMessage("Delivery date is required"),
				HttpStatus.BAD_REQUEST
			);
		}
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime deliveryDate = deliveryDTO.getDeliveryDate();
		if (deliveryDate.isAfter(now)) {
			throw new OHAPIException(
				new OHExceptionMessage("Delivery date cannot be in the future"),
				HttpStatus.BAD_REQUEST
			);
		}
		if (pregnancy.getLmp() != null && deliveryDate.toLocalDate().isBefore(pregnancy.getLmp().toLocalDate())) {
			throw new OHAPIException(
				new OHExceptionMessage("Delivery date cannot be before LMP date"),
				HttpStatus.BAD_REQUEST
			);
		}
		if (deliveryDTO.getDeliveryTypeCode() == null || deliveryDTO.getDeliveryTypeCode().isBlank()) {
			throw new OHAPIException(
				new OHExceptionMessage("Delivery type is required"),
				HttpStatus.BAD_REQUEST
			);
		}
		if (deliveryDTO.getNewborns() == null || deliveryDTO.getNewborns().isEmpty()) {
			throw new OHAPIException(
				new OHExceptionMessage("At least one newborn is required"),
				HttpStatus.BAD_REQUEST
			);
		}
		if (deliveryDTO.getFatherPhone() != null && !deliveryDTO.getFatherPhone().isBlank()) {
			String phone = deliveryDTO.getFatherPhone().trim();
			if (!phone.matches("^[0-9+\\s\\-().]+$") || phone.replaceAll("\\D", "").length() < 6) {
				throw new OHAPIException(
					new OHExceptionMessage("Invalid father phone number"),
					HttpStatus.BAD_REQUEST
				);
			}
		}

		Set<Integer> seenBirthOrders = new HashSet<>();
		for (NewbornDTO nb : deliveryDTO.getNewborns()) {
			if (nb.getFirstName() == null || nb.getFirstName().isBlank()) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn first name is required"),
					HttpStatus.BAD_REQUEST
				);
			}
			if (nb.getSecondName() == null || nb.getSecondName().isBlank()) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn last name is required"),
					HttpStatus.BAD_REQUEST
				);
			}
			if (nb.getBabySex() == null || nb.getBabySex().isBlank()) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn sex is required"),
					HttpStatus.BAD_REQUEST
				);
			}
			String normalizedSex = nb.getBabySex().trim().toUpperCase(Locale.ROOT);
			if (!"M".equals(normalizedSex) && !"F".equals(normalizedSex)) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn sex must be 'M' or 'F'"),
					HttpStatus.BAD_REQUEST
				);
			}
			if (nb.getBirthDate() == null) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn birth date is required"),
					HttpStatus.BAD_REQUEST
				);
			}
			if (nb.getBirthDate().isAfter(now)) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn birth date cannot be in the future"),
					HttpStatus.BAD_REQUEST
				);
			}
			if (nb.getBirthDate().isBefore(deliveryDate)) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn birth date cannot be before delivery date"),
					HttpStatus.BAD_REQUEST
				);
			}
			if (nb.getBirthWeight() == null || nb.getBirthWeight() <= 0) {
				throw new OHAPIException(
					new OHExceptionMessage("Newborn birth weight must be greater than 0"),
					HttpStatus.BAD_REQUEST
				);
			}
			if (nb.getBirthOrder() != null && !nb.getBirthOrder().isBlank()) {
				int order;
				try {
					order = Integer.parseInt(nb.getBirthOrder().trim());
				} catch (NumberFormatException ex) {
					throw new OHAPIException(
						new OHExceptionMessage("Newborn birth order must be a positive integer"),
						HttpStatus.BAD_REQUEST
					);
				}
				if (order < 1) {
					throw new OHAPIException(
						new OHExceptionMessage("Newborn birth order must be a positive integer"),
						HttpStatus.BAD_REQUEST
					);
				}
				if (!seenBirthOrders.add(order)) {
					throw new OHAPIException(
						new OHExceptionMessage("Duplicate newborn birth order: " + order),
						HttpStatus.BAD_REQUEST
					);
				}
			}
		}

		List<Typology> deliveryTypes = typologyManager.getTypologies(Family.DELIVERYTYPE);
		return deliveryTypes.stream()
			.filter(type -> deliveryDTO.getDeliveryTypeCode().equals(type.getCode()))
			.findFirst()
			.orElseThrow(() -> new OHAPIException(
				new OHExceptionMessage("Invalid delivery type code: " + deliveryDTO.getDeliveryTypeCode()),
				HttpStatus.BAD_REQUEST
			));
	}
}
