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
package org.isf.accounting.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.List;

import org.isf.accounting.dto.BillConfigDTO;
import org.isf.accounting.manager.BillBrowserManager;
import org.isf.partner.manager.PartnerBrowserManager;
import org.isf.priceslist.dto.PriceDTO;
import org.isf.priceslist.manager.PriceListManager;
import org.isf.priceslist.mapper.PriceMapper;
import org.isf.priceslist.model.Price;
import org.isf.priceslist.model.PriceList;
import org.isf.reductionplan.manager.PatientReductionPlanManager;
import org.isf.reductionplan.model.ReductionPlan;
import org.isf.shared.exceptions.OHAPIException;
import org.isf.stat.manager.JasperReportsManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.test.util.ReflectionTestUtils;

class BillSupportControllerTest {

	@Mock
	private PriceListManager priceListManager;

	@Mock
	private PatientReductionPlanManager reductionPlanManager;

	@Mock
	private BillBrowserManager billManager;

	@Mock
	private JasperReportsManager reportsManager;

	@Mock
	private PartnerBrowserManager partnerManager;

	private BillSupportController controller;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		PriceMapper priceMapper = new PriceMapper();
		ReflectionTestUtils.setField(priceMapper, "modelMapper", new ModelMapper());
		controller = new BillSupportController(
			priceListManager,
			priceMapper,
			reductionPlanManager,
			billManager,
			reportsManager,
			partnerManager
		);
	}

	@Test
	void getPatientBillPrices_appliesReductionPlansAndFiltersByList() throws Exception {
		PriceList list1 = new PriceList();
		list1.setId(1);
		list1.setName("Basic");
		PriceList list2 = new PriceList();
		list2.setId(2);
		list2.setName("VIP");

		Price p1 = new Price(10, list1, "EXA", "01.01", "Blood test", 100.0);
		p1.setVariable(true);
		Price p2 = new Price(11, list2, "EXA", "01.01", "Blood test", 200.0);
		Price reducedP1 = new Price(10, list1, "EXA", "01.01", "Blood test", 75.0);
		reducedP1.setVariable(true);

		ReductionPlan plan = new ReductionPlan();
		when(priceListManager.getPrices()).thenReturn(List.of(p1, p2));
		when(reductionPlanManager.getApplicableReductionPlans(eq(563), any())).thenReturn(List.of(plan));
		when(reductionPlanManager.getReducedPrice(p1, List.of(plan))).thenReturn(reducedP1);

		List<PriceDTO> result = controller.getPatientBillPrices(563, 1);
		assertThat(result).hasSize(1);
		assertThat(result.get(0).getPrice()).isEqualTo(75.0);
		assertThat(result.get(0).getDescription()).isEqualTo("Blood test");
		assertThat(result.get(0).isVariable()).isTrue();
	}

	@Test
	void getBillReceipt_throwsNotFoundWhenBillMissing() throws Exception {
		when(billManager.getBill(999)).thenReturn(null);
		assertThatThrownBy(() -> controller.getBillReceipt(999))
			.isInstanceOf(OHAPIException.class);
	}

	@Test
	void getBillConfig_returnsFlags() throws Exception {
		BillConfigDTO cfg = controller.getBillConfig(563);
		assertThat(cfg).isNotNull();
	}
}
