package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.validation.TrimmedSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

// PUT: full replacement, same rules as create (ownerId is required)
public record TutoringOfferReplaceRequest(

        @NotBlank(message = "Title is required")
        @TrimmedSize(min = 2, max = 100, message = "Title must be 2 to 100 characters after trimming")
        String title,

        @NotBlank(message = "Description is required")
        @TrimmedSize(min = 5, max = 1000, message = "Description must be 5 to 1000 characters after trimming")
        String description,

        @NotNull(message = "Tags are required (use [] for none)")
        @Size(max = 10, message = "At most 10 tags are allowed")
        List<@NotBlank(message = "Tags must not be blank")
             @TrimmedSize(min = 1, max = 40, message = "Each tag must be 1 to 40 characters after trimming")
             String> tags,

        @NotNull(message = "ownerId is required")
        @Positive(message = "ownerId must be a positive integer")
        Long ownerId
) {
}