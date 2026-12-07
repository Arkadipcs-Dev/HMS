package hospital.repository;

import hospital.model.Doctor;

public class DoctorRepository extends JsonRepository<Doctor, Integer> {

    public DoctorRepository() {
        super(
            "doctors.json",
            Doctor::getId,
            doc -> String.format(
                "{\"id\": %d, \"name\": \"%s\", \"age\": %d, \"phone\": \"%s\", \"specialization\": \"%s\", \"roomNumber\": \"%s\"}",
                doc.getId(),
                escape(doc.getName()),
                doc.getAge(),
                escape(doc.getPhone()),
                escape(doc.getSpecialization()),
                escape(doc.getRoomNumber())
            ),
            map -> new Doctor(
                Integer.parseInt(map.get("id")),
                map.get("name"),
                Integer.parseInt(map.get("age")),
                map.get("phone"),
                map.get("specialization"),
                map.get("roomNumber")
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
