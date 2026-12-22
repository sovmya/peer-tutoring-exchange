package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

// PATCH: every field is optional. Omitted fields AND explicit nulls both mean "leave unchanged".
// If "tags" is sent (even as []), the tag list is replaced.
public record TutoringOfferPatchRequest(

        @Pattern(regexp = "(?s).*\\S.*", message = "Title must not be blank")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @Pattern(regexp = "(?s).*\\S.*", message = "Description must not be blank")
        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @Size(max = 20, message = "At most 20 tags are allowed")
        List<@NotBlank(message = "Tags must not be blank") @Size(max = 50, message = "A tag must not exceed 50 characters") String> tags,

        Long ownerId
) {
}