package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.sst.peertutoringexchange.validation.ValidTutorProfilePatch;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

@ValidTutorProfilePatch
public class TutorProfilePatchRequest {

    @Size(min = 2, max = 100)
    private String name;

    @Email @Size(max = 254)
    private String email;

    @Size(min = 5, max = 1000)
    private String bio;

    @Size(max = 10)
    private List<@NotBlank @Size(min = 1, max = 40) String> subjectTags;

    private boolean namePresent;
    private boolean emailPresent;
    private boolean bioPresent;
    private boolean subjectTagsPresent;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.namePresent = true;
        this.name = name == null ? null : name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.emailPresent = true;
        this.email = email == null ? null : email.trim();
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bioPresent = true;
        this.bio = bio == null ? null : bio.trim();
    }

    public List<String> getSubjectTags() {
        return subjectTags;
    }

    public void setSubjectTags(List<String> subjectTags) {
        this.subjectTagsPresent = true;
        this.subjectTags = subjectTags == null ? null
                : subjectTags.stream().map(tag -> tag == null ? null : tag.trim()).toList();
    }

    @JsonIgnore
    public boolean isNamePresent() {
        return namePresent;
    }

    @JsonIgnore
    public boolean isEmailPresent() {
        return emailPresent;
    }

    @JsonIgnore
    public boolean isBioPresent() {
        return bioPresent;
    }

    @JsonIgnore
    public boolean isSubjectTagsPresent() {
        return subjectTagsPresent;
    }
}