package edu.sst.peertutoringexchange.dto;

import edu.sst.peertutoringexchange.entity.TutoringOffer;

import java.util.Set;

public record TutoringOfferResponse(
        Long id,
        String title,
        String description,
        Set<String> topicTags,
        Long ownerId
) {
    public static TutoringOfferResponse from(TutoringOffer offer) {
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getTitle(),
                offer.getDescription(),
                Set.copyOf(offer.getTopicTags()),
                offer.getOwner().getId()
        );
    }
}