package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Book(
        Long bookId,
        String bookTitle,
        Long authorId,
        Long categoryId,
        String isbn,
        LocalDate publishDate,
        BigDecimal price,
        int totalCopies,
        int availableCopies
) {
}
