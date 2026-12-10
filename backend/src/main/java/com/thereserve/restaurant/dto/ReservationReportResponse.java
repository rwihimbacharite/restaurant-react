package com.thereserve.restaurant.dto;

import java.time.LocalDate;
import java.util.Map;

public record ReservationReportResponse(LocalDate startDate, LocalDate endDate, long totalReservations,
                                        Map<String, Long> statusCounts, double tableUtilizationPercent,
                                        double cancellationPercent, double noShowPercent) { }
