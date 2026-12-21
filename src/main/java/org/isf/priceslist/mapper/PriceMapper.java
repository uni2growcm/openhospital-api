/*
 * Open Hospital (www.open-hospital.org)
 * Copyright © 2006-2023 Informatici Senza Frontiere (info@informaticisenzafrontiere.org)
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
package org.isf.priceslist.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.isf.priceslist.dto.PriceDTO;
import org.isf.priceslist.model.Price;
import org.isf.shared.GenericMapper;
import org.springframework.stereotype.Component;

@Component
public class PriceMapper extends GenericMapper<Price, PriceDTO> {
	public PriceMapper() {
		super(Price.class, PriceDTO.class);
	}

	@Override
	public PriceDTO map2DTO(Price fromObj) {
		PriceDTO dto = super.map2DTO(fromObj);
		if (dto != null && fromObj != null) {
			dto.setDescription(fromObj.getDesc());
			dto.setPrice(fromObj.getPrice());
			dto.setVariable(fromObj.isVariable());
		}
		return dto;
	}

	@Override
	public Price map2Model(PriceDTO toObj) {
		Price model = super.map2Model(toObj);
		if (model != null && toObj != null) {
			model.setDesc(toObj.getDescription());
			model.setPrice(toObj.getPrice());
			model.setVariable(toObj.isVariable());
		}
		return model;
	}

	@Override
	public List<PriceDTO> map2DTOList(List<Price> list) {
		return list.stream().map(this::map2DTO).collect(Collectors.toList());
	}

	@Override
	public List<Price> map2ModelList(List<PriceDTO> list) {
		return list.stream().map(this::map2Model).collect(Collectors.toList());
	}
}