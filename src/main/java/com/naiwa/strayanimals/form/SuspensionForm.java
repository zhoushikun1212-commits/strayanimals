package com.naiwa.strayanimals.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SuspensionForm(
        @NotBlank(message = "Enter a reason for suspending adoption.")
        @Size(max = 500, message = "Use at most 500 characters.") String reason) {}
