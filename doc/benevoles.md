# Module bénévoles

> Version finale : utiliser le profil `local` et la session décrite dans [auth.md](auth.md). Les exemples HTTP Basic ci-dessous sont historiques et nécessitent le profil `demo` et ses variables propres. L’interface web est disponible pour les opérations de ce module.

Le module est développé côté backend. Il permet de gérer les fiches bénévoles, leurs compétences,
leurs créneaux de disponibilité et les affectations aux missions.

## Lancement local

Depuis la racine du dépôt :

```bash
cp .env.example .env
# Modifier les mots de passe dans .env
docker compose up --build -d db backend
```

Le profil `demo` crée automatiquement une organisation `ong-demo` au premier lancement.
Il utilise un compte local défini dans `.env`. Il n'est pas destiné à être déployé en ligne.
Le profil `local` permet désormais l’accès par compte et session.

Pour ajouter un projet et une mission d'exemple :

```bash
docker compose exec -T db psql -U ong_erp -d ong_erp < doc/demo-missions.sql
```

La commande affiche l'identifiant de la mission créée. On l'utilise dans les exemples suivants.
Si l'utilisateur ou le nom de la base a été changé dans `.env`, adapter la commande.

## Routes

| Méthode | URL | Fonction |
| --- | --- | --- |
| GET | `/api/v1/benevoles` | Liste des bénévoles |
| POST | `/api/v1/benevoles` | Ajout d'un bénévole |
| GET | `/api/v1/benevoles/{id}` | Fiche d'un bénévole |
| PUT | `/api/v1/benevoles/{id}` | Modification d'une fiche et de ses compétences |
| DELETE | `/api/v1/benevoles/{id}` | Désactivation et annulation des futures affectations |
| GET | `/api/v1/benevoles/{id}/disponibilites` | Disponibilités |
| POST | `/api/v1/benevoles/{id}/disponibilites` | Ajout d'un créneau |
| DELETE | `/api/v1/benevoles/{id}/disponibilites/{disponibiliteId}` | Suppression d'un créneau |
| GET | `/api/v1/missions/{id}/affectations` | Affectations d'une mission |
| POST | `/api/v1/missions/{id}/affectations` | Affectation d'un bénévole |
| DELETE | `/api/v1/missions/{id}/affectations/{benevoleId}` | Annulation d'une affectation |

## Exemple avec curl

Remplacer le mot de passe par celui choisi dans `.env`.

Ajouter un bénévole :

```bash
curl -u coordinateur:VOTRE_MOT_DE_PASSE \
  -H 'Content-Type: application/json' \
  -d '{"nom":"Sarah Martin","email":"sarah@example.org","competences":["logistique","traduction"]}' \
  http://localhost:8080/api/v1/benevoles
```

Récupérer les bénévoles :

```bash
curl -u coordinateur:VOTRE_MOT_DE_PASSE http://localhost:8080/api/v1/benevoles
```

Créer une disponibilité pour le bénévole d'identifiant 1 :

```bash
curl -u coordinateur:VOTRE_MOT_DE_PASSE \
  -H 'Content-Type: application/json' \
  -d '{"debut":"2030-06-20T09:00:00+02:00","fin":"2030-06-20T13:00:00+02:00"}' \
  http://localhost:8080/api/v1/benevoles/1/disponibilites
```

L'affecter à la mission d'exemple (remplacer `1` par l'identifiant affiché par le script SQL) :

```bash
curl -u coordinateur:VOTRE_MOT_DE_PASSE \
  -H 'Content-Type: application/json' \
  -d '{"benevoleId":1,"competence":"logistique"}' \
  http://localhost:8080/api/v1/missions/1/affectations
```

## Vérifications métier

- Le nom est obligatoire et le format de l'email est contrôlé.
- L'email ne peut pas être utilisé deux fois au sein de la même ONG.
- Les compétences sont enregistrées sans doublon.
- Deux créneaux de disponibilité ne peuvent pas se chevaucher pour un même bénévole.
- Un bénévole inactif ne peut pas être affecté à une mission. Sa désactivation annule ses futures affectations.
- Son créneau doit couvrir la mission entière.
- Deux missions qui se chevauchent ne peuvent pas être affectées au même bénévole.
- Si une mission demande une compétence, le bénévole doit la posséder et il doit rester des places.
- Une affectation annulée peut être confirmée de nouveau si les conditions sont remplies.

Les données sont toujours filtrées par organisation. Pour ce premier rendu,
la seule organisation accessible est celle du profil local `demo`.
Les comptes et les rôles définitifs seront intégrés dans le socle commun.

## Tests

```bash
cd backend
mvn test
```

Pour revenir au comportement sécurisé du socle, retirer `SPRING_PROFILES_ACTIVE=demo`
de `.env` et relancer le backend.
