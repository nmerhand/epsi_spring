# Java
## QUESTIONS TP01

> Ouvrez le pom.xml. Combien de dépendances concernent JDBC ? Combien concernent l'API JDBC (java.sql) ?  

1 dépendance concerne JDBC 
3 dépendances concernent l'API JDBC

> Écrivez dans `NOTES.md` le nom de classe que le programme affichera, avant de lancer. Faites le changement, lancez, notez la classe obtenue et expliquez l'écart s'il y en a un.

Db 
=> Hikari

## QUESTIONS TP02

> Quel constructeur sert à un fournisseur **pas encore enregistré**, et pourquoi son identifiant est-il un `Long` et non un `long` ?

Le deuxième constructeur sert à un fournisseur pas encore enregistré :
```java
public Fournisseur(Long id, String nom, Adresse adresse) {  
    this(nom, adresse);  
    this.id = id;  
}
```

Son identifiant est un Long car ...

> Écrivez dans `NOTES.md` ce que vous pensez obtenir de `ps.getGeneratedKeys()` si l'on oublie `Statement.RETURN_GENERATED_KEYS`

rs.next serait faux
=> ![[Pasted image 20261022153535.png]]
Le fournisseur a bien été créé dans la bdd mais rs.next était bien faux donc la méthode n'a pas été plus loin

> **Prédiction.** Pour le bon 7 (`delai IS NULL`), qu'affichent `rs.getInt("delai")` puis `rs.getObject("delai", Integer.class)` ? Écrivez votre réponse, exécutez les deux lectures depuis `app.Brouillon`, notez les deux résultats. Gardez la seconde dans `delai`

`rs.getInt("delai")` => Optional[0]
![[Pasted image 20261022164418.png|416]]

`rs.getObject("delai", Integer.class)` => null 
![[Pasted image 20261022164646.png|463]]

> En deux phrases dans `NOTES.md` : pourquoi la première lecture est-elle un bug de livraison, et pas un détail d'arrondi ?

En renvoyant Optional[0] on pourrait croire que le contenu du champ est 0 alors que c'est Null. Mais vu que le Null d'un int est 0, il peut y avoir méprise.

> Recopiez dans `NOTES.md` l'identifiant que `creer` a renvoyé à votre **premier** lancement.

=> 5

## QUESTIONS TP05

> Quel type déclare `createEntityManagerFactory()` ? Quelle dépendance apporte le paquet `jakarta.persistence` ? Lancez `mvn dependency:tree -Dincludes=jakarta.persistence` et recopiez les lignes utiles.

- `createEntityManagerFactory()` déclare un type `EntityManager`. 
- `import org.hibernate.jpa.HibernatePersistenceConfiguration;`. 

```shell
[INFO] Scanning for projects...
[INFO] 
[INFO] ---------------------< org.sebsy:demo-data-access >---------------------
[INFO] Building demo-data-access 1.0.0-SNAPSHOT
[INFO]   from pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- dependency:3.7.0:tree (default-cli) @ demo-data-access ---

[INFO] org.sebsy:demo-data-access:jar:1.0.0-SNAPSHOT
[INFO] \- org.hibernate.orm:hibernate-core:jar:7.4.11.Final:compile
[INFO]    \- jakarta.persistence:jakarta.persistence-api:jar:3.2.0:compile
```

> Recopiez dans `NOTES.md` le fragment qui commence par `Schema validation`, mot pour mot

Il n'y a pas de fragment qui commence par `Schema validation` 

> En une phrase : pourquoi la correction se fait-elle chez le propriétaire ?

Car Adresse n'est pas obligatoirement utilisable dans Fournisseur et la nomination "code_postal" est propre à la table fournisseur, pour cela, la correction doit se faire chez le propriétaire.

> Notez la requête affichée par logback, et ce que renvoie `estComplete()` pour le fournisseur 4.

```SQL
select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
```

fournisseur4.getAdresse().estComplete() => false

> **Prédiction datée.** Avant toute exécution, écrivez dans `NOTES.md`, avec la date et l'heure, ce que fera `validate` face à cette entité de test, mappée sur la table `article`, qu'aucune entité de l'unité ne porte encore :
```java
package org.sebsy.compta.essai;

@Entity(name = "ArticleCourt")
@Table(name = "article")
public class ArticleCourt {
    @Id
    Integer id;     // la colonne est un BIGINT
    String ref;
}
```

23.10.2026 - 11:15

Il va pas accepter parce qu'on n'a pas toutes les colonnes.
Et le type de id est pas bon.

Constat : ça fonctionne 

> Passez ensuite `id` en `String`, relancez et recopiez le fragment `Schema validation`

Pas de fragment `Schema validation` :

```zsh
Unable to build Hibernate SessionFactory  [persistence unit: compta]
```

> Qu'est-ce que ces deux résultats disent de ce que `validate` compare ?

`validate` compare les types.

> Quel risque reste-t-il avec un `Integer` sur cette colonne ? 

jsp

> Renommez `@Table(name = "fournisseurs")`. Relancez, recopiez le fragment `Schema validation`, remettez le bon nom.

```zsh
Unable to build Hibernate SessionFactory  [persistence unit: compta]
```

> L'application démarre-t-elle ? 

Oui

> Recopiez la première commande SQL qu'Hibernate tente d'exécuter et la réponse de MariaDB (la ligne qui contient `Error:`). 

```zsh
WARN  o.h.t.s.i.ExceptionHandlerLoggedImpl - GenerationTarget encountered exception accepting command : Error executing DDL "alter table if exists fournisseur modify column ville varchar(255)" via JDBC [(conn=1672) 
```

```zsh
WARN  o.m.j.m.server.ErrorPacket - Error: 1142-42000: ALTER command denied to user 'app'@'172.18.0.1' for table `compta`.`fournisseur`
```

> Qu'est-ce qui vous a protégé ? 

Je n'ai pas les droit pour modifier la table.

> Que se serait-il passé avec un compte qui a les droits ?

La colonne ville aurait été modifiée

> Comptez les requêtes par `factory().getStatistics().getPrepareStatementCount()`, après un `clear()` des statistiques.

![[Pasted image 20261023120136.png]]

>Concluez en deux phrases : qu'est-ce que le contexte de persistance, et combien de temps vit-il ici ?

Il vit jusqu'à un close().

## QUESTIONS TP06

> Recopiez le message que renvoie MariaDB. Pourquoi `validate` a-t-il accepté une entité qu'on ne peut pas insérer ?


```zsh
Exception in thread "main" org.hibernate.exception.ConstraintViolationException: could not execute statement [(conn=2044) Field 'id_fou' doesn't have a default value] [insert into article (actif,designation,prix,ref) values (?,?,?,?)]
```

-> Parce que le constructeur est bon, c'est la relation entre Article et Fournisseur qui n'est pas instaurée 

> Passez `delai` en `int`, relancez, recopiez le message. Quel bon le provoque, et pourquoi ? Revenez à `Integer`.

```zsh
Exception in thread "main" org.hibernate.PropertyAccessException: Null value was assigned to a property [class org.sebsy.compta.domain.Bon.delai] of primitive type: 'org.sebsy.compta.domain.Bon.delai' (setter)
```

Le bon qui provoque ce message d'erreur est celui dont le `délai = null`.
Il le provoque car `int` n'accepte pas les `null`. 

> Passez `statut` en `EnumType.ORDINAL`, relancez, recopiez la ligne `Schema validation`

```
 Schema validation: wrong column type encountered in column [statut] in table [bon]; found [varchar (Types#VARCHAR)], but expecting [tinyint (Types#TINYINT)]
```

> En deux phrases : pourquoi `Adresse` est-elle un objet-valeur et pas une entité ? Citez une autre donnée du domaine `compta` qui mériterait un `@Embeddable`, et dites pourquoi.

`Adresse` ne fait pas référence à une table directement mais à des champs.
`PrixTtc` mériterait un `@Embeddable` pour pouvoir gérer cela plus facilement.

## QUESTIONS TP08



---
# Spring

## QUESTIONS TP01 

> Copiez dans `NOTES.md` la ligne `Started ComptaApiApplication in … seconds` de votre terminal.

```zsh
Started ComptaApiApplication in 5.527 seconds (process running for 5.982)
```

> Interrogez la santé de l'application et copiez la réponse :


```bash
{"groups":["liveness","readiness"],"status":"UP"}
```


> **Prédiction** : l'application tourne, la base s'arrête. Que répond la même requête, code compris ? Écrivez-le, puis vérifiez :

Ça va plus marcher.

```bash
HTTP/1.1 503   
Content-Type: application/vnd.spring-boot.actuator.v3+json  
Transfer-Encoding: chunked  
Date: Tue, 24 Nov 2026 14:23:51 GMT  
Connection: close  
  
{"groups":["liveness","readiness"],"status":"DOWN"}
```


> Copiez **le premier** message qui donne la cause, pas le dernier, et dites en une phrase pourquoi le dernier égare.

```bash
[ERROR] Failed to execute goal org.springframework.boot:spring-boot-maven-plugin:4.1.2:run (default-cli) on project compta-api: Process terminated with exit code: 1 -> [Help 1]
```
> Copiez la ligne `Schema validation: …`. Dites qui a refusé, et pourquoi c'est une bonne nouvelle.

```bash
Schema validation: missing column [date_commande] in table [bon
```
C'est l'application qui a refusée. Parce que ça évite d'avoir des erreurs de bdd.

## QUESTIONS TP02 

> Lancez `./mvnw test` et notez combien de tests échouent.

5 tests sur 6 ont échoué.

> Relancez l'application et exécutez les trois appels de la démo du cours ; copiez les réponses :

```bash
C:\EPSI\B3\Java\compta-api>curl "localhost:8081/api/devis?prixHt=2.25&quantite=10"  
{"quantite":10,"ht":22.50,"ttc":27.00}  
C:\EPSI\B3\Java\compta-api>curl "localhost:8081/api/devis/3?prixHt=74.99"  
{"quantite":3,"ht":224.97,"ttc":269.96}  
C:\EPSI\B3\Java\compta-api>curl "localhost:8081/api/devis?quantite=3"  
{"timestamp":"2026-11-26T08:13:16.741Z","status":400,"error":"Bad Request","path":"/api/devis"}  
```

> **Prédiction** : que se passe-t-il au prochain démarrage ? Écrivez-le, relancez, puis copiez la ligne `Parameter 0 of constructor …` et les deux noms de beans qui la suivent.

Il ne va pas savoir quelle bean utiliser (RemiseAucune ou RemiseVolume). Il va falloir lui donner une priorité.

```bash
Parameter 0 of constructor in org.sebsy.compta.devis.DevisService required a single bean, but 2 were found:
	- remiseAucune: defined in file [C:\EPSI\B3\Java\compta-api\target\classes\org\sebsy\compta\devis\RemiseAucune.class]
	- remiseVolume: defined in file [C:\EPSI\B3\Java\compta-api\target\classes\org\sebsy\compta\devis\RemiseVolume.class]
```

> Rejouez le premier appel de l'étape 4 et copiez la réponse.

```zsh
C:\EPSI\B3\Java\compta-api>curl "localhost:8081/api/devis?prixHt=2.25&quantite=10"  
{"quantite":10,"ht":21.38,"ttc":25.66}
```

> Notez le nom de bean que vous avez écrit et d'où il vient.

@Qualifier("RemiseAucune")

> **Prédiction** : combien d'éléments reçoit-il ? Vérifiez et notez.

Il reçoit deux éléments : RemiseAucune et RemiseVolume.

![[Pasted image 20261126095228.png]]

> Copiez le message, dites ce que le compilateur n'a pas vu

J'ai utilisé IntelliJ pour renommer, il n'y a eu aucun soucis.

> **Prédiction** : que donne le lancement sans profil, avec `dev`, avec `prod`, avec `dev,prod` ?

Sans profil : peut pas choisir, erreur
dev : Remise nulle
prod : RemiseVolume
dev, prod : peut pas choisir, erreur 

-> Sans profil 
```zsh
Parameter 0 of constructor in org.sebsy.compta.devis.DevisPublicService required a bean of type 'org.sebsy.compta.devis.remise.Remise' that could not be found.

The injection point has the following annotations:
	- @org.springframework.beans.factory.annotation.Qualifier("sansRemise")
```

-> dev
```zsh
curl "localhost:8081/api/devis?prixHt=2.25&quantite=10"  
{"quantite":10,"ht":22.50,"ttc":27.00}
```

-> prod
```zsh
Error creating bean with name 'devisPublicService' defined in file [C:\EPSI\B3\Java\compta-api\target\classes\org\sebsy\compta\devis\DevisPublicService.class]: Unsatisfied dependency expressed through constructor parameter 0: No qualifying bean of type 'org.sebsy.compta.devis.remise.Remise' available: expected at least 1 bean which qualifies as autowire candidate. Dependency annotations: {@org.springframework.beans.factory.annotation.Qualifier("sansRemise")}
```
Enfaite il veut pas.

-> dev, prod
```zsh
Parameter 0 of constructor in org.sebsy.compta.devis.DevisService required a single bean, but 2 were found:
	- remiseVolume: defined in file [C:\EPSI\B3\Java\compta-api\target\classes\org\sebsy\compta\devis\remise\RemiseVolume.class]
	- sansRemise: defined in file [C:\EPSI\B3\Java\compta-api\target\classes\org\sebsy\compta\devis\remise\SansRemise.class]
```

## QUESTIONS TP03

> **Prédiction** : le cours a compté les requêtes de `parFournisseur(3L)`. Combien de requêtes SQL `tous()` envoie-t-il ? Écrivez le nombre et votre raisonnement.

``tous()`` envoie 1 seule requête. 

> Copiez les lignes `Hibernate: …`. Dites à quoi sert chacune, et ce qui fixe leur nombre dans votre base.


```
Hibernate: select a1_0.id,a1_0.actif,a1_0.designation,a1_0.id_fou,a1_0.prix,a1_0.ref from article a1_0 order by a1_0.ref  
Hibernate: select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?  
Hibernate: select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?  
Hibernate: select f1_0.id,f1_0.rue,f1_0.code_postal,f1_0.ville,f1_0.nom from fournisseur f1_0 where f1_0.id=?
```
On a une requête pour les articles puis autant de requêtes qu'il y a de fournisseurs.

## QUESTIONS TP04

> **Prédiction** : écrivez le code attendu de chacune. Exécutez-les, puis notez le code obtenu

| #   | Requête                                          | Code attendu | Code obtenu |
| --- | ------------------------------------------------ | ------------ | ----------- |
| 1   | `GET /api/fournisseurs/3/articles`               | 200          | 200         |
| 2   | `GET /api/fournisseurs/99/articles`              | 404          | 404         |
| 3   | `GET /api/articles/1`                            | 200          | 200         |
| 4   | `GET /api/articles?page=0&size=3&sort=prix,desc` | 200          | 200         |
| 5   | `POST /api/articles` (valide)                    | 201          | 201         |
| 6   | `POST /api/articles` (ref vide)                  | 400          | 400         |

`Location` du POST valide : `/api/articles/17`

> 8. **Prédiction** : vous postez deux fois le même article. Quel code la seconde fois ? Exécutez, copiez le code et la ligne `Duplicate entry …` du journal.

`500` -> La base refuse le doublon

`403 Forbidden`
`Duplicate entry 'D07' for key 'uq_article_ref'` 

> Faites répondre `409` à ce cas, avant toute écriture en base, avec une exception `Conflit`. Rejouez et copiez la réponse.


```json
{
  "timestamp": "2026-12-19T13:55:58.382Z",
  "status": 409,
  "error": "Conflict",
  ...
}
```

> que répondent `GET /data/fournisseurs/3` et `GET /api/articles/1` ? Exécutez, et copiez le code et le début de chaque réponse.

**Prédiction** :
- `GET /data/fournisseurs/3` : `200`
- `GET /api/articles/1` : `200`

**Résultat** :
- `GET /data/fournisseurs/3` : `200` 
- `GET /api/articles/1` : `200` 

> Dans `NOTES.md`, listez ce que la réponse de `/data/fournisseurs/3` montre et que votre contrat `/api` ne montre pas. [...]

**Ce que /data montre et pas /api** : adresse complète du fournisseur (rue, code postal, ville) -> tous les champs bruts des articles (ex. `actif`) -> les liens `_links` (`self`, et `fournisseur` dans chaque article). /api ne donne que le nom du fournisseur.

**D'où viennent les articles** : Article n'est pas exporté -> pas de ressource, donc pas de lien -> Jackson sérialise la collection `Fournisseur.articles` en ligne, entière. Même raisonnement que la page, dans l'autre sens.

**Pourquoi un lien `fournisseur` dans chaque article** : Fournisseur, lui, est exporté -> Data REST écrit un lien vers sa ressource au lieu de l'objet.

**Pourquoi pas de `hibernateLazyInitializer`** : `fournisseur` est un proxy Hibernate -> écrit comme lien, donc le proxy n'est jamais sérialisé -> ses champs internes ne sortent pas.

> Prédiction : quel code pour `DELETE /data/fournisseurs/4`, et pour un `PATCH` qui renomme le fournisseur 3 ? [...]

**Prédiction** : DELETE 4 -> `409` (clé étrangère, il a des articles). PATCH 3 -> `204`. GET 4 ensuite -> `200` (pas supprimé).

**Résultat** :
- DELETE 4 -> `409`
- PATCH 3 -> `204`
- GET 4 -> `200`

## PROJET

### Jalon 1, lire un bon

> Les records `BonDto` et `LigneDto` du contrat, un `BonRepository`, un `BonService` transactionnel, la route `GET`. Le total vient de `Bon.getMontant()`.

**Prédiction**
Avant le code, `GET /api/bons/3` rend 404 « No static resource », car aucune route n'existe. Après, il doit rendre 200 avec le bon 3 et son total de 365.75.

**Réponse**
Le 404 est bien apparu au premier lancement. J'ai écrit `BonDto`, `LigneDto`, `BonRepository.findByNumero`, `BonService` et le `GET`. `numero` est un `int` dans `Bon` et n'est pas la clé primaire (`id` est un `Long`), d'où `findByNumero` et des `int` dans le DTO. Le `Bon` est converti en DTO dans la transaction, car `lignes` et `fournisseur` sont en `LAZY`.

### Jalon 2, créer un bon

> Le record `NouveauBon` et ses lignes, avec leurs contraintes : un fournisseur, au moins une ligne, des quantités positives. Le numéro vaut le plus grand numéro existant plus un. Les lignes passent par `Bon.ajouterLigne` ; un article d'un autre fournisseur lève `Conflit`, une `RuntimeException` comme `Introuvable`, à écrire si votre TP 04 ne l'a pas. Créez un bon depuis votre fichier `.http` et notez son numéro.

**Prédiction**
Avant le code, `POST /api/bons` rend 404. Après, il doit rendre 201 avec un en-tête `Location: /api/bons/{numero}`, le bon en `BROUILLON` et un numéro attribué par l'API.

**Réponse**
J'ai écrit `NouveauBon` et `NouvelleLigne` avec `@NotNull`, `@NotEmpty`, `@Valid` et `@Positive`. Le numéro vient de `numeroMax() + 1`. `Conflit` est levée pour un article d'un autre fournisseur. `creer` porte son propre `@Transactional`, sinon la classe en `readOnly` n'écrit rien.
Bon créé depuis Bruno : numéro **<à remplir>**.

### Jalon 3, refuser juste

> Un `@RestControllerAdvice` qui traduit `Introuvable` en `404` et `Conflit` en `409`, et ajoute `champs` au `400` de la validation. Retirez alors les `@ResponseStatus` de vos exceptions. Un article présent sur deux lignes ne doit plus finir en `500` : à vous de trouver qui le refuse, et de le traduire.

**Prédiction**
Sans advice, un article présent sur deux lignes finit en 500, et les erreurs ne sortent pas en `ProblemDetail`. Avec l'advice : 404 et 409 en `application/problem+json`, et un 400 avec `champs`.

**Réponse**
`Bon.ajouterLigne` refuse le doublon avec une `IllegalStateException` (`lignes.contains(ligne)`). Je l'ai traduite en `Conflit` par un `try/catch` dans `BonService.creer`, et non par un handler global, car `valider()` et `livrer()` lèvent aussi des `IllegalStateException` pour d'autres raisons. `GestionErreurs` étend `ResponseEntityExceptionHandler` et ajoute `champs` au 400. J'ai retiré les `@ResponseStatus`.

### Jalon 4, paginer

> La route des bons d'un fournisseur. Configurez la sérialisation des pages en `VIA_DTO`. Un tri sur une propriété inconnue rend `400` : l'exception à traduire se lit dans le journal, package compris.

**Prédiction**
La route doit rendre 200 avec une page stable (`content` et `page`). Un tri sur une propriété inconnue ne sera pas traduit tout seul : j'attends une erreur 500.

**Réponse**
Panne rencontrée : le contexte ne démarrait plus, avec `BeanDefinitionOverrideException` sur le bean `pageableResolver`, défini à la fois par `RepositoryRestMvcConfiguration` (Spring Data REST) et `HateoasAwareSpringDataWebConfiguration` (activée par `@EnableSpringDataWebSupport`). Correction : **<ce que tu as fait>**.
Pour le tri inconnu, le journal donne `org.springframework.data.core.PropertyReferenceException: No property 'inconnu' found for type 'Bon'`. Je la traduis en 400 dans `GestionErreurs`.