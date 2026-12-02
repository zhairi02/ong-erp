import { describe, expect, it } from 'vitest';
import { date, dateInput, droit, initials, taille } from './model';
import type { Session } from './model';
describe('affichage et permissions', () => {
    const session: Session = {
        utilisateur: { id: 1, nom: 'Camille Martin', email: 'camille@example.test', actif: true, roles: ['CHEF_PROJET'] },
        organisation: { id: 1, nom: 'Association', slug: 'association' },
    };
    it('vérifie les rôles sans donner de droits supplémentaires', () => {
        expect(droit(session, 'ADMIN', 'CHEF_PROJET')).toBe(true);
        expect(droit(session, 'ADMIN', 'FINANCIER')).toBe(false);
    });
    it('affiche les dates absentes et conserve les heures locales', () => {
        expect(date(null)).toBe('—');
        expect(dateInput('2026-12-03T10:00:00Z')).toHaveLength(16);
        expect(new Date(dateInput('2026-12-03T10:00:00Z')).toISOString()).toBe('2026-12-03T10:00:00.000Z');
    });
    it('formate les noms et la taille des fichiers', () => {
        expect(initials('Camille Martin')).toBe('CM');
        expect(taille(2048)).toBe('2 Ko');
        expect(taille(1048576)).toBe('1.0 Mo');
    });
});
