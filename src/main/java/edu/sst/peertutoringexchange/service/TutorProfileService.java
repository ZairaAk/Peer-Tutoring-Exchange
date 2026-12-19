package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.CreateTutorProfileRequest;
import edu.sst.peertutoringexchange.dto.PatchTutorProfileRequest;
import edu.sst.peertutoringexchange.dto.ReplaceTutorProfileRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.BadRequestException;
import edu.sst.peertutoringexchange.exception.DuplicateEmailException;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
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
    public TutorProfileResponse create(CreateTutorProfileRequest request) {
        String email = normalizeEmail(request.email());
        ensureEmailIsAvailable(email, null);

        TutorProfile profile = new TutorProfile(
                request.name().trim(),
                email,
                normalizeOptionalText(request.bio()),
                normalizeTags(request.subjectTags())
        );

        return TutorProfileResponse.from(tutorProfileRepository.save(profile));
    }

    public List<TutorProfileResponse> findAll() {
        return tutorProfileRepository.findAll(Sort.by("id"))
                .stream()
                .map(TutorProfileResponse::from)
                .toList();
    }

    public TutorProfileResponse findById(Long id) {
        return TutorProfileResponse.from(getProfileOrThrow(id));
    }

    @Transactional
    public TutorProfileResponse replace(Long id, ReplaceTutorProfileRequest request) {
        TutorProfile profile = getProfileOrThrow(id);
        String email = normalizeEmail(request.email());
        ensureEmailIsAvailable(email, id);

        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setBio(normalizeOptionalText(request.bio()));
        profile.setSubjectTags(normalizeTags(request.subjectTags()));

        return TutorProfileResponse.from(tutorProfileRepository.save(profile));
    }

    @Transactional
    public TutorProfileResponse patch(Long id, PatchTutorProfileRequest request) {
        TutorProfile profile = getProfileOrThrow(id);

        if (request.name() != null) {
            profile.setName(request.name().trim());
        }
        if (request.email() != null) {
            if (request.email().isBlank()) {
                throw new BadRequestException("email must not be blank");
            }
            String email = normalizeEmail(request.email());
            ensureEmailIsAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.bio() != null) {
            profile.setBio(normalizeOptionalText(request.bio()));
        }
        if (request.subjectTags() != null) {
            profile.setSubjectTags(normalizeTags(request.subjectTags()));
        }

        return TutorProfileResponse.from(tutorProfileRepository.save(profile));
    }

    public List<TutorProfileResponse> searchByTag(String tag) {
        return tutorProfileRepository.findDistinctByTag(normalizeSearchTag(tag))
                .stream()
                .map(TutorProfileResponse::from)
                .toList();
    }

    private TutorProfile getProfileOrThrow(Long id) {
        return tutorProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor profile not found: " + id));
    }

    private void ensureEmailIsAvailable(String email, Long currentProfileId) {
        tutorProfileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(currentProfileId))
                .ifPresent(existing -> {
                    throw new DuplicateEmailException("Email already in use: " + email);
                });
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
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