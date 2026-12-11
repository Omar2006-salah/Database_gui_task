package com.library.model;

import java.time.LocalDate;

public record Loan(
        Long loanId,
        Long bookId,
        Long memberId,
        LocalDate borrowDate,
        LocalDate dueDate,
        LocalDate returnDate
) {
}
