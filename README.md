# Spatial Geofencing API

A lightweight, high-performance geofencing REST API built using **Spring Boot 3**, **Java 21**, and **PostgreSQL with PostGIS**. 

This service allows you to register virtual geographic boundaries (geofences) as custom polygons or circles, and perform real-time coordinate checks to verify if a user's location falls inside or near those boundaries.

---

## 🚀 Features

* **Real-time Geofencing**: Check if coordinates (lat, lon) fall within any registered boundaries.
* **Custom Polygons**: Create complex boundaries using a list of coordinates.
* **Circular Geofences**: Register a coordinate center and radius in meters; the engine dynamically projects and maps it into a closed polygon approximation on a 3D Earth ellipsoid model (WGS84).
* **Proximity Searches**: Query all geofences within a specific distance (in meters) from a coordinate, sorted from nearest to farthest.
* **Clean DTO Layer**: Decoupled database entities from the API layer to deliver clean, proxy-safe GeoJSON outputs.

---

## 🛠️ Tech Stack

* **Backend**: Spring Boot 3, Java 21
* **Database**: PostgreSQL with PostGIS extension
* **Persistence & Spatial Mapping**: Spring Data JPA, Hibernate Spatial, JTS (Java Topology Suite)
* **Build Tool**: Maven

---

## ⚙️ Setup & Installation

### 1. Database Configuration
Ensure you have PostgreSQL and the PostGIS extension installed.

1. Create a database named `geofencing_db`.
2. Connect to your database and execute the following SQL to enable spatial functions:
   ```sql
   CREATE EXTENSION IF NOT EXISTS postgis;
   ```
3. Update your connection credentials in `src/main/resources/application.properties` (if different from default `postgres/postgres`).

*(Optional)* If you prefer using Docker, spin up the configured database container by running:
```bash
docker-compose up -d
```

### 2. Run the Application
Navigate to the root directory and run:
* **Windows (PowerShell)**:
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```
* **Linux/macOS**:
  ```bash
  ./mvnw spring-boot:run
  ```
The server will start on port **`8081`** (configured to avoid conflicts on 8080).

---

## 📡 API Endpoints & Usage

### 1. Create a Circular Geofence
Approximate a circle of `radiusInMeters` around a center lat/lon coordinate into a closed polygon.
* **POST** `http://localhost:8081/api/geofences`
* **Request Body**:
```json
{
  "name": "Central Park, NY",
  "centerLatitude": 40.785091,
  "centerLongitude": -73.968285,
  "radiusInMeters": 1000.0
}
```

### 2. Create a Custom Polygonal Geofence
Define custom geometric bounds by providing a list of coordinates forming a closed shape (minimum 3 coordinates).
* **POST** `http://localhost:8081/api/geofences`
* **Request Body**:
```json
{
  "name": "Triangle Area",
  "coordinates": [
    { "latitude": 40.780, "longitude": -73.970 },
    { "latitude": 40.790, "longitude": -73.970 },
    { "latitude": 40.785, "longitude": -73.960 }
  ]
}
```

### 3. Check Location (Geofence Breach Test)
Verify if a given coordinate is currently inside any of the registered geofence boundaries.
* **POST** `http://localhost:8081/api/geofences/check`
* **Request Body**:
```json
{
  "location": {
    "latitude": 40.784,
    "longitude": -73.967
  }
}
```
* **Response**:
```json
{
  "insideAnyGeofence": true,
  "enteredGeofences": [
    "Central Park, NY"
  ]
}
```

### 4. Find Nearby Geofences
Find all geofences within a specified distance radius (in meters) sorted from nearest to farthest.
* **GET** `http://localhost:8081/api/geofences/nearby?latitude=40.785&longitude=-73.968&radiusInMeters=5000`
