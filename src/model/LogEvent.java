package model;

import java.time.LocalDateTime;

public class LogEvent {
    private LocalDateTime timestamp;
    private String sourceIp;
    private String username;
    private String action;
    private String status;
    private String details;

    public LogEvent(LocalDateTime timestamp, String sourceIp, String username,
                    String action, String status, String details) {
        this.timestamp = timestamp;
        this.sourceIp = sourceIp;
        this.username = username;
        this.action = action;
        this.status = status;
        this.details = details;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public String getSourceIp() { return sourceIp; }
    public String getUsername() { return username; }
    public String getAction() { return action; }
    public String getStatus() { return status; }
    public String getDetails() { return details; }

    @Override
    public String toString() {
        return "[" + timestamp + "] IP=" + sourceIp + " | User=" + username
                + " | Action=" + action + " (" + status + ") - " + details;
    }
}
