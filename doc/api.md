# API REST

Préfixe : `/api/v1/`. Format JSON, sauf export CSV et transfert de fichiers. Le profil `local` utilise les sessions et les rôles ; les opérations d’écriture nécessitent un jeton CSRF. Le profil historique `demo` utilise HTTP Basic pour les anciens essais.

`GET /api/v1/status` est public et retourne :

```json
{"application":"ONG-ERP","status":"UP","version":"1.0.0"}
```

## Modules

- [Projets et missions](projets.md) : projets, missions, besoins en compétences.
- [Finances](finances.md) : donateurs, dons, dépenses et bilan par projet.
- [Bénévoles](benevoles.md) : profils, compétences, disponibilités et affectations.
- [Reporting](reporting.md) : tableau de bord, rapports et export CSV.

- [Authentification et comptes](auth.md) : connexion, session, rôles.
- [Documents et espace bénévole](backend-final.md) : fichiers, liaison des comptes et profils, données fictives.
- [Interface web](frontend.md) : lancement et parcours utilisateur.
