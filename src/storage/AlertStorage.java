package storage;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import model.Alert;

public class AlertStorage {
    public void saveAlerts(String filePath, List<Alert> alerts) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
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