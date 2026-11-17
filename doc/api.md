# API REST — conventions initiales

**Préfixe :** `/api/v1/` · **Format :** JSON · **HTTPS :** obligatoire en déploiement.

## Disponible dans le socle

`GET /api/v1/status` → `200 OK`

```json
{"application":"ONG-ERP","status":"UP","version":"0.1.0"}
```

Il n'y a **pas encore d'authentification**, donc **aucun endpoint métier n'est accessible**.

## Routes de démonstration prévues (non implémentées)

| Méthode | Route | Responsable |
| --- | --- | --- |
| POST | `/api/v1/projets` | Fatoumata |
| GET | `/api/v1/projets/{id}` | Fatoumata |
| POST | `/api/v1/dons` | Alexis |
| POST | `/api/v1/missions/{id}/affectations` | Mohammed |
| POST | `/api/v1/projets/{id}/documents` | Commun |

## Convention à valider au premier sprint

- DTO d'entrée et sortie pour chaque route, jamais les entités JPA exposées directement.
- Validation des champs et erreurs JSON uniformisées.
- Rôles et contrôle `organisation_id` obligatoires sur les routes métier.
- Codes HTTP cohérents : `200`, `201`, `400`, `401`, `403`, `404`, `409`.
- Tests unitaires et tests d'intégration pour les droits et les règles métier.
- Documentation OpenAPI / Swagger à ajouter lorsque les routes seront implémentées.
