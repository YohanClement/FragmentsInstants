package com.fragmentsinstants.domain;

public record SessionSummary(CompletionStatus status, Mode mode, int actualDurationSeconds) {
    
}
