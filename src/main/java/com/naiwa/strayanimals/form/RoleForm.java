package com.naiwa.strayanimals.form;

import com.naiwa.strayanimals.model.Role;
import jakarta.validation.constraints.NotNull;

public record RoleForm(@NotNull(message = "Choose a role.") Role role) {}
