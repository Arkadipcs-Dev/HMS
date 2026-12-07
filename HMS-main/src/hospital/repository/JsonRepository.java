package hospital.repository;

import hospital.exceptions.DuplicateRecordException;
import hospital.exceptions.RecordNotFoundException;
import hospital.interfaces.IRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class JsonRepository<T, ID> implements IRepository<T, ID> {

    private final Path filePath;
    private final Function<T, ID> idExtractor;
    private final Function<T, String> serializer;
    private final Function<Map<String, String>, T> deserializer;

    public JsonRepository(
            String fileName,
            Function<T, ID> idExtractor,
            Function<T, String> serializer,
            Function<Map<String, String>, T> deserializer) {
        this.filePath = Paths.get(fileName);
        this.idExtractor = idExtractor;
        this.serializer = serializer;
        this.deserializer = deserializer;
        initFile();
    }

    private void initFile() {
        try {
            if (!Files.exists(filePath)) {
                Path parent = filePath.getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                Files.writeString(filePath, "[]");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize JSON file: " + filePath, e);
        }
    }

    private List<T> readAllFromFile() {
        List<T> list = new ArrayList<>();
        try {
            if (!Files.exists(filePath)) {
                return list;
            }
            String content = Files.readString(filePath).trim();
            if (content.isEmpty() || content.equals("[]")) {
                return list;
            }

            int index = 0;
            while (index < content.length()) {
                int objectStart = content.indexOf('{', index);
                if (objectStart < 0) {
                    break;
                }

                int objectEnd = findObjectEnd(content, objectStart);
                if (objectEnd < 0) {
                    break;
                }

                Map<String, String> fields = parseObject(content.substring(objectStart + 1, objectEnd));
                if (!fields.isEmpty()) {
                    list.add(deserializer.apply(fields));
                }
                index = objectEnd + 1;
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read from JSON file: " + filePath, e);
        }
        return list;
    }

    private int findObjectEnd(String content, int objectStart) {
        boolean inString = false;
        boolean escaped = false;

        for (int i = objectStart; i < content.length(); i++) {
            char c = content.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
            } else if (c == '"') {
                inString = true;
            } else if (c == '}') {
                return i;
            }
        }
        return -1;
    }

    private Map<String, String> parseObject(String objectBody) {
        Map<String, String> fields = new LinkedHashMap<>();
        int index = 0;

        while (index < objectBody.length()) {
            while (index < objectBody.length()
                    && (Character.isWhitespace(objectBody.charAt(index)) || objectBody.charAt(index) == ',')) {
                index++;
            }
            if (index >= objectBody.length()) {
                break;
            }
            if (objectBody.charAt(index) != '"') {
                index++;
                continue;
            }

            int keyStart = index + 1;
            int keyEnd = findJsonStringEnd(objectBody, keyStart);
            if (keyEnd < 0) {
                break;
            }
            String key = unescapeJson(objectBody.substring(keyStart, keyEnd));
            index = keyEnd + 1;

            while (index < objectBody.length() && Character.isWhitespace(objectBody.charAt(index))) {
                index++;
            }
            if (index >= objectBody.length() || objectBody.charAt(index) != ':') {
                continue;
            }
            index++;
            while (index < objectBody.length() && Character.isWhitespace(objectBody.charAt(index))) {
                index++;
            }
            if (index >= objectBody.length()) {
                break;
            }

            if (objectBody.charAt(index) == '"') {
                int valueStart = index + 1;
                int valueEnd = findJsonStringEnd(objectBody, valueStart);
                if (valueEnd < 0) {
                    break;
                }
                fields.put(key, unescapeJson(objectBody.substring(valueStart, valueEnd)));
                index = valueEnd + 1;
            } else {
                int valueStart = index;
                while (index < objectBody.length()
                        && objectBody.charAt(index) != ','
                        && objectBody.charAt(index) != '}') {
                    index++;
                }
                fields.put(key, objectBody.substring(valueStart, index).trim());
            }
        }
        return fields;
    }

    private int findJsonStringEnd(String text, int start) {
        boolean escaped = false;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (escaped) {
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                return i;
            }
        }
        return -1;
    }

    private String unescapeJson(String value) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                switch (next) {
                    case '"': result.append('"'); break;
                    case '\\': result.append('\\'); break;
                    case 'b': result.append('\b'); break;
                    case 'f': result.append('\f'); break;
                    case 'n': result.append('\n'); break;
                    case 'r': result.append('\r'); break;
                    case 't': result.append('\t'); break;
                    default: result.append(next); break;
                }
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private void writeAllToFile(List<T> entities) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < entities.size(); i++) {
            sb.append("  ").append(serializer.apply(entities.get(i)));
            if (i < entities.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]");

        try {
            Files.writeString(filePath, sb.toString());
        } catch (IOException e) {
            throw new RuntimeException("Failed to write to JSON file: " + filePath, e);
        }
    }

    @Override
    public void save(T entity) {
        List<T> records = readAllFromFile();
        ID id = idExtractor.apply(entity);

        for (T item : records) {
            if (idExtractor.apply(item).equals(id)) {
                throw new DuplicateRecordException("ID " + id + " already exists.");
            }
        }
        records.add(entity);
        writeAllToFile(records);
    }

    @Override
    public List<T> findAll() {
        return readAllFromFile();
    }

    @Override
    public Optional<T> findById(ID id) {
        return readAllFromFile().stream()
                .filter(item -> idExtractor.apply(item).equals(id))
                .findFirst();
    }

    @Override
    public void update(ID id, T entity) {
        List<T> records = readAllFromFile();
        if (!id.equals(idExtractor.apply(entity))) {
            throw new IllegalArgumentException("Entity ID must match searched ID.");
        }

        boolean found = false;
        for (int i = 0; i < records.size(); i++) {
            if (idExtractor.apply(records.get(i)).equals(id)) {
                records.set(i, entity);
                found = true;
                break;
            }
        }

        if (!found) {
            throw new RecordNotFoundException("No record found with ID " + id + ".");
        }
        writeAllToFile(records);
    }

    @Override
    public void delete(ID id) {
        List<T> records = readAllFromFile();
        boolean removed = records.removeIf(item -> idExtractor.apply(item).equals(id));

        if (!removed) {
            throw new RecordNotFoundException("No record found with ID " + id + ".");
        }
        writeAllToFile(records);
    }
}
