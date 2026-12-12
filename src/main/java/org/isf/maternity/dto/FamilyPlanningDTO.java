/*
 * Open Hospital (www.open-hospital.org)
 * Copyright © 2006-2026 Informatici Senza Frontiere (info@informaticisenzafrontiere.org)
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
import org.isf.maternity.model.FPStatus;
import org.isf.patient.dto.PatientDTO;
import org.isf.typology.dto.TypologyDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Family planning record")
public class FamilyPlanningDTO {

    private Integer id;
    private PatientDTO patient;
    private FPStatus status;
    private TypologyDTO currentMethod;
    private LocalDateTime registrationDate;
    private LocalDate nextAppointmentDate;
    private String notes;
    private List<FamilyPlanningMethodHistoryDTO> methodHistory;
    private List<FamilyPlanningVisitDTO> visits;
    private long visitsCount;
    private Integer lock;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public PatientDTO getPatient() {
        return patient;
    }

    public void setPatient(PatientDTO patient) {
        this.patient = patient;
    }

    public FPStatus getStatus() {
        return status;
    }

    public void setStatus(FPStatus status) {
        this.status = status;
    }

    public TypologyDTO getCurrentMethod() {
        return currentMethod;
    }

    public void setCurrentMethod(TypologyDTO currentMethod) {
        this.currentMethod = currentMethod;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }

    public LocalDate getNextAppointmentDate() {
        return nextAppointmentDate;
    }

    public void setNextAppointmentDate(LocalDate nextAppointmentDate) {
        this.nextAppointmentDate = nextAppointmentDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<FamilyPlanningMethodHistoryDTO> getMethodHistory() {
        return methodHistory;
    }

    public void setMethodHistory(List<FamilyPlanningMethodHistoryDTO> methodHistory) {
        this.methodHistory = methodHistory;
    }

    public List<FamilyPlanningVisitDTO> getVisits() {
        return visits;
    }

    public void setVisits(List<FamilyPlanningVisitDTO> visits) {
        this.visits = visits;
    }

    public long getVisitsCount() {
        return visitsCount;
    }

    public void setVisitsCount(long visitsCount) {
        this.visitsCount = visitsCount;
    }

    public Integer getLock() {
        return lock;
    }

    public void setLock(Integer lock) {
        this.lock = lock;
    }
}
