package com.library.model;

import java.time.LocalDate;

public record Member(
        Long memberId,
        String memberName,
        String email,
        String phone,
        String address,
        LocalDate joinDate,
        String status
) {
}
