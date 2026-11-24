package fr.univparisnanterre.ongerp.finances;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DonateurForm(
        @NotBlank @Size(max = 200) String nom,
        @Email @Size(max = 255) String email,
        @Size(max = 200) String organisation
) {
}
