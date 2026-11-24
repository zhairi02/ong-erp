# API REST — conventions initiales

**Préfixe :** `/api/v1/` · **Format :** JSON · **HTTPS :** 

## Disponible dans le socle

`GET /api/v1/status` → `200 OK`

```json
{"application":"ONG-ERP","status":"UP","version":"0.1.0"}
```


## Module bénévoles (mode local `demo`)

Voir [benevoles.md](benevoles.md) pour les routes et les exemples de requêtes.

Les routes demandent une authentification HTTP Basic.

## Module finances (mode local `demo`)

Voir [finances.md](finances.md) : donateurs, dons, dépenses et bilan `GET /api/v1/projets/{id}/finances`.
Mêmes conditions d'accès que le module bénévoles.

## Routes prévues pour les autres modules

| Méthode | Route | Responsable |
| --- | --- | --- |
| POST | `/api/v1/projets` | Fatoumata |
| GET | `/api/v1/projets/{id}` | Fatoumata |
| POST | `/api/v1/projets/{id}/documents` | Commun |
