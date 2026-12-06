package fr.univparisnanterre.ongerp.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CompteForm(@NotBlank @Email @Size(max = 255) String email,
                         @NotBlank @Size(max = 200) String nom,
                         @NotNull Boolean actif,
                         @NotEmpty @Size(max = 5) List<@NotBlank String> roles,
                         @Size(max = 72) String motDePasse) {}
