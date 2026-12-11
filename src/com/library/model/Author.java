package com.library.model;

import java.time.LocalDate;

public record Author(
        Long authorId,
        String authorName,
        String country,
        LocalDate birthDate
) {
}
