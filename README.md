# Communication Service

This Spring Boot service manages chats and video calls in Recruiter App. It runs on port `8084` by default.

## What it does

- Provides chat lists, message history, and call endpoints under `/api/v1/chats` and `/api/v1/call`.
- Provides a STOMP WebSocket endpoint at `/ws` for real-time chat and video signaling.
- Creates a chat when it receives a Kafka chat-creation event, then publishes a result event for the recruiting service.
- Publishes notification events to Kafka.

Chat WebSocket messages use a RabbitMQ STOMP relay; video signaling uses Spring's simple broker. Kafka handles service events, not the live chat transport.

## Dependencies

Java 21, PostgreSQL, RabbitMQ, Kafka, Schema Registry, Keycloak, and Consul. This service also uses the `recruiter-event-contract` Maven library for Kafka events. Install that library locally before building this service if it is not available from a Maven repository.

## Run locally

Start the required infrastructure, then run:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

For macOS or Linux, use `./mvnw` instead of `.\mvnw.cmd`.

Shared settings are in [application.yml](src/main/resources/application.yml). Connection settings are in [application-local.yml](src/main/resources/application-local.yml); [application-dev.yml](src/main/resources/application-dev.yml) uses environment variables for deployment.
