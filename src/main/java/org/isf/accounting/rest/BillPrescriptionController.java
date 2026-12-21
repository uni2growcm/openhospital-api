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

import java.util.ArrayList;
import java.util.List;

import org.isf.accounting.dto.BillPrescriptionDTO;
import org.isf.lab.manager.LabManager;
import org.isf.lab.model.Laboratory;
import org.isf.medicals.manager.MedicalBrowsingManager;
import org.isf.medicals.model.Medical;
import org.isf.operation.manager.OperationRowBrowserManager;
import org.isf.operation.model.OperationRow;
import org.isf.patient.manager.PatientBrowserManager;
import org.isf.patient.model.Patient;
import org.isf.therapy.manager.TherapyManager;
import org.isf.therapy.model.TherapyRow;
import org.isf.utils.exception.OHServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Bills")
@SecurityRequirement(name = "bearerAuth")
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
public class BillPrescriptionController {

	private static final Logger LOGGER = LoggerFactory.getLogger(BillPrescriptionController.class);

	private final PatientBrowserManager patientManager;

	private final TherapyManager therapyManager;

	private final LabManager labManager;

	private final OperationRowBrowserManager operationRowManager;

	private final MedicalBrowsingManager medicalManager;

	public BillPrescriptionController(
		PatientBrowserManager patientManager,
		TherapyManager therapyManager,
		LabManager labManager,
		OperationRowBrowserManager operationRowManager,
		MedicalBrowsingManager medicalManager
	) {
		this.patientManager = patientManager;
		this.therapyManager = therapyManager;
		this.labManager = labManager;
		this.operationRowManager = operationRowManager;
		this.medicalManager = medicalManager;
	}

	/**
	 * Returns unbilled prescriptions (therapies with remaining quantity &gt; 0,
	 * unbilled lab exams, and unbilled operations) for a patient, matching desktop SelectPrescriptions.
	 */
	@GetMapping("/bills/prescriptions/{patientCode}")
	public List<BillPrescriptionDTO> getBillPrescriptions(@PathVariable Integer patientCode) throws OHServiceException {
		LOGGER.info("Get unbilled prescriptions for patient code: {}", patientCode);
		List<BillPrescriptionDTO> result = new ArrayList<>();
		if (patientCode == null) {
			return result;
		}

		Patient patient = patientManager.getPatientById(patientCode);
		if (patient == null) {
			return result;
		}

		List<TherapyRow> therapies = therapyManager.getTherapyRows(patientCode);
		if (therapies != null) {
			for (TherapyRow therapy : therapies) {
				Integer medId = therapy.getMedical();
				if (medId == null) {
					continue;
				}
				double remaining = therapyManager.calculateRemainingQuantity(therapy);
				if (remaining <= 0) {
					continue;
				}
				BillPrescriptionDTO dto = new BillPrescriptionDTO();
				dto.setPrescriptionId(therapy.getTherapyID());
				dto.setGroup("MED");
				dto.setItemId(String.valueOf(medId));
				dto.setDescription(resolveMedicalDescription(medId));
				dto.setQuantity(Math.max(1, (int) Math.ceil(remaining)));
				if (therapy.getStartDate() != null) {
					dto.setDate(therapy.getStartDate().toString());
				}
				result.add(dto);
			}
		}

		List<Laboratory> labs = labManager.getLabWithoutBill(patientCode);
		if (labs != null) {
			for (Laboratory lab : labs) {
				if (lab.getExam() == null || lab.getExam().getCode() == null) {
					continue;
				}
				BillPrescriptionDTO dto = new BillPrescriptionDTO();
				dto.setPrescriptionId(lab.getCode());
				dto.setGroup("EXA");
				dto.setItemId(lab.getExam().getCode());
				dto.setDescription(lab.getExam().getDescription() != null
					? lab.getExam().getDescription()
					: lab.getExam().getCode());
				dto.setQuantity(1);
				if (lab.getLabDate() != null) {
					dto.setDate(lab.getLabDate().toString());
				}
				result.add(dto);
			}
		}

		List<OperationRow> operations = operationRowManager.getOperationWithoutBill(patient);
		if (operations != null) {
			for (OperationRow op : operations) {
				if (op.getOperation() == null || op.getOperation().getCode() == null) {
					continue;
				}
				BillPrescriptionDTO dto = new BillPrescriptionDTO();
				dto.setPrescriptionId(op.getId());
				dto.setGroup("OPE");
				dto.setItemId(op.getOperation().getCode());
				dto.setDescription(op.getOperation().getDescription() != null
					? op.getOperation().getDescription()
					: op.getOperation().getCode());
				dto.setQuantity(1);
				if (op.getOpDate() != null) {
					dto.setDate(op.getOpDate().toString());
				}
				result.add(dto);
			}
		}

		return result;
	}

	private String resolveMedicalDescription(int medId) {
		try {
			Medical medical = medicalManager.getMedical(medId);
			if (medical != null && medical.getDescription() != null && !medical.getDescription().isBlank()) {
				return medical.getDescription();
			}
		} catch (OHServiceException e) {
			LOGGER.warn("Unable to resolve medical description for id {}", medId, e);
		}
		return "Medical #" + medId;
	}
}
