# Backend – authentification, documents et espace bénévole

Les API existantes sont conservées. Les nouvelles routes utilisent les sessions et le jeton CSRF du profil `local`.

## Documents

| Méthode | Route | Accès |
|---|---|---|
| GET | `/api/v1/projets/{id}/documents` | ADMIN, CHEF_PROJET, FINANCIER, COORDINATEUR |
| POST | `/api/v1/projets/{id}/documents` | ADMIN, CHEF_PROJET |
| GET | `/api/v1/documents/{id}/telecharger` | ADMIN, CHEF_PROJET, FINANCIER, COORDINATEUR |
| DELETE | `/api/v1/documents/{id}` | ADMIN, CHEF_PROJET |

Le dépôt de fichiers utilise `multipart/form-data`, champ `fichier`. Taille maximale : 8 Mio. Extensions autorisées : PDF, TXT, CSV, PNG, JPG, JPEG, DOCX et XLSX. Le contenu est stocké dans PostgreSQL avec ses métadonnées et téléchargé en pièce jointe. Les fichiers ne sont pas analysés par antivirus : ne pas utiliser de fichiers non fiables. Les anciennes lignes sans contenu ne sont pas téléchargeables.

## Espace bénévole

L'administrateur associe le compte au profil avec `PUT /api/v1/utilisateurs/{id}/benevole`, corps `{"benevoleId": 12}`. Envoyer `null` comme valeur de `benevoleId` pour dissocier. `GET` sur la même route renvoie la liaison courante.

Le compte doit avoir le rôle BENEVOLE. Les identifiants de profil sont déterminés par le serveur à partir de la session.

- `GET /api/v1/espace-benevole/profil`
- `GET /api/v1/espace-benevole/missions`
- `GET /api/v1/espace-benevole/disponibilites`
- `POST /api/v1/espace-benevole/disponibilites` : corps `{"debut":"2030-07-12T08:00:00+02:00","fin":"2030-07-12T12:00:00+02:00"}`
- `DELETE /api/v1/espace-benevole/disponibilites/{id}`

Deux listes globales sont également disponibles : `GET /api/v1/missions` et `GET /api/v1/depenses`, selon les rôles existants.

## Données fictives

Avec `SPRING_PROFILES_ACTIVE=local` et `ONG_SEED_DEMO=true`, le démarrage installe une fois les données de l'organisation `ong-demo` (Solidarités Horizon). Les dates sont calculées à l'installation. Les données existantes ne sont pas remplacées ; l'ancien nom ONG Demo est actualisé s'il est toujours présent.

En renseignant également `SEED_USER_PASSWORD` (12 caractères minimum, distinct du compte administrateur), quatre comptes fictifs sont créés :

| Email | Rôle |
|---|---|
| projets@ong.test | CHEF_PROJET |
| finances@ong.test | FINANCIER |
| coordination@ong.test | COORDINATEUR |
| camille.demo@ong.test | BENEVOLE |

La connexion utilise `ong-demo:email`. Les mots de passe existants ne sont pas modifiés. Le jeu est réservé à la démonstration ; ne pas activer en production. Les quatre comptes partagent le mot de passe de démonstration configuré à l'installation.

## Vérification

Exécuter `docker compose up --build -d --wait` puis `docker compose ps`. Les migrations Flyway sont appliquées automatiquement. Les tests backend se lancent avec `mvn -B clean verify` depuis `backend`. Les tests PostgreSQL utilisent une base dédiée avec les variables `ONG_TEST_DB_URL`, `ONG_TEST_DB_USER`, `ONG_TEST_DB_PASSWORD`.
