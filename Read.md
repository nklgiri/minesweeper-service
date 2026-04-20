# Minesweeper Backend (Spring Boot)

## Overview
This is a REST-based Minesweeper backend application built using Spring Boot.
It supports game creation, cell reveal, flagging, and game state management.

## Features
- Create a new game
- Reveal a cell (number / blank expansion / mine)
- Flag / unflag a cell
- Game status handling (IN_PROGRESS, WON, LOST)
- Global exception handling
- Unit tests (service + controller)

## APIs

### Create Game
POST /api/minesweeper/games

Request:
{
"rows": 5,
"cols": 5,
"mines": 5
}

### Reveal Cell
POST /api/minesweeper/games/{gameId}/reveal

### Flag Cell
POST /api/minesweeper/games/{gameId}/flag

### Get Game
GET /api/minesweeper/games/{gameId}

## Tech Stack
- Java 21
- Spring Boot
- JUnit 5
- Lombok

## How to Run
- mvn clean install
- mvn spring-boot:run

## Testing
Use Postman or Swagger to test APIs.