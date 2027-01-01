package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.entity.TutoringOffer;
import org.springframework.data.domain.Page;

import java.util.List;

public record TutoringOfferPageResponse(
        List<TutoringOfferResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public static TutoringOfferPageResponse from(Page<TutoringOffer> page) {
        return new TutoringOfferPageResponse(
                page.getContent().stream().map(TutoringOfferResponse::from).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}