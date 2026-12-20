package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tutoring_offers")
public class TutoringOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 1000)
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "tutoring_offer_topic_tags",
            joinColumns = @JoinColumn(name = "tutoring_offer_id")
    )
    @Column(name = "topic_tag", nullable = false, length = 50)
    private Set<String> topicTags = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private TutorProfile owner;

    protected TutoringOffer() {
        // JPA needs this empty constructor when loading rows from the database.
    }

    public TutoringOffer(String title, String description, Set<String> topicTags, TutorProfile owner) {
        this.title = title;
        this.description = description;
        setTopicTags(topicTags);
        this.owner = owner;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getTopicTags() {
        return topicTags;
    }

    public void setTopicTags(Set<String> topicTags) {
        this.topicTags = topicTags == null ? new HashSet<>() : new HashSet<>(topicTags);
    }

    public TutorProfile getOwner() {
        return owner;
    }

    public void setOwner(TutorProfile owner) {
        this.owner = owner;
    }
}