package com.naiwa.strayanimals.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The fields of the register page. It has no role field, so nobody can register as an administrator. */
public class RegisterForm {

    @NotBlank(message = "Please enter your name")
    @Size(max = 100, message = "The name can have at most 100 characters")
    private String fullName;

    @NotBlank(message = "Please enter your email")
    @Email(message = "Please enter a valid email")
    @Size(max = 120, message = "The email can have at most 120 characters")
    private String email;

    @Size(max = 20, message = "The phone number can have at most 20 characters")
    private String phone;

    @NotBlank(message = "Please enter a password")
    @Size(min = 8, max = 64, message = "The password needs 8 to 64 characters")
    private String password;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
