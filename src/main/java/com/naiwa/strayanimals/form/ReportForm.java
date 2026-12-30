package com.naiwa.strayanimals.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public record ReportForm(
        @NotBlank(message = "Describe your concern.")
        @Size(max = 1000, message = "Use at most 1000 characters.") String description,
        MultipartFile photo) {}
