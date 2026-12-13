# Digital Wallet

A minimal full-stack Digital Wallet application built with **Spring Boot 3 (Java 17)**, **PostgreSQL 16**, **Apache Kafka (KRaft)**, and a **React 19 + Redux Toolkit** frontend (`../digital-wallet-ui`).

## Features

- **Stateless JWT Authentication**: `POST /api/auth/register` (creates user + ₹0 wallet) and `POST /api/auth/login` with BCrypt password hashing and `REGULAR` / `PRO` roles.
- **Payment Strategy & Factory**: Clean `PaymentStrategy` + `PaymentStrategyFactory` supporting `CARD`, `UPI`, and `BANK`.
- **Transactional Wallet APIs** (`BigDecimal` precision + `@Transactional`):
  - `GET /api/wallet` — Current balance, role, and transaction history.
  - `POST /api/wallet/add-money` — Top up wallet via `CARD`, `UPI`, or `BANK`.
  - `POST /api/wallet/transfer` — P2P transfer by recipient email + publishes event to Kafka.
  - `POST /api/wallet/withdraw` — Bank withdrawal with 24-hour JPQL limit check (`REGULAR`: max ₹20,000/24h, `1%` fee; `PRO`: unlimited, `0.75%` fee).
- **Async Kafka Cashback Rewards**: `RewardProducer` publishes `TransferEvent` to `wallet-rewards` (3 partitions), and `RewardConsumer` credits a random ₹5–₹50 `REWARD` transaction.

## Quick Start

### 1. Start PostgreSQL & Kafka
```bash
docker compose up -d
```

### 2. Run the Spring Boot Backend (`http://localhost:8080`)
```bash
./mvnw spring-boot:run
```
*(On Windows PowerShell: `.\mvnw.cmd spring-boot:run`)*

### 3. Run the React Frontend (`http://localhost:5173`)
```bash
cd ../digital-wallet-ui
npm install
npm run dev
```
