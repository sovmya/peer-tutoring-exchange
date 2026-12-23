package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePageResponse;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import edu.sst.peertutoringexchange.validation.TrimmedSize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/api/profiles")
public class TutorProfileController {

    private final TutorProfileService profileService;

    public TutorProfileController(TutorProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping
    public ResponseEntity<TutorProfileResponse> create(@Valid @RequestBody TutorProfileCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.create(request));
    }

    @GetMapping
    public ResponseEntity<TutorProfilePageResponse> findAll(
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "page must be 0 or greater") int page,
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "size must be at least 1")
            @Max(value = 100, message = "size must not exceed 100") int size) {
        return ResponseEntity.ok(profileService.findAll(page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<TutorProfilePageResponse> searchByTag(
            @RequestParam("tag")
            @NotBlank(message = "tag is required")
            @TrimmedSize(min = 1, max = 40, message = "tag must be 1 to 40 characters after trimming") String tag,
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "page must be 0 or greater") int page,
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "size must be at least 1")
            @Max(value = 100, message = "size must not exceed 100") int size) {
        return ResponseEntity.ok(profileService.searchByTag(tag, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> findById(
            @PathVariable("id") @Positive(message = "id must be a positive integer") Long id) {
        return ResponseEntity.ok(profileService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> replace(
            @PathVariable("id") @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody TutorProfileReplaceRequest request) {
        return ResponseEntity.ok(profileService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> patch(
            @PathVariable("id") @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody TutorProfilePatchRequest request) {
        return ResponseEntity.ok(profileService.patch(id, request));
    }
}