package com.selfdriving.server.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BookingRequest {
    private Long car;
    private Long user;
    private LocalDate startDate;
    private String startTime;
    private LocalDate returnDate;
    private String returnTime;
    private Integer estimatedKm;
    private Double totalFare;
}
