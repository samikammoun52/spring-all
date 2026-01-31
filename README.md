# Architecture Microservices - Centre de Formation

## Vue d'ensemble

Cette application est basée sur une architecture microservices avec les composants suivants :

```
                                    ┌─────────────────────────────────────────┐
                                    │           Eureka Server                 │
                                    │           (Port: 8761)                  │
                                    │      Service Discovery Server           │
                                    └─────────────────────────────────────────┘
                                                      ▲
                                                      │ Register/Discover
                    ┌─────────────────────────────────┼─────────────────────────────────┐
                    │                                 │                                 │
                    ▼                                 ▼                                 ▼
    ┌───────────────────────────┐   ┌───────────────────────────┐   ┌───────────────────────────┐
    │   Centre Formation        │   │    Payment Service        │   │   Notification Service    │
    │      (Port: 8081)         │   │      (Port: 8084)         │   │      (Port: 8082)         │
    │   Spring Boot Service     │   │   Spring Boot Service     │   │   Spring Boot Service     │
    │   MySQL: centre_formation │   │   MySQL: paymentdb        │   │   MySQL: notificationdb   │
    └───────────────────────────┘   └───────────────────────────┘   └───────────────────────────┘
                    ▲                                 ▲                                 ▲
                    │                                 │                                 │
                    └─────────────────────────────────┼─────────────────────────────────┘
                                                      │
                                                      ▼
                                    ┌─────────────────────────────────────────┐
                                    │           API Gateway                   │
                                    │           (Port: 8090)                  │
                                    │     Spring Cloud Gateway                │
                                    │   - Routing                             │
                                    │   - Authentication (JWT)                │
                                    │   - Load Balancing                      │
                                    │   - CORS                                │
                                    └─────────────────────────────────────────┘
                                                      ▲
                                                      │
                                    ┌─────────────────────────────────────────┐
                                    │          Frontend React                 │
                                    │          (Port: 3000)                   │
                                    │          Node.js Service                │
                                    └─────────────────────────────────────────┘
```

## Services

### 1. Eureka Discovery Server (Port 8761)
- **Rôle** : Service de découverte pour l'enregistrement et la localisation des microservices
- **Technologie** : Spring Cloud Netflix Eureka Server
- **URL Dashboard** : http://localhost:8761

### 2. API Gateway (Port 8090)
- **Rôle** : Point d'entrée unique pour tous les clients
- **Technologie** : Spring Cloud Gateway
- **Fonctionnalités** :
  - Routage des requêtes vers les microservices
  - Authentification JWT centralisée
  - Gestion CORS
  - Load Balancing via Eureka

### 3. Centre Formation (Port 8081)
- **Rôle** : Service principal de gestion du centre de formation
- **Base de données** : MySQL - centre_formation
- **Fonctionnalités** :
  - Gestion des étudiants
  - Gestion des formateurs
  - Gestion des formations/cours
  - Gestion des inscriptions
  - Gestion des notes
  - Gestion du planning
  - Authentification/Autorisation

### 4. Payment Service (Port 8084)
- **Rôle** : Gestion des paiements
- **Base de données** : MySQL - paymentdb
- **Fonctionnalités** :
  - Création de paiements
  - Suivi des paiements
  - Historique des transactions

### 5. Notification Service (Port 8082)
- **Rôle** : Gestion des notifications
- **Base de données** : MySQL - notificationdb
- **Fonctionnalités** :
  - Envoi d'emails
  - Notifications système

### 6. Frontend React (Port 3000)
- **Rôle** : Interface utilisateur
- **Technologie** : React avec TypeScript

## Démarrage des services

### Prérequis
- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Node.js 18+ (pour le frontend)

### Ordre de démarrage

**Important** : Les services doivent être démarrés dans l'ordre suivant :

1. **Eureka Server** (doit être démarré en premier)
```bash
cd eureka-server
mvn spring-boot:run
```

2. **API Gateway**
```bash
cd api-gateway
mvn spring-boot:run
```

3. **Microservices** (peuvent être démarrés en parallèle)
```bash
# Terminal 1
cd centre-formation
mvn spring-boot:run

# Terminal 2
cd payment-service
mvn spring-boot:run

# Terminal 3
cd notification-service
mvn spring-boot:run
```

4. **Frontend**
```bash
cd frontend
npm install
npm start
```

## URLs importantes

| Service | URL |
|---------|-----|
| Eureka Dashboard | http://localhost:8761 |
| API Gateway | http://localhost:8090 |
| Centre Formation | http://localhost:8081 |
| Payment Service | http://localhost:8084 |
| Notification Service | http://localhost:8082 |
| Frontend | http://localhost:3000 |

## Routes API Gateway

| Route | Service cible |
|-------|---------------|
| `/api/formations/**` | centre-formation |
| `/api/etudiants/**` | centre-formation |
| `/api/formateurs/**` | centre-formation |
| `/api/inscriptions/**` | centre-formation |
| `/api/notes/**` | centre-formation |
| `/api/planning/**` | centre-formation |
| `/api/auth/**` | centre-formation |
| `/api/users/**` | centre-formation |
| `/api/payments/**` | payment-service |
| `/api/notifications/**` | notification-service |

## Configuration JWT

Tous les services partagent la même clé secrète JWT pour l'authentification :
```
jwt.secret=myVerySecureSecretKeyThatIsLongEnoughFor256Bits
```

**Note** : En production, utilisez une clé secrète plus sécurisée et stockez-la dans un coffre de secrets.

## Bases de données

Chaque microservice dispose de sa propre base de données :

| Service | Base de données | Port |
|---------|-----------------|------|
| Centre Formation | centre_formation | 3306 |
| Payment Service | paymentdb | 3306 |
| Notification Service | notificationdb | 3306 |

## Contraintes techniques satisfaites

✅ Trois microservices développés en Spring Boot (centre-formation, payment-service, notification-service)  
✅ Un microservice développé en Node.js (frontend React)  
✅ API Gateway basée sur Spring Cloud Gateway  
✅ Serveur de découverte basé sur Eureka Discovery Server  
✅ Chaque microservice dispose de sa propre base de données  
