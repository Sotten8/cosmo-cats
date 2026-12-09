# Cosmo Cats Intergalactic Marketplace

Java 21, Spring Boot 3.5, Gradle (Kotlin DSL), MapStruct.

## Run
Local tokens and an API key (see **Security**; the tokens are valid for one hour):

    ./gradlew localCredentials

The database (PostgreSQL 16) and WireMock (JWKS and the 3rd-party delivery stub on http://localhost:8089):

    docker compose up -d

The application (in PowerShell: `$env:COSMO_API_KEY_SHA256_HASHES = "<hash>"`, then `./gradlew bootRun`):

    COSMO_API_KEY_SHA256_HASHES=<hash> ./gradlew bootRun     # http://localhost:8080/api/v1/products

Without authentication (local runs only):

    ./gradlew bootRun --args='--spring.profiles.active=no-auth'

## Contract
`src/main/resources/api-specs/cosmo-cats-api.yml` (open it in https://editor.swagger.io)

All endpoints are versioned: `/api/v1/...`.

## Project structure
Dependencies point only inwards: `web -> application -> domain`; `infrastructure` implements the interfaces
(ports) declared in `domain` and `application`.

    com.cosmocats.marketplace
    |- domain            business model and rules, no framework code
    |  |- model          Product, Money, Category, Cart, Order, ...
    |  |- exception      ProductNotFoundException, OrderNotFoundException, InsufficientStockException, ...
    |  |- repository     ports: ProductRepository, CategoryRepository, OrderRepository, CosmoCatRepository
    |  `- common         PageResult
    |- application       use cases
    |  |- product        ProductService (+ ProductServiceImpl)
    |  |- category       CategoryService (+ CategoryServiceImpl)
    |  |- order          OrderService (+ OrderServiceImpl, placing an order)
    |  |- report         ReportService (+ ReportServiceImpl, most bought products)
    |  |- delivery       DeliveryEstimateService (+ DeliveryEstimateServiceImpl), DeliveryEstimator (port), DeliveryEstimate
    |  |- cosmocat       CosmoCatService (+ CosmoCatServiceImpl)
    |  |- feature        Feature, @FeatureToggle, FeatureToggleService
    |  `- exception      DeliveryServiceException, DeliveryTimeoutException, FeatureNotAvailableException
    |- infrastructure    adapters to the outside world
    |  |- persistence    JPA adapters (Jpa*Repository), entities, Spring Data interfaces, projections
    |  |- delivery       DeliveryClient (RestClient) + its settings and wire format
    |  |- cosmocat       InMemoryCosmoCatRepository
    |  `- feature        FeatureToggleConfig (flags from the config), FeatureToggleAspect
    `- web               REST API
       |- controller     ProductController, DeliveryController, ReportController, CosmoCatController
       |- dto            request / response
       |- mapper         MapStruct mappers
       |- validation     @CosmicWordCheck
       |- error          GlobalExceptionHandler (RFC 9457), ProblemDetails, FieldViolation
       `- security       filter chains, ApiKeyAuthenticationFilter, 401/403 handler, no-auth profile

## Demo data
Categories (ids are fixed so they can be used in requests):

| Category        | id                                     |
|-----------------|----------------------------------------|
| Toys            | `11111111-1111-1111-1111-111111111111` |
| Food and drinks | `22222222-2222-2222-2222-222222222222` |
| Treats          | `33333333-3333-3333-3333-333333333333` |

Prices are `price` + `currency` (3-letter code, the marketplace uses `GCR` - Galactic Credit).

## Errors
Every error is `application/problem+json`. Validation errors carry `errors[]` with `field`, a stable `code`
(`NotBlank`, `Size`, `DecimalMax`, `CosmicWordCheck`, `TypeMismatch`, `UnknownField`, ...)
and a human-readable `message`.

| Situation                                    | Status |
|----------------------------------------------|--------|
| Invalid body / parameters                    | 400    |
| No valid token or API key                    | 401    |
| Valid token, but the role is not allowed     | 403    |
| Token cannot be checked (JWKS not reachable) | 503    |
| Product or category not found                | 404    |
| Feature is turned off by its feature flag    | 404    |
| Product name already taken in its category   | 409    |
| Delivery service answered with an error      | 502    |
| Delivery service timed out                   | 504    |

## Security
The app only checks tokens, it does not issue them. Locally WireMock plays the authorization server
and serves its public keys (JWKS).

- Requests need `Authorization: Bearer <token>`. The signature, `exp`, `iss` and `aud` are checked.
- Roles come from the `roles` claim and are checked with `@PreAuthorize` in the services:

| Role    | Can                                                                |
|---------|--------------------------------------------------------------------|
| `USER`  | read products and cosmo cats, place orders, get delivery estimates |
| `ADMIN` | everything above, change products and categories, manage orders    |

- `GET /api/v1/reports/top-selling-products` is for other services: it takes an API key in `X-API-KEY`
  instead of a token. The app keeps only SHA-256 hashes of the keys (`COSMO_API_KEY_SHA256_HASHES`,
  comma-separated).

`./gradlew localCredentials` prints a `USER` token, an `ADMIN` token (valid for one hour), an API key and its
hash. The private key stays in `build/`. Example requests are in `requests.http`.

The `no-auth` profile turns security off. It is only for local runs.

## Feature flags
Flags are in `application.properties`:

    feature.cosmoCats.enabled=true
    feature.kittyProducts.enabled=false

A method marked with `@FeatureToggle(Feature.COSMO_CATS)` runs only while its flag is on, otherwise it throws
`FeatureNotAvailableException` (404). A flag that is not set counts as off. A flag can be changed for one run
with an environment variable, e.g. `FEATURE_COSMOCATS_ENABLED=false ./gradlew bootRun`
(in PowerShell: `$env:FEATURE_COSMOCATS_ENABLED = "false"`). `GET /api/v1/cosmo-cats` is behind the `cosmoCats` flag.

## Testing
All test running and coverage check:
    
    ./gradlew clean build

Integration tests running:

    ./gradlew integrationTest

## Database & tests
The app uses PostgreSQL. Liquibase creates the tables when the app starts (`src/main/resources/db/changelog`).
Start the database and the app as described in **Run** (database/user/password: `cosmocats`/`cosmo`/`cosmo`).
If port 5432 is already used by a local PostgreSQL, stop it or change the port in `docker-compose.yml`
and `application.properties`.

Tests use a real PostgreSQL in Docker (Testcontainers), so Docker must be running. The commands are in
**Testing**; the coverage report is in `build/reports/coverage/index.html`.

### Tables
    category 1 --- N product N --- 1 order_item N --- 1 orders

- `category` - the name is unique, ignoring case.
- `product` - belongs to a category; the name is unique inside its category, ignoring case; there is an index on the name.
- `orders` - `order_number` is unique and is used to find an order (Natural ID).
- `order_item` - one product in one order, with `quantity` and `unit_price`.

Why 3NF: each table holds one kind of thing and nothing is stored twice. For example, the category name
lives only in `category`. `unit_price` is the price at the moment of purchase, so a later price change does not
change old orders. The order total is not stored, it is calculated from the items.

- Ids come from database sequences. The API uses UUIDs, so internal ids are not exposed.
  Sequences step by 50 and Hibernate takes 50 ids per call (`allocationSize = 50`), so ids can have gaps.
- Listing orders loads items and their products in batches (`@BatchSize` on `OrderEntity.items` and `ProductEntity`).
- `OrderService.placeOrder` is one transaction: if one product is out of stock, nothing is saved.
- The "most bought products" report is a JPQL query with a projection. It counts only paid, shipped and delivered orders.
