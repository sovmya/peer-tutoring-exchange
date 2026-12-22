package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

// PUT: the complete editable state. A missing/null "tags" clears the tags.
public record TutorProfileReplaceRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @NotBlank(message = "Bio is required")
        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        String bio,

        @Size(max = 20, message = "At most 20 tags are allowed")
        List<@NotBlank(message = "Tags must not be blank") @Size(max = 50, message = "A tag must not exceed 50 characters") String> tags
) {
}