package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.validation.TrimmedSize;
import edu.sst.peertutoringexchange.validation.ValidationPatterns;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

// PUT: full replacement, same rules as create
public record TutorProfileReplaceRequest(

        @NotBlank(message = "Name is required")
        @TrimmedSize(min = 2, max = 100, message = "Name must be 2 to 100 characters after trimming")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Pattern(regexp = ValidationPatterns.EMAIL, message = "Email must be a valid email address")
        @Size(max = 254, message = "Email must not exceed 254 characters")
        String email,

        @NotBlank(message = "Bio is required")
        @TrimmedSize(min = 5, max = 1000, message = "Bio must be 5 to 1000 characters after trimming")
        String bio,

        @NotNull(message = "Tags are required (use [] for none)")
        @Size(max = 10, message = "At most 10 tags are allowed")
        List<@NotBlank(message = "Tags must not be blank")
             @TrimmedSize(min = 1, max = 40, message = "Each tag must be 1 to 40 characters after trimming")
             String> tags
) {
}