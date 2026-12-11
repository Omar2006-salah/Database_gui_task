package com.library.model;

import java.time.LocalDate;

public record Loan(
        Long loanId,
        String bookIsbn,
        Long memberId,
        LocalDate borrowDate,
        LocalDate dueDate,
        LocalDate returnDate
) {
}
