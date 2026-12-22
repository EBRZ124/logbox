package com.logbox.logbox.service.profile;

/** A problem with one field of the edit form (the field name is what the template looks up in errors). */
public class ProfileException extends RuntimeException {

    private final String field;

    public ProfileException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
