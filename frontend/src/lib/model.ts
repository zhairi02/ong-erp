export type Projet = {
    id: number;
    titre: string;
    description: string | null;
    budgetPrevisionnel: number;
    objectifFamilles: number | null;
    dateDebut: string | null;
    dateFin: string | null;
    statut: string;
};
export type Mission = {
    id: number;
    projetId: number;
    titre: string;
    description: string | null;
    debut: string;
    fin: string;
    lieu: string | null;
    statut: string;
};
export type Besoin = {
    id: number;
    missionId: number;
    competence: string;
    effectifRequis: number;
};
export type Benevole = {
    id: number;
    nom: string;
    email: string | null;
    actif: boolean;
    competences: string[];
};
export type Disponibilite = {
    id: number;
    debut: string;
    fin: string;
};
export type Affectation = {
    id: number;
    missionId: number;
    benevoleId: number;
    nomBenevole: string;
    competence: string | null;
    statut: string;
};
export type Donateur = {
    id: number;
    nom: string;
    email: string | null;
    organisation: string | null;
};
export type Don = {
    id: number;
    projetId: number;
    donateurId: number | null;
    montant: number;
    recuLe: string;
    reference: string | null;
};
export type Depense = {
    id: number;
    projetId: number;
    libelle: string;
    montant: number;
    depenseeLe: string;
};
export type DocumentProjet = {
    id: number;
    projetId: number;
    nom: string;
    typeMime: string;
    tailleOctets: number;
    dateAjout: string;
    auteurId: number | null;
};
export type Compte = {
    id: number;
    nom: string;
    email: string;
    actif: boolean;
    roles: string[];
};
export type Session = {
    utilisateur: Compte;
    organisation: {
        id: number;
        nom: string;
        slug: string;
    };
};
export type Rapport = {
    projetId: number;
    titre: string;
    statut: string;
    budgetPrevisionnel: number;
    totalDons: number;
    totalDepenses: number;
    solde: number;
    budgetRestant: number;
    missions: number;
    missionsPlanifiees: number;
    missionsAVenir: number;
    missionsEnCours: number;
    missionsTerminees: number;
    missionsAnnulees: number;
    affectationsConfirmees: number;
    placesRestantes: number;
};
export type Dashboard = Omit<Rapport, 'projetId' | 'titre' | 'statut'> & {
    projets: number;
    projetsEnCours: number;
    benevoles: number;
    benevolesActifs: number;
    benevolesDisponibles: number;
};
export type MissionPersonnelle = {
    affectationId: number;
    missionId: number;
    mission: string;
    projet: string;
    lieu: string;
    debut: string;
    fin: string;
    competence: string;
    statut: string;
    statutMission: string;
};
export const roles = ['ADMIN', 'CHEF_PROJET', 'FINANCIER', 'COORDINATEUR', 'BENEVOLE'];
export const roleLabels: Record<string, string> = { ADMIN: 'Administrateur', CHEF_PROJET: 'Chef de projet', FINANCIER: 'Financier', COORDINATEUR: 'Coordinateur', BENEVOLE: 'Bénévole' };
export const statutLabels: Record<string, string> = { BROUILLON: 'Brouillon', EN_COURS: 'En cours', TERMINE: 'Terminé', TERMINEE: 'Terminée', ANNULE: 'Annulé', ANNULEE: 'Annulée', PLANIFIEE: 'Planifiée', CONFIRMEE: 'Confirmée', ACTIF: 'Actif', INACTIF: 'Inactif' };
export const projetStatuts = ['BROUILLON', 'EN_COURS', 'TERMINE', 'ANNULE'];
export const missionStatuts = ['PLANIFIEE', 'EN_COURS', 'TERMINEE', 'ANNULEE'];
export function droit(session: Session, ...autorises: string[]) { return session.utilisateur.roles.some(r => autorises.includes(r)); }
export function euros(value: number) { return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR', maximumFractionDigits: 2 }).format(value); }
export function nombre(value: number) { return new Intl.NumberFormat('fr-FR').format(value); }
export function date(value: string | null | undefined, heure = false) {
    if (!value)
        return '—';
    const d = new Date(value.length === 10 ? value + 'T00:00:00' : value);
    return Number.isNaN(d.getTime()) ? '—' : new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', ...(heure ? { timeStyle: 'short' } : {}) }).format(d);
}
export function dateInput(value?: string | null) {
    if (!value)
        return '';
    const d = new Date(value);
    const local = new Date(d.getTime() - d.getTimezoneOffset() * 60000);
    return local.toISOString().slice(0, 16);
}
export function today() { const d = new Date(); return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 10); }
export function initials(name: string) { return name.trim().split(/\s+/).slice(0, 2).map(s => s[0]?.toUpperCase()).join(''); }
export function taille(n: number) { return n < 1024 ? `${n} o` : n < 1048576 ? `${Math.round(n / 1024)} Ko` : `${(n / 1048576).toFixed(1)} Mo`; }
