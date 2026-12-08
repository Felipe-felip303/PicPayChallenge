# PicPay Simplificado — Task List

## Goal
Deliver a REST API for money transfers using the fixed `POST /transfer` contract. Transfers must enforce user and balance rules, authorize before committing, and notify only after success; signup/login and frontend are out of scope.

## Hard requirements
- CPF/CNPJ and email are unique; COMMON and MERCHANT users each have a wallet.
- Merchants may receive transfers but cannot send; validate payer balance before transfer.
- Authorization (`GET /api/v2/authorize`) must approve before the transfer completes.
- Debit and credit are atomic; notification (`POST /api/v1/notify`) failure cannot undo a completed transfer.
- Keep the request fields `value`, `payer`, and `payee` and expose a RESTful `POST /transfer`.

## Ordered tasks

- [x] TASK-1: Establish domain and persistence
  - Depends on: none
  - Skill: none
  - Done when: Java 17/Spring Boot 3 entities, repositories, unique CPF/CNPJ and email constraints, wallet balances, and domain exceptions are in place.

- [x] TASK-2: Implement core transfer rules
  - Depends on: TASK-1
  - Skill: transfer-business-rules
  - Done when: missing users, merchant payers, and insufficient balances are rejected; an allowed transfer debits and credits wallets in one transaction.

- [x] TASK-3: Implement external service clients
  - Depends on: TASK-1
  - Skill: external-service-integration
  - Done when: authorization and notification clients use the specified GET/POST services with timeouts; authorization fails closed and notification errors are logged without propagating.

- [x] TASK-4: Integrate authorization and post-commit notification
  - Depends on: TASK-2, TASK-3
  - Skill: transfer-business-rules, external-service-integration
  - Done when: authorization denial aborts and rolls back the transfer; notification runs only after commit and cannot roll it back.

- [x] TASK-5: Expose the transfer REST API
  - Depends on: TASK-4
  - Skill: none
  - Done when: validated DTOs preserve `{ "value": 100.0, "payer": 4, "payee": 15 }`; `POST /transfer` maps success and domain/validation failures to documented HTTP statuses.

- [x] TASK-6: Complete transfer and API tests
  - Depends on: TASK-4, TASK-5
  - Skill: transfer-business-rules, external-service-integration
  - Done when: unit and integration tests cover success, each rejection, authorization failure, notifier failure, HTTP mappings, and absence of partial updates.

- [x] TASK-7: Add development seed data
  - Depends on: TASK-1
  - Skill: none
  - Done when: startup provides a known COMMON payer and MERCHANT payee with wallets, without duplicating seed records.

## Differentials / nice-to-haves

- [x] TASK-8: Add Docker support
  - Depends on: TASK-6
  - Skill: none
  - Done when: the image builds and the application starts with documented configuration.

- [x] TASK-9: Document and automate project checks
  - Depends on: TASK-6
  - Skill: none
  - Done when: README explains how to run and test the API, and CI runs the test suite.
