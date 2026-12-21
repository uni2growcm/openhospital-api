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
package org.isf.priceslist.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.isf.priceslist.dto.PriceDTO;
import org.isf.priceslist.model.Price;
import org.isf.priceslist.model.PriceList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.test.util.ReflectionTestUtils;

class PriceMapperTest {

	private PriceMapper priceMapper;

	@BeforeEach
	void setUp() {
		priceMapper = new PriceMapper();
		ReflectionTestUtils.setField(priceMapper, "modelMapper", new ModelMapper());
	}

	@Test
	void map2DTO_and_map2DTOList_preserveDescription() {
		PriceList list = new PriceList();
		list.setId(1);
		list.setCode("BASIC");
		list.setName("Basic");

		Price price = new Price(10, list, "MED", "24", "Paracetamol 500 mg", 100.0);

		PriceDTO dto = priceMapper.map2DTO(price);
		assertThat(dto.getDescription()).isEqualTo("Paracetamol 500 mg");
		assertThat(dto.getItem()).isEqualTo("24");
		assertThat(dto.getPrice()).isEqualTo(100.0);

		List<PriceDTO> dtos = priceMapper.map2DTOList(List.of(price));
		assertThat(dtos).hasSize(1);
		assertThat(dtos.get(0).getDescription()).isEqualTo("Paracetamol 500 mg");
		assertThat(dtos.get(0).getPrice()).isEqualTo(100.0);
	}

	@Test
	void map2Model_and_map2ModelList_preserveDesc() {
		PriceDTO dto = new PriceDTO();
		dto.setId(10);
		dto.setGroup("EXA");
		dto.setItem("01.01");
		dto.setDescription("Full blood count");
		dto.setPrice(5000.0);

		Price model = priceMapper.map2Model(dto);
		assertThat(model.getDesc()).isEqualTo("Full blood count");
		assertThat(model.getPrice()).isEqualTo(5000.0);

		List<Price> models = priceMapper.map2ModelList(List.of(dto));
		assertThat(models).hasSize(1);
		assertThat(models.get(0).getDesc()).isEqualTo("Full blood count");
		assertThat(models.get(0).getPrice()).isEqualTo(5000.0);
	}
}
