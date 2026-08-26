package com.gamesUP.gamesUP.Dto.Request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public class UpdateAccountRequest {
    @NotNull(message = "Le prénom ne doit pas être null")
    private String firstname;

    @NotNull(message = "Le nom ne doit pas être null")
    private String lastname;

    @NotNull(message = "L'email ne doit pas être null")
    @Email
    private String email;

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
