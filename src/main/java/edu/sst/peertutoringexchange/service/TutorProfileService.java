package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.DuplicateResourceException;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TutorProfileService {

    private final TutorProfileRepository profileRepository;

    public TutorProfileService(TutorProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = request.email().trim();
        ensureEmailAvailable(email, null);

        TutorProfile profile = new TutorProfile();
        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio().trim());
        profile.getTags().addAll(TagUtils.clean(request.tags()));

        return toResponse(profileRepository.saveAndFlush(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return profileRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(findProfile(id));
    }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = findProfile(id);
        String email = request.email().trim();
        ensureEmailAvailable(email, id);

        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio().trim());
        profile.getTags().clear();
        profile.getTags().addAll(TagUtils.clean(request.tags()));

        return toResponse(profileRepository.saveAndFlush(profile));
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = findProfile(id);

        // Only non-null fields are applied; null (omitted or explicit) means "leave unchanged"
        if (request.email() != null) {
            String email = request.email().trim();
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.name() != null) {
            profile.setName(request.name().trim());
        }
        if (request.bio() != null) {
            profile.setBio(request.bio().trim());
        }
        if (request.tags() != null) {
            profile.getTags().clear();
            profile.getTags().addAll(TagUtils.clean(request.tags()));
        }

        return toResponse(profileRepository.saveAndFlush(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        return profileRepository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    // ---------- helpers ----------

    private TutorProfile findProfile(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor profile not found with id: " + id));
    }

    // currentId = the profile being updated (null on create), so it can keep its own email
    private void ensureEmailAvailable(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new DuplicateResourceException("A tutor profile with email " + email + " already exists");
            }
        });
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                List.copyOf(profile.getTags())
        );
    }
}