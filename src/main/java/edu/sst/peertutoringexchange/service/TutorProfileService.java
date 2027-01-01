package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePageResponse;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.DuplicateTutorProfileEmailException;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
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
public class TutorProfileService {

    private final TutorProfileRepository tutorProfileRepository;

    public TutorProfileService(TutorProfileRepository tutorProfileRepository) {
        this.tutorProfileRepository = tutorProfileRepository;
    }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = normalizeEmail(request.email());
        ensureEmailIsAvailable(email, null);

        TutorProfile profile = new TutorProfile(
                request.name(),
                email,
                request.bio(),
                normalizeTags(request.subjectTags())
        );

        return TutorProfileResponse.from(save(profile, email));
    }

    public TutorProfilePageResponse findAll(int page, int size) {
        return TutorProfilePageResponse.from(
                tutorProfileRepository.findAll(pageable(page, size)));
    }

    public TutorProfileResponse findById(Long id) {
        return TutorProfileResponse.from(getProfileOrThrow(id));
    }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = getProfileOrThrow(id);
        String email = normalizeEmail(request.email());
        ensureEmailIsAvailable(email, id);

        profile.setName(request.name());
        profile.setEmail(email);
        profile.setBio(request.bio());
        profile.setSubjectTags(normalizeTags(request.subjectTags()));

        return TutorProfileResponse.from(save(profile, email));
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = getProfileOrThrow(id);

        if (request.isNamePresent()) {
            profile.setName(request.getName());
        }
        if (request.isEmailPresent()) {
            String email = normalizeEmail(request.getEmail());
            ensureEmailIsAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.isBioPresent()) {
            profile.setBio(request.getBio());
        }
        if (request.isSubjectTagsPresent()) {
            profile.setSubjectTags(normalizeTags(request.getSubjectTags()));
        }

        return TutorProfileResponse.from(save(profile, profile.getEmail()));
    }

    public TutorProfilePageResponse searchByTag(String tag, int page, int size) {
        return TutorProfilePageResponse.from(
                tutorProfileRepository.findDistinctByTag(normalizeSearchTag(tag), pageable(page, size)));
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by("id").ascending());
    }

    private TutorProfile save(TutorProfile profile, String email) {
        try {
            return tutorProfileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateTutorProfileEmailException("Email already in use: " + email);
        }
    }

    private TutorProfile getProfileOrThrow(Long id) {
        return tutorProfileRepository.findById(id)
                .orElseThrow(() -> new TutorProfileNotFoundException("Tutor profile not found: " + id));
    }

    private void ensureEmailIsAvailable(String email, Long currentProfileId) {
        tutorProfileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentProfileId))
                .ifPresent(existing -> {
                    throw new DuplicateTutorProfileEmailException("Email already in use: " + email);
                });
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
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