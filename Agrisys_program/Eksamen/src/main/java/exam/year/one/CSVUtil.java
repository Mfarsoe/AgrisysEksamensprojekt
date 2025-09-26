/* Martin */
package exam.year.one;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CSVUtil {

    public static void exportToCsv(List<LabelDTO> keyNumbers,
                                   List<LabelDTO> lowFcrAlarms,
                                   List<LabelDTO> dailyConsumptionAlarms,
                                   List<LabelDTO> locationConsumptionAlarms,
                                   String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.append("Title,Value\n");

            // --- Key Numbers ---
            writer.append("\n--- Key Numbers ---\n");
            writeLabelSection(writer, keyNumbers);

            // --- Alarm KPI 15 ---
            writer.append("\n--- Alarm KPI : Low FCR Alarm ---\n");
            writeLabelSection(writer, lowFcrAlarms);

            // --- Alarm KPI 16 ---
            writer.append("\n--- Alarm KPI : Daily Consumption Alarm ---\n");
            writeLabelSection(writer, dailyConsumptionAlarms);

            // --- Alarm KPI 17 ---
            writer.append("\n--- Alarm KPI : Location Consumption Alarm ---\n");
            writeLabelSection(writer, locationConsumptionAlarms);

            writer.flush();
            System.out.println("CSV export successful: " + filePath);
        } catch (IOException e) {
            System.err.println("Error writing CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void writeLabelSection(FileWriter writer, List<LabelDTO> labels) throws IOException {
        for (LabelDTO dto : labels) {
            writer.append(escapeCsv(dto.title)).append(',')
                    .append(escapeCsv(dto.val)).append('\n');
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            value = value.replace("\"", "\"\"");
            return "\"" + value + "\"";
        }
        return value;
    }
}

