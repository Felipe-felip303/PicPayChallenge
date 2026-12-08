# AGENTS.md - PicPay Simplificado

This file contains project-specific instructions for GitHub Copilot CLI. Global engineering
conventions are provided separately by the user's Copilot instructions.

## Project Overview

A simplified payment platform. Users can deposit money and transfer it to other users. There are two user types — **common** users and **merchants** — both have a wallet. Merchants can only *receive* transfers, never send.

**Assumption (confirm if wrong):** since this challenge has no legacy constraint, I'm assuming a modern stack — Java 17 + Spring Boot 3.x — instead of reusing the Java 8 / Spring Boot 2.7 pinned versions from the previous project. Adjust below if you want to stick to Java 8.

**Tech Stack:**
- Java 17
- Spring Boot 3.x (Web, Data JPA, Validation)
- H2 (dev/test) — swap for PostgreSQL if you want it closer to production
- JUnit 5 + Mockito
- Maven
- Docker (listed as a differential in the challenge — worth doing)

## Available Skills

Before starting a task, check `.github/skills/` for a matching project skill. Load the applicable
skill before implementing work governed by it.

- **transfer-business-rules** — use whenever implementing or changing the transfer flow (balance check, merchant restriction, authorization, transaction rollback).
- **external-service-integration** — use whenever touching the authorizer or notifier HTTP clients — they have opposite failure-handling requirements.

## Package Structure (proposed)

```
com.estudos.felipe.desafio
  ├── controller/       # TransferController
  ├── domain/           # User, Wallet, Transfer, UserType (enum: COMMON, MERCHANT)
  ├── dto/              # TransferRequest, TransferResponse, ErrorResponse
  ├── repository/       # UserRepository, WalletRepository, TransferRepository (Spring Data JPA)
  ├── service/          # TransferService, UserService, WalletService
  ├── client/           # AuthorizationClient, NotificationClient interfaces + impls
  ├── exception/        # InsufficientBalanceException, MerchantCannotTransferException, UnauthorizedTransferException, UserNotFoundException
  └── config/           # RestTemplateConfig / WebClientConfig
```

## REST API Style

- Fixed contract from the challenge — do not change the request/response shape:
  ```
  POST /transfer
  Content-Type: application/json

  { "value": 100.0, "payer": 4, "payee": 15 }
  ```
- Use `ResponseEntity<?>` with proper HTTP status codes.
- `422 Unprocessable Entity` (or `400`) for business rule violations (insufficient balance, merchant sending money).
- `403 Forbidden` when the external authorizer denies the transfer.
- `404 Not Found` for unknown payer/payee.
- `500 Internal Server Error` for unexpected errors.
- Custom `RuntimeException` subclasses per domain exception, mapped via `@ControllerAdvice`.

## Testing

- Use `@ExtendWith(MockitoExtension.class)` for unit tests.
- Mock `AuthorizationClient` / `NotificationClient` — never call the real mock endpoints in unit tests.
- Cover: successful transfer, merchant-as-payer rejection, insufficient balance, authorizer denial, notifier failure (must not roll back the transfer).
- Consider `@SpringBootTest` + Testcontainers or an embedded DB for a couple of integration tests around the full `/transfer` flow.

## Hard Constraints (from the challenge)

- CPF/CNPJ and email must be unique per user.
- Merchants can only receive transfers, never send.
- Validate payer balance before transferring.
- Call the external authorizer (`GET https://util.devi.tools/api/v2/authorize`) before finalizing — if it denies, the transfer must not go through.
- The transfer must be transactional: any inconsistency rolls back and the money returns to the payer's wallet.
- Send a notification (`POST https://util.devi.tools/api/v1/notify`) after a successful transfer. This external service can be unstable — its failure must **not** break or roll back an already-completed transfer.
- User signup/login flow and frontend are explicitly out of scope for evaluation.
