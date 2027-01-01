package edu.sst.peertutoringexchange.validation;

import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TutoringOfferPatchValidator
        implements ConstraintValidator<ValidTutoringOfferPatch, TutoringOfferPatchRequest> {

    @Override
    public boolean isValid(TutoringOfferPatchRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }
        boolean valid = true;
        context.disableDefaultConstraintViolation();
        if (request.isTitlePresent() && request.getTitle() == null) {
            addViolation(context, "title");
            valid = false;
        }
        if (request.isDescriptionPresent() && request.getDescription() == null) {
            addViolation(context, "description");
            valid = false;
        }
        if (request.isTopicTagsPresent() && request.getTopicTags() == null) {
            addViolation(context, "topicTags");
            valid = false;
        }
        if (request.isOwnerIdPresent() && request.getOwnerId() == null) {
            addViolation(context, "ownerId");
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