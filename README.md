BINOME - APPLICATION FRONT + API
================================
Fichier : binome-0.0.1.jar
Prerequis : Java 17 ou superieur

Le jar contient le front Thymeleaf et l'API REST dans une seule application.


1) LANCEMENT DEMO AUTONOME (base H2 en memoire)
-----------------------------------------------
Aucune base de donnees a installer. Les donnees sont perdues a l'arret.

    java -jar binome-0.0.1.jar --spring.profiles.active=frontend

Acces :
    Front      : http://localhost:8080/
    Chambres   : http://localhost:8080/chambres
    Salles     : http://localhost:8080/salles
    Swagger    : http://localhost:8080/swagger-ui.html
    API        : http://localhost:8080/api/ressources
                 http://localhost:8080/api/reservations


2) LANCEMENT AVEC MARIADB / MYSQL
---------------------------------
Configuration par defaut attendue :
    Base     : jee
    Utilisateur : jeeUser
    Mot de passe : jeePassword
    Adresse  : localhost:3306

    java -jar binome-0.0.1.jar

Pour utiliser une autre base, passer les parametres au lancement :

    java -jar binome-0.0.1.jar \
      --spring.datasource.url=jdbc:mariadb://localhost:3306/jee \
      --spring.datasource.username=jeeUser \
      --spring.datasource.password=jeePassword

Les tables et les donnees initiales sont creees automatiquement au premier
demarrage (ddl-auto=update + data.sql).


3) IDENTIFIANTS DE DEMONSTRATION
--------------------------------
    Utilisateur : admin
    Mot de passe : admin

Endpoint de connexion :
    POST http://localhost:8080/api/auth/login
    {"username":"admin","password":"admin"}


4) ARRET
--------
    Ctrl + C dans le terminal


5) PERSONNALISATION
-------------------
Changer le port :

    java -jar binome-0.0.1.jar --server.port=9090

Avant une mise en production, modifier dans la configuration :
    - app.auth.username / app.auth.password
    - app.jwt.secret
    - les identifiants de la base de donnees


6) INTEGRITE DU FICHIER
-----------------------
Le fichier binome-0.0.1.jar.sha256 contient l'empreinte SHA-256 du jar.
Verification sous Linux :

    sha256sum -c binome-0.0.1.jar.sha256
