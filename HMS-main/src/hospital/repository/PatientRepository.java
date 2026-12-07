package hospital.repository;

import hospital.model.Patient;

public class PatientRepository extends JsonRepository<Patient, Integer> {

    public PatientRepository() {
        super(
            "patients.json",
            Patient::getId,
            pat -> String.format(
                "{\"id\": %d, \"name\": \"%s\", \"age\": %d, \"phone\": \"%s\", \"ailment\": \"%s\", \"bloodGroup\": \"%s\"}",
                pat.getId(),
                escape(pat.getName()),
                pat.getAge(),
                escape(pat.getPhone()),
                escape(pat.getAilment()),
                escape(pat.getBloodGroup())
            ),
            map -> new Patient(
                Integer.parseInt(map.get("id")),
                map.get("name"),
                Integer.parseInt(map.get("age")),
                map.get("phone"),
                map.get("ailment"),
                map.get("bloodGroup")
            )
        );
    }

    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\b", "\\b")
            .replace("\f", "\\f")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }
}
