# 🌼 Pollen

> Des **alertes pollens personnalisées** : Pollen croise chaque jour les pollens, la pluie et l'ozone de votre commune avec **vos** allergies et votre sensibilité, et vous prévient la veille quand votre risque monte. Chaque niveau est expliqué : pas de boîte noire.

**Pollen est un projet open source** développé ticket après ticket, avec une revue de code systématique.

Le squelette fonctionne déjà de bout en bout (PostgreSQL → Spring Boot → calcul du risque → Angular). Les fonctionnalités manquantes sont marquées dans le code par :

```java
// TODO: À implémenter par le développeur (POL-0XX)
```

… et chaque `POL-0XX` correspond à une User Story détaillée dans le [backlog du wiki](https://github.com/beezzy-coach/Pollen/wiki/Backlog) et à une **issue GitHub** suivie sur le **kanban du projet**.

> 💡 **Aucun compte ni clé d'API pour commencer.** Au premier démarrage, l'API génère un mois de pollens **factices** pour 12 villes, qui rejouent un printemps quelle que soit la date, et une personne de démonstration (*Inès*, allergique aux graminées et au bouleau). Le branchement sur les vraies données (API Open-Meteo, gratuite et sans clé) est le ticket POL-011.

---

## 🧱 Stack

| Couche | Techno |
|---|---|
| Frontend | Angular 18 (composants standalone, signaux), TypeScript |
| Backend | Java 21, Spring Boot 3 (Web, Data JPA, Validation, Actuator), springdoc-openapi |
| Base de données | PostgreSQL 16, migrations Flyway |
| Tests | JUnit 5, AssertJ, MockMvc |
| Infra locale | Docker Compose |
| Source de données | [Open-Meteo Air Quality](https://open-meteo.com/en/docs/air-quality-api) (pollens Copernicus CAMS, ozone) |

## 🚀 Démarrage rapide

**Prérequis :** [Docker Desktop](https://www.docker.com/products/docker-desktop/) et Git. C'est tout.

```bash
git clone https://github.com/beezzy-coach/Pollen.git
cd Pollen
cp .env.example .env
docker compose up --build
```

Puis ouvrir :

| Service | URL |
|---|---|
| 🖥️ Application | http://localhost:4200 |
| 📘 API — doc interactive (Swagger) | http://localhost:8080/swagger-ui.html |
| 🔌 API — santé | http://localhost:8080/actuator/health |
| 🌼 API — pollens de Lyon | http://localhost:8080/api/communes/69123/pollens |
| 🗄️ Adminer (UI SQL) | http://localhost:8081 — système *PostgreSQL*, serveur `db`, utilisateur/mot de passe/base `pollen` |

### Sans Docker (optionnel)

```bash
# Terminal 1 — base de données seule
docker compose up db

# Terminal 2 — API (Java 21 et Maven 3.9 installés)
cd backend
mvn spring-boot:run

# Terminal 3 — frontend (Node 20)
cd frontend
npm install
npm start
```

> 💡 Si l'API n'est pas joignable, le frontend affiche des **données factices** (avec un bandeau d'avertissement) : vous pouvez travailler sur l'interface seule.

### Commandes utiles

```bash
cd backend && mvn test                 # tests de l'API
cd backend && mvn verify               # tests + vérifications complètes
cd frontend && npm run build           # build de production du front
cd frontend && npm run build:demo      # version de démonstration (GitHub Pages)
docker compose logs -f backend         # journaux de l'API
docker compose down -v                 # tout arrêter ET effacer la base
```

## 📚 Documentation

Toute la documentation du projet vit dans le **[wiki](https://github.com/beezzy-coach/Pollen/wiki)**. Chaque membre de l'équipe peut la compléter et la corriger directement, sans passer par une Pull Request (règles dans [CONTRIBUTING.md](CONTRIBUTING.md#documentation-wiki)).

| Page du wiki | Contenu |
|---|---|
| [Cahier des charges](https://github.com/beezzy-coach/Pollen/wiki/Cahier-des-charges) | Personas, règles métier, périmètre, glossaire |
| [Architecture technique](https://github.com/beezzy-coach/Pollen/wiki/Architecture) | Modèle de données, API, arborescence, configuration |
| [Maquettes](https://github.com/beezzy-coach/Pollen/wiki/Maquettes) | Maquettes texte des écrans et arbre de composants |
| [Sources des données](https://github.com/beezzy-coach/Pollen/wiki/Sources-des-donnees) | ⚠️ Open-Meteo / Copernicus : conditions d'utilisation — **à lire avant POL-011** |
| [Backlog](https://github.com/beezzy-coach/Pollen/wiki/Backlog) | User Stories classées par difficulté |
| [Contribuer](CONTRIBUTING.md) | Prendre un ticket, workflow Git, revue de code, documentation |

## ✅ Avancement

L'état des fonctionnalités (fait / à faire) est tenu à jour sur la [page d'accueil du wiki](https://github.com/beezzy-coach/Pollen/wiki), et le détail ticket par ticket dans les [issues](https://github.com/beezzy-coach/Pollen/issues).

## 💬 Communication

L'équipe échange dans **[Discussions](https://github.com/beezzy-coach/Pollen/discussions)** (annonces, questions techniques, entraide, idées, points hebdo, sondages). Présentez-vous dans le message de bienvenue épinglé ! Les règles d'usage sont dans [CONTRIBUTING.md](CONTRIBUTING.md).

## 🤝 Contribuer

Lisez [CONTRIBUTING.md](CONTRIBUTING.md), choisissez un ticket 🟢 dans la colonne **À faire** du kanban et lancez-vous !

## 📄 Licence

MIT.
