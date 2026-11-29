# EduLink — Frontend React 🏫

Frontend 100% React (Vite + TypeScript) de l'application **EduLink**, qui consomme l'API Quarkus du dépôt (`Edulink-API`, dossier racine). Le backend n'est **pas modifié**.

## Démarrage

Prérequis : Node.js ≥ 18 et l'API lancée (par défaut `http://localhost:8080`, voir README racine : `docker compose up postgresql` puis `./mvnw quarkus:dev`).

```bash
cd frontend
npm install
npm run dev        # http://localhost:5173  (proxy /api → localhost:8080)
```

- **Aucun port 3000 nulle part** : dev = **5173**, preview = **4180**, tests = vitest en jsdom (aucun port réseau).
- Le proxy Vite redirige `/api/*` vers l'API (variable `VITE_API_TARGET` pour changer la cible, `VITE_API_BASE` pour changer la base côté front).
- Build de production : `npm run build` puis `npm run preview` (port **4180**).

## Tests

```bash
npm test           # vitest run — jsdom, aucun port utilisé
```

## Fonctionnalités

- **Connexion JWT** : `POST /api/connection/authenticate` ; le client récupère à chaque réponse le nouveau token renvoyé dans le header `Authorization` (sliding refresh implémenté dans `src/api/client.ts`). Déconnexion, mot de passe oublié par e-mail (`/api/mail/*`).
- **Événements** : liste, recherche, filtre par dates, **calendrier mensuel** (`/calendrier`, un clic sur un jour/événement ouvre la fiche), fiche détaillée (créneaux, classes, fenêtre de vente).
- **Vente « à l'unité » (`venteSeule`)** : quand elle est cochée sur un événement, l'API plafonne la quantité totale commandable (pour cet événement) au **nombre d'enfants** du responsable — ex. 1 photo de classe par enfant (`PanierServiceImpl`). Le formulaire d'événement l'indique explicitement.
- **Boutique** : ajout au panier par événement, quantités, suppression, prix avec bon de réduction, validation du panier (global ou par événement) → commande.
- **Commandes** : suivi (payée / livrée), côté gestionnaire : toutes les commandes, filtre par événement, marquer payée/livrée, annuler.
- **Produits** : catalogue avec images (`/api/produit/{id}/image`), CRUD + upload d'image en multipart côté gestionnaire.
- **Rôles** :
  - `ADMIN` / `PRESIDENT` : utilisateurs (création, édition, rôles, suppression), enfants (CRUD + rattachement aux responsables), classes & niveaux (filtre par niveau sélectionnable, assignation d'élèves existants à une classe en création **et** en édition via `listExistantStudents`, niveaux parasites `ClassLevel{...}` filtrés côté affichage car générés par un fixture backend).
- **Roulette du bon de réduction** (`POST /api/reduction/{id}`, 1 essai/jour, 409 si bon déjà acquis) : carte 🎡 présente dans **Mon profil** et dans **Mon panier** (le bon s'applique à la prochaine commande).
  - `ADMIN` / `PRESIDENT` / `ORGANISATEUR` : événements (CRUD, création depuis un preset), presets, produits, commandes.
  - `PARENT` : mes enfants, achats.
- **Profil** : édition de ses informations, roulette du bon de réduction (`/api/reduction/{id}`), rappels (`/api/remind-info/{id}`).

## Comptes de démo (fixtures réelles du backend)

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| `admin` | `admin` | PARENT + ADMIN + PRESIDENT + VISITEUR |
| `orga1` | `orga1` | ORGANISATEUR |
| `miles` | `morales` | PARENT |
| `ethan` | `hunt` | PRESIDENT + VISITEUR |

## Structure

```
frontend/
├── index.html
├── vite.config.ts          # ports 5173/4180 + proxy /api → :8080, config vitest
└── src/
    ├── api/                # client HTTP (sliding token) + endpoints + types miroir de l'API
    ├── auth/               # AuthContext (login/logout/me, rôles)
    ├── components/         # Layout (ardoise + sommaire), composants UI, helpers dates
    ├── pages/              # login, événements, panier, commandes, produits, profil…
    │   └── admin/          # gestion événements/presets, commandes, utilisateurs, enfants, classes
    ├── theme/school.css    # thème école (ardoise, papier ligné, washi tape…)
    └── test/               # tests vitest (jsdom, aucun port)
```
