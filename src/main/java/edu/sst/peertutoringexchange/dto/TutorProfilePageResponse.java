package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import org.springframework.data.domain.Page;

import java.util.List;

public record TutorProfilePageResponse(
        List<TutorProfileResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public static TutorProfilePageResponse from(Page<TutorProfile> page) {
        return new TutorProfilePageResponse(
                page.getContent().stream().map(TutorProfileResponse::from).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}