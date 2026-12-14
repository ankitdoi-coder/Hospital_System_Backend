# HealthCare-Backend — Architecture & Configuration Reference

> **Companion Reference to [`README.md`](../README.md)**  
> Every service, route, controller endpoint, JPA entity, environment variable, and Docker Compose definition listed here is verified directly against source and configuration files in `HealthCare-Backend/` and the workspace root (`../`).

---

## 1. Module & Build Matrix

### Root Maven Aggregator ([`pom.xml`](../pom.xml))
- **Parent**: `org.springframework.boot:spring-boot-starter-parent:3.2.5`
- **Coordinates**: `com.healthcare:healthcare-microservices:1.0.0` (`<packaging>pom</packaging>`)
- **Java / Spring Cloud**: Java `17`, `spring-cloud.version` `2023.0.3`
- **Declared `<modules>`**: `eureka-server`, `api-gateway`, `user-service`, `appointment-service`, `notification-service`

### Standalone Modules Outside Root `<modules>`
- **[`legacy-monolith/pom.xml`](../legacy-monolith/pom.xml)** (`core-service`): `org.springframework.boot:spring-boot-starter-parent:3.3.13`, Java `17`, `spring-cloud.version` `2023.0.3`, `springdoc-openapi-starter-webmvc-ui:2.6.0`, `razorpay-java:1.4.9`, `cloudinary-http44:1.36.0`, `dotenv-java:3.0.0`
- **[`genai-service/requirements.txt`](../genai-service/requirements.txt)**: Python `3.11` (`python:3.11-slim`), `fastapi==0.115.0`, `uvicorn[standard]==0.30.6`, `langchain==0.3.0`, `langchain-groq==0.2.0`, `pydantic==2.9.2`, `python-dotenv==1.0.1`

### Dockerfile Build Context Matrix
All 6 Java `Dockerfile`s are single-stage `eclipse-temurin:17-jre-alpine` images that copy pre-built JARs from `target/*.jar`:

| Service | Dockerfile | Expected Docker Build Context | Source Path Copied | Port |
|---|---|---|---|---|
| `eureka-server` | [`eureka-server/Dockerfile`](../eureka-server/Dockerfile) | `./HealthCare-Backend/eureka-server` | `target/*.jar` | `8761` |
| `api-gateway` | [`api-gateway/Dockerfile`](../api-gateway/Dockerfile) | `./HealthCare-Backend` | `api-gateway/target/*.jar` | `8080` |
| `user-service` | [`user-service/Dockerfile`](../user-service/Dockerfile) | `./HealthCare-Backend` | `user-service/target/*.jar` | `8081` |
| `appointment-service` | [`appointment-service/Dockerfile`](../appointment-service/Dockerfile) | `./HealthCare-Backend/appointment-service` | `target/*.jar` | `8082` |
| `notification-service` | [`notification-service/Dockerfile`](../notification-service/Dockerfile) | `./HealthCare-Backend` | `notification-service/target/*.jar` | `8083` |
| `core-service` | [`legacy-monolith/Dockerfile`](../legacy-monolith/Dockerfile) | `./HealthCare-Backend/legacy-monolith` | `target/*.jar` | `8085` |
| `genai-service` | [`genai-service/Dockerfile`](../genai-service/Dockerfile) | `./HealthCare-Backend/genai-service` | `requirements.txt` + `.` | `8090` |

---

## 2. Complete Endpoint Catalog (By Owning Service)

### 2.1 `user-service` (`8081`)

| Controller | HTTP Method & Path | Auth / Headers Expected | Behavior & Notes | Source |
|---|---|---|---|---|
| `AuthController` | `POST /api/auth/send-otp` | Public | Generates 6-digit OTP in `ConcurrentHashMap` (10m expiry) and logs via Slf4j | [`AuthController.java`](../user-service/src/main/java/com/healthcare/user/controller/AuthController.java) |
| `AuthController` | `POST /api/auth/verify-otp` | Public | Verifies one-time OTP; marks email verified for 25m in memory | [`EmailOtpService.java`](../user-service/src/main/java/com/healthcare/user/service/EmailOtpService.java) |
| `AuthController` | `POST /api/auth/register` | Public | BCrypt password (`12-72` chars); creates `User` + `Patient`/`Doctor` (`isApproved=false`, `token=null` for doctors) | [`AuthServiceImpl.java`](../user-service/src/main/java/com/healthcare/user/service/AuthServiceImpl.java) |
| `AuthController` | `POST /api/auth/login` | Public | Issues HS256 JWT (`sub=email`, `role`, `userId`, 24h TTL); rejects unapproved doctors | [`JwtService.java`](../user-service/src/main/java/com/healthcare/user/security/JwtService.java) |
| `AuthController` | `POST /api/auth/forgot-password` | Public | Creates UUID token in `user_password_reset_tokens`; logs token when `app.password-reset.mode=log` | [`AuthServiceImpl.java`](../user-service/src/main/java/com/healthcare/user/service/AuthServiceImpl.java) |
| `AuthController` | `POST /api/auth/reset-password` | Public | Validates unused/unexpired reset token and updates BCrypt password | [`AuthController.java`](../user-service/src/main/java/com/healthcare/user/controller/AuthController.java) |
| `AuthController` | `POST /api/auth/verify-reset-token` | Public | Returns boolean validity of password reset token | [`AuthController.java`](../user-service/src/main/java/com/healthcare/user/controller/AuthController.java) |
| `UserController` | `GET /api/users/instance-info` | Gateway `JwtAuthFilter` | Returns service name, status, `runningOnPort`, and server timestamp | [`UserController.java`](../user-service/src/main/java/com/healthcare/user/controller/UserController.java) |
| `UserController` | `GET /api/users/patients/{id}` | Gateway `JwtAuthFilter` (also Feign internal) | Patient DTO lookup by `patient.id` (Feign target from `appointment-service`) | [`UserController.java`](../user-service/src/main/java/com/healthcare/user/controller/UserController.java) |
| `UserController` | `GET /api/users/doctors/{id}` | Gateway `JwtAuthFilter` (also Feign internal) | Doctor DTO lookup by `doctor.id` (Feign target from `appointment-service`) | [`UserController.java`](../user-service/src/main/java/com/healthcare/user/controller/UserController.java) |
| `UserController` | `GET /api/users/patients/by-user/{userId}` | Gateway `JwtAuthFilter` (also Feign internal) | Patient DTO lookup by `user.id` | [`UserController.java`](../user-service/src/main/java/com/healthcare/user/controller/UserController.java) |
| `UserController` | `GET /api/users/doctors/by-user/{userId}` | Gateway `JwtAuthFilter` (also Feign internal) | Doctor DTO lookup by `user.id` | [`UserController.java`](../user-service/src/main/java/com/healthcare/user/controller/UserController.java) |
| `UserController` | `GET /api/users/doctors` | Gateway `JwtAuthFilter` | Lists all approved doctors (`findByIsApprovedTrue()`) | [`UserController.java`](../user-service/src/main/java/com/healthcare/user/controller/UserController.java) |
| `UserController` | `GET /api/users/patients` | Gateway `JwtAuthFilter` | Lists all patients | [`UserController.java`](../user-service/src/main/java/com/healthcare/user/controller/UserController.java) |
| `AccountProfileController` | `GET /api/patient/profile`, `PUT /api/patient/profile` | `@RequestHeader("X-User-Email")` | Reads/updates patient profile for authenticated user | [`AccountProfileController.java`](../user-service/src/main/java/com/healthcare/user/controller/AccountProfileController.java) |
| `AccountProfileController` | `GET /api/doctor/profile`, `PUT /api/doctor/profile` | `@RequestHeader("X-User-Email")` | Reads/updates doctor profile for authenticated user | [`AccountProfileController.java`](../user-service/src/main/java/com/healthcare/user/controller/AccountProfileController.java) |
| `AccountProfileController` | `GET /api/patient/doctors` | Gateway `JwtAuthFilter` | Lists approved doctors for booking | [`AccountProfileController.java`](../user-service/src/main/java/com/healthcare/user/controller/AccountProfileController.java) |
| `ProfileImageController` | `POST /api/profile/upload-image`, `DELETE /api/profile/delete-image` | `@RequestHeader("X-User-Email")` | Uploads (`image/*`, `<= 5MB`) / deletes Cloudinary `healthcare/profiles` image | [`ProfileImageController.java`](../user-service/src/main/java/com/healthcare/user/controller/ProfileImageController.java) |
| `AdminAccountController` | `GET /api/admin/doctors`, `GET /api/admin/patients` | `@RequestHeader("X-User-Role") == "ROLE_ADMIN"` | Paginated listing (`page=0`, `size=10`, max `100`) | [`AdminAccountController.java`](../user-service/src/main/java/com/healthcare/user/controller/AdminAccountController.java) |
| `AdminAccountController` | `PUT /api/admin/doctors/{id}/approve`, `PUT /api/admin/doctors/{id}/reject` | `@RequestHeader("X-User-Role") == "ROLE_ADMIN"` | Sets `doctor.isApproved` to `true` or `false` | [`AdminAccountController.java`](../user-service/src/main/java/com/healthcare/user/controller/AdminAccountController.java) |

### 2.2 `appointment-service` (`8082`)

| Controller | HTTP Method & Path | Auth / Headers Expected | Behavior & Notes | Source |
|---|---|---|---|---|
| `AppointmentController` | `GET /api/appointments/instance-info` | Gateway `JwtAuthFilter` | Load-balancer verification endpoint returning `runningOnPort` | [`AppointmentController.java`](../appointment-service/src/main/java/com/healthcare/appointment/controller/AppointmentController.java) |
| `AppointmentController` | `POST /api/appointments` | Gateway `JwtAuthFilter` | Creates appointment (`AppointmentStatus.PENDING` default), enriches via `UserClient`, emits `APPOINTMENT_BOOKED` | [`AppointmentController.java`](../appointment-service/src/main/java/com/healthcare/appointment/controller/AppointmentController.java) |
| `AppointmentController` | `GET /api/appointments/{id}` | Gateway `JwtAuthFilter` (also Feign from `core-service`) | Fetches appointment + Feign patient/doctor details | [`AppointmentController.java`](../appointment-service/src/main/java/com/healthcare/appointment/controller/AppointmentController.java) |
| `AppointmentController` | `GET /api/appointments/patient/{patientId}`, `GET /api/appointments/doctor/{doctorId}` | Gateway `JwtAuthFilter` (also Feign from `core-service`) | Lists appointments enriched with N+1 Feign calls | [`AppointmentServiceImpl.java`](../appointment-service/src/main/java/com/healthcare/appointment/service/AppointmentServiceImpl.java) |
| `AppointmentController` | `PATCH /api/appointments/{id}/status?status=` | Gateway `JwtAuthFilter` | Updates status and emits `APPOINTMENT_STATUS_UPDATED` | [`AppointmentController.java`](../appointment-service/src/main/java/com/healthcare/appointment/controller/AppointmentController.java) |
| `PatientDoctorAppointmentController` | `POST /api/patient/appointments/new` | `@RequestHeader("X-User-Id")` | Books appointment for `userId` (`UserClient.getPatientByUserId`), emits `APPOINTMENT_BOOKED` | [`PatientDoctorAppointmentController.java`](../appointment-service/src/main/java/com/healthcare/appointment/controller/PatientDoctorAppointmentController.java) |
| `PatientDoctorAppointmentController` | `GET /api/patient/appointments/my` | `@RequestHeader("X-User-Id")` | Returns patient's appointments with `billingStatus="UNPAID"` and default fee `500` | [`PatientDoctorAppointmentController.java`](../appointment-service/src/main/java/com/healthcare/appointment/controller/PatientDoctorAppointmentController.java) |
| `PatientDoctorAppointmentController` | `DELETE /api/patient/appointments/{id}/cancel` | Gateway `JwtAuthFilter` | Deletes appointment row directly (no Kafka event, no ownership check) | [`AppointmentServiceImpl.java`](../appointment-service/src/main/java/com/healthcare/appointment/service/AppointmentServiceImpl.java) |
| `PatientDoctorAppointmentController` | `GET /api/doctor/appointments/my` | `@RequestHeader("X-User-Id")` | Paginated doctor appointments (`page=0`, `size=10`) | [`PatientDoctorAppointmentController.java`](../appointment-service/src/main/java/com/healthcare/appointment/controller/PatientDoctorAppointmentController.java) |
| `PatientDoctorAppointmentController` | `PUT /api/doctor/appointments/{id}/status` | Gateway `JwtAuthFilter` | Updates status via `UpdateStatusDTO`, emits `APPOINTMENT_STATUS_UPDATED` | [`PatientDoctorAppointmentController.java`](../appointment-service/src/main/java/com/healthcare/appointment/controller/PatientDoctorAppointmentController.java) |

*Note*: `api-gateway` Route 6 (`appointment-service`) includes `/api/slots/**`, for which no controller exists in `appointment-service`.

### 2.3 `notification-service` (`8083`)

| Controller | HTTP Method & Path | Auth / Headers Expected | Behavior & Notes | Source |
|---|---|---|---|---|
| `NotificationController` | `GET /api/notifications/my` | `@RequestHeader("X-User-Id")` | Returns user's notifications ordered by `createdAt DESC` | [`NotificationController.java`](../notification-service/src/main/java/com/healthcare/notification/controller/NotificationController.java) |
| `NotificationController` | `GET /api/notifications/unread-count` | `@RequestHeader("X-User-Id")` | Returns count where `isRead = false` | [`NotificationController.java`](../notification-service/src/main/java/com/healthcare/notification/controller/NotificationController.java) |
| `NotificationController` | `GET /api/notifications/stream` | `@RequestHeader("X-User-Id")` (`TEXT_EVENT_STREAM_VALUE`) | Subscribes `SseEmitter` (30m timeout), emits `"connected"` event with `unreadCount` | [`SseNotificationService.java`](../notification-service/src/main/java/com/healthcare/notification/service/SseNotificationService.java) |
| `NotificationController` | `PUT /api/notifications/{id}/read` | `@RequestHeader("X-User-Id")` | Marks single notification as read (ownership checked by `receiverId`) | [`NotificationQueryService.java`](../notification-service/src/main/java/com/healthcare/notification/service/NotificationQueryService.java) |
| `NotificationController` | `PUT /api/notifications/mark-all-read` | `@RequestHeader("X-User-Id")` | Marks all unread notifications for `userId` as read | [`NotificationQueryService.java`](../notification-service/src/main/java/com/healthcare/notification/service/NotificationQueryService.java) |

### 2.4 `core-service` / `legacy-monolith` (`8085`) — Active vs Shadowed Endpoints

| Controller | HTTP Method & Path | Gateway Reachability | Behavior & Notes | Source |
|---|---|---|---|---|
| `AuthenticationController` | `POST /api/auth/logout` | **Active** (Route 2 `core-service-auth`) | Blacklists JWT in Redis (`blacklist:<token>`) with remaining TTL | [`AuthenticationController.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/authentication/controller/AuthenticationController.java) |
| `AuthenticationController` | `GET /api/auth/oauth2/callback`, `/oauth2/error` | **Active** (Route 2), `OAuth2Config` disabled | Redirects to frontend `/login` (`OAuth2Config` `@Component` commented out) | [`AuthenticationController.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/authentication/controller/AuthenticationController.java) |
| `AuthenticationController` | `POST /api/auth/forgot-password`, `/reset-password`, `/verify-reset-token` | **Shadowed** by Route 1 (`user-service-auth`) | Legacy password reset endpoints | [`AuthenticationController.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/authentication/controller/AuthenticationController.java) |
| `ContactUsController` | `POST /api/contact` | **Active** (Route 3 `core-service-communication`) | Saves public contact enquiry in `contact_us` | [`ContactUsController.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/communication/controller/ContactUsController.java) |
| `DoctorController` | `GET /api/doctor/patients`, `POST /api/doctor/prescription`, `GET /api/doctor/prescriptions` | **Active** (Route 8 `core-service-protected`) | Reads `X-User-Id`, fetches appointments via Feign `AppointmentClient` | [`DoctorController.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/usermanagement/doctor/controller/DoctorController.java) |
| `PatientController` | `GET /api/patient/prescriptions`, `PUT /api/patient/appointments/{id}/pay` | **Active** (Route 8 `core-service-protected`) | Prescription lookup & lazy `Billing` creation (`amount=500`, `PAID`) | [`PatientController.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/usermanagement/patient/controller/PatientController.java) |
| `RazorpayController` | `POST /api/payments/create-order`, `POST /api/payments/verify` | **Active** (Route 8 `core-service-protected`) | Creates Razorpay order (`amount * 100` paise); verifies HMAC signature then calls `makePayment(appointmentId)` | [`RazorpayController.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/Payments/RazorpayController.java) |
| `AdminController` | `GET /api/admin/billing`, `PUT /api/admin/billing/{id}/status`, `GET /api/admin/revenue/daily`, `GET /api/admin/revenue/monthly`, `GET /api/admin/enquries` | **Active** (Route 8 `core-service-protected`) | Billing management, revenue aggregation, enquiries (note spelling `enquries`) | [`AdminController.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/usermanagement/admin/controller/AdminController.java) |
| `AdminController` / `DoctorController` / `PatientController` / `ProfileController` | `/api/admin/doctors/**`, `/api/admin/patients`, `/api/doctor/profile`, `/api/patient/profile`, `/api/patient/doctors`, `/api/profile/**` | **Shadowed** by Routes 4 & 5 (`user-service`) | Retained in monolith codebase; Gateway routes traffic to `user-service` | [`application.yml`](../api-gateway/src/main/resources/application.yml) |
| `ChatbotController` | `POST /api/patient/chatbot/ask` | **Unmapped at Gateway** (direct `:8085` only) | Uses `RestTemplate` + Groq (`groq.model=openai/gpt-oss-120b`, `temperature=0.5`, `max_tokens=400`) | [`ChatbotController.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/chatBot/controller/ChatbotController.java) |
| `DemoController` | `GET /api/v1/demo/greeting` | **Unmapped at Gateway** (direct `:8085` only; requires auth in `core-service` `SecurityConfig`) | Legacy secured demo greeting endpoint (`"Hello from a SECURED endpoint!"`) | [`DemoController.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/shared/util/DemoController.java) |
| `TestController` | `GET /test`, `GET /oauth2/test`, `GET /debug/endpoints` | **Unmapped at Gateway** (direct `:8085` only; requires auth in `core-service` `SecurityConfig`) | Legacy diagnostic/debug endpoints (`"Backend is running!"`, OAuth2 & endpoint info) | [`TestController.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/shared/util/TestController.java) |

### 2.5 `genai-service` (`8090`)

| Router / App | HTTP Method & Path | Gateway Path (`StripPrefix=1`) | Behavior & Notes | Source |
|---|---|---|---|---|
| `symptom.py` | `POST /ai/symptom-check` | `POST /api/ai/symptom-check` (Public) | LangChain + `ChatGroq` (`openai/gpt-oss-120b`, `temperature=0.3`); returns `SymptomResponse` or `502`/`500` | [`symptom.py`](../genai-service/app/routers/symptom.py) |
| `main.py` | `GET /health` | Direct `:8090/health` (not matched by `/api/ai/**`) | Returns `{"status": "UP", "service": "genai-service", "port": 8090}` | [`main.py`](../genai-service/app/main.py) |

---

## 3. Shared MySQL Schema (`healthcaredb`) & Logical Table Ownership

All four Java data services connect to `jdbc:mysql://mysql-db:3306/healthcaredb` with `spring.jpa.hibernate.ddl-auto=update`.

| Table Name | Logical Owner | Secondary / Overlapping Mapping | Key Columns & Cross-Service Notes | Source |
|---|---|---|---|---|
| `users` | `user-service` | — | `id`, `email` (unique), `password`, `full_name`, `phone`, `role` (enum), `is_enabled`, `created_at` | [`User.java`](../user-service/src/main/java/com/healthcare/user/entity/User.java) |
| `Users` | `core-service` (`legacy-monolith`) | Case-collision risk on case-insensitive MySQL (Windows/macOS); distinct table on Linux MySQL container | `id`, `Email`, `Password`, `is_approved`, `role_id` (FK to `roles`) + audit columns | [`User.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/usermanagement/user/entity/User.java) |
| `doctors` | `user-service` | `core-service` (`Doctor.java`) maps to same `doctors` table | Column divergence: `user-service` has `department`, `qualification`, `consultation_fee`; `core-service` omits them | [`Doctor.java`](../user-service/src/main/java/com/healthcare/user/entity/Doctor.java) |
| `patients` | `user-service` | `core-service` (`Patient.java`) maps to same `patients` table | Both use `user_id` FK, but point to `users` vs `Users` respectively | [`Patient.java`](../user-service/src/main/java/com/healthcare/user/entity/Patient.java) |
| `user_password_reset_tokens` | `user-service` | — | `id`, `token`, `user_id`, `expiry_date`, `used` | [`AuthServiceImpl.java`](../user-service/src/main/java/com/healthcare/user/service/AuthServiceImpl.java) |
| `appointments` | `appointment-service` | — | Scalar `patient_id` and `doctor_id` (no JPA FKs), `appointment_date`, `appointment_time`, `reason_for_visit`, `status` | [`Appointment.java`](../appointment-service/src/main/java/com/healthcare/appointment/entity/Appointment.java) |
| `notifications` | `notification-service` | — | `id`, `sender_id`, `receiver_id`, `message`, `type` (`APPOINTMENT`/`PRESCRIPTION`/`PAYMENT`/`REGISTRATION`), `is_read`, `created_at`, `updated_at` | [`NotificationEntity.java`](../notification-service/src/main/java/com/healthcare/notification/entity/NotificationEntity.java) |
| `billing` | `core-service` | — | `id`, `Appointment Id` (`appointmentId`), `Amount`, `Billing Status` (`UNPAID`/`PAID`) + audit columns; created lazily in `makePayment` | [`Billing.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/billing/entity/Billing.java) |
| `prescription` | `core-service` | — | `id`, `appointment_Id`, `medication_details`, `dosage` + audit columns | [`Prescription.java`](../legacy-monolith/src/main/java/com/ankit/HealthCare_Backend/prescription/entity/Prescription.java) |
| `contact_us`, `roles`, `admins`, `email_otps`, `password_reset_tokens` | `core-service` | — | Monolith-owned support/seed/legacy tables | [`data.sql`](../legacy-monolith/src/main/resources/data.sql) |

---

## 4. Environment Variables Reference

| Variable | Consumed By | Default / Compose Override | Purpose & Requiredness |
|---|---|---|---|
| `JWT_SECRET` | `api-gateway`, `user-service`, `core-service` | **No default** in `application.yml`/`properties` (must be Base64-encoded HMAC key >= 256 bits) | **Required** for startup and cross-service JWT verification |
| `JWT_EXPIRATION_MS` | `core-service` (`.env` also defines `86400000`) | `86400000` (24h) | Token TTL (`user-service` hardcodes `86400000` in YAML) |
| `GROQ_API_KEY` | `genai-service`, `core-service` | Optional at boot (`genai-service` warns on startup; `core-service` Compose defaults `""`) | **Required** at runtime for `POST /api/ai/symptom-check` and chatbot |
| `GROQ_MODEL` | `genai-service` | `openai/gpt-oss-120b` (`core-service` hardcodes `openai/gpt-oss-120b` in `application.properties`) | Overrides Groq LLM model ID in `genai-service` |
| `SPRING_DATASOURCE_URL` | `user-service`, `appointment-service`, `notification-service`, `core-service` | Localhost `healthcaredb`; Compose sets `jdbc:mysql://mysql-db:3306/healthcaredb?...` | MySQL JDBC connection string |
| `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | `user-service`, `appointment-service`, `notification-service`, `core-service` | Local defaults (`root` / `NewStrongPassword` or `secretpassword`); Compose sets `root` / `secretpassword` | MySQL credentials |
| `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`, `REDIS_SSL` | `core-service` (active), `user-service` (YAML only) | `localhost`, `6379`, `""`, `false`; Compose sets `redis-cache:6379` on `core-service` | Redis connection for `core-service` OTP & JWT blacklist |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `appointment-service`, `notification-service`, `core-service` | `localhost:9092`; workspace-root `../docker-compose.yml` sets `kafka:29092` | Kafka broker bootstrap address |
| `EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE` | `notification-service`, `core-service` (`${...}` placeholder); `api-gateway`, `user-service`, `appointment-service` (relaxed env-var binding) | `http://localhost:8761/eureka/` (`${...}` default in `notification-service`/`core-service`; hardcoded YAML overridden via Spring Boot relaxed binding in the other 3 services); Compose sets `http://eureka-server:8761/eureka/` | Eureka service registry endpoint |
| `EUREKA_CLIENT_REGISTER_WITH_EUREKA`, `EUREKA_CLIENT_FETCH_REGISTRY` | `eureka-server` (relaxed env-var binding) | Hardcoded `false` in `application.yml`; Compose (`docker-compose.yml`, `HealthCare-Backend/docker-compose.yml`) explicitly sets `"false"` via relaxed binding | Keeps `eureka-server` in standalone mode without self-registration or peer fetch |
| `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD` | `notification-service`, `user-service` | `smtp.brevo.com`, `587`, `""`, `""` in `application.yml` & Compose | SMTP credentials for async email notifications & password reset (`PASSWORD_RESET_MODE=smtp`) |
| `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD` | `core-service` | **No default** in `application.properties` (Docker Compose defaults `smtp.brevo.com`, `587`, `""`, `""`) | Must be exported when running `core-service` outside Compose; SMTP credentials for legacy mail |
| `PASSWORD_RESET_MODE` | `user-service` | `log` | `"log"` logs reset token via Slf4j; any other value triggers SMTP email |
| `RAZORPAY_KEY`, `RAZORPAY_SECRET` | `core-service` | `your-razorpay-key` / `""` in Compose | Required for Razorpay order creation & HMAC signature verification |
| `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` | `user-service`, `core-service` | `""` in Compose | Required for profile picture upload/deletion |
| `CORS_ALLOWED_ORIGINS`, `FRONTEND_URL` | `core-service`, `user-service` | `http://localhost:5173,http://localhost:8080`, `http://localhost:5173` | Allowed origins & frontend redirect base URL |
| `OAUTH2_REDIRECT_URI`, `OAUTH2_CALLBACK_URI` | `core-service` | `${app.frontend.url}/oauth2/redirect`, `http://localhost:8080/login/oauth2/code/google` (`application.properties`) | Frontend redirect and Google OAuth2 callback URIs (`OAuth2Config` `@Component` currently commented out) |
| `SERVER_PORT` | `notification-service`, `core-service` (`${SERVER_PORT:...}` placeholder); `eureka-server`, `api-gateway`, `user-service`, `appointment-service` (relaxed env-var binding) | `8083` / `8085` via `${SERVER_PORT:...}`; `8761` / `8080` / `8081` / `8082` hardcoded in YAML and overridable via Spring Boot relaxed binding | Container/host listening port |
| `VITE_API_BASE_URL` | `frontend` (`HealthCare-Frontend` Docker build arg) | `http://localhost:8080` (`HealthCare-Frontend/Dockerfile` `ARG`); `docker-compose.1gb.yml` overrides to `http://129.203.90.45:8080` | Build-time API Gateway base URL baked into the Nginx-served React bundle |

---

## 5. Docker Compose Variants Comparison

| Dimension | Workspace-Root [`../docker-compose.yml`](../../docker-compose.yml) | Backend [`docker-compose.yml`](../docker-compose.yml) | Legacy [`legacy-monolith/docker-compose.yml`](../legacy-monolith/docker-compose.yml) |
|---|---|---|---|
| Services Count | **12** (full stack) | **8** (partial backend) | **3** (archived standalone monolith) |
| Kafka KRaft + `kafka-ui` | **Included** (`apache/kafka:3.7.0` on `9092`/`29092`, `kafka-ui` on `8091`) | **Omitted** | **Omitted** |
| `notification-service` (`8083`) | **Included** | **Omitted** | **Omitted** |
| `frontend` (`5173:80`) | **Included** | **Omitted** | **Omitted** |
| `api-gateway` `JWT_SECRET` | **Passed** (`JWT_SECRET: ${JWT_SECRET}`) | **Omitted** (breaks gateway startup unless added) | N/A |
| `user-service` Cloudinary env | **Passed** | **Omitted** | N/A |
| `user-service` Redis env | **Omitted** (`user-service` does not use Redis in Java code) | **Passed** (`redis-cache:6379`) | N/A |
| `mysql-db` config | `healthcaredb`, `3306:3306`, `start_period: 90s` | `healthcaredb`, `3306:3306`, `start_period: 30s` | `hospital_db`, `3307:3306`, `env_file: .env` |
| Low-memory overlay | [`../docker-compose.1gb.yml`](../../docker-compose.1gb.yml) (`SerialGC`, `kafka-ui` in `debug` profile) | None | None |
