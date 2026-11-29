# Edulink API Quarkus

Ce repository regroupe l'ensemble des fonctionnalités liées aux services de l'application EduLink et aux bases de données.  
La base choisie est en **Postgresql**, et l'API a été développée en **Quarkus**.

## Contributeurs
- Liam Mayeux
- Dorian Drancourt
- Michael Valet

## Détails sur l'API

### Schéma des relations au sein de la base de données
![alt schema-databases](./schema-database.png)

### Technos utilisées au sein de l'API
- JPA via EntityManager pour organiser les données relationnelles. 
- JWT pour gérer les tokens
- JUnit pour les tests unitaires
- SonarQube
- Docker pour créer l'image JVM
- Gitlab (Pipeline CI)
- MailTemplates
- Faker pour générer des fixtures
- Flyway

### Fonctionnalités implémentées en relation avec l'utilisation de l'application
- Gestion des utilisateurs, enfants, classes, événements, produits, paniers, commandes (obtention, création, modification, suppression)
- Gestion des accès aux ressources selon les rôles des utilisateurs, les tokens de connection
- Achat de produits dans un événement par un simple parent s'il a au moins un enfant qui est dans la classe concernée
- Ajout et suppression de produits à un panier
- Validation d'un panier et transformation en une commande
- Validation / annulation des commandes par un organisateur
- Gestion des retraits de commandes
- Création de presets (modèle sauvegardé d'un événement)
- Réinitialisation de mot de passe via mails (un premier pour confirmer qu'il s'agit bien de la personne, un autre pour la réinitialisation)
- Batchs automatiques des mails (vérification des informations selon un intervalle de temps quand la requête est reçue)
- Envoi des informations au mobile pour afficher des notifications (le mobile est l'initiateur grâce à un timer)
- Système de réduction sur une commande (1 fois par jour)


## Prérequis
- Java 17
- En fonction du système d'exploitation, faire les commandes mentionnées dans ce lien : https://quarkus.io/get-started/  
- Initialiser les clés en local `bash init-api.sh`


## Variables d'environnement à prendre en compte
Toutes les variables sont présentes dans le fichier [application.propreties](src/main/resources/application.properties)
- Pour un démarrage simple de l'API (sans utiliser le mobile) :
  - en ligne de commande, il suffit de mettre l'adresse IP à `localhost` pour les variables `%dev.quarkus.datasource.jdbc.url` et `quarkus.http.host`
  - avec l'image JVM, c'est `QUARKUS_DATASOURCE_JDBC_URL` du fichier [docker-compose.yml](./docker-compose.yml)

- Pour un démarrage avec mobile, suivre la liste des instructions mentionnées dans le [README.md](https://gitlab.univ-artois.fr/projet-jee-mobilite/projet-mobilite/-/blob/main/README.md?ref_type=heads) du repository mobile

- Lien du swagger : `quarkus.swagger-ui.path=/swagger`

- Durée du token : `mp.jwt.token-expiry-time=10000` en ms

- Fixtures fakes et/ou réelles générées :
```
%dev.quarkus.fixtures.real.enabled=true
%test.quarkus.fixtures.real.enabled=true
%dev.quarkus.fixtures.fake.enabled=false
```
/!\ Il est possible qu'en activant les fixtures fakes, l'API prennent un peu de temps à charger. Cela est du à la génération des événements, commandes
et paniers, qui sont au centre de la base de données (reliées à d'autres tables via de multiples clés étrangères).

- Flyway : (désactiver par défaut)
```
quarkus.flyway.migrate-at-start=false
%dev.quarkus.flyway.clean-at-start=false
```

- Gestion des mails :  
Dans le cadre de ce projet, nous avons opté pour une utilisation de gmail. Les variables à configurer sont présentes
ci-dessous, mais pour une utilisation d'une adresse personnelle, cela demande quelques ajustements au niveau du mot de passe. 
Voici le [lien des instructions à suivre](https://support.google.com/accounts/answer/185833?hl=en&sjid=17993957299812462819-EU).  
Sinon les valeurs déjà présentes dans le fichier feront l'affaire. Elles utilisent le mail créé à l'occasion pour ce projet.  
```
quarkus.mailer.auth-methods=DIGEST-MD5 CRAM-SHA256 CRAM-SHA1 CRAM-MD5 PLAIN LOGIN
quarkus.mailer.from=x
quarkus.mailer.host=smtp.gmail.com
quarkus.mailer.port=587
quarkus.mailer.ssl=false
quarkus.mailer.username=x
quarkus.mailer.password=x
quarkus.mailer.mock=false
# Activation des mails automatiques
mail.enable=true
```
A noter : la variable `mail.enable` décide si oui ou non les batchs des mails automatiques sont actifs. Le reset de password 
restera fonctionnel quelque soit sa valeur

## Démarrer l'API en mode dev

- Lancer la base de données : `docker compose up postgresql`  
Par défaut, sur le port 5050

- Lancer Quarkus en mode dev : `./mvnw quarkus:dev`  
Par défaut sur le port 8080.  
Lien du swagger : http://localhost:8080/swagger  


## Démarrer l'API avec l'image JVM
- `bash run.sh`

## Lancer l'application complète (API + frontend React)

Le frontend React (thème école) se trouve dans le dossier **`frontend/`** et consomme l'API ci-dessus.

1. **API** : la démarrer comme décrit au-dessus (ex. `./mvnw quarkus:dev` → http://localhost:8080, swagger sur `/swagger`).
2. **Frontend** :
   ```bash
   cd frontend
   npm install
   npm run dev        # http://localhost:5173  (aucun port 3000 utilisé ; preview : 4180)
   ```
   - En dev, le proxy Vite redirige `/api/*` vers `http://localhost:8080` (modifiable via `VITE_API_TARGET`).
   - Build de production : `npm run build` puis `npm run preview` (port 4180).
   - Tests : `npm test` (vitest, jsdom — aucun port réseau utilisé).
3. **Se connecter** avec un compte des fixtures : `admin / admin`, `orga1 / orga1`, `miles / morales`, `ethan / hunt`.

Détails complets (fonctionnalités, structure, tests E2E) : voir [frontend/README.md](frontend/README.md).
