package engine;

import model.Alert;
import model.LogEvent;
import model.Severity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DetectionEngine {
    private static final int BRUTE_FORCE_THRESHOLD = 3;

    public List<Alert> analyze(List<LogEvent> events) {
        List<Alert> alerts = new ArrayList<>();
        Map<String, Integer> failedAttemptsByIp = new HashMap<>();

        for (LogEvent event : events) {
            if ("LOGIN".equalsIgnoreCase(event.getAction())
                    && "FAILED".equalsIgnoreCase(event.getStatus())) {
                String ip = event.getSourceIp();
                int count = failedAttemptsByIp.getOrDefault(ip, 0) + 1;
                failedAttemptsByIp.put(ip, count);

                if (count == BRUTE_FORCE_THRESHOLD) {
                    alerts.add(new Alert(
                            event.getTimestamp(),
                            Severity.HIGH,
                            "BRUTE_FORCE",
                            ip,
                            "Au moins " + BRUTE_FORCE_THRESHOLD + " echecs de connexion detectes"
                    ));
                }
            }

            int hour = event.getTimestamp().getHour();
            if ("LOGIN".equalsIgnoreCase(event.getAction())
                    && "SUCCESS".equalsIgnoreCase(event.getStatus())
                    && hour < 6) {
                alerts.add(new Alert(
                        event.getTimestamp(),
                        Severity.MEDIUM,
                        "OFF_HOURS_LOGIN",
                        event.getSourceIp(),
                        "Connexion reussie a " + String.format("%02d:00", hour)
                                + " par l'utilisateur " + event.getUsername()
                ));
            }
        }

        return alerts;
    }
}
