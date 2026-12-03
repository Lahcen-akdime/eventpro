# Jour 2 – Documentation Spring Security

## 2.1. Architecture des filtres

### 1. DelegatingFilterProxy

**Nature : Classe Java – Servlet Filter (proxy).**

C'est un pont entre le conteneur Servlet (comme Tomcat) et le conteneur Spring.

Il permet au conteneur Servlet de déléguer le traitement d'une requête à un composant géré par Spring, généralement `FilterChainProxy`.

**Son rôle :** faire le lien entre Tomcat et Spring Security.

### 2. FilterChainProxy

**Nature : Classe Java – implémentation de Filter.**

C'est le composant central de Spring Security qui reçoit les requêtes transmises par `DelegatingFilterProxy`.

Il sélectionne la première `SecurityFilterChain` correspondant à la requête, puis délègue son traitement aux filtres de cette chaîne.

**Son rôle :** sélectionner et orchestrer la chaîne de filtres de sécurité appropriée.

### 3. SecurityFilterChain

**Nature : Interface Java.**

Elle représente une chaîne de filtres de sécurité configurés pour traiter certaines requêtes HTTP.

Chaque chaîne peut contenir différents filtres selon les besoins de l'application : authentification, CSRF, autorisation, etc.

**Son rôle :** définir les filtres et les règles de sécurité applicables à certaines requêtes.

### 4. BasicAuthenticationFilter

**Nature : Classe Java – filtre Servlet de Spring Security.**

C'est un filtre qui intercepte les requêtes HTTP utilisant le mécanisme HTTP Basic.

Il récupère les identifiants envoyés dans l'en-tête `Authorization: Basic ...`, puis participe au processus d'authentification en transmettant la demande à l'`AuthenticationManager`.

**Son rôle :** traiter l'authentification HTTP Basic.

Attention : les identifiants sont encodés en Base64, et non chiffrés. HTTPS est indispensable pour protéger leur transmission.

### 5. UsernamePasswordAuthenticationFilter

**Nature : Classe Java – filtre Servlet de Spring Security.**

C'est un filtre qui intercepte les requêtes de connexion utilisant le mécanisme Form Login.

Il récupère le username et le password envoyés par l'utilisateur, crée une demande d'authentification et déclenche le processus d'authentification via l'`AuthenticationManager`.

**Son rôle :** traiter l'authentification classique par formulaire.

### 6. ExceptionTranslationFilter

**Nature : Classe Java – filtre Servlet de Spring Security.**

C'est un filtre qui intercepte et traduit les exceptions liées à la sécurité provenant des composants situés en aval dans la chaîne.

Il traite notamment :
- `AuthenticationException`
- `AccessDeniedException`

Selon la situation, il déclenche un mécanisme d'authentification (par exemple 401 ou redirection vers la connexion) ou un refus d'accès (403).

**Son rôle :** traduire les exceptions de sécurité en réponses adaptées.

### 7. AuthorizationFilter

**Nature : Classe Java – filtre Servlet de Spring Security.**

C'est un filtre responsable de vérifier si l'utilisateur possède les autorisations nécessaires pour accéder à une ressource HTTP.

Il applique les règles d'autorisation configurées dans Spring Security en utilisant les autorités de l'utilisateur.

**Son rôle :** contrôler l'accès aux ressources après les contrôles d'authentification nécessaires.

---

## 2.2. Architecture de l'authentification

### 1. Authentication

**Nature : Interface Java (`org.springframework.security.core.Authentication`).**

C'est une interface qui représente une demande d'authentification ou une authentification déjà effectuée.

Elle contient notamment :
- Le principal : identité de l'utilisateur.
- Les credentials : informations d'identification, comme le mot de passe.
- Les authorities : rôles et permissions.
- L'état d'authentification : authentifié ou non.

**Son rôle :** représenter les informations relatives à l'identité et à l'authentification d'un utilisateur.

Attention : `Authentication` représente un objet d'authentification, et non le processus d'authentification lui-même.

### 2. AuthenticationManager

**Nature : Interface Java.**

C'est l'interface qui définit le contrat d'authentification dans Spring Security.

Elle reçoit une demande d'authentification (`Authentication`) et coordonne sa vérification à travers les fournisseurs d'authentification.

Si l'authentification réussit, elle retourne un objet `Authentication` authentifié.

**Son rôle :** coordonner le processus d'authentification.

### 3. ProviderManager

**Nature : Classe Java – implémentation principale d'AuthenticationManager.**

C'est l'implémentation habituelle de l'interface `AuthenticationManager`.

Elle possède une liste de composants `AuthenticationProvider` et cherche celui qui peut traiter la demande d'authentification.

**Son rôle :** sélectionner et appeler le fournisseur d'authentification approprié.

### 4. AuthenticationProvider

**Nature : Interface Java.**

Elle définit le contrat que doivent respecter les fournisseurs d'authentification.

Chaque implémentation prend en charge un ou plusieurs mécanismes d'authentification et vérifie les informations fournies par l'utilisateur.

**Son rôle :** définir comment une demande d'authentification doit être vérifiée.

### 5. DaoAuthenticationProvider

**Nature : Classe Java – implémentation d'AuthenticationProvider.**

C'est un fournisseur d'authentification qui utilise une source de données pour retrouver un utilisateur et vérifier ses identifiants.

Il utilise principalement :
- `UserDetailsService` pour charger les informations de l'utilisateur.
- `PasswordEncoder` pour vérifier le mot de passe fourni avec le mot de passe hashé enregistré.

**Son rôle :** authentifier un utilisateur à partir de ses informations stockées dans une source de données.

### 6. UserDetailsService

**Nature : Interface Java.**

Elle permet de rechercher et de charger les informations d'un utilisateur à partir de son identifiant, généralement depuis une base de données.

Elle retourne un objet `UserDetails`.

**Son rôle :** charger les informations de l'utilisateur pour Spring Security.

Attention : elle ne vérifie pas directement le mot de passe.

### 7. UserDetails

**Nature : Interface Java.**

Elle représente les informations de sécurité d'un utilisateur déjà identifié dans le système.

Elle contient notamment :
- Username.
- Password hashé.
- Authorities.
- État du compte : activé, verrouillé, expiré, etc.

**Son rôle :** fournir à Spring Security les informations nécessaires concernant un utilisateur.

Attention : elle ne communique pas directement avec la base de données. C'est généralement `UserDetailsService` qui charge ces informations.

### 8. PasswordEncoder

**Nature : Interface Java.**

C'est une interface de Spring Security qui définit un contrat pour :
- Hasher les mots de passe avant leur stockage.
- Vérifier un mot de passe fourni avec son hash enregistré.

Elle utilise des mécanismes de hachage adaptés au stockage sécurisé des mots de passe, comme BCrypt ou Argon2.

**Son rôle :** assurer le hachage et la vérification sécurisée des mots de passe.

Attention : le hachage est différent du chiffrement. Un mot de passe hashé n'est pas destiné à être déchiffré.

### 9. SecurityContextHolder

**Nature : Classe Java – classe utilitaire.**

C'est une classe qui permet d'accéder au `SecurityContext` associé à l'exécution actuelle.

Le `SecurityContext` contient notamment l'objet `Authentication`, qui représente l'utilisateur actuellement authentifié.

**Son rôle :** donner accès au contexte de sécurité de l'utilisateur courant.

À retenir :
- `SecurityContextHolder` : classe qui donne accès au contexte.
- `SecurityContext` : interface qui représente le contexte de sécurité.
- `Authentication` : interface qui représente l'identité et les autorités de l'utilisateur.

---

## 2.3. Gestion des rôles et des authorities

### 1. Role vs GrantedAuthority

**Role**

Nature : concept de sécurité (ce n'est pas une interface Java de Spring Security).

Un rôle représente la catégorie ou les responsabilités d'un utilisateur dans une application.

Exemples :
- ADMIN
- ORGANIZER
- USER

**GrantedAuthority**

Nature : Interface Java (`org.springframework.security.core.GrantedAuthority`).

C'est une interface de Spring Security qui représente une autorité accordée à un utilisateur.

Une autorité peut représenter :
- Un rôle : `ROLE_ADMIN`.
- Une permission : `CREATE_EVENT`.
- Une autre permission : `DELETE_EVENT`.

**Relation :** un rôle est généralement représenté par une `GrantedAuthority`, mais une `GrantedAuthority` peut également représenter une permission précise.

L'association entre un rôle et ses permissions doit être définie par l'application. Spring Security ne l'effectue pas automatiquement.

### 2. Le préfixe ROLE_

**Nature : convention de nommage configurable dans Spring Security.**

`ROLE_` est un préfixe utilisé par convention pour identifier les autorités représentant des rôles.

Exemples :
- `ROLE_ADMIN`
- `ROLE_ORGANIZER`
- `ROLE_USER`

Il permet notamment de distinguer les rôles des permissions dans les conventions de l'application.

Par défaut, `hasRole()` utilise le préfixe `ROLE_` pour effectuer ses vérifications.

### 3. hasRole() vs hasAuthority()

**Nature : méthodes d'expression d'autorisation de Spring Security.**

**hasRole()**

Permet de vérifier si l'utilisateur possède un rôle.

Avec la configuration standard, Spring Security ajoute automatiquement le préfixe `ROLE_`.

Exemple conceptuel :
- Vérification : `hasRole("ADMIN")`
- Autorité recherchée : `ROLE_ADMIN`

**hasAuthority()**

Permet de vérifier si l'utilisateur possède une autorité précise.

Elle ne rajoute pas automatiquement le préfixe `ROLE_`.

Exemples :
- `hasAuthority("ROLE_ADMIN")`
- `hasAuthority("CREATE_EVENT")`
- `hasAuthority("DELETE_EVENT")`

**Différence à retenir :**
- `hasRole("ADMIN")` recherche par défaut `ROLE_ADMIN`.
- `hasAuthority("ROLE_ADMIN")` recherche exactement `ROLE_ADMIN`.
- `hasAuthority("CREATE_EVENT")` recherche exactement `CREATE_EVENT`.

---

## 2.4. Évolution de la configuration Spring Security

### 1. WebSecurityConfigurerAdapter

**Nature : Classe abstraite Java.**

C'était une classe abstraite fournie par Spring Security qui permettait de configurer la sécurité d'une application Web en héritant de cette classe et en redéfinissant certaines méthodes.

Elle permettait notamment de configurer :
- L'authentification.
- L'autorisation.
- Les rôles et permissions.
- CSRF.
- HTTP Basic.
- Form Login.

**Son rôle :** fournir une approche centralisée de configuration de la sécurité basée sur l'héritage.

### 2. Dépréciation et suppression de WebSecurityConfigurerAdapter

**Dépréciation – Spring Security 5.7 (2022)**

Spring Security a officiellement déprécié `WebSecurityConfigurerAdapter`.

Cela signifie que la classe fonctionnait encore, mais que son utilisation n'était plus recommandée.

Spring encourageait les développeurs à adopter une configuration basée sur les Beans, notamment avec `SecurityFilterChain`.

**Suppression – Spring Security 6.0 (2022)**

La classe a été complètement supprimée de Spring Security 6.0.

Cela signifie qu'elle n'est plus disponible et qu'on ne peut plus l'utiliser dans les projets utilisant cette version.

**Alternative moderne : SecurityFilterChain**

Aujourd'hui, la configuration moderne repose principalement sur la déclaration d'un ou plusieurs Beans de type `SecurityFilterChain`.

Cette approche permet :
- D'éviter l'héritage d'une classe centralisée.
- De séparer les configurations de sécurité.
- De définir plusieurs chaînes de filtres.
- De rendre la configuration plus flexible et modulaire.

**À retenir :**

- Deprecated = son utilisation n'est plus recommandée, mais elle existe encore dans la version concernée.
- Removed = la classe a été supprimée et n'est plus disponible.
---


