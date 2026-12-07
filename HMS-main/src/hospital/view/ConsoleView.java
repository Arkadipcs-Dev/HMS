package hospital.view;

import hospital.controller.HospitalController;
import hospital.model.*;

import java.util.*;

public class ConsoleView {

    private final HospitalController controller;
    private final Scanner input;

    public ConsoleView(
            HospitalController c,
            Scanner s) {

        controller = c;
        input = s;
    }

    public void start() {

        boolean running = true;

        System.out.println(
            "========================================"
        );

        System.out.println(
            "       HOSPITAL MANAGEMENT SYSTEM"
        );

        System.out.println(
            "========================================"
        );

        while (running) {

            System.out.println(
                "\n1. Patient Management" +
                "\n2. Doctor Management" +
                "\n0. Exit"
            );

            int choice = readInt("Choose: ");

            try {

                switch (choice) {

                    case 1 -> patientMenu();

                    case 2 -> doctorMenu();

                    case 0 -> {
                        running = false;
                        System.out.println(
                            "Thank you. Application closed."
                        );
                    }

                    default ->
                        System.out.println(
                            "Please select 0, 1 or 2."
                        );
                }

            } catch (RuntimeException ex) {

                System.out.println(
                    "Error: " + ex.getMessage()
                );
            }
        }
    }


    // ================= PATIENT MENU =================

    private void patientMenu() {

        boolean back = false;

        while (!back) {

            System.out.println(
                "\n--- PATIENT MENU ---" +
                "\n1. Add" +
                "\n2. View all" +
                "\n3. Search by ID" +
                "\n4. Update" +
                "\n5. Delete" +
                "\n0. Back"
            );

            int c = readInt("Choose: ");

            try {

                switch (c) {

                    case 1 ->
                        addPatient();

                    case 2 ->
                        showPatients(
                            controller.getPatients()
                        );

                    case 3 ->
                        System.out.println(
                            controller.getPatient(
                                readInt("Patient ID: ")
                            ).summary()
                        );

                    case 4 ->
                        updatePatient();

                    case 5 -> {

                        controller.deletePatient(
                            readInt(
                                "Patient ID to delete: "
                            )
                        );

                        System.out.println(
                            "Patient deleted."
                        );
                    }

                    case 0 ->
                        back = true;

                    default ->
                        System.out.println(
                            "Invalid menu choice."
                        );
                }

            } catch (RuntimeException ex) {

                System.out.println(
                    "Error: " + ex.getMessage()
                );
            }
        }
    }


    // ================= ADD PATIENT =================

    private void addPatient() {

        System.out.println(
            "\n--- ADD PATIENT ---"
        );

        int id = readInt("ID: ");

        String name =
            readText("Name: ");

        int age =
            readInt("Age: ");

        String phone =
            readText("10-digit phone: ");

        String ailment =
            readText("Ailment: ");

        String bloodGroup =
            readText("Blood group: ");

        Patient patient =
            new Patient(
                id,
                name,
                age,
                phone,
                ailment,
                bloodGroup
            );

        controller.addPatient(patient);

        System.out.println(
            "Patient added successfully."
        );
    }


    // ================= UPDATE PATIENT =================

    private void updatePatient() {

        int id =
            readInt("Patient ID to update: ");

        // Check if patient exists
        controller.getPatient(id);

        String name =
            readText("New name: ");

        int age =
            readInt("New age: ");

        String phone =
            readText("New phone: ");

        String ailment =
            readText("New ailment: ");

        String bloodGroup =
            readText("New blood group: ");

        Patient patient =
            new Patient(
                id,
                name,
                age,
                phone,
                ailment,
                bloodGroup
            );

        controller.updatePatient(
            id,
            patient
        );

        System.out.println(
            "Patient updated successfully."
        );
    }
    private void doctorMenu() {

        boolean back = false;

        while (!back) {

            System.out.println(
                "\n--- DOCTOR MENU ---" +
                "\n1. Add" +
                "\n2. View all" +
                "\n3. Search by ID" +
                "\n4. Update" +
                "\n5. Delete" +
                "\n0. Back"
            );

            int c = readInt("Choose: ");

            try {

                switch (c) {

                    case 1 ->
                        addDoctor();

                    case 2 ->
                        showDoctors(
                            controller.getDoctors()
                        );

                    case 3 ->
                        System.out.println(
                            controller.getDoctor(
                                readInt("Doctor ID: ")
                            ).summary()
                        );

                    case 4 ->
                        updateDoctor();

                    case 5 -> {

                        controller.deleteDoctor(
                            readInt(
                                "Doctor ID to delete: "
                            )
                        );

                        System.out.println(
                            "Doctor deleted."
                        );
                    }

                    case 0 ->
                        back = true;

                    default ->
                        System.out.println(
                            "Invalid menu choice."
                        );
                }

            } catch (RuntimeException ex) {

                System.out.println(
                    "Error: " + ex.getMessage()
                );
            }
        }
    }
 private void addDoctor() {

        System.out.println(
            "\n--- ADD DOCTOR ---"
        );

        int id =
            readInt("ID: ");

        String name =
            readText("Name: ");

        int age =
            readInt("Age: ");

        String phone =
            readText("10-digit phone: ");

        String specialization =
            readText("Specialization: ");

        String room =
            readText("Room number: ");

        Doctor doctor =
            new Doctor(
                id,
                name,
                age,
                phone,
                specialization,
                room
            );

        controller.addDoctor(doctor);

        System.out.println(
            "Doctor added successfully."
        );
    }
private void updateDoctor() {

        int id =
            readInt("Doctor ID to update: ");

        controller.getDoctor(id);

        String name =
            readText("New name: ");

        int age =
            readInt("New age: ");

        String phone =
            readText("New phone: ");

        String specialization =
            readText("New specialization: ");

        String room =
            readText("New room number: ");

        Doctor doctor =
            new Doctor(
                id,
                name,
                age,
                phone,
                specialization,
                room
            );

        controller.updateDoctor(
            id,
            doctor
        );

        System.out.println(
            "Doctor updated successfully."
        );
    }
 private void showPatients(
            List<Patient> list) {

        if (list.isEmpty()) {

            System.out.println(
                "No patient records."
            );

            return;
        }

        list.forEach(
            p -> System.out.println(
                p.summary()
            )
        );
    }
private void showDoctors(
            List<Doctor> list) {

        if (list.isEmpty()) {

            System.out.println(
                "No doctor records."
            );

            return;
        }

        list.forEach(
            d -> System.out.println(
                d.summary()
            )
        );
    }
 private int readInt(String prompt) {

        while (true) {

            System.out.print(prompt);

            String value =
                input.nextLine().trim();

            try {

                return Integer.parseInt(value);

            } catch (NumberFormatException ex) {

                System.out.println(
                    "Enter a valid whole number."
                );
            }
        }
    }
    private String readText(String prompt) {

        while (true) {

            System.out.print(prompt);

            String value =
                input.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println(
                "This field cannot be blank."
            );
        }
    }
}
