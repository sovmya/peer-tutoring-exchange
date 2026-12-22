package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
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
    public ResponseEntity<List<TutorProfileResponse>> findAll() {
        return ResponseEntity.ok(profileService.findAll());
    }

    @GetMapping("/search")
    public ResponseEntity<List<TutorProfileResponse>> searchByTag(@RequestParam("tag") String tag) {
        return ResponseEntity.ok(profileService.searchByTag(tag));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> findById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(profileService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> replace(@PathVariable("id") Long id,
                                                        @Valid @RequestBody TutorProfileReplaceRequest request) {
        return ResponseEntity.ok(profileService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TutorProfileResponse> patch(@PathVariable("id") Long id,
                                                      @Valid @RequestBody TutorProfilePatchRequest request) {
        return ResponseEntity.ok(profileService.patch(id, request));
    }
}