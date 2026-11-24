package fr.univparisnanterre.ongerp.benevoles;

import java.util.List;

public record BenevoleDto(Long id, String nom, String email, boolean actif, List<String> competences) {
}
