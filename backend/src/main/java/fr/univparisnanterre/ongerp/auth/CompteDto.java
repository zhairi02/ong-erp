package fr.univparisnanterre.ongerp.auth;

import java.util.List;

public record CompteDto(long id, String email, String nom, boolean actif, List<String> roles) {}
