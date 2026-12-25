# 🏥 Smart HealthCare and Record System — Clinic / Hospital ke liye Smart Software

**Register aur phone-call wali jhanjhat khatam. Patient ki file, appointment aur payment — sab ek jagah, computer/mobile par.**

Ye software maine, **Ankit Kumar Gurjar (Jaipur)** — Java / Spring Boot developer — ne chhoti clinics aur hospitals ke roz ke kaam ko asaan banane ke liye banaya hai.

## ❓ Problem kya hai?

- Patient ka naam **register mein dhundhna** padta hai, purani file milti hi nahi.
- Appointment ke liye baar-baar **phone** aata hai, staff ka time wahi chala jata hai.
- Kis patient ne **payment kiya, kiska baki hai** — hisaab alag-alag jagah bikhra hota hai.
- Doctor ko patient ki purani jaankari (prescription, purani visit) turant nahi milti.

## ✅ Is software se kya fayda hoga?

| Fayda | Matlab |
|---|---|
| ⏰ **Staff ka time bachega** | Patient record search karo, file seconds mein saamne — register palatna band |
| 📅 **Smart appointment** | Patient online appointment book kare, doctor accept / complete / cancel kare — sab screen par dikhe |
| 🗂️ **Records ek jagah** | Patient, doctor, prescription aur billing — sab ek hi system mein safe |
| 💳 **Online payment (Razorpay)** | UPI / card / netbanking se payment, PAID / UNPAID status turant update |
| 🔔 **Notifications** | Appointment ki jaankari in-app notification aur email se milti hai |
| 🔐 **Secure login** | JWT secure login, OTP support, aur alag-alag access — Admin, Doctor aur Patient ke liye alag panel |
| 🧾 **Prescription print** | Doctor prescription banaye, patient A4 slip print / PDF download kare |

> Koi jhoothe numbers ya bade-bade daave nahi — jo hai, demo mein khud dekh lo. 👇

## 🎬 Demo dekho (1 minute)

▶️ **Demo video:** https://youtube.com/shorts/Wjb5lsjAds0

🌐 **Mera portfolio:** https://ankitgurjar.netlify.app/

🖥️ **Frontend (jo screen par dikhta hai):** https://github.com/ankitdoi-coder/Hospital_System_Frontend

## 📞 Free Demo chahiye?

Apni clinic / hospital ke liye **free demo** dekhna hai to bas email kar do — main khud samjha dunga ki ye aapke yahan kaise kaam karega. Koi zabardasti nahi, pehle dekho, phir faisla karo.

📧 **Email:** [ankitdoi82@gmail.com](mailto:ankitdoi82@gmail.com)
👨‍💻 **Developer:** Ankit Kumar Gurjar, Jaipur — Java / Spring Boot Backend Developer

---

## 👨‍💻 For Developers / Technical Readers

Neeche is system ka poora technical detail hai — architecture, tech stack, modules/APIs, setup aur environment variables (sirf naam, koi secret nahi).

**Quick summary:** Java 17 · Spring Boot 3 · Spring Cloud Gateway + Eureka · MySQL 8 · Redis · Apache Kafka · JWT / OAuth2 · Razorpay · Docker Compose · React frontend (alag repo)

**Main modules (code mein maujood):**

- `api-gateway` (:8080) — single entry point, JWT check
- `eureka-server` (:8761) — service discovery
- `user-service` (:8081) — registration, login, OTP, profiles, doctor approval
- `appointment-service` (:8082) — appointment booking aur lifecycle
- `notification-service` (:8083) — in-app (SSE) + email notifications, Kafka events par
- `legacy-monolith` / `core-service` (:8085) — Razorpay payments, billing, prescriptions, contact enquiries
- `genai-service` (:8090) — AI symptom checker (Python / FastAPI)

**Environment variables (names only):** `JWT_SECRET`, `JWT_EXPIRATION_MS`, `GROQ_API_KEY`, `GROQ_MODEL`, `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `RAZORPAY_KEY`, `RAZORPAY_SECRET`, `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`

Setup/run ke steps neeche **"Verified Local Docker Compose Walkthrough"** section mein hain.

---

## Smart Healthcare System — Backend Architecture & Engineering Showcase

A polyglot **Strangler-Fig microservices backend** built with **Java 17**, **Spring Boot 3.2.5 / 3.3.13**, **Spring Cloud 2023.0.3**, **Apache Kafka (KRaft)**, **Redis**, **MySQL 8.0**, and **Python 3.11 / FastAPI + LangChain + Groq**.

Rather than rewriting a working monolith from scratch, this codebase demonstrates an incremental **Strangler-Fig migration**: extracting high-churn identity, scheduling, real-time notification, and AI triage domains behind a reactive **Spring Cloud Gateway** while retaining billing, Razorpay payments, prescriptions, and session revocation in the legacy core service (`legacy-monolith`, registered as `core-service`).

> **Companion Reference:** For the complete endpoint catalog, full MySQL entity/column ownership matrix, environment variable reference, and Docker Compose diff table, see [`docs/ARCHITECTURE_REFERENCE.md`](docs/ARCHITECTURE_REFERENCE.md).

---

## 1. Architecture Summary & Technology Matrix

| Layer / Service | Port | Tech Stack & Runtime | Discovery / Routing | Primary Responsibilities | Source Module |
|---|---|---|---|---|---|
| **API Gateway** (`api-gateway`) | `8080` | Spring Boot `3.2.5`, Spring Cloud Gateway (WebFlux/Netty), `jjwt 0.11.5` | Registers in Eureka; routes via `lb://` + Docker DNS | Single ingress, global CORS, route-level `JwtAuthFilter` (`X-User-*` header injection) | [`api-gateway/`](api-gateway/pom.xml) |
| **Service Registry** (`eureka-server`) | `8761` | Spring Boot `3.2.5`, Netflix Eureka Server | Standalone (`register-with-eureka: false`) | Dynamic service discovery for Java microservices | [`eureka-server/`](eureka-server/pom.xml) |
| **User Service** (`user-service`) | `8081` | Spring Boot `3.2.5`, Spring Security, JPA/MySQL, Cloudinary `1.36.0`, `jjwt 0.11.5` | `lb://USER-SERVICE` | Registration, login, JWT issuance, in-memory/logged OTP, password reset, profiles, doctor approval, Cloudinary avatars | [`user-service/`](user-service/pom.xml) |
| **Appointment Service** (`appointment-service`) | `8082` | Spring Boot `3.2.5`, JPA/MySQL, OpenFeign, Resilience4j, Spring Kafka | `lb://APPOINTMENT-SERVICE` | Appointment lifecycle, `UserClient` Feign enrichment + fallback, Kafka `appointment-events` producer | [`appointment-service/`](appointment-service/pom.xml) |
| **Notification Service** (`notification-service`) | `8083` | Spring Boot `3.2.5`, Spring Kafka (`@RetryableTopic`/`@DltHandler`), `SseEmitter`, JPA/MySQL, JavaMail | `lb://NOTIFICATION-SERVICE` | Dual Kafka consumer groups (in-app MySQL + SSE push, and async SMTP email with retry/DLT) | [`notification-service/`](notification-service/pom.xml) |
| **Core Service** (`core-service` / `legacy-monolith`) | `8085` | Spring Boot `3.3.13`, Spring Security, OpenFeign, Redis, Razorpay `1.4.9`, SpringDoc `2.6.0` | Eureka registered; Gateway static `http://core-service:8085` | Retained monolith: prescriptions, Razorpay payments & billing, admin revenue, contact enquiries, JWT logout blacklist, chatbot | [`legacy-monolith/`](legacy-monolith/pom.xml) |
| **GenAI Service** (`genai-service`) | `8090` | Python `3.11`, FastAPI `0.115.0`, LangChain `0.3.0`, `langchain-groq 0.2.0`, Pydantic `2.9.2` | No Eureka; Gateway static `http://genai-service:8090` | Stateless AI symptom checker (`POST /ai/symptom-check`) using `ChatGroq` (`openai/gpt-oss-120b`) | [`genai-service/`](genai-service/requirements.txt) |
| **Data & Messaging Infra** | `3306`, `6379`, `9092`/`29092`, `8091` | MySQL `8.0`, Redis `7-alpine`, Apache Kafka `3.7.0` (KRaft), `kafka-ui` | `healthcare-network` bridge | Shared physical MySQL schema `healthcaredb`, Redis OTP/JWT blacklist (`core-service`), Kafka event bus | [`../docker-compose.yml`](../docker-compose.yml) |

---

## 2. Visual Architecture & Runtime Flows

### 2.1 System Architecture & Polyglot Topology

```mermaid
flowchart LR
    Client["Client / React Frontend :5173"] -->|"HTTP :8080"| GW["api-gateway :8080 - Spring Cloud Gateway"]

    GW -.->|"Register & Poll 5s"| Eureka["eureka-server :8761 - Netflix Eureka"]
    UserSvc -.->|"Heartbeat"| Eureka
    ApptSvc -.->|"Heartbeat"| Eureka
    NotifSvc -.->|"Heartbeat"| Eureka
    CoreSvc -.->|"Heartbeat"| Eureka

    GW -->|"lb USER-SERVICE - Auth & Profiles"| UserSvc["user-service :8081"]
    GW -->|"lb APPOINTMENT-SERVICE - Scheduling"| ApptSvc["appointment-service :8082"]
    GW -->|"lb NOTIFICATION-SERVICE - REST & SSE"| NotifSvc["notification-service :8083"]
    GW -->|"core-service:8085 - Billing, Rx, Logout"| CoreSvc["core-service / legacy-monolith :8085"]
    GW -->|"genai-service:8090 - /api/ai/**"| GenAI["genai-service :8090 - FastAPI + Groq"]

    ApptSvc -->|"OpenFeign UserClient + Fallback"| UserSvc
    CoreSvc -->|"OpenFeign AppointmentClient"| ApptSvc

    UserSvc --> MySQL[("mysql-db :3306 - healthcaredb")]
    ApptSvc --> MySQL
    NotifSvc --> MySQL
    CoreSvc --> MySQL

    CoreSvc -->|"OTP + JWT Blacklist"| Redis[("redis-cache :6379 - Redis 7")]
    UserSvc -.->|"YAML configured, unused in Java"| Redis

    ApptSvc -->|"Produce: appointment-events"| Kafka["kafka :29092 - Apache Kafka 3.7 KRaft"]
    Kafka -->|"Consume: in-app + email groups"| NotifSvc
    KafkaUI["kafka-ui :8091"] -.->|"Inspect"| Kafka
```

### 2.2 API Gateway Request & Stateless `JwtAuthFilter` Flow

`api-gateway` evaluates routes in YAML declaration order ([`api-gateway/src/main/resources/application.yml`](api-gateway/src/main/resources/application.yml)). Gateway-level `SecurityConfig` permits all exchanges so route-attached `JwtAuthFilter` handles authentication statelessly.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant G as api-gateway 8080
    participant E as eureka-server 8761
    participant D as Downstream Service

    C->>G: HTTP Request + optional Bearer JWT
    G->>G: Match Route Predicates in YAML order & apply Global CORS

    alt Public Route
        Note over G: No JwtAuthFilter attached. genai-service applies StripPrefix=1
        G->>D: Forward request without X-User-* injection
        D-->>C: HTTP Response
    else Protected Route
        G->>G: Check Authorization header starts with Bearer
        alt Missing or malformed header
            G-->>C: 401 Unauthorized
        else Bearer token present
            G->>G: Verify HMAC-SHA signature & exp via app.jwt.secret
            alt JwtException invalid or expired
                G-->>C: 401 Unauthorized
            else Valid JWT
                G->>G: Strip X-User-* headers and inject verified sub, role, userId
                opt lb service URI
                    G->>E: Resolve instance via 5s LoadBalancer cache
                end
                G->>D: Forward request + sanitized X-User-* + Authorization
                D-->>C: HTTP Response with DedupeResponseHeader
            end
        end
    end
```

### 2.3 Appointment Booking, OpenFeign `UserClient`, Resilience4j Fallback & Kafka Emit

```mermaid
sequenceDiagram
    autonumber
    participant C as Patient Client
    participant G as api-gateway 8080
    participant A as appointment-service 8082
    participant U as user-service 8081
    participant M as MySQL appointments
    participant K as Kafka appointment-events

    C->>G: POST /api/patient/appointments/new with Bearer JWT
    G->>A: Forward + X-User-Id header
    A->>U: Feign GET /api/users/patients/by-user/userId
    alt user-service healthy
        U-->>A: PatientDTO
    else Circuit open or transport failure
        Note over A: UserClientFallback returns PatientDTO with id = userId
    end

    A->>U: Feign GET /api/users/doctors/doctorId
    alt user-service healthy
        U-->>A: DoctorDTO
    else Circuit open or transport failure
        Note over A: UserClientFallback returns DoctorDTO with fee = 0.0
    end

    A->>M: INSERT INTO appointments with status PENDING
    A->>K: Async send topic appointment-events key appointmentId
    A-->>C: 200 OK AppointmentDTO
```

### 2.4 Async Kafka Dual Consumer Groups, `@RetryableTopic` / `@DltHandler` & `SseEmitter`

```mermaid
flowchart TB
    Topic["Kafka Topic: appointment-events - Key appointmentId"]

    Topic -->|"groupId: notification-inapp-group"| InApp["NotificationEventConsumer.handleInAppNotification"]
    InApp -->|"BOOKED: 2 rows, STATUS_UPDATED: 1 row"| QuerySvc["NotificationQueryService.createAndPush"]
    QuerySvc -->|"Save NotificationEntity"| NotifDB[("MySQL: notifications")]
    QuerySvc -->|"pushToUser"| SSE["SseNotificationService - ConcurrentHashMap of SseEmitter"]
    SSE -->|"event: notification 30m timeout"| Browser["React Client fetch stream"]
    Heartbeat["Scheduled fixedRate 25000ms"] -->|"comment: heartbeat"| SSE

    Topic -->|"groupId: notification-email-group"| Email["NotificationEventConsumer.handleEmailNotification"]
    Email -->|"JavaMailSender SMTP"| SMTP["External SMTP Relay"]
    Email -->|"Exception Attempt 1"| Retry0["appointment-events-retry-0 - Backoff 2000ms"]
    Retry0 -->|"Exception Attempt 2"| Retry1["appointment-events-retry-1 - Backoff 4000ms"]
    Retry1 -->|"Exception Attempt 3"| DLT["appointment-events-dlt"]
    DLT --> DltHandler["DltHandler handleEmailDlt - log.error only"]
```

---

## 3. Deep Engineering Breakdowns

### 3.1 Strangler-Fig Boundary & API Gateway Route Precedence

`api-gateway` implements the Strangler-Fig seam purely through **ordered path predicates** in [`api-gateway/src/main/resources/application.yml`](api-gateway/src/main/resources/application.yml) (no explicit `order` property is set, so declaration order governs precedence):

| Order | Route ID | Target URI | Path Predicates | Filters | Auth & Migration Notes |
|---|---|---|---|---|---|
| 1 | `user-service-auth` | `lb://USER-SERVICE` | `/api/auth/login`, `/api/auth/register`, `/api/auth/send-otp`, `/api/auth/verify-otp`, `/api/auth/forgot-password`, `/api/auth/reset-password`, `/api/auth/verify-reset-token` | None | Public; shadows monolith's legacy password-reset endpoints |
| 2 | `core-service-auth` | `http://core-service:8085` | `/api/auth/**` | None | Catch-all for remaining auth paths (`/api/auth/logout`, `/api/auth/oauth2/**`) |
| 3 | `core-service-communication` | `http://core-service:8085` | `/api/communication/**`, `/api/contact`, `/api/contact/**` | None | Public contact/enquiry submission |
| 4 | `user-service-protected` | `lb://USER-SERVICE` | `/api/users/**`, `/api/patient/profile`, `/api/doctor/profile`, `/api/patient/doctors`, `/api/profile/**` | `JwtAuthFilter` | Extracted identity, profile CRUD, approved doctors list, Cloudinary images |
| 5 | `user-service-account-admin` | `lb://USER-SERVICE` | `/api/admin/doctors`, `/api/admin/doctors/**`, `/api/admin/patients` | `JwtAuthFilter` | Must precede Route 8 so doctor approval & user listings hit `user-service` |
| 6 | `appointment-service` | `lb://APPOINTMENT-SERVICE` | `/api/appointments/**`, `/api/slots/**`, `/api/patient/appointments/new`, `/api/patient/appointments/my`, `/api/patient/appointments/*/cancel`, `/api/doctor/appointments/**` | `JwtAuthFilter` | Extracted scheduling; note `/api/slots/**` has no controller in `appointment-service` |
| 7 | `notification-service` | `lb://NOTIFICATION-SERVICE` | `/api/notifications/**` | `JwtAuthFilter` | Extracted Kafka + SSE notifications (present in workspace-root Compose, omitted in `HealthCare-Backend/docker-compose.yml`) |
| 8 | `core-service-protected` | `http://core-service:8085` | `/api/patient/appointments/*/pay`, `/api/patient/prescriptions`, `/api/doctor/patients`, `/api/doctor/prescription`, `/api/doctor/prescriptions/**`, `/api/patients/**`, `/api/doctors/**`, `/api/admin/**`, `/api/prescriptions/**`, `/api/payments/**`, `/api/billing/**` | `JwtAuthFilter` | Retained monolith capabilities: Razorpay payments, billing/revenue (`/api/admin/billing`, `/api/admin/revenue/**`, `/api/admin/enquries`), prescriptions, doctor's patients |
| 9 | `genai-service` | `http://genai-service:8090` | `/api/ai/**` | `StripPrefix=1` | Intentionally public (no `JwtAuthFilter`); strips `/api` so FastAPI receives `/ai/...` |

**Verified Strangler-Fig Boundary Gaps:**
- **Unmapped Legacy Chatbot**: `core-service` implements `POST /api/patient/chatbot/ask` ([`ChatbotController.java`](legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/chatBot/controller/ChatbotController.java)), but **no route** in `api-gateway` forwards `/api/patient/chatbot/**`. It is unreachable through `:8080` and only accessible directly on `:8085`.
- **Unimplemented Slots Route**: Route 6 forwards `/api/slots/**` to `appointment-service`, which has no slots controller.
- **Static DNS Coupling**: `core-service` and `genai-service` routes use Docker DNS (`http://core-service:8085`, `http://genai-service:8090`) rather than `lb://` discovery, even though `core-service` registers in Eureka.

---

### 3.2 Event-Driven Kafka + SSE + `@RetryableTopic` / `@DltHandler` Pipeline

- **Producer Decoupling (`appointment-service`)**: [`NotificationEventProducer.java`](appointment-service/src/main/java/com/healthcare/appointment/event/NotificationEventProducer.java) publishes `AppointmentNotificationEvent` records to topic `"appointment-events"` keyed by `String.valueOf(event.getAppointmentId())` for per-appointment partition ordering. `spring.json.add.type.headers: false` ([`appointment-service/src/main/resources/application.yml`](appointment-service/src/main/resources/application.yml)) prevents producer package names from coupling to consumer classes; [`notification-service/src/main/resources/application.yml`](notification-service/src/main/resources/application.yml) sets `spring.json.use.type.headers: false` and `spring.json.value.default.type: com.healthcare.notification.event.AppointmentNotificationEvent`.
- **No Outbox Pattern**: `AppointmentServiceImpl` invokes `publishBookedEvent` / `publishStatusUpdatedEvent` asynchronously via `kafkaTemplate.send(...).whenComplete(...)` inside `@Transactional` methods. If Kafka is unreachable, the error is logged without rolling back the MySQL `appointments` write. Also note `cancelAppointment` deletes the row directly without publishing an event, and `publishStatusUpdatedEvent` omits `doctorEmail`.
- **Dual Consumer Groups (`notification-service`)**: [`NotificationEventConsumer.java`](notification-service/src/main/java/com/healthcare/notification/consumer/NotificationEventConsumer.java) isolates real-time UI delivery from slow or failing SMTP relays using two separate consumer groups on `"appointment-events"`:
  1. `notification-inapp-group` (`handleInAppNotification`): Persists `NotificationEntity` rows in `notifications` (`APPOINTMENT_BOOKED` writes to both patient and doctor; `APPOINTMENT_STATUS_UPDATED` writes to patient) and pushes immediately via `SseNotificationService`.
  2. `notification-email-group` (`handleEmailNotification`): Decorated with `@RetryableTopic(attempts = "3", backoff = @Backoff(delay = 2000, multiplier = 2.0), dltTopicSuffix = "-dlt")`. Failures retry across auto-created retry topics (2s -> 4s delays) before routing to `appointment-events-dlt`, where `@DltHandler handleEmailDlt(...)` logs the failed `appointmentId` and `eventId`.
- **SSE Stream Mechanics (`SseNotificationService`)**: [`SseNotificationService.java`](notification-service/src/main/java/com/healthcare/notification/service/SseNotificationService.java) stores emitters in `ConcurrentHashMap<Long, List<SseEmitter>>` (`CopyOnWriteArrayList` per user for multi-tab support) with a 30-minute timeout (`30 * 60 * 1000L`). On subscribe, it emits an initial `"connected"` event (`{"unreadCount": ...}`); on new events, it emits `"notification"` (`{"notification": ..., "unreadCount": ...}`). A `@Scheduled(fixedRate = 25000)` task sends `:heartbeat` comments to prevent idle proxy timeouts.
- **Verified Streaming & DLT Limitations**:
  - **Auth Header vs `EventSource`**: Because `JwtAuthFilter` requires `Authorization: Bearer <jwt>` and standard browser `EventSource` cannot attach custom headers, clients must connect using `fetch()` streaming (`response.body.getReader()`).
  - **Single-JVM Emitter State**: `emitters` is local to one JVM; horizontal scaling of `notification-service` requires sticky sessions or a Redis Pub/Sub fan-out layer.
  - **No `Last-Event-ID` Replay**: SSE events do not carry event IDs; disconnected clients reconcile missed notifications via `GET /api/notifications/my`.
  - **Log-Only DLT**: `@DltHandler` logs to Slf4j without persisting failed payloads to a DLT table or exposing a replay trigger.

---

### 3.3 OpenFeign + Resilience4j Monolith Decoupling

- **Appointment Enrichment via `UserClient`**: [`UserClient.java`](appointment-service/src/main/java/com/healthcare/appointment/client/UserClient.java) declares `@FeignClient(name = "user-service", fallback = UserClientFallback.class)` with 4 GET lookups (`/api/users/patients/{id}`, `/api/users/doctors/{id}`, `/api/users/patients/by-user/{userId}`, `/api/users/doctors/by-user/{userId}`).
- **Graceful Degradation (`UserClientFallback`)**: With `spring.cloud.openfeign.circuitbreaker.enabled: true` ([`appointment-service/src/main/resources/application.yml`](appointment-service/src/main/resources/application.yml)), [`UserClientFallback.java`](appointment-service/src/main/java/com/healthcare/appointment/client/UserClientFallback.java) returns placeholder DTOs (`fullName = "Unavailable (Fallback)"`, `email = "n/a"`, `consultationFee = 0.0`) so read endpoints remain available when `user-service` is down.
- **Verified Configuration & Behavioral Nuances**:
  - **Breaker Name Mismatch**: `appointment-service/src/main/resources/application.yml` configures `resilience4j.circuitbreaker.instances.userServiceBreaker` (`sliding-window-size: 5`, `permitted-number-of-calls-in-half-open-state: 3`, `failure-rate-threshold: 50`, `wait-duration-in-open-state: 10s`), **but** no `@CircuitBreaker(name = "userServiceBreaker")` annotation or `CircuitBreakerNameResolver` bean exists in Java code. Spring Cloud OpenFeign therefore creates method-keyed circuit breakers (`UserClient#getPatientById(Long)`, etc.) with Resilience4j default thresholds unless a resolver or annotation binds them to `userServiceBreaker`.
  - **Fallback ID Side Effect on Booking**: In `AppointmentServiceImpl.bookAppointmentForUser(...)` ([`AppointmentServiceImpl.java`](appointment-service/src/main/java/com/healthcare/appointment/service/AppointmentServiceImpl.java)), `patient = userClient.getPatientByUserId(userId)`. If `user-service` is down, `UserClientFallback.getPatientByUserId(userId)` delegates to `getPatientById(userId)`—setting `patient.id = userId` (the `users.id` rather than `patients.id`) and persisting an appointment with that fallback ID instead of failing fast.
  - **N+1 Feign Calls**: List endpoints (`getAppointmentsByPatientId`, `getAppointmentsByDoctorId`, `getPatientAppointmentsByUserId`, `getDoctorAppointmentsByUserId`) invoke `UserClient` per appointment row without batching or caching.
  - **Asymmetric Monolith Client**: `core-service` calls `appointment-service` via [`AppointmentClient.java`](legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/client/AppointmentClient.java) (`@FeignClient(name = "appointment-service")`) for doctor patients, prescriptions, and payment validation, with **no Resilience4j fallback** configured.

---

### 3.4 Gateway & JWT Authentication Trust Boundary

- **Stateless Verification & Claim Propagation**: [`JwtAuthFilter.java`](api-gateway/src/main/java/com/healthcare/gateway/security/JwtAuthFilter.java) validates `Authorization: Bearer <token>` using Base64-decoded `app.jwt.secret` (`Decoders.BASE64.decode(secretKey)` -> `Keys.hmacShaKeyFor(...)`), then **strips** any client-supplied `X-User-Email`, `X-User-Role`, and `X-User-Id` headers before injecting the verified JWT claims (`sub`, `role`, `userId`) and forwarding the request.
- **Downstream Trust Assumption**: `user-service` [`SecurityConfig.java`](user-service/src/main/java/com/healthcare/user/security/SecurityConfig.java) explicitly configures `anyRequest().permitAll()`, and `appointment-service` / `notification-service` omit Spring Security altogether—trusting gateway-injected `X-User-*` headers (`AdminAccountController` checks `"ROLE_ADMIN".equals(role)`).
- **Verified Security Gaps**:
  - **Revoked JWTs Still Pass Gateway**: `POST /api/auth/logout` routes to `core-service` ([`AuthenticationController.java`](legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/authentication/controller/AuthenticationController.java)), which writes `blacklist:<token>` to Redis ([`JwtService.java`](legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/authentication/security/JwtService.java)). However, `api-gateway` has no Redis dependency and `JwtAuthFilter` never checks Redis—so logged-out tokens remain accepted by `user-service`, `appointment-service`, and `notification-service` until their 24h expiry.
  - **Direct Container Port Exposure**: All Docker Compose files publish downstream ports (`8081`, `8082`, `8083`, `8085`, `8090`) to the host without mTLS or an internal gateway shared secret. Bypassing `:8080` allows direct callers to supply arbitrary `X-User-Id` / `X-User-Role` headers to `user-service`, `appointment-service`, and `notification-service`.
  - **Public AI Endpoint**: Contrary to legacy documentation, `/api/ai/**` is intentionally unauthenticated in both `api-gateway` YAML (Route 9 has no `JwtAuthFilter`) and [`SecurityConfig.java`](api-gateway/src/main/java/com/healthcare/gateway/config/SecurityConfig.java) (`.pathMatchers("/api/auth/**", "/actuator/**", "/api/ai/**").permitAll()`).

---

### 3.5 Persistence (`healthcaredb`) & Redis Divergence

- **Logical Table Ownership on a Shared Schema**: All four Java data services connect to `jdbc:mysql://mysql-db:3306/healthcaredb` (`hibernate.ddl-auto=update`). Cross-service references (`appointments.patient_id`, `appointments.doctor_id`, `notifications.sender_id`, `notifications.receiver_id`, `billing.Appointment Id`, `prescription.appointment_Id`) are scalar `Long` IDs without JPA `@ManyToOne` foreign keys.
- **Monolith vs `user-service` Schema Overlap**: Both `user-service` and `core-service` map JPA entities to `doctors` and `patients` with diverging columns (e.g., `user-service` `Doctor` defines `department`, `qualification`, `consultation_fee`, which `core-service` `Doctor` lacks), while `user-service` maps `User` to `@Table(name = "users")` (`role` enum) and `core-service` maps `User` to `@Table(name = "Users")` (`role_id` FK to `roles`). On Linux Docker MySQL (case-sensitive table names), `users` and `Users` become separate tables; on case-insensitive Windows/macOS MySQL, they collide.
- **Lazy Billing Creation**: `appointment-service` never writes to `billing`; `AppointmentServiceImpl.mapToFrontendDto` hardcodes `billingStatus = "UNPAID"` and defaults `amount` to `500` if `consultationFee` is null. In `core-service`, `PatientServiceImpl.makePayment(appointmentId)` ([`PatientServiceImpl.java`](legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/usermanagement/patient/service/PatientServiceImpl.java)) creates the `Billing` row lazily with a hardcoded `amount = 500` and status `PAID` after Razorpay signature verification.
- **Redis OTP & Password Reset Divergence**:
  - `core-service` actively uses `RedisTemplate<String, String>` for OTPs (`otp:<email>` with 10m TTL, `otp:verified:<email>` with 25m TTL in [`legacy-monolith/.../EmailOtpService.java`](legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/authentication/service/EmailOtpService.java)) and JWT blacklisting (`blacklist:<token>`).
  - `user-service` includes `spring-boot-starter-data-redis` in `pom.xml` and `spring.data.redis.*` in `application.yml`, **but** [`user-service/.../EmailOtpService.java`](user-service/src/main/java/com/healthcare/user/service/EmailOtpService.java) stores OTPs in an in-memory `ConcurrentHashMap` and logs them via Slf4j without calling `JavaMailSender` or Redis (and `AuthServiceImpl.register` does not enforce `isEmailVerified()`). Similarly, `app.password-reset.mode` defaults to `log` in [`user-service/src/main/resources/application.yml`](user-service/src/main/resources/application.yml), logging reset UUIDs to stdout unless overridden.

---

### 3.6 Polyglot GenAI Symptom Checker (`genai-service:8090`)

- **Stack & Endpoint**: [`genai-service/app/main.py`](genai-service/app/main.py) mounts [`symptom.py`](genai-service/app/routers/symptom.py) at `/ai`, exposing `POST /ai/symptom-check` (routed publicly via Gateway `POST /api/ai/symptom-check` with `StripPrefix=1`) and `GET /health`.
- **LangChain + Groq Chain**: [`llm_service.py`](genai-service/app/services/llm_service.py) instantiates `ChatGroq(model=os.getenv("GROQ_MODEL", "openai/gpt-oss-120b"), api_key=os.getenv("GROQ_API_KEY"), temperature=0.3)` and pipes `SYMPTOM_PROMPT | llm` asynchronously (`await chain.ainvoke(...)`).
- **Contract & Error Semantics**: [`schemas.py`](genai-service/app/models/schemas.py) validates `SymptomRequest` (`symptoms: list[str]` min 1, `0 < age < 120`, `gender: str`, optional `duration_days`) and serializes `SymptomResponse` (`patient_profile`, 3 `ConditionResult` items with `condition`/`urgency`/`description`/`recommended_specialist`, `general_advice`, `disclaimer`). Because output parsing calls `json.loads(result.content)` rather than structured output / JSON mode, malformed LLM output raises `json.JSONDecodeError` -> `HTTP 502` (`"AI service returned malformed response. Please retry."`).
- **Stateless Boundaries**: `genai-service` has no database access, no RAG/knowledge base, and no awareness of patient medical history or available doctors. Note that `python-dotenv` is listed in `requirements.txt` without a `load_dotenv()` call in `main.py`, so running natively outside Docker requires exporting `GROQ_API_KEY` in the shell.

---

## 4. Honest Trade-offs & Current Limitations

| Area | Architectural Trade-off | Verified Current Limitation / Risk |
|---|---|---|
| **Migration Strategy** | Strangler-Fig routing via `api-gateway` lets extracted services ship independently of `legacy-monolith`. | Legacy `core-service` remains required at runtime for Razorpay payments, billing, prescriptions, `/api/auth/logout`, and `/api/contact`. |
| **Database Topology** | Shared `healthcaredb` avoids distributed 2PC/Saga complexity during migration. | Not physical DB-per-service; `users` vs `Users`, `doctors`, and `patients` schemas diverge between `user-service` and `core-service`. |
| **Auth & Security** | Centralized `JwtAuthFilter` removes JWT boilerplate from new services. | Gateway lacks Redis blacklist checks on logout; downstream ports (`8081`–`8090`) are host-exposed without internal auth/mTLS. |
| **Resilience4j** | `UserClientFallback` prevents cascading thread exhaustion when `user-service` is down. | `userServiceBreaker` YAML settings are not bound to `UserClient` methods; fallback `id = userId` side effect can persist wrong `patientId` on booking. |
| **Async Events & SSE** | Dual Kafka consumer groups decouple SMTP latency/failures from real-time SSE UI updates. | No Outbox pattern on producer; log-only `@DltHandler`; single-JVM `SseEmitter` map with no `Last-Event-ID` replay. |
| **Compose Drift** | Workspace-root [`../docker-compose.yml`](../docker-compose.yml) runs the full 12-service stack cleanly. | [`HealthCare-Backend/docker-compose.yml`](docker-compose.yml) is an older 8-service subset missing `kafka`, `notification-service`, `frontend`, and `JWT_SECRET` on `api-gateway`. |

---

## 5. Verified Local Docker Compose Walkthrough

### Important: Compose Files in This Repository

1. **Recommended — Workspace-Root Full Stack ([`../docker-compose.yml`](../docker-compose.yml))**: **12 services** including `mysql-db`, `redis-cache`, `eureka-server`, `user-service`, `appointment-service`, `core-service`, `kafka` (KRaft), `kafka-ui` (`:8091`), `notification-service` (`:8083`), `genai-service` (`:8090`), `api-gateway` (`:8080`, with `JWT_SECRET`), and `frontend` (`:5173`). Includes a 1 GB RAM overlay [`../docker-compose.1gb.yml`](../docker-compose.1gb.yml).
2. **Backend-Only Subset ([`HealthCare-Backend/docker-compose.yml`](docker-compose.yml))**: **8 services** (`mysql-db`, `redis-cache`, `eureka-server`, `user-service`, `appointment-service`, `api-gateway`, `genai-service`, `core-service`). It **omits** `kafka`, `kafka-ui`, `notification-service`, `frontend`, and `JWT_SECRET` on `api-gateway` (causing `api-gateway` startup failure unless `JWT_SECRET` is added to `api-gateway.environment`).
3. **Archived Monolith ([`legacy-monolith/docker-compose.yml`](legacy-monolith/docker-compose.yml))**: Legacy 3-container setup (`hospital_db` on `3307:3306`, `hospital_redis`, `hospital-backend` on `8080:8080`).

### Step 1: Pre-Build All 6 Java JARs (Required)

Every Java `Dockerfile` (`eureka-server`, `api-gateway`, `user-service`, `appointment-service`, `notification-service`, `legacy-monolith`) is a single-stage `eclipse-temurin:17-jre-alpine` image that runs `COPY ...target/*.jar app.jar`. **Maven does not run inside Docker**, so you must package the JARs on the host first (JDK 17+):

```bash
# From HealthCare-Backend/
./mvnw clean package -DskipTests
cd legacy-monolith && ../mvnw clean package -DskipTests && cd ..
```

On Windows PowerShell:

```powershell
# From HealthCare-Backend\
.\mvnw.cmd clean package -DskipTests
Push-Location legacy-monolith; ..\mvnw.cmd clean package -DskipTests; Pop-Location
```

### Step 2: Configure Environment Variables (Workspace Root `.env`)

Create or verify `.env` at the **workspace root** (next to `../docker-compose.yml`):

```env
# Required for api-gateway, user-service, and core-service (Base64-encoded >= 256-bit HMAC key)
JWT_SECRET=your-base64-encoded-256-bit-secret-key-here==
JWT_EXPIRATION_MS=86400000

# Required at runtime for genai-service & core-service chatbot
GROQ_API_KEY=gsk_your_groq_api_key
GROQ_MODEL=openai/gpt-oss-120b

# Optional: SMTP for notification-service emails & user-service password reset (when PASSWORD_RESET_MODE=smtp)
SMTP_HOST=smtp.brevo.com
SMTP_PORT=587
SMTP_USERNAME=
SMTP_PASSWORD=

# Optional: Razorpay & Cloudinary (core-service / user-service)
RAZORPAY_KEY=
RAZORPAY_SECRET=
CLOUDINARY_CLOUD_NAME=
CLOUDINARY_API_KEY=
CLOUDINARY_API_SECRET=
```

> **Security Note:** Never commit real credentials in `.env` files to version control.

### Step 3: Validate & Boot the Full Stack (From Workspace Root)

```bash
# From workspace root (parent of HealthCare-Backend/)
docker compose config -q
docker compose up -d --build
```

For constrained hosts (1 GB RAM + swap), apply [`../docker-compose.1gb.yml`](../docker-compose.1gb.yml) (`SerialGC` + heap caps; `kafka-ui` moved to `--profile debug`):

```bash
docker compose -f docker-compose.yml -f docker-compose.1gb.yml config -q
docker compose -f docker-compose.yml -f docker-compose.1gb.yml up -d mysql-db redis-cache kafka eureka-server
docker compose -f docker-compose.yml -f docker-compose.1gb.yml up -d user-service appointment-service notification-service
docker compose -f docker-compose.yml -f docker-compose.1gb.yml up -d core-service api-gateway genai-service frontend
```

### Step 4: Verify Running Services & Health Endpoints

Once containers are healthy:
- **API Gateway**: `http://localhost:8080/actuator/health` and `http://localhost:8080/actuator/gateway/routes`
- **Eureka Dashboard**: `http://localhost:8761` (confirm `API-GATEWAY`, `USER-SERVICE`, `APPOINTMENT-SERVICE`, `NOTIFICATION-SERVICE`, `CORE-SERVICE` are `UP`)
- **Kafka UI**: `http://localhost:8091` (inspect `appointment-events`, retry topics, and `appointment-events-dlt`)
- **GenAI Health**: `http://localhost:8090/health` (`{"status":"UP","service":"genai-service","port":8090}`)
- **Core Service Swagger UI**: `http://localhost:8085/swagger-ui.html`
- **Frontend UI**: `http://localhost:5173`

> **Native Windows Script Note:** [`start-microservices.ps1`](start-microservices.ps1) launches only `eureka-server`, `api-gateway`, `user-service`, and two `appointment-service` instances (`8082` and `8085`, which conflicts with `core-service` on `8085`). It does not start `notification-service`, `core-service`, `genai-service`, MySQL, Redis, or Kafka, and `api-gateway` uses Docker DNS names (`core-service`, `genai-service`) for static routes. Use the workspace-root Docker Compose stack for full local reproduction.
