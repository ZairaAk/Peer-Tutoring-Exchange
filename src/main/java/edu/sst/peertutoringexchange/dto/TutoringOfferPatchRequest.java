package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.sst.peertutoringexchange.validation.ValidTutoringOfferPatch;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

@ValidTutoringOfferPatch
public class TutoringOfferPatchRequest {

    @Size(min = 2, max = 100)
    private String title;

    @Size(min = 5, max = 1000)
    private String description;

    @Size(max = 10)
    private List<@NotBlank @Size(min = 1, max = 40) String> topicTags;

    @Positive
    private Long ownerId;

    private boolean titlePresent;
    private boolean descriptionPresent;
    private boolean topicTagsPresent;
    private boolean ownerIdPresent;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.titlePresent = true;
        this.title = title == null ? null : title.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.descriptionPresent = true;
        this.description = description == null ? null : description.trim();
    }

    public List<String> getTopicTags() {
        return topicTags;
    }

    public void setTopicTags(List<String> topicTags) {
        this.topicTagsPresent = true;
        this.topicTags = topicTags == null ? null
                : topicTags.stream().map(tag -> tag == null ? null : tag.trim()).toList();
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerIdPresent = true;
        this.ownerId = ownerId;
    }

    @JsonIgnore
    public boolean isTitlePresent() {
        return titlePresent;
    }

    @JsonIgnore
    public boolean isDescriptionPresent() {
        return descriptionPresent;
    }

    @JsonIgnore
    public boolean isTopicTagsPresent() {
        return topicTagsPresent;
    }

    @JsonIgnore
    public boolean isOwnerIdPresent() {
        return ownerIdPresent;
    }
}