package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

// PATCH: every field is optional. Omitted fields AND explicit nulls both mean "leave unchanged".
// If "tags" is sent (even as []), the tag list is replaced.
public record TutorProfilePatchRequest(

        @Pattern(regexp = "(?s).*\\S.*", message = "Name must not be blank")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @Pattern(regexp = "(?s).*\\S.*", message = "Email must not be blank")
        @Email(message = "Email must be a valid email address")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @Pattern(regexp = "(?s).*\\S.*", message = "Bio must not be blank")
        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        String bio,

        @Size(max = 20, message = "At most 20 tags are allowed")
        List<@NotBlank(message = "Tags must not be blank") @Size(max = 50, message = "A tag must not exceed 50 characters") String> tags
) {
}