package com.zenda.activation.dto;

public record StudentDto(
        Long id,
        String fullName,
        String grade,
        String avatarUrl
) {
}
