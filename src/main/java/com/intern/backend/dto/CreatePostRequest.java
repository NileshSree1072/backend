package com.intern.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostRequest {

    @NotNull
    private Long authorId;

    @NotBlank
    private String authorType;

    @NotBlank
    private String content;
}