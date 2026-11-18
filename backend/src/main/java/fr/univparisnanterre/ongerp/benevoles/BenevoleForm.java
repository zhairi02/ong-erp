package fr.univparisnanterre.ongerp.benevoles;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record BenevoleForm(
        @NotBlank @Size(max = 200) String nom,
        @Email @Size(max = 255) String email,
        Boolean actif,
        List<@NotBlank @Size(max = 120) String> competences
) {
}
