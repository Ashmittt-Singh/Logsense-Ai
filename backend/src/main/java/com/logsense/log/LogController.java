package com.logsense.log;

import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class LogController {
    private final LogRepository repo;
    public LogController(LogRepository repo) { this.repo = repo; }

    @PostMapping("/logs/ingest")
    public ResponseEntity<Map<String, Object>> ingest(@Valid @RequestBody LogRequest r) {
        Instant ts = r.timestamp() != null ? r.timestamp() : Instant.now();
        LogEntry saved = repo.save(new LogEntry(r.applicationName(), r.level(), r.message(), ts));
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", saved.getId()));
    }

    @GetMapping("/logs")
    public List<LogEntry> list(@RequestParam(required = false) String level,
                               @RequestParam(defaultValue = "100") int limit) {
        var page = PageRequest.of(0, Math.min(limit, 1000));
        return level == null || level.isBlank()
                ? repo.findAllByOrderByTimestampDesc(page)
                : repo.findByLevelOrderByTimestampDesc(level.toUpperCase(), page);
    }

    @GetMapping("/stats")
    public Map<String, Long> stats() {
        Map<String, Long> out = new LinkedHashMap<>();
        for (String l : List.of("INFO", "WARNING", "ERROR", "CRITICAL")) out.put(l, 0L);
        repo.countByLevel().forEach(row -> out.put((String) row[0], (Long) row[1]));
        return out;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> invalid(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(f -> errors.put(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }
}
