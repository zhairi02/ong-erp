# API REST — conventions initiales

**Préfixe :** `/api/v1/` · **Format :** JSON · **HTTPS :** 

## Disponible dans le socle

`GET /api/v1/status` → `200 OK`

```json
{"application":"ONG-ERP","status":"UP","version":"0.1.0"}
```


## Routes de démonstration prévues (non implémentées)

| Méthode | Route | Responsable |
| --- | --- | --- |
| POST | `/api/v1/projets` | Fatoumata |
| GET | `/api/v1/projets/{id}` | Fatoumata |
| POST | `/api/v1/dons` | Alexis |
| POST | `/api/v1/missions/{id}/affectations` | Mohammed |
| POST | `/api/v1/projets/{id}/documents` | Commun |
