# Réponses — Partie 1 : Projet Maven

### 1. À quoi servent groupId, artifactId et version ?

- **groupId** : identifie le groupe ou l'organisation auquel appartient le projet.
- **artifactId** : représente le nom du projet.
- **version** : indique la version actuelle du projet.

### 2. Où Maven a-t-il rangé le fichier mysql-connector-j-9.1.0.jar sur votre poste ?

Maven télécharge le fichier dans son dépôt local :

`/home/mairame-thierno/.m2/repository/com/mysql/mysql-connector-j/9.1.0/mysql-connector-j-9.1.0.jar`

### 3. Quelle dépendance apparaît sans que vous l'ayez écrite ? Pourquoi est-elle là ?

Il s'agit d'une dépendance transitive.

Elle est nécessaire au fonctionnement de MySQL Connector/J. Maven la télécharge automatiquement parce qu'elle est déclarée comme dépendance du pilote JDBC.

### 4. Que contient le dossier target après mvn compile ? Pourquoi ne faut-il pas le pousser sur GitHub ?

Le dossier `target` contient les fichiers générés par Maven lors de la compilation, notamment les fichiers `.class` compilés.

Il ne faut pas le pousser sur GitHub parce qu'il est généré automatiquement à chaque compilation et peut être recréé avec Maven.

On l'ajoute donc dans `.gitignore` pour éviter de versionner ces fichiers générés.
