---
name: transfer-business-rules
description: Use whenever implementing or changing the money-transfer flow in PicPay Simplificado (balance validation, merchant restriction, authorization check, transactional rollback). Skip for unrelated changes (e.g. controller wiring, logging format).
---

# Transfer Business Rules

## When to use

Invoke this skill when touching `TransferService`, the transfer validation chain, or anything that decides whether a transfer is allowed to happen.

## Rules to enforce, in order

1. **Payer and payee must exist.** Reject with a clear domain exception if either lookup fails — don't let a `NullPointerException` leak out.
2. **Payer must not be a merchant.** Merchants can only receive money, never send it. This check should happen before the balance check (cheaper, and it's a hard business rule, not a resource constraint).
3. **Payer must have sufficient balance.** Check this before calling the external authorizer — no point paying the latency/failure cost of an external call for a transfer that can't happen anyway.
4. **External authorization is mandatory and blocking.** The transfer cannot proceed unless the authorizer approves it. If the authorizer call fails or times out, treat it as "not authorized" — don't default to allowing the transfer.
5. **The debit + credit + persistence must be one atomic transaction.** Use `@Transactional` around the operation that debits the payer's wallet and credits the payee's wallet. Any exception inside that boundary must roll back both sides — money should never end up debited from one wallet without being credited to the other.
6. **Notification happens after the transaction commits, and its failure must not roll anything back.** See the `external-service-integration` skill for how to isolate that call.

## Testing this logic

Write one unit test per rule violation (merchant-as-payer, insufficient balance, authorizer denial, payer/payee not found) plus the happy path. Assert not just the exception/status but that no partial state was persisted (e.g. payer's balance is unchanged after a rejected transfer).
