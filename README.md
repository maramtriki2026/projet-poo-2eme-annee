# Gestion du parc automobile

## Application actuelle

`Main.java` est le programme de démonstration en console et reste indépendant.
La nouvelle interface Swing démarre avec `app.InterfaceMain`.

## Prérequis

- JDK 17 ou plus récent
- Maven
- PostgreSQL en cours d'exécution

XAMPP, phpMyAdmin et MySQL ne sont pas utilisés pour cette application.

## Démarrage de l'interface

L'application se connecte au serveur PostgreSQL local sur le port `5432`.
Au premier démarrage, elle crée la base `gestion_parc` et ses tables. L'utilisateur
PostgreSQL doit avoir le droit de créer une base de données.

Dans PowerShell, configurez l'utilisateur et le mot de passe PostgreSQL pour la session :

```powershell
$env:PARC_DB_USER = "postgres"
$env:PARC_DB_PASSWORD = "votre-mot-de-passe-postgresql"
mvn compile exec:java '-Dexec.mainClass=app.InterfaceMain'
```

Dans VS Code, vous pouvez aussi utiliser `Terminal > Run Task...` puis
`Run Swing app with Maven`. Évitez le bouton **Run Java** pour cette classe :
il peut lancer l'application sans charger le pilote JDBC déclaré dans Maven.

La connexion par défaut vise `localhost:5432`. Pour un autre serveur, définissez
également `PARC_DB_URL`, par exemple :

```powershell
$env:PARC_DB_URL = "jdbc:postgresql://localhost:5432/gestion_parc"
```

Le schéma SQL est aussi disponible dans [`database/schema.sql`](database/schema.sql).
