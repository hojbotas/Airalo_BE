# Airalo Partner API – Backend Test Suite

## 1. Overview

This project contains **backend integration tests** for the **Airalo Partner REST API**, implemented in **Java**, **JUnit 5**, and **REST-assured**.

The current test suite focuses on two core flows:

1. **Request Access Token**  
   `POST /v2/token` using the **client credentials grant**.
2. **Submit Order & Verify eSIMs**  
   - `POST /v2/orders` – submit an order for multiple eSIMs.  
   - `GET /v2/sims/{sim_iccid}` – fetch and validate each eSIM created by the order.

All configuration (base URL, package ID, quantity, etc.) is driven by a **properties file** with **environment-variable overrides**, so you can run the same code against Sandbox or Production without recompiling.

---

## 2. Project Structure

```text
src
└── test
    ├── java
    │   └── com
    │       └── airalo
    │           └── partner
    │               ├── api
    │               │   ├── AiraloEndpoints.java
    │               │   └── AiraloPartnerApiClient.java
    │               ├── config
    │               │   └── TestConfig.java
    │               ├── http
    │               │   └── RestAssuredClient.java
    │               ├── model
    │               │   ├── EsimSummary.java
    │               │   ├── OrderSummary.java
    │               │   └── SubmitOrderRequest.java
    │               └── tests
    │                   └── SubmitOrderAndFetchEsimsTest.java
    └── resources
        └── airalo-test.properties
```

- **`config`** – centralised test configuration and property loading.
- **`http`** – a very small wrapper over REST-assured so the rest of the code does not depend on its DSL.
- **`api`** – high-level API client for the Partner API endpoints under test.
- **`model`** – minimal domain objects tailored to the test assertions.
- **`tests`** – JUnit 5 tests.
- **`airalo-test.properties`** – default configuration for the test scenario.

---

## 3. Setup

### 3.1. Prerequisites

- Java **17** or higher.
- Maven **3.8+**.
- Network access to **https://partners-api.airalo.com**.

### 3.2. Configuration

All configurable values live in:

```text
src/test/resources/airalo-test.properties
```

Example (default) content:

```properties
airalo.baseUrl=https://partners-api.airalo.com

airalo.clientId=92d73dd36ed012dbd5f59220076d845a
airalo.clientSecret=DDpoEo76i3S0kH7xOYwLiAqZ0yxCs1N6352wLoSD

airalo.test.packageId=moshi-moshi-7days-1gb
airalo.test.quantity=6
airalo.test.include=order,order.status,order.user,share
```

At runtime, **environment variables override** these properties if set:

- `AIRALO_BASE_URL`  → `airalo.baseUrl`
- `AIRALO_CLIENT_ID` → `airalo.clientId`
- `AIRALO_CLIENT_SECRET` → `airalo.clientSecret`

This lets you, for example, run locally with the defaults, then point CI at a different environment by injecting environment variables.

> **Note:** The client ID and secret in the sample properties are the ones provided for this exercise. In a real project, secrets should not be committed and should come from a secure store.

---

## 4. Running the Tests

### 4.1. Run all tests with Maven

From the project root:

```bash
mvn test
```

### 4.2. Run only the integration test

```bash
mvn test -Dtest=SubmitOrderAndFetchEsimsTest
```

### 4.3. Running with custom configuration

Example: run against a different base URL and credentials:

```bash
AIRALO_BASE_URL=https://partners-api.airalo.com \
AIRALO_CLIENT_ID=your-client-id \
AIRALO_CLIENT_SECRET=your-client-secret \
mvn test -Dtest=SubmitOrderAndFetchEsimsTest
```
### 4.5. Generating test report

To generate an HTML report, run:

```bash
mvn test surefire-report:report
open target/site/surefire-report.html
```
---

## 5. Reporting

### 5.1. Maven Surefire XML reports

By default, Maven Surefire produces JUnit‑style XML reports under:

```text
target/surefire-reports/
```

These files can be consumed by most CI systems (Jenkins, GitLab, GitHub Actions, Azure DevOps, etc.) to display test results and trends.

### 5.2. HTML report with Maven Surefire Report Plugin (optional)

To generate an HTML summary locally, you can add the following plugin to your `pom.xml`:

```xml
<build>
  <plugins>
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-surefire-report-plugin</artifactId>
      <version>3.2.5</version>
    </plugin>
  </plugins>
</build>
```

Then run:

```bash
mvn test surefire-report:report
```

The HTML report will be available at:

```text
target/site/surefire-report.html
```

---

## 6. Approach and Design

### 6.1. Overall approach

The implementation follows a few guiding principles:

- **Separation of concerns**
  - HTTP details are contained in `RestAssuredClient`.
  - JSON structure and endpoint specifics are encapsulated in `AiraloPartnerApiClient`.
  - Tests focus on **behaviour and assertions**, not HTTP wiring.
- **Configuration, not constants**
  - Values that might change (base URL, package ID, quantity, include params, credentials) live in `airalo-test.properties` and can be overridden via environment variables.
- **Readable assertions**
  - Assertions use **AssertJ**, which produces descriptive failure messages and encourages fluent, readable checks.

### 6.2. Test case 1 – Request Access Token

**File:** `AiraloPartnerApiClient#getAccessToken()`  
**Endpoint:** `POST /v2/token`

**Implementation details:**

- Uses `RestAssuredClient.postMultipart` to send `multipart/form-data` with:
  - `client_id`
  - `client_secret`
  - `grant_type=client_credentials`
- Expects a `200 OK` response.
- Extracts the token from `data.access_token`.
- Throws a descriptive `IllegalStateException` if:
  - The status is not `200`.
  - `data.access_token` is missing or empty.

**Why this design:**

- The token logic is kept in a single method so the test code does not repeat the grant details.
- Fail-fast behaviour with clear exception messages makes debugging misconfiguration easier.

### 6.3. Test case 2 – Submit Order & Verify eSIMs

**Test file:** `SubmitOrderAndFetchEsimsTest`  
**API client methods:**  
- `AiraloPartnerApiClient#submitOrder(...)`  
- `AiraloPartnerApiClient#getEsim(...)`

#### 6.3.1. Submit order (`POST /v2/orders`)

**Flow:**

1. The test builds a `SubmitOrderRequest` using:
   - `packageId` and `quantity` from `TestConfig`.
   - A random description to make the order easy to recognise.
2. `submitOrder(...)` converts this into multipart form fields:
   - `quantity` (as string, as per docs)
   - `package_id`
   - `type` = `"sim"`
   - `description` (optional)
3. The method checks that the response status code is `200`.
4. It then parses:
   - `data.id` → `orderId`
   - `data.package_id` → `packageId`
   - `data.quantity` → `quantity`
   - `data.sims[*].iccid` → list of ICCIDs
5. These values are wrapped into an `OrderSummary`, which is returned to the test.

**Assertions in the test:**

- `orderId` is present and non-empty.
- `packageId` in the response matches the configured `packageId`.
- `quantity` in the response equals the configured `quantity`.
- There are exactly `quantity` ICCIDs, and each ICCID is non-blank.

#### 6.3.2. Get eSIM (`GET /v2/sims/{sim_iccid}`)

**Flow:**

For each ICCID from the order:

1. The test calls `getEsim(accessToken, iccid)`.
2. The client sends a GET request to `/v2/sims/{iccid}` with:
   - Header `Authorization: Bearer <token>`
   - Query parameter `include` taken from `TestConfig` (by default: `order,order.status,order.user,share`).
3. The method checks that the status code is `200`.
4. It parses the response:
   - `data.iccid`
   - `data.simable.package_id`
   - `data.qrcode_url`
5. These are returned as an `EsimSummary`.

**Assertions in the test:**

- `data.iccid` matches the ICCID used in the request.
- `data.simable.package_id` matches the package originally ordered.
- `data.qrcode_url` is present and non-blank.

### 6.4. Error handling

- The API client is intentionally strict: any unexpected HTTP status results in an `IllegalStateException` that includes both the status and body.
- Missing or malformed fields in the response also trigger clear exceptions.
- This keeps the test logic straightforward; if a test fails, the stack trace and message should lead directly to the cause.

---

## 7. Extending the Suite

To add more endpoints or test cases:

1. **Add new methods** to `AiraloPartnerApiClient` that wrap the new endpoints.
2. **Create small models** in `com.airalo.partner.model` for any additional response data you need to assert on.
3. **Add tests** under `com.airalo.partner.tests` that call the new client methods and assert on the returned models.
4. If a test needs different default data (e.g. a different `package_id` or additional flags), add properties to `airalo-test.properties` rather than hard-coding values.

This approach keeps the suite maintainable as coverage grows.
