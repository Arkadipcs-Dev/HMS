package hospital.controller;

import hospital.exceptions.RecordNotFoundException;
import hospital.model.*;
import hospital.repository.*;

import java.util.List;

public class HospitalController {

    private final PatientRepository patients;
    private final DoctorRepository doctors;

    public HospitalController(
            PatientRepository p,
            DoctorRepository d) {

        patients = p;
        doctors = d;
    }

    // ================= PATIENT CRUD =================

    // CREATE
    public void addPatient(Patient p) {
        patients.save(p);
    }

    // READ ALL
    public List<Patient> getPatients() {
        return patients.findAll();
    }

    // READ ONE
    public Patient getPatient(int id) {

        return patients.findById(id)
                .orElseThrow(() ->
                    new RecordNotFoundException(
                        "Patient ID " + id +
                        " was not found."
                    ));
    }

    // UPDATE
    public void updatePatient(
            int id,
            Patient p) {

        patients.update(id, p);
    }

    // DELETE
    public void deletePatient(int id) {

        patients.delete(id);
    }


    // ================= DOCTOR CRUD =================

    // CREATE
    public void addDoctor(Doctor d) {
        doctors.save(d);
    }

    // READ ALL
    public List<Doctor> getDoctors() {
        return doctors.findAll();
    }

    // READ ONE
    public Doctor getDoctor(int id) {

        return doctors.findById(id)
                .orElseThrow(() ->
                    new RecordNotFoundException(
                        "Doctor ID " + id +
                        " was not found."
                    ));
    }

    // UPDATE
    public void updateDoctor(
            int id,
            Doctor d) {

        doctors.update(id, d);
    }

    // DELETE
    public void deleteDoctor(int id) {

        doctors.delete(id);
    }
}