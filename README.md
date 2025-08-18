# Bet App

A Spring Boot application for managing sports betting events and bet slips.
This project provides REST APIs for creating events, managing odds, placing bets.

## Features
### Event Management
- User can create new sports events with teams, odds, and match start time.
- Prevents duplicate events with the same teams and date.
- Odds are validated using annotations (e.g., @DecimalMin, @Min).
- User can view the betting odds changing every second.

### Bet Slip Management
- Customers can create bet slips by selecting one or more events.
- Each bet slip includes amount and event selections.


## Tech Stack
- Spring Boot 3.x
- Java 17
- Maven
- H2 (in-memory, for development & testing)
- Lombok
- JPA / Hibernate
- JUNit 5, Mockito, Spring Boot Test
- Reactive Programming (Project Reactor)

## Getting Started

### 1. Clone the repository

git clone https://github.com/selinatss/bet.git
cd digital-wallet

### 2. Run the application

./mvnw spring-boot:run


### 3. Project Structure
```json

src/
├── controller/       -> REST API controllers
├── service/          -> Business logic layer
├── repository/       -> JPA repositories for data access
├── dto/
│   ├── request/      -> DTOs for incoming requests
│   └── response/     -> DTOs for outgoing responses
├── entity/           -> JPA entity classes (mapped to DB tables)
├── enums/            -> Enums for various types
├── utils/            -> Converter classes and helper utilities
└── exception/        -> Global exception handlers
```

### 4. API Documentation
#### 1- POST /api/v1/event

Create a new sports event with teams, odds, and match start time.

**Request Body:**
```json
{
  "league": "Super League",
  "homeTeam": "Fenerbah",
  "awayTeam": "Galatasay",
  "homeWinOdds": 0.01,
  "drawOdds": 0.40,
  "awayWinOdds": 0.30,
  "matchStartTime": "2025-08-13T14:45:12.345"
}
```

**Response Body:**
```json
{
  "eventId": 3,
  "league": "Super",
  "homeTeam": "Fenerbah",
  "awayTeam": "Galatasay",
  "matchStartTime": "2025-08-13T14:45:12.345",
  "odds": [
    {
      "betType": "HOMEWIN",
      "odd": 0.3
    },
    {
      "betType": "DRAW",
      "odd": 0.4
    },
    {
      "betType": "AWAYWIN",
      "odd": 0.3
    }
  ]
}
```

#### 2- GET /api/v1/event/bulletin/stream

Get a stream of all sports events with changing odds for each second.

**Response Body:**
```json
data:{"eventId":1,"league":"Super League","homeTeam":"Fenerbah","awayTeam":"Galatasay","matchStartTime":"2025-08-13T14:45:12.345","odds":[{"betType":"HOMEWIN","odd":1.42},{"betType":"DRAW","odd":1.13},{"betType":"AWAYWIN","odd":1.22}]}

data:{"eventId":1,"league":"Super League","homeTeam":"Fenerbah","awayTeam":"Galatasay","matchStartTime":"2025-08-13T14:45:12.345","odds":[{"betType":"HOMEWIN","odd":1.28},{"betType":"DRAW","odd":1.16},{"betType":"AWAYWIN","odd":1.22}]}

data:{"eventId":1,"league":"Super League","homeTeam":"Fenerbah","awayTeam":"Galatasay","matchStartTime":"2025-08-13T14:45:12.345","odds":[{"betType":"HOMEWIN","odd":1.22},{"betType":"DRAW","odd":1.21},{"betType":"AWAYWIN","odd":1.32}]}
```

#### 3- GET /api/v1/event/bulletin/

Get a of all sports events.

**Response Body:**
```json
[
  {
    "eventId": 1,
    "league": "Super",
    "homeTeam": "Fenerbahce",
    "awayTeam": "Galatasay",
    "matchStartTime": "2025-08-13T14:45:12.345",
    "odds": [
      {
        "betType": "HOMEWIN",
        "odd": 3.31
      },
      {
        "betType": "DRAW",
        "odd": 1.48
      },
      {
        "betType": "AWAYWIN",
        "odd": 1.25
      }
    ]
  },
  {
    "eventId": 3,
    "league": "Super",
    "homeTeam": "Fenerbah",
    "awayTeam": "Galatasay",
    "matchStartTime": "2025-08-13T14:45:12.345",
    "odds": [
      {
        "betType": "HOMEWIN",
        "odd": 2.68
      },
      {
        "betType": "DRAW",
        "odd": 1.43
      },
      {
        "betType": "AWAYWIN",
        "odd": 1.64
      }
    ]
  }
```

#### 4- POST /api/v1/betslip

Create a new bet slip by selecting event.

**Request Headers:**
- `Customer-Id: 1`


**Request Body:**
```json
{
  "eventId": 1,
  "betType": "HOMEWIN",
  "customerId": 1,
  "multipleCount": 5,
  "amount": 200
}
```

**Response Body:**
```json
{
  "eventId": 1,
  "betType": "HOMEWIN",
  "customerId": 1,
  "multipleCount": 5,
  "amount": 200.0
}
```