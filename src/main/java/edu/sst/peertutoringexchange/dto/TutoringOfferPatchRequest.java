package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.validation.TrimmedSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// PATCH: omitted field = unchanged. Supplied values follow the create rules.
// An explicit JSON null is detected in the setters and rejected by the service with 400.
// "tags": [] clears the tags. {} is a valid no-op.
public class TutoringOfferPatchRequest {

    @TrimmedSize(min = 2, max = 100, message = "Title must be 2 to 100 characters after trimming")
    private String title;

    @TrimmedSize(min = 5, max = 1000, message = "Description must be 5 to 1000 characters after trimming")
    private String description;

    @Size(max = 10, message = "At most 10 tags are allowed")
    private List<@NotBlank(message = "Tags must not be blank")
                 @TrimmedSize(min = 1, max = 40, message = "Each tag must be 1 to 40 characters after trimming")
                 String> tags;

    @Positive(message = "ownerId must be a positive integer")
    private Long ownerId;

    private final Set<String> explicitNulls = new LinkedHashSet<>();

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        if (title == null) {
            explicitNulls.add("title");
        }
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        if (description == null) {
            explicitNulls.add("description");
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        if (ownerId == null) {
            explicitNulls.add("ownerId");
        }
    }

    // Names of fields that were sent as explicit null (setters only run for fields present in the JSON)
    public Set<String> explicitNulls() {
        return explicitNulls;
    }
}