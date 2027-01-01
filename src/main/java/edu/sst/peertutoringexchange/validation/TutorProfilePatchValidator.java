package edu.sst.peertutoringexchange.validation;

import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TutorProfilePatchValidator
        implements ConstraintValidator<ValidTutorProfilePatch, TutorProfilePatchRequest> {

    @Override
    public boolean isValid(TutorProfilePatchRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }
        boolean valid = true;
        context.disableDefaultConstraintViolation();
        if (request.isNamePresent() && request.getName() == null) {
            addViolation(context, "name");
            valid = false;
        }
        if (request.isEmailPresent() && request.getEmail() == null) {
            addViolation(context, "email");
            valid = false;
        }
        if (request.isBioPresent() && request.getBio() == null) {
            addViolation(context, "bio");
            valid = false;
        }
        if (request.isSubjectTagsPresent() && request.getSubjectTags() == null) {
            addViolation(context, "subjectTags");
            valid = false;
        }
        return valid;
    }

    private void addViolation(ConstraintValidatorContext context, String field) {
        context.buildConstraintViolationWithTemplate("must not be null")
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}