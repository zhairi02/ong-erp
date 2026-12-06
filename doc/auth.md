# Connexion et comptes

Le profil `local` initialise une ONG fictive (`ong-demo`) et son premier administrateur à partir de `ADMIN_EMAIL` et `ADMIN_PASSWORD`. Si des comptes existent déjà dans cette ONG, ils sont conservés. Le mot de passe n'est pas réinitialisé à chaque démarrage.

Les utilisateurs sont enregistrés dans PostgreSQL avec un mot de passe haché par BCrypt. Ils peuvent avoir plusieurs rôles. L'organisation utilisée dans les requêtes métier est celle du compte connecté, et non une valeur envoyée par le client.

## Routes

| Méthode | Route | Accès |
| --- | --- | --- |
| GET | `/api/v1/auth/csrf` | Public, jeton de session |
| POST | `/api/v1/auth/login` | Public avec jeton CSRF |
| GET | `/api/v1/auth/me` | Connecté |
| POST | `/api/v1/auth/logout` | Connecté, jeton CSRF |
| GET | `/api/v1/utilisateurs` | Admin |
| GET | `/api/v1/utilisateurs/{id}` | Admin |
| POST | `/api/v1/utilisateurs` | Admin |
| PUT | `/api/v1/utilisateurs/{id}` | Admin |

Le login reçoit les champs `username` (`slug:email`) et `password` en `application/x-www-form-urlencoded`. Après une réponse 204, le client conserve le cookie de session, consulte `/auth/me` et récupère un nouveau jeton CSRF. Les requêtes POST, PUT, DELETE doivent envoyer ce jeton dans l'en-tête `X-CSRF-TOKEN`. Après la déconnexion, il faut récupérer un nouveau jeton avant une autre connexion.

Le frontend passe par le même serveur (proxy Vite ou Nginx), avec des URL relatives `/api/v1/...`.

## Droits

- ADMIN : accès à tous les modules et gestion des comptes.
- CHEF_PROJET : gestion des projets, missions, besoins ; lecture des bénévoles et affectations.
- FINANCIER : gestion des finances, lecture des projets/missions et reporting.
- COORDINATEUR : gestion des bénévoles, disponibilités et affectations ; lecture des projets et missions.
- BENEVOLE : accès à son compte et à son espace personnel (profil associé, missions et disponibilités). Voir [backend-final.md](backend-final.md).

Le tableau de bord actuel contient des informations financières : il est réservé aux administrateurs et financiers. La modification ou désactivation d'un compte invalide ses sessions à la prochaine requête. Le dernier administrateur actif ne peut pas être retiré.

Exemple de création d'un compte :

```json
{
  "email": "finance@ong.test",
  "nom": "Responsable financier",
  "actif": true,
  "roles": ["FINANCIER"],
  "motDePasse": "mot-de-passe-local-a-changer"
}
```

La modification utilise les mêmes champs. Omettre `motDePasse` ou le laisser vide pour garder le mot de passe actuel. Les identifiants sont propres à chaque organisation.

## Test en local

Dans `.env`, utiliser `SPRING_PROFILES_ACTIVE=local`, `ADMIN_EMAIL=admin@ong.test` et un `ADMIN_PASSWORD` d'au moins 12 caractères (maximum 72 octets). Garder les ports et les paramètres PostgreSQL existants.

```bash
docker compose up --build -d --wait --wait-timeout 180
```

Exemple avec `curl` et Python 3 (adapter le port et le mot de passe) :

```bash
BASE=http://localhost:8085/api/v1
COOKIE=$(mktemp)
CSRF=$(curl -fsS -c "$COOKIE" "$BASE/auth/csrf" | python3 -c 'import json,sys; print(json.load(sys.stdin)["token"])')
read -r -s ADMIN_PASS
curl -fsS -b "$COOKIE" -c "$COOKIE" -H "X-CSRF-TOKEN: $CSRF" \
  --data-urlencode 'username=ong-demo:admin@ong.test' \
  --data-urlencode "password=$ADMIN_PASS" "$BASE/auth/login"
unset ADMIN_PASS
curl -fsS -b "$COOKIE" "$BASE/auth/me"
curl -fsS -b "$COOKIE" "$BASE/dashboard"
CSRF=$(curl -fsS -b "$COOKIE" -c "$COOKIE" "$BASE/auth/csrf" | python3 -c 'import json,sys; print(json.load(sys.stdin)["token"])')
curl -fsS -b "$COOKIE" -H "X-CSRF-TOKEN: $CSRF" -X POST "$BASE/auth/logout"
rm -f "$COOKIE"
```

Le profil historique `demo` (HTTP Basic, compte unique en mémoire) reste disponible pour les anciens tests. Il ne faut pas l'activer en même temps que `local`, ni l'utiliser pour la version avec gestion des comptes. Sans profil `local`, les comptes doivent être provisionnés au préalable. La configuration Docker est réservée à la machine locale, pas à une exposition publique.
