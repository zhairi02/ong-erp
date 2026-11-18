package fr.univparisnanterre.ongerp.benevoles;

public record AffectationDto(
        Long id, Long missionId, Long benevoleId, String nomBenevole,
        String competence, String statut
) {
}
