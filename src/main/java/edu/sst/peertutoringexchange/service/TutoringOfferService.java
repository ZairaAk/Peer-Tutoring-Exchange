package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.CreateTutoringOfferRequest;
import edu.sst.peertutoringexchange.dto.PatchTutoringOfferRequest;
import edu.sst.peertutoringexchange.dto.ReplaceTutoringOfferRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.BadRequestException;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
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
    public TutoringOfferResponse create(CreateTutoringOfferRequest request) {
        TutorProfile owner = getOwnerOrThrow(request.ownerId());

        TutoringOffer offer = new TutoringOffer(
                request.title().trim(),
                normalizeOptionalText(request.description()),
                normalizeTags(request.topicTags()),
                owner
        );

        return TutoringOfferResponse.from(tutoringOfferRepository.save(offer));
    }

    public List<TutoringOfferResponse> findAll() {
        return tutoringOfferRepository.findAll(Sort.by("id"))
                .stream()
                .map(TutoringOfferResponse::from)
                .toList();
    }

    public TutoringOfferResponse findById(Long id) {
        return TutoringOfferResponse.from(getOfferOrThrow(id));
    }

    @Transactional
    public TutoringOfferResponse replace(Long id, ReplaceTutoringOfferRequest request) {
        TutoringOffer offer = getOfferOrThrow(id);
        TutorProfile owner = getOwnerOrThrow(request.ownerId());

        offer.setTitle(request.title().trim());
        offer.setDescription(normalizeOptionalText(request.description()));
        offer.setTopicTags(normalizeTags(request.topicTags()));
        offer.setOwner(owner);

        return TutoringOfferResponse.from(tutoringOfferRepository.save(offer));
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, PatchTutoringOfferRequest request) {
        TutoringOffer offer = getOfferOrThrow(id);

        if (request.title() != null) {
            offer.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            offer.setDescription(normalizeOptionalText(request.description()));
        }
        if (request.topicTags() != null) {
            offer.setTopicTags(normalizeTags(request.topicTags()));
        }
        if (request.ownerId() != null) {
            offer.setOwner(getOwnerOrThrow(request.ownerId()));
        }

        return TutoringOfferResponse.from(tutoringOfferRepository.save(offer));
    }

    public List<TutoringOfferResponse> searchByTag(String tag) {
        return tutoringOfferRepository.findDistinctByTag(normalizeSearchTag(tag))
                .stream()
                .map(TutoringOfferResponse::from)
                .toList();
    }

    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        getOwnerOrThrow(ownerId);

        return tutoringOfferRepository.findByOwner_Id(ownerId)
                .stream()
                .map(TutoringOfferResponse::from)
                .toList();
    }

    private TutoringOffer getOfferOrThrow(Long id) {
        return tutoringOfferRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutoring offer not found: " + id));
    }

    private TutorProfile getOwnerOrThrow(Long ownerId) {
        return tutorProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor profile not found: " + ownerId));
    }

    private String normalizeOptionalText(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return text.trim();
    }

    private Set<String> normalizeTags(Set<String> tags) {
        return tags.stream()
                .map(tag -> tag.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    private String normalizeSearchTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new BadRequestException("tag must not be blank");
        }
        return tag.trim().toLowerCase(Locale.ROOT);
    }
}