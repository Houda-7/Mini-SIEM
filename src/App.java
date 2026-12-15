import engine.DetectionEngine;
import java.util.List;
import model.Alert;
import model.LogEvent;
import parser.LogParser;
import storage.AlertStorage;

public class App {
    public static void main(String[] args) {
        LogParser parser = new LogParser();
        List<LogEvent> events = parser.parseFile("data/sample.log");

        DetectionEngine engine = new DetectionEngine();
        List<Alert> alerts = engine.analyze(events);

        AlertStorage storage = new AlertStorage();
        storage.saveAlerts("data/alerts.log", alerts);

        System.out.println("=== MINI-SIEM : LOGS CHARGES (" + events.size() + ") ===");
        for (LogEvent event : events) {
            System.out.println(event);
        }

        System.out.println("\n=== ALERTES DETECTEES (" + alerts.size() + ") ===");
        for (Alert alert : alerts) {
            System.out.println(alert);
        }
    }
}
