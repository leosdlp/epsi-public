# RPG Vulnérable

Ce projet est une application de jeu de rôle (RPG) simplifiée, conçue pour illustrer des concepts de sécurité et de performance dans le développement d'applications web.

## Description

L'application permet aux joueurs de combattre des monstres, de gagner de l'expérience, de collecter des objets et d'améliorer leur personnage. Elle est construite avec Spring Boot et utilise une base de données H2 en mémoire.

## Fonctionnalités

*   **Combat :** Attaquez des monstres manuellement ou automatiquement.
*   **Progression :** Gagnez de l'XP, montez de niveau et améliorez vos statistiques.
*   **Inventaire :** Collectez et utilisez des objets pour vous soigner ou infliger des dégâts.
*   **Logs :** Suivez l'historique des événements du jeu.

## Installation et Démarrage

1.  Clonez ce dépôt.
2.  Assurez-vous d'avoir Java 21 et Maven installés.
3.  Lancez l'application avec la commande :
    ```bash
    mvn spring-boot:run
    ```
4.  L'application sera accessible à l'adresse `http://localhost:8080`.

## Analyse SonarQube

Une configuration SonarQube locale a ete ajoutee pour faire remonter automatiquement les problemes de code, les duplications et certaines mauvaises pratiques.

Pourquoi ce choix :

- le projet sert de TP d'analyse et de maintenabilite ;
- SonarQube donne un retour rapide sur les code smells, bugs potentiels et zones a refactorer ;
- cela permet d'appuyer les remarques du TP avec un outil standard du monde pro.

### Lancer SonarQube

1. Demarrer le serveur :
   ```bash
   docker compose up -d
   ```
2. Ouvrir `http://localhost:9000`
3. Se connecter avec les identifiants par defaut `admin` / `admin`, puis changer le mot de passe si demande.

### Lancer une analyse

Il faut d'abord generer les classes Java, car SonarQube s'appuie sur les binaires du projet.

```bash
mvn clean verify
```

Ensuite, lancer le scanner Sonar depuis Docker :

```bash
docker run --rm ^
  -e SONAR_HOST_URL="http://host.docker.internal:9000" ^
  -e SONAR_TOKEN="VOTRE_TOKEN" ^
  -v "%cd%:/usr/src" ^
  sonarsource/sonar-scanner-cli
```

Notes :

- creez le token dans SonarQube : `My Account` > `Security` > `Generate Tokens` ;
- si vous lancez la commande depuis un terminal Unix, remplacez `^` par `\` ou mettez tout sur une ligne ;
- la configuration du projet est dans `sonar-project.properties`.

## Changements realises

Des changements de structure et de correction ont ete faits pour rendre le TP plus maintenable et pour repondre aux retours de SonarQube.

- le controller principal a ete decoupe pour separer l'HTTP, l'initialisation, les combats, l'etat du jeu et les logs ;
- cette separation reduit le couplage, simplifie la lecture du code et facilite les futurs tests ;
- le front a ete nettoye apres analyse SonarQube : gestion d'erreurs centralisee, labels relies aux champs, contraste ameliore et logique de rendu decoupee ;
- ces corrections ont ete faites pour eviter les erreurs silencieuses, ameliorer l'accessibilite et diminuer la complexite du code ;
- l'objectif est d'avoir un projet plus defendable dans un TP de qualite logicielle et de maintenabilite.

## Objectifs Pédagogiques

Ce projet contient volontairement des vulnérabilités et des problèmes de conception. Votre mission est d'analyser le code source, d'identifier ces faiblesses et de proposer des améliorations.

Bonne chasse aux bugs !
