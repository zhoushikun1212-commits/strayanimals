package com.naiwa.strayanimals.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The fields a reporter can fill in. The reporter and the status are set by the server. */
public class RescueForm {

    @NotBlank(message = "Please enter the location")
    @Size(max = 200, message = "The location can have at most 200 characters")
    private String location;

    @NotBlank(message = "Please describe the animal")
    @Size(max = 1000, message = "The description can have at most 1000 characters")
    private String description;

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
