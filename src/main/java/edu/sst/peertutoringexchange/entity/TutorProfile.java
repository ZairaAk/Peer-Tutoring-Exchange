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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "tutor_profiles")
public class TutorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(length = 1000)
    private String bio;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "tutor_profile_subject_tags",
            joinColumns = @JoinColumn(name = "tutor_profile_id")
    )
    @Column(name = "subject_tag", nullable = false, length = 50)
    private Set<String> subjectTags = new HashSet<>();

    @OneToMany(mappedBy = "owner")
    private List<TutoringOffer> offers = new ArrayList<>();

    protected TutorProfile() {
        // JPA needs this empty constructor when loading rows from the database.
    }

    public TutorProfile(String name, String email, String bio, Set<String> subjectTags) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        setSubjectTags(subjectTags);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Set<String> getSubjectTags() {
        return subjectTags;
    }

    public void setSubjectTags(Set<String> subjectTags) {
        this.subjectTags = subjectTags == null ? new HashSet<>() : new HashSet<>(subjectTags);
    }

    public List<TutoringOffer> getOffers() {
        return offers;
    }
}