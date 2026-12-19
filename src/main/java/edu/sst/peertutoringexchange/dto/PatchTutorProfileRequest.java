package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record PatchTutorProfileRequest(
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 100) String name,
        @Email @Size(max = 255) String email,
        @Size(max = 1000) String bio,
        Set<@NotBlank @Size(max = 50) String> subjectTags
) {
}