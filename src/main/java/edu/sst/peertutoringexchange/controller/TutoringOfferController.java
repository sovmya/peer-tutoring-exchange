package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPageResponse;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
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
@RequestMapping("/api/listings")
public class TutoringOfferController {

    private final TutoringOfferService offerService;

    public TutoringOfferController(TutoringOfferService offerService) {
        this.offerService = offerService;
    }

    @PostMapping
    public ResponseEntity<TutoringOfferResponse> create(@Valid @RequestBody TutoringOfferCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(offerService.create(request));
    }

    @GetMapping
    public ResponseEntity<TutoringOfferPageResponse> findAll(
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "page must be 0 or greater") int page,
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "size must be at least 1")
            @Max(value = 100, message = "size must not exceed 100") int size) {
        return ResponseEntity.ok(offerService.findAll(page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<TutoringOfferPageResponse> searchByTag(
            @RequestParam("tag")
            @NotBlank(message = "tag is required")
            @TrimmedSize(min = 1, max = 40, message = "tag must be 1 to 40 characters after trimming") String tag,
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "page must be 0 or greater") int page,
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "size must be at least 1")
            @Max(value = 100, message = "size must not exceed 100") int size) {
        return ResponseEntity.ok(offerService.searchByTag(tag, page, size));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<TutoringOfferPageResponse> findByOwnerId(
            @PathVariable("ownerId") @Positive(message = "ownerId must be a positive integer") Long ownerId,
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "page must be 0 or greater") int page,
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "size must be at least 1")
            @Max(value = 100, message = "size must not exceed 100") int size) {
        return ResponseEntity.ok(offerService.findByOwnerId(ownerId, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> findById(
            @PathVariable("id") @Positive(message = "id must be a positive integer") Long id) {
        return ResponseEntity.ok(offerService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> replace(
            @PathVariable("id") @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody TutoringOfferReplaceRequest request) {
        return ResponseEntity.ok(offerService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TutoringOfferResponse> patch(
            @PathVariable("id") @Positive(message = "id must be a positive integer") Long id,
            @Valid @RequestBody TutoringOfferPatchRequest request) {
        return ResponseEntity.ok(offerService.patch(id, request));
    }
}