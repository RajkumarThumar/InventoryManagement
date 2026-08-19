# Inventory / Stock Manager

A small full-stack app for managing **Products** and their **Stock Movements**,
computing current stock from the movement ledger, and flagging products that
have fallen below their reorder level.

- **Backend:** Java 21, Spring Boot, Spring Data JPA, PostgreSQL (Supabase), Bean Validation
- **Frontend:** React 18 + Vite (no extra UI framework — plain fetch + CSS)

```
inventory-stock-manager/
├── backend/    Spring Boot API
└── frontend/   React app
```

## Data model

**Product** — `id, name, sku (unique), category, reorderLevel, createdAt, updatedAt`

**StockMovement** — `id, type (IN|OUT), quantity, date, product (FK), createdAt`

Current stock is **not stored** on Product — it's derived on every read as
`sum(IN quantities) - sum(OUT quantities)` from that product's movements, so it
can never drift out of sync with the ledger. A product is flagged
`belowReorderLevel: true` whenever that computed stock is less than
`reorderLevel`. As a related edge case, an `OUT` movement is rejected with a
`400` if it would take stock negative.

## Prerequisites

- Java 21 + Maven
- Node.js 18+
- A reachable Postgres database (a Supabase project is already set up per your
  `application.properties`)

## Running the backend

The datasource is read from environment variables (falling back to the values
you already had) so the real password never has to live in git history:

```bash
cd backend
export DB_URL="jdbc:postgresql://db.jfdvbvamfvvhvuogzdna.supabase.co:5432/postgres"
export DB_USERNAME="postgres"
export DB_PASSWORD="your-actual-password"
./mvnw spring-boot:run
```

(On Windows use `mvnw.cmd`, or just run it from your IDE with those env vars
set / paste your real values directly into `application.properties` if you
prefer — just don't commit real credentials.)

The API comes up on `http://localhost:8080`. `spring.jpa.hibernate.ddl-auto=update`
will create the `products` and `stock_movements` tables in your Supabase
database automatically on first run.

**Optional write-protection (stretch goal):** set `APP_API_KEY=some-secret`
before starting the backend to require an `X-API-KEY` header on every
POST/PUT/PATCH/DELETE under `/api/**`. Leave it unset and writes stay open —
handy for the demo/walkthrough.

**Docker (backend, alternative):**
```bash
cd backend
docker build -t inventory-backend .
docker run -p 8080:8080 -e DB_URL=... -e DB_USERNAME=... -e DB_PASSWORD=... inventory-backend
```

### Running backend tests

```bash
cd backend
./mvnw test
```

Covers the two pieces of core business logic: stock computation
(`sum(IN) - sum(OUT)`, empty-ledger case) and the OUT-cannot-exceed-stock
guard (blocked, allowed, unaffected IN case, unknown product).

## Running the frontend

```bash
cd frontend
npm install
cp .env.example .env   # defaults already point at http://localhost:8080/api
npm run dev
```

Open `http://localhost:5173`. If you turned on `APP_API_KEY` on the backend,
also set `VITE_API_KEY` in `frontend/.env` to the same value.

## API overview

| Method | Path | Description |
|---|---|---|
| POST | `/api/products` | Create a product |
| GET | `/api/products?search=&category=&page=&size=&sortBy=&sortDir=` | Paginated/filterable product list, each with `currentStock` + `belowReorderLevel` |
| GET | `/api/products/{id}` | Get one product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product (cascades its movements) |
| GET | `/api/products/{id}/movements?type=&page=&size=` | Paginated movements for a product — the required listing view |
| POST | `/api/movements` | Create a movement (`{ type, quantity, date, productId }`) |
| GET | `/api/movements/{id}` | Get one movement |
| PUT | `/api/movements/{id}` | Update a movement |
| DELETE | `/api/movements/{id}` | Delete a movement |

## Error handling

A single `GlobalExceptionHandler` maps everything to a consistent JSON body
(`timestamp, status, error, message, path, fieldErrors?`):

- **400** — Bean Validation failures (missing/invalid fields, with a
  `fieldErrors` map), malformed JSON, bad query params, the OUT-exceeds-stock
  edge case
- **404** — unknown product/movement id
- **409** — duplicate SKU
- **500** — anything unexpected

## Notes on this submission

- Commit incrementally as you build on top of this (e.g. "add Product entity
  + repository", "add Product CRUD endpoints", "add StockMovement + edge
  case", "add pagination/filtering", "add React product list", "add
  movements view", "add tests + README") rather than one final dump — that's
  part of what's being evaluated.
- Rotate the Supabase database password before pushing, since it was shared
  in plaintext earlier and may already be sitting in `application.properties`
  history — the version in this project reads it from an environment
  variable instead so a fresh password never needs to touch git.
