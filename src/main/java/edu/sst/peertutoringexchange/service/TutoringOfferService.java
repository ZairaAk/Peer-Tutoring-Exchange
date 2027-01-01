package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPageResponse;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.exception.TutoringOfferNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TutoringOfferService {

    private final TutoringOfferRepository tutoringOfferRepository;
    private final TutorProfileRepository tutorProfileRepository;

    public TutoringOfferService(
            TutoringOfferRepository tutoringOfferRepository,
            TutorProfileRepository tutorProfileRepository
    ) {
        this.tutoringOfferRepository = tutoringOfferRepository;
        this.tutorProfileRepository = tutorProfileRepository;
    }

    @Transactional
    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutorProfile owner = getOwnerOrThrow(request.ownerId());

        TutoringOffer offer = new TutoringOffer(
                request.title(),
                request.description(),
                normalizeTags(request.topicTags()),
                owner
        );

        return TutoringOfferResponse.from(tutoringOfferRepository.save(offer));
    }

    public TutoringOfferPageResponse findAll(int page, int size) {
        return TutoringOfferPageResponse.from(
                tutoringOfferRepository.findAll(pageable(page, size)));
    }

    public TutoringOfferResponse findById(Long id) {
        return TutoringOfferResponse.from(getOfferOrThrow(id));
    }

    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = getOfferOrThrow(id);
        TutorProfile owner = getOwnerOrThrow(request.ownerId());

        offer.setTitle(request.title());
        offer.setDescription(request.description());
        offer.setTopicTags(normalizeTags(request.topicTags()));
        offer.setOwner(owner);

        return TutoringOfferResponse.from(tutoringOfferRepository.save(offer));
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = getOfferOrThrow(id);

        if (request.isTitlePresent()) {
            offer.setTitle(request.getTitle());
        }
        if (request.isDescriptionPresent()) {
            offer.setDescription(request.getDescription());
        }
        if (request.isTopicTagsPresent()) {
            offer.setTopicTags(normalizeTags(request.getTopicTags()));
        }
        if (request.isOwnerIdPresent()) {
            offer.setOwner(getOwnerOrThrow(request.getOwnerId()));
        }

        return TutoringOfferResponse.from(tutoringOfferRepository.save(offer));
    }

    public TutoringOfferPageResponse searchByTag(String tag, int page, int size) {
        return TutoringOfferPageResponse.from(
                tutoringOfferRepository.findDistinctByTag(normalizeSearchTag(tag), pageable(page, size)));
    }

    public TutoringOfferPageResponse findByOwnerId(Long ownerId, int page, int size) {
        getOwnerOrThrow(ownerId);

        return TutoringOfferPageResponse.from(
                tutoringOfferRepository.findByOwner_Id(ownerId, pageable(page, size)));
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by("id").ascending());
    }

    private TutoringOffer getOfferOrThrow(Long id) {
        return tutoringOfferRepository.findById(id)
                .orElseThrow(() -> new TutoringOfferNotFoundException("Tutoring offer not found: " + id));
    }

    private TutorProfile getOwnerOrThrow(Long ownerId) {
        return tutorProfileRepository.findById(ownerId)
                .orElseThrow(() -> new TutorProfileNotFoundException("Tutor profile not found: " + ownerId));
    }

    private Set<String> normalizeTags(List<String> tags) {
        return tags.stream()
                .map(tag -> tag.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    private String normalizeSearchTag(String tag) {
        if (tag == null || tag.isBlank() || tag.trim().length() > 40) {
            throw new InvalidRequestException("tag must be 1 to 40 characters");
        }
        return tag.trim().toLowerCase(Locale.ROOT);
    }
}