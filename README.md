# Gestion du parc automobile

Application Java pour gérer les chauffeurs, les véhicules et leurs missions. Le projet contient le modèle objet du cours, une démonstration console et une interface graphique Swing reliée à PostgreSQL.

## Contenu du projet

```text
.
├── Main.java                       Démonstration console d'origine
├── classes/                         Modèle métier Java
│   ├── Chauffeur.java
│   ├── Date.java
│   ├── DateTime.java
│   ├── Mission.java
│   ├── Personne.java
│   ├── Vehicule.java
│   └── exceptions/                  Exceptions métier
├── app/                             Interface et accès à la base de données
│   ├── InterfaceMain.java            Point d'entrée Swing
│   ├── ParcFrame.java                Fenêtre, formulaires et tableaux
│   └── ParcDatabase.java             Connexion JDBC et requêtes SQL
├── database/
│   └── schema.sql                    Schéma PostgreSQL des tables
├── docs/
│   └── POO Projet 26 27.pdf          Sujet du projet
├── .vscode/
│   ├── launch.json                   Configuration Run/Debug de l'interface
│   └── tasks.json                    Préparation du pilote JDBC
└── pom.xml                           Configuration Maven et dépendance JDBC
```

## Fonctionnement

### Modèle métier

- `Personne` contient le nom, le prénom et la date de naissance.
- `Chauffeur` ajoute le numéro CIN et le permis (`tourisme` ou `poids lourds`).
- `Vehicule` contient le matricule, la marque, la puissance, la couleur et le tonnage.
- `Date` vérifie les dates calendaires; `DateTime` ajoute l'heure.
- `Mission` relie un chauffeur, un véhicule et une date/heure.
- Les erreurs métier sont représentées par des exceptions dans `classes/exceptions`.

Règles métier appliquées :

1. Un chauffeur avec un permis tourisme ne peut pas conduire un véhicule de 3,5 tonnes ou plus.
2. Un véhicule ne peut avoir qu'une mission par jour.
3. Les matricules des véhicules et les CIN des chauffeurs sont uniques dans la base.
4. Les missions enregistrées doivent référencer un chauffeur et un véhicule existants.

### Interface Swing

L'interface possède quatre onglets :

- **Chauffeurs** : ajouter et consulter les chauffeurs.
- **Véhicules** : ajouter et consulter les véhicules; la catégorie tourisme/poids lourd est déterminée par le tonnage.
- **Missions** : choisir un chauffeur et un véhicule, puis planifier une mission. Les règles de permis et de disponibilité sont contrôlées avant l'enregistrement.
- **Calendrier** : parcourir les mois, voir le nombre de véhicules libres chaque jour, puis sélectionner une date pour consulter les véhicules disponibles/réservés et les missions prévues pour chaque chauffeur.

Les compteurs en haut de la fenêtre indiquent le nombre de chauffeurs, de véhicules et de missions enregistrés. Les informations sont conservées dans PostgreSQL et restent disponibles après fermeture de l'application.

Le calendrier reflète strictement les règles existantes : un véhicule ayant une mission est marqué « En mission » pour cette date. Le modèle ne bloque pas un chauffeur qui a déjà une mission ce jour-là; le calendrier affiche donc ses heures de mission sans le déclarer indisponible.

Le document de consignes est disponible dans [`docs/POO Projet 26 27.pdf`](<docs/POO Projet 26 27.pdf>).

### Base de données

L'application utilise PostgreSQL via JDBC. Au premier lancement, elle se connecte à la base système `postgres`, crée `gestion_parc` si elle n'existe pas, puis crée les tables `chauffeurs`, `vehicules` et `missions`.

Le compte PostgreSQL doit pouvoir se connecter au serveur et créer une base de données (`CREATEDB`). La contrainte unique `(vehicule_id, date_mission)` protège aussi la règle « un véhicule par jour » au niveau de la base.

Le schéma des tables est décrit dans [`database/schema.sql`](database/schema.sql). L'application crée automatiquement la base et les tables; il n'est pas nécessaire de les créer à la main.

## Prérequis

- JDK 17 ou plus récent
- Maven
- PostgreSQL installé et démarré localement (port par défaut `5432`)
- Extension **Extension Pack for Java** de VS Code

MySQL, XAMPP et phpMyAdmin ne sont pas utilisés.

## Lancer l'interface depuis VS Code

1. Ouvrir le dossier du projet dans VS Code.
2. Ouvrir **Run and Debug** et choisir **Run Parc Auto interface** dans la liste des configurations.
3. Appuyer sur **F5**. La tâche Maven prépare le projet et charge le pilote PostgreSQL.
4. Quand la fenêtre le demande, saisir le mot de passe du rôle PostgreSQL `postgres`.

On peut aussi ouvrir `app/InterfaceMain.java` et utiliser **Run Java** si le projet Java est correctement importé par VS Code. Si VS Code affiche `No suitable driver found`, utiliser la configuration **Run Parc Auto interface** dans **Run and Debug** : elle ajoute explicitement le pilote JDBC de Maven au lancement.

Autre méthode depuis le terminal intégré de VS Code :

```powershell
mvn compile exec:java '-Dexec.mainClass=app.InterfaceMain'
```

L'utilisateur PostgreSQL vaut `postgres` par défaut. Pour utiliser un autre compte, définir `PARC_DB_USER` dans l'environnement avant de démarrer. Pour changer le serveur, définir `PARC_DB_URL`; la valeur par défaut est :

```text
jdbc:postgresql://localhost:5432/gestion_parc
```

Le mot de passe est demandé dans une fenêtre sécurisée lorsqu'il n'est pas fourni par la variable d'environnement `PARC_DB_PASSWORD`.

## Lancer la démonstration console

`Main.java` est conservé comme point d'entrée de démonstration indépendant :

```powershell
mvn compile exec:java '-Dexec.mainClass=Main'
```

## Build

Compiler tous les fichiers Java :

```powershell
mvn compile
```
