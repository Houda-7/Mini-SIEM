package parser;

import model.LogEvent;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LogParser {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public List<LogEvent> parseFile(String filePath) {
        List<LogEvent> events = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|");
                if (parts.length < 6) {
                    System.out.println("Ligne ignoree (format invalide) #" + lineNumber);
                    continue;
                }

                try {
                    LocalDateTime timestamp = LocalDateTime.parse(parts[0].trim(), FORMATTER);
                    String sourceIp = parts[1].trim();
                    String username = parts[2].trim();
                    String action = parts[3].trim();
                    String status = parts[4].trim();
                    String details = parts[5].trim();

                    events.add(new LogEvent(timestamp, sourceIp, username, action, status, details));
                } catch (Exception e) {
                    System.out.println("Erreur de lecture a la ligne #" + lineNumber + " : " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Impossible d'ouvrir le fichier : " + e.getMessage());
        }

        return events;
    }
}
