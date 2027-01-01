package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TutorProfileReplaceRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 5, max = 1000) String bio,
        @NotNull @Size(max = 10) List<@NotBlank @Size(min = 1, max = 40) String> subjectTags
) {
    public TutorProfileReplaceRequest {
        name = name == null ? null : name.trim();
        email = email == null ? null : email.trim();
        bio = bio == null ? null : bio.trim();
        subjectTags = subjectTags == null ? null
                : subjectTags.stream().map(tag -> tag == null ? null : tag.trim()).toList();
    }
}