# Jour 1 Documentation 
## 1.1. Authentication and authorization 

### 1 - l'authentification et l'autorisation
L'authentification permet de verifier l'identité d'un utilisateur 
L'authorisation intervient aprés l'authentification , 
elle determine les ressources et les actions auxquelle l'utilisateur peut accéder

### 2 - HTTP 401 et HTTP 403
401 = Unauthorized : L'utilisateur n'est pas correctement authenifié ( Jwt invalid , une fonctionnalité qui nessisite l'auth)
403 = Forbidden : Le service connait ton identité mais tu n'a pas les permisions d'accéder a ca

### 3 - Rôles, Prmissions et Authorities
role = une categorie des permission a été effecter a les utilisateurs 
permission = presente une action precise que un utilisateur est authorisé a effectuer
authority = une permission roconnu par spring il est assigné a un utilisateur il s'appelle GrantedAuthority a spring
examples : 
hasRole("ADMIN")	            ROLE_ADMIN
hasAuthority("ROLE_ADMIN")	    ROLE_ADMIN
hasAuthority("CREATE_EVENT")	CREATE_EVENT

### 4 - Le principe du moindre privilège ( POLP )
un principe fondamentale de la cybersecurié 
ile consiste a donner a chaque utilisateur 
uniquement les droits nécessaires pour accomplir ses taches , et rien plus
un utilisateur ne doit jamais avoir plus de permissions 
que celles dont il a réellement besoin. ( la philosophie de i ( solid ))

## 1.2. Principales attaques Web

### Brute Force 
Une technique de cyberattaque dans laquel un pirate essaie automatiquement
un grand nombre de combainaison de mot de passe j'usqua trouver le bon

### XSS 
Cross-Site Scripting : une attaque informatique ou l'utilisateur 
injecte un script js dans une page consulté par des autres utilisateurs

### [CSRF]()
>*Cross-Site Request Forgery* : une attaque qui consiste a tromper un utilisateur
deja connecté a une application pour lui faire exécuter une action qu'il n'a 
pas été demandée

### Session Fixation
c'est une attaque dans laquelle un pirate fait utiliser a une victime un identifiant de session qu'il connait déja 
comment spring securité a fixer le probléme ? 
L'utislisateur authentifié = changer la session et elimine directement l'ancien

### Session Hijacking 
c'est une attaque dans laquelle un pirate recupére ton session id ca qui lui permet 
de prendre la place d'utilisateur et comme ca prendre leur place  

###  Broken Object Level Authorization
c'est une faile de secutité ,
il apparait lorsque un api a verifier juste :
est ce que un utilisateur est authentifié 
mais il verifier pas est ce qu'il a la permission de faire l'action  

## 1.3. Sécurité des communications

## TLS vs HTTPS
TLS ( Transfert layer security ) : un protocole qui protege les donnée envoyer ou 
recu l'interaction entre le navigateur et le serveur
si le tls presente le pirate ne peut pas lire les informations partagées ( proteger les echanges )
HTTPS ( Hypertext Transfert Protocol Secure ) = HTTP + TLS : Interaction entre le serveur et le navigateur 
d'une maniere securisé

### CIA
confidentialité : consiste a garantir que seul les personnes autorisé peuvent accéder aux informations 
intégrité : consiste a garantir les données ne sont pas modifié , supprimée ou altérer de maniere non autorisé 
authenticity : verifier que l'identité d'une personne , d'un serveur
ou l'origine d'une information est bien celle quelle prétend étre

### HSTS
http strict transport security c'est un protocole qui oblige le navigateur d'accepter juste les requétes https 

### Expliquer pourquoi HTTPS est indispensable pour HTTP Basic.
Https chifrement avec tls , http les données en risque

## 1.4. Sécurité des API REST

### le frontend ne peut pas assurer seul la sécurité du backend ?
non , par example dans le frontend on peut cacher un button ,
mais si l'utilisateur authentifié il peut tous simplement envoyer
une requéte qui n'a pas aluée a faire 

### les risques liés aux appels directs avec Postman et cURL.
les requéte ici ne passe pas avec la validation frontend 
la on a besoin d'une verification backend

### les principales vulnérabilités de l'OWASP API Security Top 10
API1 – Broken Object Level Authorization (BOLA) : un utilisateur
accède aux données d'un autre utilisateur en 
manipulant l'identifiant d'une ressource.

API2 – Broken Authentication : des mécanismes
d'authentification faibles permettent à un attaquant
d'usurper l'identité d'un utilisateur.

API3 – Broken Object Property Level Authorization :
un utilisateur peut lire ou modifier des propriétés 
d'un objet auxquelles il ne devrait pas avoir accès.

API4 – Unrestricted Resource Consumption : une API consomme
trop de ressources à cause d'un manque de limites sur les requêtes,
provoquant potentiellement un déni de service.

API5 – Broken Function Level Authorization (BFLA) : un utilisateur 
exécute une fonctionnalité réservée à un rôle supérieur, comme ADMIN.

API6 – Unrestricted Access to Sensitive Business Flows : un attaquant 
automatise ou abuse d'un processus métier sensible,
comme la réservation massive de places.

API7 – Server Side Request Forgery (SSRF) : un attaquant pousse
le serveur à envoyer des requêtes vers des ressources internes
ou externes non autorisées.

API8 – Security Misconfiguration : une mauvaise configuration
de sécurité expose l'API à des accès ou comportements dangereux.

API9 – Improper Inventory Management : des API anciennes,
oubliées ou non documentées restent accessibles et insuffisamment protégées.

API10 – Unsafe Consumption of APIs : l'application fait confiance
aux données provenant d'API tierces sans les vérifier correctement.

### Defense in depth
une stratigie qui consiste a ajouter pleusieurs layer de security ,
si un ne block pas l'attaque ou l'erroor l'autre faire ca 












