package com.onwelo.voting.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VoterRequest(
        @NotBlank(message = "PESEL jest wymagany")
        @Pattern(regexp = "\\d{11}", message = "PESEL musi składać się z 11 cyfr")
        String pesel,

        @NotBlank(message = "Imię jest wymagane")
        String firstName,

        @NotBlank(message = "Nazwisko jest wymagane")
        String lastName,

        @NotBlank(message = "Email jest wymagany")
        @Email(message = "Email musi być poprawny")
        String email
) {
}
