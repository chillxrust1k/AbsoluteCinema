package com.server.model.entities;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Movie {
    private Integer id;
    private String title;
    private String posterUrl;
    private int durationMinutes;
    private int releaseYear;
    private BigDecimal rating;
}