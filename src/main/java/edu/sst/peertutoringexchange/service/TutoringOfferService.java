package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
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
    public List<TutoringOfferResponse> findAll() {
        return offerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(findOffer(id));
    }

    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = findOffer(id);

        if (request.ownerId() != null) {
            offer.setOwner(findOwner(request.ownerId()));
        }
        offer.setTitle(request.title().trim());
        offer.setDescription(request.description().trim());
        offer.getTags().clear();
        offer.getTags().addAll(TagUtils.clean(request.tags()));

        return toResponse(offerRepository.saveAndFlush(offer));
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = findOffer(id);

        // Only non-null fields are applied; null (omitted or explicit) means "leave unchanged"
        if (request.ownerId() != null) {
            offer.setOwner(findOwner(request.ownerId()));
        }
        if (request.title() != null) {
            offer.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            offer.setDescription(request.description().trim());
        }
        if (request.tags() != null) {
            offer.getTags().clear();
            offer.getTags().addAll(TagUtils.clean(request.tags()));
        }

        return toResponse(offerRepository.saveAndFlush(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        return offerRepository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        // Check the owner exists first: unknown owner -> 404, known owner with no listings -> []
        if (!profileRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("Tutor profile not found with id: " + ownerId);
        }
        return offerRepository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    // ---------- helpers ----------

    private TutoringOffer findOffer(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutoring offer not found with id: " + id));
    }

    private TutorProfile findOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor profile not found with id: " + ownerId));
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
}