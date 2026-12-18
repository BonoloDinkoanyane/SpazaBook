
# SpazaBook

## Group Members

| Name | Student Number |
|---|---|
| Bonolo Dinkoanyane | ST10443065 |
| Joradan Harding | ST10439633 |
| Tiisetso Lebeola | ST10092101 |
| Lindokuhle Makhubalo | ST10081087 |

---

A mobile credit-book and stock-management application built for South African spaza shop owners enabling them to track customer credit, record repayments, and manage inventory from their mobile device.

---

# 1. Purpose & Scope

SpazaBook solves a real problem faced by small informal retailers: manual, paper-based credit tracking is error-prone, hard to audit, and gives no visibility into cash flow

The application provides:

| Feature | Description |
|---|---|
| **Credit book** | Log credit sales against named customers with a configurable credit limit |
| **Repayments** | Record cash repayments and automatically reduce outstanding balances |
| **Ledger** | A chronological, filterable view of all credit transactions and repayments |
| **Stock management** | Add, edit, and delete inventory items with low-stock alerts |
| **Dashboard** | Real-time KPIs — total credit issued, total repaid, outstanding balance, low-stock items (with a date filter) |
| **Notifications** | In-app and system push notifications triggered automatically for overdue debts (at configurable intervals) and when inventory reaches low stock or runs out entirely. Tapping a notification routes directly to the relevant customer ledger or stock item. Includes settings to toggle alert categories. |
| **Owner profile** | Configurable shop name and preferred language |

All data is scoped per authenticated owner.

---

# 2. System Architecture

The project is split into two independently deployable units: a REST API (Node.js) and an Android client.

```text
┌─────────────────────────────────────────────────────────────┐
│                        ANDROID APP                          │
│                                                             │
│  ┌──────────┐   ┌────────────┐   ┌───────────────────────┐ │
│  │ Fragment │──▶│ ViewModel  │──▶│     Repository        │ │
│  │  (View)  │   │(StateFlow) │   │  (data/repository/)   │ │
│  └──────────┘   └────────────┘   └──────────┬────────────┘ │
│                                             │               │
│                                  ┌──────────▼────────────┐  │
│                                  │   RetrofitClient       │  │
│                                  │  + TokenInterceptor    │  │
│                                  └──────────┬────────────┘  │
└─────────────────────────────────────────────│───────────────┘
                                              │ HTTPS + Bearer token
                          ┌───────────────────▼───────────────────┐
                          │         SpazaBook REST API             │
                          │    (Express · TypeScript · Prisma)     │
                          │                                        │
                          │  requireAuth ──▶ Firebase Admin SDK    │
                          │                                        │
                          │  /api/customers   /api/stock           │
                          │  /api/dashboard   /api/profile         │
                          │  /api/ledger                           │
                          └───────────────────┬───────────────────┘
                                              │
                                      ┌───────▼───────────┐
                                      │ PostgreSQL (Azure)│
                                      │   via Prisma ORM  │
                                      └───────────────────┘
```

## Key Architectural Decisions

### Firebase Authentication for identity, not session management

The API never stores passwords or issues its own tokens. Every request must carry a Firebase ID token in the `Authorization: Bearer` header.

The `requireAuth` middleware verifies it with the Firebase Admin SDK and attaches the decoded `uid` as `req.ownerId`.

This keeps auth stateless, eliminates session storage, and lets Firebase handle token refresh on the client.

### Owner-scoped data isolation

Customer and StockItem rows both carry an `ownerId` column that is indexed.

All Prisma queries include:

```ts
where: { ownerId }
```

This ensures no data leaks between owners without any application-level row security layer.

### Derived balances, never stored

Customer outstanding balances are computed at query time by summing `CreditTransaction.amount` minus `Repayment.amount`.

This eliminates the class of bugs caused by stored totals going out of sync with their source events.

### MVVM with StateFlow on Android

Every screen is backed by a ViewModel that exposes immutable `StateFlow` state.

Fragments observe state and never mutate it directly. This makes the UI testable and separates concerns cleanly.

---

# 3. Backend — SpazaBook API

**Tech stack:** Node.js · TypeScript · Express · Prisma ORM · PostgreSQL · Firebase Admin SDK

**Deployed to:** Azure App Service

**Base URL:**  
https://spazabookapi-eag4c6hfhsdkcqaz.uaenorth-01.azurewebsites.net

## Project Structure

```text
spazabook-api/
├── prisma/
│   ├── schema.prisma          
│   └── migrations/            
└── src/
    ├── index.ts               # Express app mounts all routers
    ├── prisma.ts              # Shared Prisma client singleton
    ├── middleware/
    │   └── auth.ts            # Firebase token verification
    ├── routes/
    │   ├── customers.ts       # CRUD + credit/repayment sub-routes
    │   ├── stock.ts           
    │   ├── dashboard.ts       
    │   ├── profile.ts         
    │   └── ledger.ts          # Paginated, filterable transaction log
    └── utils/
        └── validators.ts      # validates inputted values
```

## Authentication Flow

```text
Android App                     SpazaBook API              Firebase
    │                               │                          │
    │── POST /auth (Firebase) ──────────────────────────────▶ │
    │◀─────────────────── idToken ─────────────────────────── │
    │                               │                          │
    │── GET /api/customers ────────▶│                          │
    │   Authorization: Bearer <idToken>                        │
    │                               │── verifyIdToken ────────▶│
    │                               │◀─── { uid } ─────────── │
    │                               │  req.ownerId = uid       │
    │◀──────── 200 JSON ────────────│                          │
```

---

# 4. Android Application

**Tech stack:** Kotlin · Android · Retrofit · OkHttp · Gson · Firebase Auth · Kotlin Coroutines · StateFlow

## Package Structure

```text
com.example.spazabook/
├── Auth/
│   ├── AuthRepository.kt          # Firebase sign-in / sign-out
│   ├── AuthViewModel.kt
│   ├── AuthViewModelFactory.kt
│   └── FirebaseAuthManager.kt
├── data/
│   ├── Models/                    # UI-only domain models
│   │                              # Customer, StockItem, LedgerEntry, BasketItem
│   │                              # RiskLevel + StockStatus enums
│   ├── remote/
│   │   ├── RetrofitClient.kt      # Singleton Retrofit instance + TokenInterceptor
│   │   ├── SpazaBookApi.kt        # Retrofit interface — all endpoint declarations
│   │   ├── TokenInterceptor.kt    # Injects Bearer token on every request
│   │   ├── NetworkResult.kt       # Sealed class: Success / Error / Loading
│   │   └── dto/                   # API response/request shapes (13 files)
│   └── repository/
│       ├── CustomerRepository.kt  # Wraps customer + credit + repayment API calls
│       ├── StockRepository.kt     # Wraps stock CRUD API calls
│       └── DashboardRepository.kt # Wraps dashboard API call
├── ui/
│   ├── auth/
│   │   └── LoginActivity.kt
│   ├── credit/                    # CreditBook, CustomerLedger, NewCreditSale,
│   │                              # RecordPayment, OverLimitWarn, SaleConfirmation
│   ├── home/                      # HomeFragment, AttentionAdapter, StockAdapter
│   ├── settings/
│   │   └── SettingsFragment.kt
│   ├── stock/                     # StockList, AddEditStockItem, BarcodeScanner, ReceiveStock
│   ├── utils/
│   │   └── Money.kt               # Rand formatting extension function
│   ├── viewModel/                 # 9 ViewModels + factories + observers
│   └── Models/                    # UiCustomer, UiStockItem, UiShopProfile + toUi() mappers
└── MainActivity.kt
```

## Networking Layer

```text
SpazaBookApi (interface)
    │
    ▼
RetrofitClient (singleton object)
    ├── OkHttpClient
    │   ├── TokenInterceptor    — reads current Firebase ID token,
    │   │                          adds Authorization header
    │   └── HttpLoggingInterceptor
    │                              — logs full request/response in debug builds
    │
    └── Retrofit
        ├── baseUrl → Azure App Service
        └── GsonConverterFactory
            → deserialises JSON into dto.* data classes

---

# 5. Data Models

## Database Schema 

```text
Owner
  id          String  PK         ← Firebase UID (no auto-generate, set on first login)
  shopName    String?
  language    String  default="en"
  createdAt   DateTime
  │
  ├─── Customer  (ownerId FK, indexed)
  │      id           String   PK (UUID)
  │      name         String
  │      phone        String?
  │      address      String?
  │      creditLimit  Decimal(10,2)
  │      createdAt    DateTime
  │      │
  │      ├─── CreditTransaction
  │      │      id           String  PK (UUID)
  │      │      amount       Decimal(10,2)
  │      │      description  String?
  │      │      createdAt    DateTime
  │      │
  │      └─── Repayment
  │             id        String  PK (UUID)
  │             amount    Decimal(10,2)
  │             createdAt DateTime
  │
  └─── StockItem  (ownerId FK, indexed)
         id                String  PK (UUID)
         name              String
         quantity          Int     default=0
         price             Decimal(10,2)
         category          String?
         lowStockThreshold Int     default=5
         createdAt         DateTime
```

## Android DTO Layer (`data/remote/dto/`)

| File | Maps to |
|---|---|
| `Customer.kt` | `GET /api/customers` response item |
| `CreateCustomerRequest.kt` | `POST /api/customers` body |
| `CreditTransaction.kt` | `POST /api/customers/{id}/credit` response |
| `LogCreditRequest.kt` | `POST /api/customers/{id}/credit` body |
| `Repayment.kt` | `POST /api/customers/{id}/repayments` response |
| `LogRepaymentRequest.kt` | `POST /api/customers/{id}/repayments` body |
| `StockItem.kt` | Stock CRUD request/response |
| `DashboardResponse.kt` | `GET /api/dashboard` response |
| `OwnerProfile.kt` | `GET/PUT /api/profile` response |
| `UpdateProfileRequest.kt` | `PUT /api/profile` body |
| `LedgerEntry.kt` | Single entry in the ledger response |
| `LedgerCustomer.kt` | Nested `{ id, name }` customer summary on each entry |
| `LedgerResponse.kt` | Paginated envelope from `GET /api/ledger` |

---

# 6. API Endpoint Reference

All endpoints require:

```http
Authorization: Bearer <Firebase ID Token>
```

## Customers

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/customers` | List all customers with computed balance |
| `GET` | `/api/customers/:id` | Get a single customer |
| `POST` | `/api/customers` | Create a customer |
| `PUT` | `/api/customers/:id` | Update a customer |
| `DELETE` | `/api/customers/:id` | Delete a customer |
| `POST` | `/api/customers/:id/credit` | Log a credit transaction |
| `POST` | `/api/customers/:id/repayments` | Record a repayment |

## Stock

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/stock` | List all stock items |
| `POST` | `/api/stock` | Create a stock item |
| `PUT` | `/api/stock/:id` | Update a stock item |
| `DELETE` | `/api/stock/:id` | Delete a stock item |

## Dashboard

| Method | Path | Query params | Description |
|---|---|---|---|
| `GET` | `/api/dashboard` | `period=day\|week\|month` | KPI summary (credit issued, repaid, outstanding, low stock) |

## Profile

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/profile` | Fetch (or lazily create) the owner's profile |
| `PUT` | `/api/profile` | Update `shopName` (required) and/or `language` (optional) |

## Ledger

| Method | Path | Query params | Description |
|---|---|---|---|
| `GET` | `/api/ledger` | `period`, `type=credit\|repayment`, `page`, `limit` | Paginated, merged transaction log across all customers |

### Ledger Response Envelope

```json
{
  "page": 1,
  "limit": 50,
  "total": 124,
  "pages": 3,
  "entries": [
    {
      "id": "uuid",
      "type": "credit",
      "customerId": "uuid",
      "customer": {
        "id": "uuid",
        "name": "Bheki Ndlovu"
      },
      "amount": 286.00,
      "description": "Bread, milk, Joko 100s",
      "createdAt": "2026-08-03T08:14:00Z"
    }
  ]
}
```

---

# 7. Version Control Strategy

## Branching Model

The project uses a feature-branch workflow with `main` as the protected integration branch.

## Branches

| Branch | Purpose |
|---|---|
| `main` | Protected. Receives merges via pull requests only. Auto-deploys the API to Azure on push. |
| `kotlin-api-integration` | Android networking layer |
| `backend-viewModels` | Android MVVM layer |
| `backend-Repositories` | Server-side route and repository implementation |
| `feature/lindo-credit-stock` | Credit book and stock UI feature work |
| `login` | Firebase authentication screens |

## Pull Request Conventions

Every feature branch targets `main` via a PR.

Merge conflicts are resolved locally before requesting review.

---

# 8. GitHub Actions — CI/CD Automation

## Workflow: Deploy SpazaBook API to Azure

**File:** `.github/workflows/deploy-api.yml`

```yaml
name: Deploy SpazaBook API to Azure

on:
  push:
    branches: [main]
    paths: ['spazabook-api/**']   # Only triggers when API files change
  workflow_dispatch:               # Allows manual trigger from GitHub UI

jobs:
  deploy:
    runs-on: ubuntu-latest

    steps:
      - uses: actions/checkout@v4

      - uses: azure/webapps-deploy@v3
        with:
          app-name: SpazaBookAPI
          publish-profile: ${{ secrets.AZURE_WEBAPP_PUBLISH_PROFILE }}
          package: spazabook-api
```
