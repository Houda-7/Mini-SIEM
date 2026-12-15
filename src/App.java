import engine.DetectionEngine;
import java.util.List;
import javax.swing.SwingUtilities;
import model.Alert;
import model.LogEvent;
import parser.LogParser;
import storage.AlertStorage;
import ui.SiemDashboardFrame;

public class App {
    public static void main(String[] args) {
        String logFile = "data/sample.log";
        String alertFile = "data/alerts.log";

        LogParser parser = new LogParser();
        List<LogEvent> events = parser.parseFile(logFile);

        DetectionEngine engine = new DetectionEngine();
        List<Alert> alerts = engine.analyze(events);

        AlertStorage storage = new AlertStorage();
        storage.saveAlerts(alertFile, alerts);

        System.out.println("=========================================");
        System.out.println("        MINI-SIEM - ANALYSE DE LOGS      ");
        System.out.println("=========================================");
        System.out.println("Evenements charges : " + events.size());
        for (LogEvent event : events) {
            System.out.println("  - " + event);
        }

        System.out.println("\nAlertes detectees : " + alerts.size());
        if (alerts.isEmpty()) {
            System.out.println("  Aucune anomalie detectee.");
        } else {
            for (Alert alert : alerts) {
                System.out.println("  - " + alert);
            }
        }
        System.out.println("=========================================");

        SwingUtilities.invokeLater(() -> {
            SiemDashboardFrame frame = new SiemDashboardFrame();
            frame.setVisible(true);
        });
    }
}