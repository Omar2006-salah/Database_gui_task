package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Book(
        String isbn,
        String bookTitle,
        Long authorId,
        Long categoryId,
        LocalDate publishDate,
        BigDecimal price,
        int availableCopies
) {
}
