package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPageResponse;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.exception.TutoringOfferNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TutoringOfferService {

    private final TutoringOfferRepository offerRepository;
    private final TutorProfileRepository profileRepository;

    public TutoringOfferService(TutoringOfferRepository offerRepository,
                                TutorProfileRepository profileRepository) {
        this.offerRepository = offerRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutorProfile owner = findOwner(request.ownerId());

        TutoringOffer offer = new TutoringOffer();
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.setOwner(owner);
        offer.getTags().addAll(TagUtils.clean(request.tags()));

        return toResponse(offerRepository.saveAndFlush(offer));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findAll(int page, int size) {
        ServiceChecks.checkPaging(page, size);
        if (ServiceChecks.offsetOverflows(page, size)) {
            return emptyPage(page, size, offerRepository.count());
        }
        return toPageResponse(offerRepository.findAll(ServiceChecks.pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        ServiceChecks.checkId(id, "id");
        return toResponse(findOffer(id));
    }

    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        ServiceChecks.checkId(id, "id");
        TutoringOffer offer = findOffer(id);
        TutorProfile owner = findOwner(request.ownerId());

        offer.setOwner(owner);
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.getTags().clear();
        offer.getTags().addAll(TagUtils.clean(request.tags()));

        return toResponse(offerRepository.saveAndFlush(offer));
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        ServiceChecks.checkId(id, "id");
        ServiceChecks.rejectExplicitNulls(request.explicitNulls());
        TutoringOffer offer = findOffer(id);

        // Only supplied (non-null) fields are applied; omitted fields stay unchanged
        if (request.getOwnerId() != null) {
            offer.setOwner(findOwner(request.getOwnerId()));
        }
        if (request.getTitle() != null) {
            offer.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            offer.setDescription(request.getDescription().trim());
        }
        if (request.getTags() != null) {
            offer.getTags().clear();
            offer.getTags().addAll(TagUtils.clean(request.getTags()));
        }

        return toResponse(offerRepository.saveAndFlush(offer));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse searchByTag(String tag, int page, int size) {
        ServiceChecks.checkTag(tag);
        ServiceChecks.checkPaging(page, size);
        String normalizedTag = tag.trim();

        if (ServiceChecks.offsetOverflows(page, size)) {
            long total = offerRepository.findDistinctByTag(normalizedTag, ServiceChecks.pageable(0, 1))
                    .getTotalElements();
            return emptyPage(page, size, total);
        }
        return toPageResponse(offerRepository.findDistinctByTag(normalizedTag, ServiceChecks.pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public TutoringOfferPageResponse findByOwnerId(Long ownerId, int page, int size) {
        ServiceChecks.checkId(ownerId, "ownerId");
        ServiceChecks.checkPaging(page, size);

        // Unknown owner -> 404 (never an empty success). Known owner with no listings -> 200 with empty content.
        if (!profileRepository.existsById(ownerId)) {
            throw new TutorProfileNotFoundException("Tutor profile not found with id: " + ownerId);
        }

        if (ServiceChecks.offsetOverflows(page, size)) {
            long total = offerRepository.findByOwner_Id(ownerId, ServiceChecks.pageable(0, 1)).getTotalElements();
            return emptyPage(page, size, total);
        }
        return toPageResponse(offerRepository.findByOwner_Id(ownerId, ServiceChecks.pageable(page, size)));
    }

    // ---------- helpers ----------

    private TutoringOffer findOffer(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new TutoringOfferNotFoundException("Tutoring offer not found with id: " + id));
    }

    private TutorProfile findOwner(Long ownerId) {
        ServiceChecks.checkId(ownerId, "ownerId");
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new TutorProfileNotFoundException("Tutor profile not found with id: " + ownerId));
    }

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getTitle(),
                offer.getDescription(),
                List.copyOf(offer.getTags()),
                offer.getOwner().getId()
        );
    }

    private TutoringOfferPageResponse toPageResponse(Page<TutoringOffer> result) {
        return new TutoringOfferPageResponse(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isFirst(),
                result.isLast()
        );
    }

    private TutoringOfferPageResponse emptyPage(int page, int size, long totalElements) {
        return new TutoringOfferPageResponse(
                List.of(), page, size, totalElements,
                ServiceChecks.totalPages(totalElements, size), page == 0, true);
    }
}