package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.validation.TrimmedSize;
import edu.sst.peertutoringexchange.validation.ValidationPatterns;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// PATCH: omitted field = unchanged. Supplied values follow the create rules.
// An explicit JSON null is detected in the setters and rejected by the service with 400.
// "tags": [] clears the tags. {} is a valid no-op.
public class TutorProfilePatchRequest {

    @TrimmedSize(min = 2, max = 100, message = "Name must be 2 to 100 characters after trimming")
    private String name;

    @Email(message = "Email must be a valid email address")
    @Pattern(regexp = ValidationPatterns.EMAIL, message = "Email must be a valid email address")
    @Size(max = 254, message = "Email must not exceed 254 characters")
    private String email;

    @TrimmedSize(min = 5, max = 1000, message = "Bio must be 5 to 1000 characters after trimming")
    private String bio;

    @Size(max = 10, message = "At most 10 tags are allowed")
    private List<@NotBlank(message = "Tags must not be blank")
                 @TrimmedSize(min = 1, max = 40, message = "Each tag must be 1 to 40 characters after trimming")
                 String> tags;

    private final Set<String> explicitNulls = new LinkedHashSet<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        if (name == null) {
            explicitNulls.add("name");
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        if (email == null) {
            explicitNulls.add("email");
        }
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        if (bio == null) {
            explicitNulls.add("bio");
        }
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
        if (tags == null) {
            explicitNulls.add("tags");
        }
    }

    // Names of fields that were sent as explicit null (setters only run for fields present in the JSON)
    public Set<String> explicitNulls() {
        return explicitNulls;
    }
}