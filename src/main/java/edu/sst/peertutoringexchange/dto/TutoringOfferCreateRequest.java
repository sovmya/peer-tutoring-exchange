package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TutoringOfferCreateRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @Size(max = 20, message = "At most 20 tags are allowed")
        List<@NotBlank(message = "Tags must not be blank") @Size(max = 50, message = "A tag must not exceed 50 characters") String> tags,

        @NotNull(message = "ownerId is required")
        Long ownerId
) {
}