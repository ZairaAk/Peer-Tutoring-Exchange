package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.entity.TutorProfile;

import java.util.Set;

public record TutorProfileResponse(
        Long id,
        String name,
        String email,
        String bio,
        Set<String> subjectTags
) {
    public static TutorProfileResponse from(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                Set.copyOf(profile.getSubjectTags())
        );
    }
}