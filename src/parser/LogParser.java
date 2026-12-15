package parser;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import model.LogEvent;

public class LogParser {

    private static final DateTimeFormatter SPACE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public List<LogEvent> parseFile(String filePath) {
        List<LogEvent> events = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();

                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                String[] parts = trimmed.split("\\|");
                if (parts.length < 5) {
                    System.out.println("Ligne #" + lineNumber + " ignoree (format incomplet) : " + trimmed);
                    continue;
                }

                try {
                    LocalDateTime timestamp = parseTimestamp(parts[0].trim());
                    String ip = parts[1].trim();
                    String user = parts[2].trim();
                    String action = parts[3].trim();
                    String status = parts[4].trim();
                    String message = parts.length >= 6 ? parts[5].trim() : "";

                    events.add(new LogEvent(timestamp, ip, user, action, status, message));
                } catch (DateTimeParseException e) {
                    System.out.println("Erreur de lecture a la ligne #" + lineNumber + " : " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Erreur lors de l'ouverture du fichier de logs : " + e.getMessage());
        }

        return events;
    }

    private LocalDateTime parseTimestamp(String rawTimestamp) {
        try {
            return LocalDateTime.parse(rawTimestamp);
        } catch (DateTimeParseException ex) {
            return LocalDateTime.parse(rawTimestamp, SPACE_FORMATTER);
        }
    }
}