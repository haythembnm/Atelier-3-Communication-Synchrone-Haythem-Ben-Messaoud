# Eureka Discovery Server & Observability

Projet microservices basé sur **Spring Cloud Eureka** pour la découverte de services et **Spring Boot Actuator** pour l'observabilité.

## Structure du projet

```text
Eureka-Observability-Atelier-main/
├── Backend/
│   ├── eureka-server/            # Serveur Eureka (Spring Boot) - port 8761
│   └── microservices/
│       ├── candidat-service/     # Microservice Spring Boot - port 8081
│       ├── job-service/          # Microservice Spring Boot - port 8082
│       ├── candidature-service/  # OpenFeign + JPA/H2 + Resilience4j - port 8085
│       ├── meeting-service/      # Microservice Node.js / Express - port 8083 (+ 8084)
│       └── notification-service/ # Microservice Python / Flask - port 8085
├── README.md
├── .gitignore
└── captures/                     # Captures d'écran de validation
```

Le serveur Eureka est dans **`Backend/eureka-server/`**. Les microservices métier sont regroupés dans **`Backend/microservices/`**.

## Microservices

| Service | Technologie | Port | Enregistrement Eureka |
|---|---|---|---|
| `eureka-server` | Spring Boot | 8761 | Serveur (registre) |
| `candidat-service` | Spring Boot | 8081 | Client |
| `job-service` | Spring Boot | 8082 | Client |
| `candidature-service` | Spring Boot / OpenFeign | 8085 | Client; appels candidat et job par Eureka |
| `meeting-service` | Node.js / Express | 8083 (2ᵉ instance : 8084) | Client `eureka-js-client` |
| `notification-service` | Python / Flask | 8085 | Client `py_eureka_client` |

## Technologies

Spring Boot, Spring Cloud Eureka, Spring Boot Actuator, Node.js, Express, Python, Flask.

## Prérequis

- **Java 21** (pour `eureka-server`, `candidat-service`, `job-service`)
- **Node.js + npm** (pour `meeting-service`)
- **Python 3** avec `flask` et `py_eureka_client` (pour `notification-service`)

---

## Démarrage

> Ordre recommandé : démarrer **Eureka** en premier, puis les microservices.
> Chaque commande est à exécuter depuis la racine du projet.

### 1. Serveur Eureka

```powershell
cd Backend\eureka-server
.\mvnw.cmd spring-boot:run
```

Tableau de bord : <http://localhost:8761>

### 2. Candidat Service (Spring Boot)

```powershell
cd Backend\microservices\candidat-service
.\mvnw.cmd spring-boot:run
```

### 3. Job Service (Spring Boot)

```powershell
cd Backend\microservices\job-service
.\mvnw.cmd spring-boot:run
```

### 4. Candidature Service (Spring Boot, H2)

Depuis la racine du dépôt, après avoir démarré Eureka, candidat et job :

```powershell
.\Backend\microservices\candidat-service\mvnw.cmd -f Backend\microservices\candidature-service\pom.xml spring-boot:run
```

Le service utilise H2 en mémoire (aucun MySQL requis), se déclare dans Eureka sous
`CANDIDATURE-SERVICE` et appelle les deux fournisseurs via OpenFeign. Resilience4j
active un circuit breaker Feign ; la Gateway expose aussi un fallback `503` si
candidature est indisponible.

Les clients Feign utilisent des DTO distincts pour l'adresse, le candidat, la catégorie
et l'offre d'emploi. `GET /mic3/candidature/applications/{id}` renvoie la candidature
avec les réponses complètes du candidat (adresse incluse) et de l'offre (catégorie incluse).
Les classes sont organisées dans les packages `dto`, `feign`, `entity`, `repository`
et `metier` sous `Backend/microservices/candidature-service/src/main/java/com/educonnect/candidature/`.

Exemple de candidature :

```powershell
$body = @{ candidateId = 1; jobId = 1; motivation = "Ma candidature" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8085/mic3/candidature/applications `
  -ContentType "application/json" -Body $body
```

Les services exposent aussi les données de démonstration de l’atelier :
`GET /mic1/candidates/1`, `GET /api/jobs/1` et
`PATCH /api/jobs/1/availability?available=false`.

### Captures de validation

| Preuve | Capture |
|---|---|
| Eureka : candidat, candidature et job enregistrés en `UP` | [eureka-dashboard.png](./captures/eureka-dashboard.png) |
| Création d’une candidature (`201 Created`) | [candidature-post-201.png](./captures/candidature-post-201.png) |
| Candidature en doublon (`409 Conflict`) | [candidature-doublon-409.png](./captures/candidature-doublon-409.png) |

### 5. API Gateway (Spring Cloud Gateway)

Après démarrage des services, la Gateway est disponible sur `http://localhost:8080`.
Son profil par défaut utilise les routes dynamiques Eureka (`lb://`) :

```powershell
cd Backend\api-gateway
.\mvnw.cmd spring-boot:run
```

Vérifier l’appel Feign via Gateway :

```powershell
Invoke-RestMethod http://localhost:8080/mic3/candidature/candidat/1
```

Routes et santé de la Gateway : `http://localhost:8080/actuator/gateway/routes`
et `http://localhost:8080/actuator/health`.

### 6. Meeting Service (Node.js)

```powershell
cd Backend\microservices\meeting-service
npm install
node server.js
```

Deuxième instance sur le port 8084 :

```powershell
$env:PORT=8084
node server.js
```

### 7. Notification Service (Python)

```powershell
cd Backend\microservices\notification-service
pip install flask py_eureka_client
python app.py
```

---

## Vérification

| URL | Description |
|---|---|
| <http://localhost:8761> | Tableau de bord Eureka (services enregistrés) |
| <http://localhost:8761/eureka/apps> | Registre au format JSON |
| <http://localhost:8081/actuator/health> | Santé de `candidat-service` |
| <http://localhost:8082/actuator/health> | Santé de `job-service` |
| <http://localhost:8085/mic3/candidature/applications> | API de `candidature-service` |
| <http://localhost:8080/actuator/health> | Santé de la Gateway |
| <http://localhost:8083/> | `meeting-service` |
| <http://localhost:8085/health> | Santé de `notification-service` |

Dans le tableau de bord Eureka, les applications doivent apparaître en statut **UP** :

```text
CANDIDAT-SERVICE
JOB-SERVICE
MEETING-SERVICE
NOTIFICATION-SERVICE
```

---

## Résultats

Four services registered in Eureka.
Two instances of MEETING-SERVICE and NOTIFICATION-SERVICE.

## Team members

- Farah Shimi
- Mohamed saad
- Hyathem ben Messaoud
- Wajih soussou
