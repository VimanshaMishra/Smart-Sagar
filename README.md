# Smart Sagar

**Smart Sagar** is a full-stack marine intelligence dashboard focused on Indian coastal fishing. It brings together fishing-zone exploration, live marine weather checks, market-price visibility, biodiversity research, fish-population projections, and an SOS workflow in one web experience.

> **Important:** The fish prediction, ocean-intelligence, and SOS transmission features are demonstrations/simulations. Smart Sagar is not a substitute for official weather warnings, navigation systems, or emergency services. In an emergency, contact the appropriate maritime rescue authority immediately.

## Highlights

- Explore Indian marine fishing zones by risk category or name.
- Check weather conditions and wind-based storm risk for a location on an interactive map.
- View market-price records and a daily ocean-intelligence snapshot.
- Browse marine species with filtering, pagination, and summary statistics.
- Generate and retain simplified fish-population and extinction-risk projections.
- Start a simulated SOS protocol and identify the nearest stored coastal radio station.

## Technology

| Area | Stack |
| --- | --- |
| Frontend | React 19, Vite, React Router, Axios |
| Maps | Leaflet and React Leaflet |
| Backend | Java 21, Spring Boot, Spring Web MVC, Spring Data JPA |
| Database | MySQL |
| External data | [Open-Meteo](https://open-meteo.com/) forecast API for current weather |

## Project structure

```text
smart-sagar/
├── frontend/              # React single-page application
│   └── src/
│       ├── api/           # API client modules
│       ├── components/    # Shared UI components
│       └── pages/         # Dashboard feature screens
└── backend/               # Spring Boot REST API
    └── src/main/java/com/smartsagar/backend/
        ├── controller/    # HTTP endpoints
        ├── service/       # Application logic
        ├── model/         # JPA entities and enums
        ├── repository/    # Data access
        └── dto/           # Request and response contracts
```

## Prerequisites

- Node.js 20+ and npm
- Java Development Kit (JDK) 21
- MySQL 8+
- Internet access for the weather lookup

## Getting started

### 1. Create the database

Create a local MySQL database:

```sql
CREATE DATABASE smartsagar;
```

The backend currently reads its connection details from `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smartsagar
spring.datasource.username=root
spring.datasource.password=root123
```

Update the username and password to match your local MySQL installation. Hibernate is configured with `ddl-auto=update`, so tables are created or updated when the backend starts.

### 2. Run the backend

From the repository root:

```bash
cd backend
./mvnw spring-boot:run
```

On Windows, run `mvnw.cmd spring-boot:run`. The API starts at `http://localhost:8080`.

### 3. Run the frontend

In a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open the local URL printed by Vite, normally `http://localhost:5173`.

The frontend API clients are configured for `http://localhost:8080/api`, and the backend CORS policy allows the Vite development origin (`http://localhost:5173`).

## Available scripts

| Location | Command | Purpose |
| --- | --- | --- |
| `frontend` | `npm run dev` | Start the Vite development server |
| `frontend` | `npm run build` | Create a production build |
| `frontend` | `npm run lint` | Run ESLint |
| `frontend` | `npm run preview` | Preview the production build |
| `backend` | `./mvnw spring-boot:run` | Start the REST API |
| `backend` | `./mvnw test` | Run backend tests |

## API overview

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/home/ocean-intelligence` | Returns a simulated ocean-intelligence snapshot |
| `GET` | `/api/market/prices` | Lists stored market prices |
| `GET` | `/api/zones` | Lists fishing zones |
| `GET` | `/api/zones/type/{zoneType}` | Filters zones by `SAFE`, `RESTRICTED`, or `DANGEROUS` |
| `GET` | `/api/zones/search?keyword={keyword}` | Searches zones by name |
| `GET` | `/api/weather?lat={lat}&lng={lng}` | Retrieves current weather and calculated risk |
| `GET` | `/api/species?page=0&size=10&type={type}` | Lists species; type is optional (`FISH`, `CRUSTACEAN`, `MOLLUSK`, `MAMMAL`) |
| `POST` | `/api/fish/predict` | Creates a population projection |
| `GET` | `/api/fish/predictions` | Returns the 10 most recent projections |
| `POST` | `/api/sos/start` | Starts a simulated distress workflow |
| `GET` | `/api/sos/nearest-station?lat={lat}&lng={lng}` | Finds the nearest stored radio station |
| `GET` | `/api/sos/stations` | Lists stored radio stations |

### Example: fish prediction

```bash
curl -X POST http://localhost:8080/api/fish/predict \
  -H "Content-Type: application/json" \
  -d '{
    "speciesName": "Atlantic Cod",
    "yearsToPredict": 10,
    "confidenceWeight": 75
  }'
```

`yearsToPredict` must be between 1 and 100; `confidenceWeight` must be between 0 and 100.

## Data notes

Smart Sagar persists market prices, fishing zones, species, radio stations, prediction history, and SOS incidents in MySQL. The repository does not include a seed-data script, so populate the relevant tables before expecting zone, price, biodiversity, or radio-station listings. The application handles empty collections, but SOS nearest-station lookup requires at least one radio-station record.

Weather results are fetched from Open-Meteo at request time. A weather lookup may fail if the service is unavailable or the backend cannot reach the internet.

## Safety and scope

- Wind-based risk and storm alerts are simple application rules, not official marine forecasts.
- Fish projections use a deterministic, simplified formula based on the submitted inputs; they are not scientific stock assessments.
- The SOS route stores an incident and simulates Wi-Fi or satellite transmission latency. It does **not** send a real distress signal.

## Contributing

1. Create a feature branch.
2. Make focused changes and keep the frontend and backend contracts aligned.
3. Run `npm run lint`, `npm run build`, and `./mvnw test` as applicable.
4. Open a pull request describing the change and any data or API implications.

## License

No license file is currently included. Add a license before distributing or reusing this project outside the repository's intended scope.
