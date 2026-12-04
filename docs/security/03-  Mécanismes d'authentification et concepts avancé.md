# Jour 3 – Mécanismes d'authentification et concepts avancée

## 3.1. Configuration moderne de Spring Security

### 1. HttpSecurity
une classe , qui permet de configurer les régles de security http
de ton application spring boot

### DSL Lambda
C'est un style de configuration il permet d'organiser les modifications clairement

### authorizeHttpResquest 
une methode java il permet de configurer les régle d'accées par example authenticated()

### requestMatchers() 
une methode qui recoit l'url pour configurer leur protection 

### csrf() 
une methode de httpSecurity qui permet de configurer la protection contre
les attaques CSRF (Cross-Site Request Forgery)

### cors()
une methode de httpSecurity qui permet de configurer la protection et
les régles de cors (Cross-Origin Resource Sharing)

### httpBasic()
une methode de httpSecurity qui permet d'activer et configurer le mecanisme 
de l'autentification basique

### exceptionHandling()
"" "" configurer la gestion des erreur d'authentification et d'authorisation 

### 3.2. HTTP Basic Authentication 
HTTP Basic Authentication est un mecanisme qui permet d'identifier un utilisateur d'aprés leur creadatials

### RFC 7617 
Request for comments , c'est un document technique qui décit des protocoles ,
des standards ou des mechanismes utilisé sur internet 

### Le header Authorization
C'est le format username:password en téte (header) de http il reperesente les credantials d'authentification
avec l'algorithme Base64 si en utilise pas https

example : Basic JSFJKGjyegdf_

### Base64 
un mecanisme d'encodage qui transforme les données 
en une representation textuelle composée de caractéres ASCII
est c'est pas un chifrement , et n'mporte qui peut le dicoder 

### BasicAuthenticationFilter
un filter servlet de spring security qui traite les requétes http 
utilisant le mécanisme http basic authentication son role
est de récuperer les idantifiants envoyés dans le header Authorization 

### Expliquer PasswordEncoder et BCryptPasswordEncode
PasswordEncoder : une intrface de spring security qui definit
les operations nécessaires pour encoder et verifier les mots de passe 

Par example il fournit des methodes comme : encode() mathches()

## 3.3. Gestion des mots de passe

### BCryptPasswordEncoder 
c'est une classe de spring security qui implimante l'interface PasswordEncoder 
il utilise l'algorithme BCrypt

### Work Factor 
Le cout de calcul : 12 par example

### BCrypt, MD5, SHA-256 et Argon2.
BCrypt : Alg de hash avec salt | lente
Argon2 : Alg de hash avec salt et memoire
SHA-256 : alg de hash | trés rapide
MD5 : alg de hash | trés rapide

### DelegatingPasswordEncoder
une classe de spring security qui permet de gerer pleusieurs algorithmes 
de hashage de mots de passe au sein de méme application 

## 3.5. Gestion des sessions

### Fonctionnement de HttpSession et du cookie JSESSIONID .
* HttpSession : est une interface elle permet au serveur a
concerver les données d'utilisateur entre pleusieur requéte http
* JSESSIONID : un Cookie HTTP il indique le nom généralement 
utilisée par le serveur pour identifié une session http par le navigateur

### Attributs , HttpOnly , Secure et SameSite 
HttpOnly : attribute de cockie http il permet d'empecher javascript a le accéder , 
alors que juste http peut faire ca 
Secure : attribute de cockie http il autorise l'envoi de cockie uniquement 
si la requéte est une https
SameSite : attribute de cookie http qui controller l'envoi du cockie lors de requéte d'un autre site
et il ya deux type STRICT et Lax et NONE

### Remember-Me, logout et invalidation des sessions.
* Remember Me : une fonctionnalitée de spring security qui permet 
de reconnaitre automatiquement un utilisateur lors 
de ses prochaines visites , méme aprés la fermeture de navigateur
* logout : determiner l'authentification d'un utilisateur et de nettoyer 
les informations de sécurité associé a sa session 
* invalidation des sessions : rendre une session inutilisable au coté serveur

### STATEFUL vs STATELESS
STATEFUL : le serveur conserve des informations concernant l'utilisateur entre ses différentes requêtes.
ex : session 
STATELESS : le serveur ne conserve pas de session d'authentification pour se souvenir de l'utilisateur entre les requêtes.
ex : jwt

## 3.6. Form Login (documentation uniquement)

### DefaultLoginPageGeneratingFilter et UsernamePasswordAuthenticationFilter :
* DefaultLoginPageGeneratingFilter : il permet de generer automatiquement
une page HTML de connexion lorsque il n'ya aucune
* UsernamePasswordAuthenticationFilter : une classe de spring security chargée de 
de traiter les demandes d'authentification envoyer via u formulaire contenant 
un username et un password

### process :
1. UsernamePasswordAuthenticationFilter intercepte la requéte post qui 
admet name et password 
2. il creer UsernamePasswordAuthenticationToken qui admet les info : Attribut	Valeur
* Principal	lahcen
* Credentials	Mot de passe fourni
* Authorities	Aucune autorité validée
* Authenticated	false
3. il le transforme au AuthenticationManager qui coordonner le processus d'authentification
4. DaoAuthenticationProvider intervient est commence a authentifié 
l'utilisateur en utilisant UserDetailsService et PasswordEncoder

### Création et stockage du SecurityContext avec HttpSessionSecurityContextRepository :
HttpSessionSecurityContextRepository : il implimente les methode de SecurityContextRepository 
qui conservent et récupérent le contexte 

### defaultSuccessUrl() , failureUrl() , failureHandler() , successHandler() : 
* defaultSuccessUrl() : methode de configuration de FormLoginConfigurer utilisé dans
la configuration de formLogin() , leur role est tous simplement definir la page vers laquel
l'utilisateur est redirigée aprés une authentication réussi
* failureUrl() : l'nverse de defaultSuccessUrl() 
* successHandler() : methode de configuration de FormLoginConfigurer utilisé pour
definir un traitement personnalisé aprés une authentification réussi
* failureHandler() : définir un gestionnaire personnalisé pour traiter un échec d'authentification.

### LogoutFilter 
c'est une classe concréte de spring security qui intercepte les requétes de deconnexion (logout) 
et declencher le processus de deconnexion de l'utilisateur 
















