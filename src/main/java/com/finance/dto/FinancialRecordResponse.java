package com.finance.dto;

import lombok.*;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialRecordResponse {

    private Long id;
    private Double amount;
    private String type;
    private String category;
    private LocalDate date;
    private String description;
    private Long userId;
    private Long createdAt;
    private Long updatedAt;
}
