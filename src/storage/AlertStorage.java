package storage;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import model.Alert;
import model.Severity;

public class AlertStorage {
    public void saveAlerts(String filePath, List<Alert> alerts) {
        int highCount = 0;
        int mediumCount = 0;

        for (Alert alert : alerts) {
            if (alert.getSeverity() == Severity.HIGH) {
                highCount++;
            } else if (alert.getSeverity() == Severity.MEDIUM) {
                mediumCount++;
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("=== RAPPORT D'ALERTES MINI-SIEM ===");
            writer.newLine();
            writer.write("Total alertes : " + alerts.size() + " (HIGH: " + highCount + ", MEDIUM: " + mediumCount + ")");
            writer.newLine();
            writer.newLine();

            for (Alert alert : alerts) {
                writer.write(alert.toString());
                writer.newLine();
            }

            System.out.println("Alertes sauvegardees dans : " + filePath);
        } catch (IOException e) {
            System.out.println("Erreur lors de la sauvegarde des alertes : " + e.getMessage());
        }
    }
}
