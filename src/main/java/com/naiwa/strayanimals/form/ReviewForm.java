package com.naiwa.strayanimals.form;

import jakarta.validation.constraints.*;

public class ReviewForm {
    @NotBlank(message = "Choose a decision.")
    @Pattern(regexp = "APPROVE|REJECT", message = "Choose Approve or Reject.")
    private String decision;

    @Size(max = 1000, message = "Use at most 1000 characters.")
    private String note;

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
