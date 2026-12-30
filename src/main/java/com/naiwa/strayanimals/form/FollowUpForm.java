package com.naiwa.strayanimals.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** What the adopter writes in a follow-up. */
public class FollowUpForm {

    @NotBlank(message = "Please tell us how the animal is doing")
    @Size(max = 1000, message = "The note can have at most 1000 characters")
    private String note;

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
