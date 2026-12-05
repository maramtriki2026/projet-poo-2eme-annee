# Gestion du parc automobile

## Application actuelle

`Main.java` est le programme de démonstration en console et reste indépendant.
La nouvelle interface Swing démarre avec `app.InterfaceMain`.

## Prérequis

- JDK 17 ou plus récent
- Maven
- MySQL Community Server en cours d'exécution

XAMPP et phpMyAdmin ne sont pas nécessaires pour cette application Java.

## Démarrage de l'interface

Le pilote JDBC crée automatiquement la base `gestion_parc` et l'application crée
les tables au premier démarrage. L'utilisateur MySQL doit avoir le droit de créer
une base de données.

Dans PowerShell, configurez l'utilisateur et le mot de passe MySQL pour la session :

```powershell
$env:PARC_DB_USER = "root"
$env:PARC_DB_PASSWORD = "votre-mot-de-passe-mysql"
mvn compile exec:java '-Dexec.mainClass=app.InterfaceMain'
```

Dans VS Code, vous pouvez aussi utiliser `Terminal > Run Task...` puis
`Run Swing app with Maven`. Évitez le bouton **Run Java** pour cette classe :
il peut lancer l'application sans charger le pilote JDBC déclaré dans Maven.

La connexion par défaut vise `localhost:3306`. Pour un autre serveur, définissez
également `PARC_DB_URL`, par exemple :

```powershell
$env:PARC_DB_URL = "jdbc:mysql://localhost:3306/gestion_parc?createDatabaseIfNotExist=true&serverTimezone=UTC"
```

Le schéma SQL est aussi disponible dans [`database/schema.sql`](database/schema.sql).
