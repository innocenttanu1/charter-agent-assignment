# Customer Rewards API

Spring Boot REST API for calculating retailer reward points from customer transactions.

## Requirement Summary

A customer earns:

- 2 points for every whole dollar spent over $100 in a transaction.
- 1 point for every whole dollar spent over $50 up to $100 in a transaction.
- Example: `$120 = (20 * 2) + (50 * 1) = 90 points`.

The API calculates reward points per customer, per month, and as a total for a configurable reporting period. Months are derived from transaction dates and are not hard coded. The default reporting period is three months and can be changed with `rewards.default-months`.

## Technology Stack

- Java 17
- Spring Boot 3.3.2
- Spring Web
- Spring Data JPA
- H2 in-memory database
- Maven
- JUnit 5 and MockMvc

## Project Structure

```text
src/main/java/com/charter/assignment/rewards
  controller      REST API endpoints
  dto             API response records
  entity          JPA entities
  exception       Custom exceptions and REST error handling
  repository      Spring Data JPA repositories
  service         Reward calculation and summary logic
  util            Reward point calculation helper

src/main/resources
  schema.sql      H2 table definitions
  data.sql        Sample customers and transactions

src/test/java
  controller      REST integration tests
  service         Reward calculator and service tests
```

## Running the Application
```

The application starts on port `8080`.

H2 console:

```text
http://localhost:8080/h2-console
```

Use these H2 settings:

```text
JDBC URL: jdbc:h2:mem:rewardsdb
User Name: sa
Password:
```

## REST Endpoints

### Get Rewards for All Customers

Uses the configured default month period. The application anchors the period to the latest transaction month in the database.

```http
GET /api/rewards/allCustomer
```

Example:

```bash
curl "http://localhost:8080/api/rewards/allCustomer"
```
Response:

```json
[
  {
    "customerId": 1,
    "customerName": "John Doe",
    "monthlyRewards": [
      {
        "month": "2024-03",
        "points": 90
      },
      {
        "month": "2024-02",
        "points": 50
      }
    ],
    "totalPoints": 140
  },
  {
    "customerId": 2,
    "customerName": "Jane Smith",
    "monthlyRewards": [
      {
        "month": "2024-03",
        "points": 30
      }
    ],
    "totalPoints": 30
  }
]
```

### Get Rewards for One Customer

```http
GET /api/rewards/{customerId}
```

Example:

```bash
curl "http://localhost:8080/api/rewards/1"
```
Response:   

```json
{
  "customerId": 1,
  "customerName": "Asha Patel",
  "monthlyRewards": [
    {
      "month": "March",
      "points": 115
    },
    {
      "month": "April",
      "points": 250
    },
    {
      "month": "May",
      "points": 60
    }
  ],
  "totalPoints": 425
}
```


## Sample Data

Sample data is loaded from:

```text
src/main/resources/data.sql
```

The data includes ten customers with multiple transactions across March, April, and May 2026. It also includes edge cases such as purchases below `$50`, exactly `$50`, exactly `$100`, decimal amounts, and amounts over `$100`.

## Reward Calculation Details

The implementation floors decimal purchases to whole dollars before calculating points. For example, `$75.50` is calculated as `$75`, earning `25` points.

The service groups points by `YearMonth` from the actual transaction date, sorts those months chronologically, and returns readable month names such as `March`, `April`, and `May`.

When no `months` value is supplied, the service uses `rewards.default-months=3` and calculates the inclusive period ending with the latest transaction month.

## Validation and Error Handling

The API returns:

- `400 Bad Request` when `months` is less than `1`.
- `400 Bad Request` when query parameters are malformed.
- `404 Not Found` when a requested customer does not exist.

Errors use a consistent JSON response with timestamp, status, error, message, and path.

## Testing


Test coverage includes:

- Reward calculation boundary cases.
- Multiple customers with multiple transactions.
- Monthly and total reward summaries.
- Invalid date range scenarios.
- Missing customer scenarios.
- REST endpoint integration tests.

