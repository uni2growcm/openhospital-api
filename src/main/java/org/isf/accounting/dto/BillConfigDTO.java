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
package org.isf.accounting.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Billing feature flags and patient partner eligibility (aligned with desktop PatientBillEdit)")
public class BillConfigDTO {

	@Schema(description = "Whether bill guarantor feature (ALLOWBILLGUARANTOR) is enabled")
	private boolean allowBillGuarantor;

	@Schema(description = "Whether partners module (PARTNERSMODULEENABLED) is enabled")
	private boolean partnersModuleEnabled;

	@Schema(description = "Whether stock movement on bill save (STOCKMVTONBILLSAVE) is enabled")
	private boolean stockMvtOnBillSave;

	@Schema(description = "Whether the requested patient has an active partner")
	private boolean patientHasPartners;

	public boolean isAllowBillGuarantor() {
		return allowBillGuarantor;
	}

	public void setAllowBillGuarantor(boolean allowBillGuarantor) {
		this.allowBillGuarantor = allowBillGuarantor;
	}

	public boolean isPartnersModuleEnabled() {
		return partnersModuleEnabled;
	}

	public void setPartnersModuleEnabled(boolean partnersModuleEnabled) {
		this.partnersModuleEnabled = partnersModuleEnabled;
	}

	public boolean isStockMvtOnBillSave() {
		return stockMvtOnBillSave;
	}

	public void setStockMvtOnBillSave(boolean stockMvtOnBillSave) {
		this.stockMvtOnBillSave = stockMvtOnBillSave;
	}

	public boolean isPatientHasPartners() {
		return patientHasPartners;
	}

	public void setPatientHasPartners(boolean patientHasPartners) {
		this.patientHasPartners = patientHasPartners;
	}
}
