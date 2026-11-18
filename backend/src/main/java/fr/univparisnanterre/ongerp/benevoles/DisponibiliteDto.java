package fr.univparisnanterre.ongerp.benevoles;

import java.time.OffsetDateTime;

public record DisponibiliteDto(Long id, Long benevoleId, OffsetDateTime debut, OffsetDateTime fin) {
}
