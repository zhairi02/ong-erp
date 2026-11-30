package fr.univparisnanterre.ongerp.reporting;

import java.util.List;

public class ExportCsv {
    public static String projets(List<RapportProjetDto> projets) {
        StringBuilder csv = new StringBuilder("id;titre;statut;budget_previsionnel;dons;depenses;solde;budget_restant;missions;missions_planifiees;missions_a_venir;missions_en_cours;missions_terminees;missions_annulees;affectations_confirmees;places_restantes\r\n");
        for (RapportProjetDto p : projets) {
            csv.append(p.projetId()).append(';').append(texte(p.titre())).append(';').append(texte(p.statut()))
                    .append(';').append(p.budgetPrevisionnel().toPlainString())
                    .append(';').append(p.totalDons().toPlainString()).append(';').append(p.totalDepenses().toPlainString())
                    .append(';').append(p.solde().toPlainString()).append(';').append(p.budgetRestant().toPlainString())
                    .append(';').append(p.missions()).append(';').append(p.missionsPlanifiees())
                    .append(';').append(p.missionsAVenir()).append(';').append(p.missionsEnCours())
                    .append(';').append(p.missionsTerminees()).append(';').append(p.missionsAnnulees())
                    .append(';').append(p.affectationsConfirmees()).append(';').append(p.placesRestantes()).append("\r\n");
        }
        return csv.toString();
    }

    static String texte(String valeur) {
        // Evite qu'un titre soit interprete comme une formule dans un tableur.
        String debut = valeur.stripLeading();
        if ((!debut.isEmpty() && "=+-@".indexOf(debut.charAt(0)) >= 0)
                || valeur.startsWith("\t") || valeur.startsWith("\r") || valeur.startsWith("\n")) {
            valeur = "'" + valeur;
        }
        return "\"" + valeur.replace("\"", "\"\"") + "\"";
    }
}
