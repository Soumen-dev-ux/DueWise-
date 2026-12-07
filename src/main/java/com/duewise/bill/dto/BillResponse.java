package com.duewise.bill.dto;

import com.duewise.bill.Bill;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record BillResponse(
        Long id,
        String title,
        BigDecimal amount,
        LocalDate dueDate,
        String category,
        boolean paid,
        Instant createdAt
) {
    public static BillResponse from(Bill bill){
        return new BillResponse(
                bill.getId(),
                bill.getTitle(),
                bill.getAmount(),
                bill.getDueDate(),
                bill.getCategory(),
                bill.isPaid(),
                bill.getCreatedAt()
        );
    }

}
