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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.isf.accounting.dto.BillConfigDTO;
import org.isf.accounting.manager.BillBrowserManager;
import org.isf.accounting.model.Bill;
import org.isf.generaldata.GeneralData;
import org.isf.partner.manager.PartnerBrowserManager;
import org.isf.priceslist.dto.PriceDTO;
import org.isf.priceslist.manager.PriceListManager;
import org.isf.priceslist.mapper.PriceMapper;
import org.isf.priceslist.model.Price;
import org.isf.reductionplan.manager.PatientReductionPlanManager;
import org.isf.reductionplan.model.ReductionPlan;
import org.isf.shared.exceptions.OHAPIException;
import org.isf.stat.dto.JasperReportResultDto;
import org.isf.stat.manager.JasperReportsManager;
import org.isf.utils.exception.OHServiceException;
import org.isf.utils.exception.model.OHExceptionMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;

@RestController
@Tag(name = "Bills")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
public class BillSupportController {

	private static final Logger LOGGER = LoggerFactory.getLogger(BillSupportController.class);

	private final PriceListManager priceListManager;

	private final PriceMapper priceMapper;

	private final PatientReductionPlanManager reductionPlanManager;

	private final BillBrowserManager billManager;

	private final JasperReportsManager reportsManager;

	private final PartnerBrowserManager partnerManager;

	public BillSupportController(
		PriceListManager priceListManager,
		PriceMapper priceMapper,
		PatientReductionPlanManager reductionPlanManager,
		BillBrowserManager billManager,
		JasperReportsManager reportsManager,
		PartnerBrowserManager partnerManager
	) {
		this.priceListManager = priceListManager;
		this.priceMapper = priceMapper;
		this.reductionPlanManager = reductionPlanManager;
		this.billManager = billManager;
		this.reportsManager = reportsManager;
		this.partnerManager = partnerManager;
	}

	/**
	 * Returns billing feature flags (guarantor, partners, stock movement) and whether the given patient has a partner.
	 */
	@GetMapping("/bills/config")
	public BillConfigDTO getBillConfig(
		@RequestParam(value = "patientCode", required = false) Integer patientCode
	) throws OHServiceException {
		BillConfigDTO dto = new BillConfigDTO();
		dto.setAllowBillGuarantor(GeneralData.ALLOWBILLGUARANTOR);
		dto.setPartnersModuleEnabled(GeneralData.PARTNERSMODULEENABLED);
		dto.setStockMvtOnBillSave(GeneralData.STOCKMVTONBILLSAVE);
		boolean hasPartner = false;
		if (GeneralData.PARTNERSMODULEENABLED && patientCode != null && patientCode > 0 && partnerManager != null) {
			hasPartner = partnerManager.patientHasPartners(patientCode);
		}
		dto.setPatientHasPartners(hasPartner);
		return dto;
	}

	/**
	 * Returns prices with the patient's applicable reduction plans applied (matching desktop PatientBillEdit).
	 */
	@GetMapping("/bills/prices/patient/{patientCode}")
	public List<PriceDTO> getPatientBillPrices(
		@PathVariable Integer patientCode,
		@RequestParam(value = "listId", required = false) Integer listId
	) throws OHServiceException {
		LOGGER.info("Get reduced bill prices for patient {} (listId={})", patientCode, listId);
		List<Price> prices = priceListManager.getPrices();
		if (prices == null || prices.isEmpty()) {
			return List.of();
		}

		List<ReductionPlan> plans = patientCode != null && patientCode > 0
			? reductionPlanManager.getApplicableReductionPlans(patientCode, LocalDateTime.now())
			: List.of();

		List<Price> effective = new ArrayList<>();
		for (Price price : prices) {
			if (listId != null && (price.getList() == null || price.getList().getId() != listId)) {
				continue;
			}
			Price resolved = plans != null && !plans.isEmpty()
				? reductionPlanManager.getReducedPrice(price, plans)
				: price;
			effective.add(resolved != null ? resolved : price);
		}
		return priceMapper.map2DTOList(effective);
	}

	/**
	 * Generates and returns the PDF receipt for a bill (matching desktop PatientBillEdit Print Receipt).
	 */
	@GetMapping(value = "/bills/{id}/receipt", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> getBillReceipt(@PathVariable Integer id) throws OHServiceException {
		LOGGER.info("Generate PDF receipt for bill {}", id);
		Bill bill = billManager.getBill(id);
		if (bill == null) {
			throw new OHAPIException(new OHExceptionMessage("Bill not found with ID :" + id), HttpStatus.NOT_FOUND);
		}
		JasperReportResultDto result = reportsManager.getGenericReportBillPdf(id, "PatientBill", false, false);
		if (result == null || result.getJasperPrint() == null) {
			throw new OHAPIException(new OHExceptionMessage("Unable to generate bill receipt."), HttpStatus.INTERNAL_SERVER_ERROR);
		}
		try {
			byte[] pdfBytes = JasperExportManager.exportReportToPdf(result.getJasperPrint());
			return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"bill_" + id + ".pdf\"")
				.body(pdfBytes);
		} catch (JRException e) {
			LOGGER.error("Failed to export bill receipt PDF for bill {}", id, e);
			throw new OHAPIException(new OHExceptionMessage("Unable to export bill receipt PDF."), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
