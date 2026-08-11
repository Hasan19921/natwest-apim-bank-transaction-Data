# Banking Transaction Processor

Java 21 implementation of the NatWest Banking Transaction Processor kata.

The kata asks for unique accounts, deposits, withdrawals, transfers, validation against invalid amounts and overdrafts, timestamped per-account ledgers, and APIs for balances and transaction history. The solution intentionally favors simple, readable code and an in-memory implementation for the timeboxed exercise.

## Development approach

This repository is built test-first. Each behavior is introduced with tests before its production implementation, followed by small refactors and integration work. The Git history is intentionally incremental so the evolution of the solution is visible.

## Run

```bash
./scripts/run-tests.sh
```

The script compiles the application and test sources with the installed JDK and executes the complete test suite without requiring Maven at runtime.

## API

- `POST /accounts`
- `GET /accounts/{id}/balance`
- `POST /accounts/{id}/deposit`
- `POST /accounts/{id}/withdraw`
- `POST /transfers`
- `GET /accounts/{id}/transactions`

## Trade-offs

The kata uses in-memory storage and a lightweight JDK HTTP server to keep the implementation small and dependency-free. A production system would normally use a transactional database, stronger concurrency controls, authentication, structured observability, and a mature JSON/HTTP framework.

## Example requests

Create an account:

```text
POST /accounts
{"id":"A-100","openingBalance":"100.00"}
```

Deposit and withdraw:

```text
POST /accounts/A-100/deposit
{"amount":"25.00"}

POST /accounts/A-100/withdraw
{"amount":"10.00"}
```

Transfer:

```text
POST /transfers
{"fromId":"A-100","toId":"A-200","amount":"20.00"}
```

The transaction history response contains transaction id, type, amount, related account and UTC timestamp.
