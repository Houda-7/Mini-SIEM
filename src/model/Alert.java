package model;

import java.time.LocalDateTime;

public class Alert {
    private LocalDateTime detectedAt;
    private Severity severity;
    private String ruleName;
    private String sourceIp;
    private String description;

    public Alert(LocalDateTime detectedAt, Severity severity, String ruleName,
                 String sourceIp, String description) {
        this.detectedAt = detectedAt;
        this.severity = severity;
        this.ruleName = ruleName;
        this.sourceIp = sourceIp;
        this.description = description;
    }

    public LocalDateTime getDetectedAt() { return detectedAt; }
    public Severity getSeverity() { return severity; }
    public String getRuleName() { return ruleName; }
    public String getSourceIp() { return sourceIp; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return "[" + severity + "] " + ruleName + " | IP: " + sourceIp
                + " -> " + description + " (a " + detectedAt + ")";
    }
}
