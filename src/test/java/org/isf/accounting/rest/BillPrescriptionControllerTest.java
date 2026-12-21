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
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.isf.accounting.dto.BillPrescriptionDTO;
import org.isf.exa.model.Exam;
import org.isf.lab.manager.LabManager;
import org.isf.lab.model.Laboratory;
import org.isf.medicals.manager.MedicalBrowsingManager;
import org.isf.medicals.model.Medical;
import org.isf.operation.manager.OperationRowBrowserManager;
import org.isf.operation.model.Operation;
import org.isf.operation.model.OperationRow;
import org.isf.patient.manager.PatientBrowserManager;
import org.isf.patient.model.Patient;
import org.isf.therapy.manager.TherapyManager;
import org.isf.therapy.model.TherapyRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class BillPrescriptionControllerTest {

	@Mock
	private PatientBrowserManager patientManager;

	@Mock
	private TherapyManager therapyManager;

	@Mock
	private LabManager labManager;

	@Mock
	private OperationRowBrowserManager operationRowManager;

	@Mock
	private MedicalBrowsingManager medicalManager;

	private BillPrescriptionController controller;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		controller = new BillPrescriptionController(
			patientManager,
			therapyManager,
			labManager,
			operationRowManager,
			medicalManager
		);
	}

	@Test
	void getBillPrescriptions_returnsRemainingTherapiesAndUnbilledLabsAndOps() throws Exception {
		Patient patient = new Patient();
		patient.setCode(563);
		when(patientManager.getPatientById(563)).thenReturn(patient);

		Medical paracetamol = new Medical();
		paracetamol.setCode(24);
		paracetamol.setDescription("Paracetamol 500 mg");

		Medical amoxicillin = new Medical();
		amoxicillin.setCode(25);
		amoxicillin.setDescription("Amoxicillin");

		TherapyRow remaining = new TherapyRow();
		remaining.setTherapyID(11);
		remaining.setMedical(paracetamol);
		remaining.setStartDate(LocalDateTime.of(2026, 12, 18, 10, 0));

		TherapyRow fullyBought = new TherapyRow();
		fullyBought.setTherapyID(12);
		fullyBought.setMedical(amoxicillin);

		when(therapyManager.getTherapyRows(563)).thenReturn(List.of(remaining, fullyBought));
		when(therapyManager.calculateRemainingQuantity(remaining)).thenReturn(5.2);
		when(therapyManager.calculateRemainingQuantity(fullyBought)).thenReturn(0.0);
		when(medicalManager.getMedical(24)).thenReturn(paracetamol);

		Exam exam = new Exam();
		exam.setCode("01.01");
		exam.setDescription("Full blood count");
		Laboratory lab = new Laboratory();
		lab.setCode(31);
		lab.setExam(exam);
		lab.setLabDate(LocalDateTime.of(2026, 12, 18, 11, 0));
		when(labManager.getLabWithoutBill(563)).thenReturn(List.of(lab));

		Operation op = new Operation();
		op.setCode("OP1");
		op.setDescription("Appendectomy");
		OperationRow opRow = new OperationRow();
		opRow.setId(41);
		opRow.setOperation(op);
		opRow.setOpDate(LocalDateTime.of(2026, 12, 18, 12, 0));
		when(operationRowManager.getOperationWithoutBill(patient)).thenReturn(List.of(opRow));

		List<BillPrescriptionDTO> result = controller.getBillPrescriptions(563);
		assertThat(result).hasSize(3);

		assertThat(result.get(0).getGroup()).isEqualTo("MED");
		assertThat(result.get(0).getItemId()).isEqualTo("24");
		assertThat(result.get(0).getDescription()).isEqualTo("Paracetamol 500 mg");
		assertThat(result.get(0).getQuantity()).isEqualTo(6);

		assertThat(result.get(1).getGroup()).isEqualTo("EXA");
		assertThat(result.get(1).getItemId()).isEqualTo("01.01");
		assertThat(result.get(1).getDescription()).isEqualTo("Full blood count");

		assertThat(result.get(2).getGroup()).isEqualTo("OPE");
		assertThat(result.get(2).getItemId()).isEqualTo("OP1");
		assertThat(result.get(2).getDescription()).isEqualTo("Appendectomy");
	}
}
