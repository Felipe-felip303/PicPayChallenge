---
name: external-service-integration
description: Use whenever implementing or modifying the AuthorizationClient or NotificationClient in PicPay Simplificado. These two external calls have opposite failure-handling requirements — mixing them up breaks the transfer flow.
---

# External Service Integration

## The two services are NOT symmetric

| | Authorizer (`GET .../authorize`) | Notifier (`POST .../notify`) |
|---|---|---|
| When it's called | Before the transfer is committed | After the transfer is committed |
| If it fails or is slow | The transfer **must not** proceed — treat as denied | The transfer has **already succeeded** — must not be undone |
| Failure handling | Blocking, propagate as a domain exception (e.g. `UnauthorizedTransferException`) | Log and move on (optionally retry/queue); never throw back into the transaction |

## Guidance

- Define both as interfaces (`AuthorizationClient`, `NotificationClient`) so they're easy to mock in tests and easy to swap implementations later (e.g. adding retries or a circuit breaker to the notifier without touching the transfer flow).
- Set explicit timeouts on both HTTP calls — an unstable mock service should not be able to hang the whole request indefinitely.
- Because the notifier is explicitly documented as "eventually unstable", don't call it inside the same `@Transactional` boundary as the money movement — call it after the transaction has committed, so a notifier failure can never trigger a rollback of a real, already-persisted transfer.
- Wrap notifier failures in a `try/catch` at the call site (or handle them inside the client implementation) and log a `warn`, not an `error` — this is an expected, tolerated failure mode per the spec, not a bug.

## When to use

Invoke this skill when implementing or modifying `AuthorizationClient`, `NotificationClient`, their Spring configuration (`RestTemplateConfig`/`WebClientConfig`), or the point in `TransferService` where either is called.
