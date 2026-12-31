# drone-server

## Building and Running the Application

**Prerequisites:** JDK 21.

Open a terminal in the project root directory and execute the following commands.

### Test and Build

#### Windows
```bash
gradlew.bat clean build
```

#### macOS / Linux
```bash
./gradlew clean build
```

### Run

#### Windows
```bash
gradlew.bat bootRun
```

#### macOS / Linux
```bash
./gradlew bootRun
```

---

## Implementation Details

### Database

The application initializes the database schema and populates it with dummy records on startup. Refer to `src/main/resources/db/schema.sql` and `src/main/resources/db/data.sql` for complete details.

1. `drone` (10 dummy data)
    - UNIQUE constraint on `serial_number`
2. `medication` (5 dummy data)
    - `drone_id` references the drone currently carrying the medication. Upon successful delivery, `drone_id` of affected medication records is set to NULL.
3. `drone_model` (model, weight capacity in grams)
    - LIGHTWEIGHT, 250
    - MIDDLEWEIGHT, 500
    - CRUISERWEIGHT, 750
    - HEAVYWEIGHT, 1000

### Scheduler

A scheduled job running every minute handles state transitions of all non-IDLE drones in the repository. Each eligible drone advances by one state per execution.

#### State Transition Flow
`LOADING` → `LOADED` → `DELIVERING` → `DELIVERED` → `RETURNING` → `IDLE`

---

## Misc

### Postman Collection

See `src/main/resources/Drone Server.postman_collection.json` for sample API requests.

### Unit Test Results

![Unit Test results](ut-results.png)

See `build/reports/tests/test/index.html` for the full Gradle test report. 

