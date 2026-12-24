package com.taskflow.dto;

public record DashboardResumenResponse(
        long pending,
        long inProgress,
        long completed,
        long total,
        long low,
        long medium,
        long high,
        long overdue,
        long dueSoon
) {
}
