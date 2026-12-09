package com.logsense.log;

import jakarta.persistence.*;
import java.time.Instant;

/** One log line received from a monitored application. */
@Entity
@Table(name = "logs")
public class LogEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String applicationName;
    @Column(nullable = false) private String level;
    @Column(nullable = false, length = 2000) private String message;
    @Column(nullable = false) private Instant timestamp;

    protected LogEntry() {}
    public LogEntry(String applicationName, String level, String message, Instant timestamp) {
        this.applicationName = applicationName; this.level = level;
        this.message = message; this.timestamp = timestamp;
    }
    public Long getId() { return id; }
    public String getApplicationName() { return applicationName; }
    public String getLevel() { return level; }
    public String getMessage() { return message; }
    public Instant getTimestamp() { return timestamp; }
}
