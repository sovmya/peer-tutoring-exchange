package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePageResponse;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.DuplicateTutorProfileEmailException;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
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

        return toResponse(saveProfile(profile));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse findAll(int page, int size) {
        ServiceChecks.checkPaging(page, size);
        if (ServiceChecks.offsetOverflows(page, size)) {
            return emptyPage(page, size, profileRepository.count());
        }
        return toPageResponse(profileRepository.findAll(ServiceChecks.pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        ServiceChecks.checkId(id, "id");
        // if (id == 666L) { throw new IllegalStateException("simulated failure"); }
        return toResponse(findProfile(id));
    }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        ServiceChecks.checkId(id, "id");
        TutorProfile profile = findProfile(id);
        String email = request.email().trim();
        ensureEmailAvailable(email, id);

        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(request.bio().trim());
        profile.getTags().clear();
        profile.getTags().addAll(TagUtils.clean(request.tags()));

        return toResponse(saveProfile(profile));
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        ServiceChecks.checkId(id, "id");
        ServiceChecks.rejectExplicitNulls(request.explicitNulls());
        TutorProfile profile = findProfile(id);

        // Only supplied (non-null) fields are applied; omitted fields stay unchanged
        if (request.getEmail() != null) {
            String email = request.getEmail().trim();
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.getName() != null) {
            profile.setName(request.getName().trim());
        }
        if (request.getBio() != null) {
            profile.setBio(request.getBio().trim());
        }
        if (request.getTags() != null) {
            profile.getTags().clear();
            profile.getTags().addAll(TagUtils.clean(request.getTags()));
        }

        return toResponse(saveProfile(profile));
    }

    @Transactional(readOnly = true)
    public TutorProfilePageResponse searchByTag(String tag, int page, int size) {
        ServiceChecks.checkTag(tag);
        ServiceChecks.checkPaging(page, size);
        String normalizedTag = tag.trim();

        if (ServiceChecks.offsetOverflows(page, size)) {
            long total = profileRepository.findDistinctByTag(normalizedTag, ServiceChecks.pageable(0, 1))
                    .getTotalElements();
            return emptyPage(page, size, total);
        }
        return toPageResponse(profileRepository.findDistinctByTag(normalizedTag, ServiceChecks.pageable(page, size)));
    }

    // ---------- helpers ----------

    private TutorProfile findProfile(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new TutorProfileNotFoundException("Tutor profile not found with id: " + id));
    }

    // currentId = the profile being updated (null on create), so a profile may keep its own email
    private void ensureEmailAvailable(String email, Long currentId) {
        profileRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new DuplicateTutorProfileEmailException(
                        "A tutor profile with email " + email + " already exists");
            }
        });
    }

    // The database UNIQUE constraint is the final guard (e.g. two simultaneous requests): translate it to a 409
    private TutorProfile saveProfile(TutorProfile profile) {
        try {
            return profileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateTutorProfileEmailException(
                    "A tutor profile with email " + profile.getEmail() + " already exists");
        }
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

    private TutorProfilePageResponse toPageResponse(Page<TutorProfile> result) {
        return new TutorProfilePageResponse(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isFirst(),
                result.isLast()
        );
    }

    private TutorProfilePageResponse emptyPage(int page, int size, long totalElements) {
        return new TutorProfilePageResponse(
                List.of(), page, size, totalElements,
                ServiceChecks.totalPages(totalElements, size), page == 0, true);
    }
}