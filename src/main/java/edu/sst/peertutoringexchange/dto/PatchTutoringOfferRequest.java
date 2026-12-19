package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record PatchTutoringOfferRequest(
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") @Size(max = 100) String title,
        @Size(max = 1000) String description,
        Set<@NotBlank @Size(max = 50) String> topicTags,
        Long ownerId
) {
}