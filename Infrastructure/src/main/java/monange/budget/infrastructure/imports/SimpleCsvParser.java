package monange.budget.infrastructure.imports;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Simple CSV parser that returns list of maps keyed by header name.
 * Assumes first non-empty row contains headers.
 */
@Slf4j
@Component
public class SimpleCsvParser {

    public List<Map<String, String>> parse(byte[] content, String charset) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(content), charset))) {
            String line;
            String headerLine = null;
            while ((line = br.readLine()) != null) {
                if (!line.isBlank()) {
                    headerLine = line;
                    break;
                }
            }
            if (headerLine == null) return List.of();

            String[] headers = splitCsvLine(headerLine);
            List<Map<String, String>> rows = new ArrayList<>();
            int colCount = headers.length;

            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] values = splitCsvLine(line);
                // Normalize length
                String[] row = new String[colCount];
                for (int i = 0; i < colCount; i++) {
                    row[i] = i < values.length ? values[i] : "";
                }
                java.util.Map<String, String> map = new java.util.HashMap<>();
                for (int i = 0; i < colCount; i++) {
                    map.put(headers[i].trim(), row[i].trim());
                }
                rows.add(map);
            }
            return rows;
        }
    }

    private String[] splitCsvLine(String line) {
        // naive CSV split supporting quoted fields
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"' ) {
                if (inQuotes && i+1 < line.length() && line.charAt(i+1) == '"') {
                    // escaped quote
                    cur.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}
