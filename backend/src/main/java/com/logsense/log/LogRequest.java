package com.logsense.log;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record LogRequest(
        @NotBlank String applicationName,
        @NotBlank @Pattern(regexp = "INFO|WARNING|ERROR|CRITICAL", message = "level must be INFO, WARNING, ERROR or CRITICAL") String level,
        @NotBlank @Size(max = 2000) String message,
        Instant timestamp) {}
