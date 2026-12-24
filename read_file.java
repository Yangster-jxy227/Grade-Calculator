import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Loads and saves one course per text file. The format is described in CLAUDE.md. */
public class read_file{

    public static course load(Path file) throws IOException {
        String code = "";
        String name = "";
        String section = "";
        course result = null;
        int lineNumber = 0;

        for (String raw : Files.readAllLines(file)) {
            lineNumber++;
            String line = raw.replace("\uFEFF", "").strip();
            try {
                if (line.isEmpty()) continue;
                if (line.equals("Weights") || line.equals("Grades")) {
                    section = line;
                    if (result == null) result = new course(code, name);
                } else if (section.isEmpty() && line.startsWith("Class:")) {
                    code = line.substring(6).strip();
                } else if (section.isEmpty() && line.startsWith("Name:")) {
                    name = line.substring(5).strip();
                } else if (section.equals("Weights")) {
                    String[] parts = splitFromRight(line, 2);
                    if (result.getWeights().containsKey(parts[0])) {
                        throw new IllegalArgumentException("Category \"" + parts[0] + "\" is listed twice");
                    }
                    result.assignWeight(parts[0], parseNumber(parts[1]));
                } else if (section.equals("Grades")) {
                    String[] parts = splitFromRight(line, 4);
                    result.addAssignment(new assignment(parts[0], parts[1], parseNumber(parts[2]), parseTotal(parts[3])));
                } else {
                    throw new IllegalArgumentException("Unexpected text \"" + line + "\"");
                }
            } catch (IllegalArgumentException e) {
                throw new IOException(file.getFileName() + " line " + lineNumber + ": " + e.getMessage());
            }
        }
        if (result == null || code.isEmpty()) {
            throw new IOException(file.getFileName() + ": needs a \"Class:\" line and a \"Weights\" section");
        }
        return result;
    }

    public static void save(course c, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("Class: " + c.getCode());
        lines.add("Name: " + c.getName());
        lines.add("");
        lines.add("Weights");
        for (Map.Entry<String, Double> entry : c.getWeights().entrySet()) {
            lines.add(entry.getKey() + ", " + course.number(entry.getValue()));
        }
        lines.add("");
        lines.add("Grades");
        for (assignment a : c.getAssignments()) {
            lines.add(String.join(", ", a.name(), a.category(), course.number(a.earned()), course.number(a.total())));
        }
        // Write to a temporary file first so a failed save can't destroy the existing grades.
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(temp, lines);
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Splits on the last commas, so an assignment name may contain commas itself. */
    private static String[] splitFromRight(String line, int count){
        String[] parts = new String[count];
        String rest = line;
        for (int i = count - 1; i > 0; i--) {
            int comma = rest.lastIndexOf(',');
            if (comma < 0) throw new IllegalArgumentException("Expected " + count + " values separated by commas");
            parts[i] = rest.substring(comma + 1).strip();
            rest = rest.substring(0, comma);
        }
        parts[0] = rest.strip();
        return parts;
    }

    /** "-" means not known yet and gives null. A trailing % is allowed. */
    public static Double parseNumber(String text){
        String value = text.strip();
        if (value.equals("-")) return null;
        if (value.endsWith("%")) value = value.substring(0, value.length() - 1).strip();
        if (!value.matches("\\d+(\\.\\d*)?|\\.\\d+")) {
            throw new IllegalArgumentException("\"" + text + "\" is not a number (use - if it isn't known)");
        }
        return Double.valueOf(value);
    }

    public static Double parseTotal(String text){
        Double total = parseNumber(text);
        if (total != null && total == 0) throw new IllegalArgumentException("Total points must be more than 0");
        return total;
    }
}
