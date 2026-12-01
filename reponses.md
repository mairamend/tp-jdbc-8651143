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

# Réponses - Partie 2 :
### 5. Arrêtez MySQL (ou mettez un mauvais mot de passe) et relancez Main . Recopiez le message de l'exception.
Erreur de connexion à la base de données : Access denied for user 'dev'@'localhost' (using password: YES)
### 6. Que se passe-t-il si vous retirez la dépendance mysql-connector-j du pom.xml ? Recopiez l'erreur et expliquez-la.
Lorsque je retire la dépendance mysql-connector-j du fichier pom.xml, Java ne parvient plus à établir une connexion avec MySQL.
L'erreur obtenue est :
Erreur de connexion à la base de données : No suitable driver found for jdbc:mysql://localhost:3306/isepcash?
Le pilote MySQL Connector/J est donc indispensable pour permettre à notre application Java de communiquer avec MySQL.
### 7. Pourquoi ne faut-il jamais pousser un vrai mot de passe dans db.properties sur GitHub ?
Il ne faut jamais publier un vrai mot de passe sur GitHub parce que des personnes non autorisées pourraient le récupérer et accéder à notre base de données. Cela représente un risque pour la sécurité et la confidentialité des données.
### 8. Pourquoi commencer par DROP TABLE IF EXISTS ? Que se passe-t-il au deuxièmelancement sans cette ligne ?
L'instruction DROP TABLE IF EXISTS permet de supprimer la table si elle existe déjà avant de la recréer. Cela permet de repartir sur une base de données propre et vierge à chaque exécution du programme. Sans cette instruction, dès le deuxième lancement, le SGBD déclenchera une SQLException avec l'erreur Table 'compte' already exists lors de l'exécution du CREATE TABLE. 
### Pourquoi colonnes() utilise-t-elle executeQuery et pas executeUpdate ?
La méthode colonnes() utilise executeQuery() car la requête SHOW COLUMNS FROM compte est une requête de lecture / consultation qui renvoie un tableau de résultats (lignes et colonnes) encapsulé dans un objet ResultSet. À l'inverse, executeUpdate() est réservé aux requêtes qui modifient les données ou la structure de la base (INSERT, UPDATE, DELETE, CREATE, DROP) et ne renvoie qu'un entier (int) correspondant au nombre de lignes affectées.
### 10. Avant d'écrire trouver , que se passe-t-il pour le doublon ? Recopiez le nom de l'exception et le message de MySQL.
Il n'est pas inserer car il y'a deja un compte avec le meme numéro 
Nom de l'exception: SQLIntegrityConstraintViolationException
message d'erreur :Erreur de connexion à la base de données : Duplicate entry '771234567' for key 'compte.PRIMARY'
###  11. Essayez d'ajouter un compte dont le titulaire est Ndeye N'Diaye . Que se passe-t-il ?
ça ne marche pas car il y'a un un caracter speciale 
### Question 12
Que se passe-t-il si vous appelez `rs.getString("numero")` sans avoir appelé `rs.next()` ?

Le curseur du `ResultSet` est initialement positionné avant la première ligne. Si on appelle `getString()` avant `rs.next()`, une exception `SQLException` est déclenchée, car aucune ligne n'est encore sélectionnée.

### Question 13
Dans `trouver`, pourquoi un `if (rs.next())` suffit-il, sans `while` ?

Parce que le numéro du compte est une clé primaire : il est unique dans la table. La requête ne peut donc renvoyer qu'un seul compte au maximum. Un `if` suffit pour vérifier si le compte existe. Si aucune ligne n'est trouvée, la méthode retourne `null`.

### Question 14
Pourquoi faire la somme en SQL (`SUM`) plutôt que de charger tous les comptes en Java et de les additionner ?

Faire la somme directement en SQL est plus efficace : le serveur MySQL effectue le calcul et renvoie seulement le résultat. Cela évite de transférer tous les comptes vers Java et de parcourir inutilement les données.
### Question 15
Pourquoi écrire `solde = solde + 50000` plutôt que de lire le solde en Java, d'ajouter, puis d'écrire le résultat ?

Il est préférable d'effectuer directement le calcul dans SQL, car MySQL met à jour le solde sans avoir besoin de récupérer sa valeur en Java. Cela réduit les échanges entre Java et la base de données et limite les risques de perte de mise à jour lorsque plusieurs opérations sont effectuées simultanément sur le même compte.

### Question 16
Qu'aurait fait `bonusParType` si vous aviez oublié le `WHERE` ? Comment l'auriez-vous remarqué dans la valeur renvoyée ?

Sans la clause `WHERE`, la requête aurait augmenté le solde de tous les comptes de la table, et pas uniquement ceux du type demandé.

On l'aurait remarqué grâce à la valeur retournée par `executeUpdate()`, qui aurait indiqué le nombre total de comptes modifiés au lieu du nombre de comptes du type concerné.
### Question 17
Quelle différence entre `DELETE FROM compte`, `TRUNCATE TABLE compte` et `DROP TABLE compte` ?

- `DELETE FROM compte` : supprime toutes les lignes de la table, mais conserve la structure de la table.
- `TRUNCATE TABLE compte` : vide complètement la table en supprimant toutes ses lignes. C'est une opération plus directe que `DELETE`.
- `DROP TABLE compte` : supprime entièrement la table, y compris sa structure et ses données.

### Question 18
Avant de lancer un DELETE avec un WHERE compliqué, quelle requête prudente exécutez-vous d'abord dans le client MySQL ?

Il faut d'abord exécuter un `SELECT` avec la même condition `WHERE` que celle prévue dans le `DELETE`.

Cela permet de vérifier les lignes qui seront concernées avant de les supprimer définitivement.
### Question 19
Les comptes existaient avant l'ajout de `ville`. Pourquoi ont-ils tous la valeur Dakar ? Et pourquoi `courriel` vaut-il `null` ?

Tous les comptes ont la valeur `Dakar` parce que la colonne `ville` a été créée avec la contrainte `DEFAULT 'Dakar'`. MySQL attribue donc cette valeur par défaut aux lignes déjà présentes.

La colonne `courriel` vaut `null` parce qu'elle a été ajoutée sans valeur par défaut et qu'aucune valeur ne lui a encore été attribuée.

### Question 20
Essayez `MODIFY COLUMN titulaire VARCHAR(5) NOT NULL`. Que répond MySQL ? Pourquoi est-ce une protection utile ?

MySQL refuse la modification si certaines valeurs existantes dans la colonne `titulaire` dépassent cinq caractères. Il renvoie une erreur indiquant que les données ne peuvent pas être converties sans perte.

C'est une protection utile, car elle évite de tronquer ou de perdre des données existantes lors de la modification de la structure d'une table.

### Question 21
Après la suppression de `courriel`, `lister()` fonctionne toujours. Pourquoi ? Quelle partie du code casserait si vous supprimiez la colonne `solde` ?

`lister()` fonctionne toujours parce que cette méthode récupère uniquement les colonnes `numero`, `titulaire`, `type` et `solde`. Elle ne dépend donc pas de la colonne `courriel`.

Si on supprimait la colonne `solde`, les méthodes qui utilisent cette colonne ne fonctionneraient plus correctement. Par exemple, `lister()` échouerait lorsqu'elle essaierait d'exécuter `rs.getLong("solde")`. Les méthodes `deposer()`, `bonusParType()`, `soldeAuMoins()` et `statistiquesParType()` seraient également affectées.