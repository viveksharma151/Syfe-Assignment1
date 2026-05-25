package com.syfe.finance.dto;

import java.math.BigDecimal;

public record CategorySummaryResponse(
        String category,
        BigDecimal totalAmount
) {}
