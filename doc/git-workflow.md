# Publication GitHub et travail d'équipe

## 1. Créer le dépôt distant

Sur le compte qui hébergera le projet (personnel ou organisation) : **GitHub → New repository**.

- Nom : `ong-erp`
- Visibilité : **Private** au départ (vous pourrez le rendre public après décision de l'équipe).
- **Ne pas** cocher « Add a README », « Add .gitignore » ou « Choose a license » : ils sont déjà gérés par ce dossier ou doivent être décidés collectivement.

## 2. Premier commit et premier push

Ouvrir un terminal **à l'intérieur du dossier `ong-erp`** téléchargé :

```bash
git init -b main
git add .
git commit -m "chore: initialiser le socle ONG-ERP"
git remote add origin https://github.com/VOTRE_COMPTE/ong-erp.git
git push -u origin main
```

Remplacer **VOTRE_COMPTE** par le compte propriétaire du dépôt. Sur GitHub HTTPS, utilisez l'authentification de GitHub CLI ou un jeton / gestionnaire d'identifiants, **pas votre mot de passe GitHub**. Si votre version de Git ne reconnaît pas `git init -b main`, lancer `git init` puis `git branch -M main`.

**Alternative GitHub CLI** (avec `gh` installé et authentifié) :

```bash
git init -b main
git add .
git commit -m "chore: initialiser le socle ONG-ERP"
gh repo create ong-erp --private --source=. --remote=origin --push
```

Ne pas exécuter les deux méthodes sur le même dépôt.

## 3. Inviter les collègues

GitHub → dépôt → **Settings → Collaborators and teams** (ou Collaborators) → inviter `Fatou24d` et `AlexisLacombe` (ou `zhairi02` si l'organisateur du dépôt est un autre membre).

## 4. Développement des fonctionnalités

```bash
git checkout main
git pull origin main
git checkout -b feat/benevoles-profils
# ... changements et tests ...
git add .
git commit -m "feat(benevoles): ajouter les profils"
git push -u origin feat/benevoles-profils
```

Ensuite, ouvrir une **Pull Request** sur GitHub vers `main`, attendre le passage de la CI et la relecture d'un autre membre. Exemples de branches : `feat/projets-missions`, `feat/finances-dons`, `feat/benevoles-affectations`, `chore/authentification`.

**Règle de responsabilité** : Fatoumata gère la mission et ses besoins, Mohammed gère les affectations. Pour une modification de contrat commun, définir d'abord l'API dans une issue.

## 5. Paramétrages GitHub suggérés

Après le premier push : **Settings → Branches / Rulesets**, cibler `main`, imposer si disponible :

- PR avant fusion.
- 1 relecture/approbation.
- Validation des deux jobs CI `backend` et `frontend` (noms réels à choisir après le premier run).
- Refus de push direct sur `main`, selon les droits de votre plan GitHub.

GitHub Actions : onglet **Actions** ; vérifier que les exécutions sont autorisées et que `.github/workflows/ci.yml` est détecté.

## 6. Avant de présenter le dépôt au professeur

- Vérifier `docker compose up --build -d` et ouvrir `http://localhost:5173`.
- Consulter `http://localhost:8080/api/v1/status`.
- Vérifier la CI sur GitHub (ne pas prétendre qu'elle est verte avant exécution réelle).
- Compléter les URL du dépôt, les responsables des tickets et le choix de licence.
- Faire une mini revue du dossier et des critères de démonstration.
