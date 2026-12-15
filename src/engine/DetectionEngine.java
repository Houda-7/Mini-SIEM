package engine;

import model.Alert;
import model.LogEvent;
import model.Severity;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DetectionEngine {

    public List<Alert> analyze(List<LogEvent> events) {
        List<Alert> alerts = new ArrayList<>();
        Map<String, Integer> failedAttemptsByIp = new HashMap<>();
        Map<String, Integer> failedAttemptsByUser = new HashMap<>();

        for (LogEvent event : events) {
            String ip = event.getIp();
            String user = event.getUser();
            String action = event.getAction();
            String status = event.getStatus();

            // 1. Brute-force par IP (3 echecs ou plus)
            if ("LOGIN".equalsIgnoreCase(action) && "FAILED".equalsIgnoreCase(status)) {
                int ipCount = failedAttemptsByIp.getOrDefault(ip, 0) + 1;
                failedAttemptsByIp.put(ip, ipCount);

                if (ipCount == 3) {
                    alerts.add(new Alert(
                            Severity.HIGH,
                            "BRUTE_FORCE",
                            ip,
                            "Au moins 3 echecs de connexion detectes (a " + event.getTimestamp() + ")"
                    ));
                }

                // 2. Ciblage repetitif d'un compte sensible (root / admin)
                if ("root".equalsIgnoreCase(user) || "admin".equalsIgnoreCase(user)) {
                    int userCount = failedAttemptsByUser.getOrDefault(user, 0) + 1;
                    failedAttemptsByUser.put(user, userCount);

                    if (userCount == 3) {
                        alerts.add(new Alert(
                                Severity.HIGH,
                                "SENSITIVE_ACCOUNT_ATTACK",
                                ip,
                                "3 echecs de connexion sur le compte sensible '" + user + "' (a " + event.getTimestamp() + ")"
                        ));
                    }
                }
            }

            // 3. Connexion reussie hors horaires habituels (00:00 - 05:59)
            if ("LOGIN".equalsIgnoreCase(action) && "SUCCESS".equalsIgnoreCase(status)) {
                LocalTime time = event.getTimestamp().toLocalTime();
                if (time.getHour() >= 0 && time.getHour() < 6) {
                    alerts.add(new Alert(
                            Severity.MEDIUM,
                            "OFF_HOURS_LOGIN",
                            ip,
                            "Connexion reussie a " + time + " par l'utilisateur " + user + " (a " + event.getTimestamp() + ")"
                    ));
                }
            }
        }

        return alerts;
    }
}
