# API REST

Préfixe : `/api/v1/`. Format JSON, sauf export CSV. Les routes métier sont protégées par HTTP Basic en profil local `demo` ; hors de ce profil elles sont fermées. Ne pas utiliser ce mode en production.

`GET /api/v1/status` est public et retourne :

```json
{"application":"ONG-ERP","status":"UP","version":"0.2.0"}
```

## Modules

- [Projets et missions](projets.md) : projets, missions, besoins en compétences.
- [Finances](finances.md) : donateurs, dons, dépenses et bilan par projet.
- [Bénévoles](benevoles.md) : profils, compétences, disponibilités et affectations.
- [Reporting](reporting.md) : tableau de bord, rapports et export CSV.

Le dépôt de documents et la gestion définitive des comptes restent à développer.
