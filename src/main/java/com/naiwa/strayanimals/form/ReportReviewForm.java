package com.naiwa.strayanimals.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReportReviewForm(
        @NotBlank(message = "Enter a review note.")
        @Size(max = 1000, message = "Use at most 1000 characters.") String note) {}
