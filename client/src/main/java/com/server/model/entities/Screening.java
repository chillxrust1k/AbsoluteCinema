package com.server.model.entities;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Screening {
    private Integer id;
    private Movie movie;
    private LocalDateTime startTime;
    private BigDecimal basePrice;
}