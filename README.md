# Projet Démo E-Commerce — SonarQube

> ⚠️ **Ce projet contient des défauts intentionnels** pour la démonstration de SonarQube.
> **NE PAS UTILISER EN PRODUCTION.**

## Description

Application e-commerce Spring Boot contenant volontairement :

| Catégorie | Nombre | Exemples |
|-----------|--------|----------|
| **Bugs** | 8+ | NPE, division par zéro, stock négatif |
| **Vulnérabilités** | 10+ | SQL injection, hardcoded credentials, MD5, XSS |
| **Code Smells** | 15+ | Méthodes trop longues, noms génériques, TODO |
| **Duplications** | 6+ | Logique de calcul copiée-collée |
| **Dette technique** | 5+ | Code mort, imports inutilisés |
| **Complexité** | 4+ | Nesting 8 niveaux, cognitive complexity > 50 |
| **Couverture faible** | ✅ | Tests vides, 0 assertions significatives |
| **Hotspots sécurité** | 8+ | Auth hardcodée, crypto faible |

## Branches

| Branche | Description |
|---------|-------------|
| `v1-mauvais-code` | Code complet avec tous les défauts intentionnels |
| `v2-corrections-partielles` | Bugs critiques et vulnérabilités majeures corrigés |
| `v3-code-propre` | Code refactorisé, couverture > 80%, zéro vulnérabilité |

## Technologies

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- Spring Security
- H2 Database (dev) / PostgreSQL (prod)
- Maven
- JaCoCo (couverture)
- SonarQube Scanner

## Installation

```bash
# Cloner
git clone <url>
cd demo-ecommerce

# Compiler
mvn clean install

# Lancer
mvn spring-boot:run

# Scanner avec SonarQube
mvn sonar:sonar -Dsonar.token=sqp_xxxxxxxxxxxx
```

## Structure

```
src/main/java/com/shop/
├── ShopApplication.java          # Point d'entrée
├── model/                        # Entités JPA
│   ├── Product.java
│   ├── Order.java
│   ├── Customer.java
│   └── OrderItem.java
├── repository/                   # Spring Data JPA
│   ├── ProductRepository.java
│   ├── OrderRepository.java
│   └── CustomerRepository.java   # ⚠️ SQL Injection
├── service/                      # Logique métier
│   ├── ProductService.java       # Bugs, duplications
│   ├── OrderService.java         # Complexité, bugs
│   ├── PaymentService.java       # Vulnérabilités crypto
│   └── NotificationService.java  # Code smells
├── controller/                   # REST API
│   ├── ProductController.java    # XSS
│   ├── OrderController.java      # Logique métier dans controller
│   └── CustomerController.java   # Trop d'infos exposées
├── security/
│   └── SecurityConfig.java       # Credentials hardcodés
└── util/
    ├── StringUtils.java          # Duplications massives
    └── MathUtils.java            # Bugs de calcul
```

## Scénarios de démo

### Scénario 1 : Scan initial (v1-mauvais-code)
1. Scannez le projet avec SonarQube
2. Observez le Quality Gate en échec
3. Explorez les bugs, vulnérabilités, code smells
4. Identifiez les hotspots de sécurité

### Scénario 2 : Corrections partielles (v2-corrections-partielles)
1. Comparez avec le scan précédent
2. Voyez les métriques qui s'améliorent
3. Identifiez ce qui reste à corriger

### Scénario 3 : Code propre (v3-code-propre)
1. Observez le Quality Gate en succès
2. Vérifiez la couverture > 80%
3. Zéro vulnérabilité
4. Dette technique résiduelle minimale
