# Interface web

L'interface utilise React et TypeScript. Les écrans appellent les routes REST avec la session de l'utilisateur et un jeton CSRF pour les opérations d'écriture. Les menus et actions sont affichés en fonction des rôles du compte. Les autorisations sont également vérifiées par le backend.

## Démarrage

Depuis la racine, configurer `.env` avec le profil `local`, les identifiants de l'administrateur et, si nécessaire, le peuplement initial. Puis lancer `docker compose up --build -d`. Ouvrir le port frontend configuré dans `.env` (par défaut 5173).

Pour développer le frontend séparément, démarrer le backend puis exécuter dans `frontend` :

```sh
npm install
VITE_API_TARGET=http://localhost:8085 npm run dev -- --port 5174
```

Le port de la cible Vite doit correspondre au port externe du backend. Nginx utilise directement le service `backend` dans le réseau Docker.

## Écrans

- Connexion et déconnexion, compte et organisation.
- Tableau de bord, projets et missions, besoins et affectations.
- Bénévoles et disponibilités.
- Dons, dépenses, donateurs et bilans par projet.
- Rapports et export CSV.
- Documents par projet : ajout, téléchargement et suppression.
- Administration des comptes et association aux profils bénévoles.
- Espace personnel des bénévoles : missions, profil et disponibilités.

Les données affichées sont issues du backend, y compris les indicateurs du tableau de bord. Aucun jeu de données métier n'est intégré au frontend.

## Vérification

Dans `frontend`, exécuter `npm run lint`, `npm test` puis `npm run build`. Vérifier ensuite les parcours avec les différents comptes et les données de démonstration via Docker.
