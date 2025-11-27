# GeoAPI Advanced (Spring Boot + PostGIS + Redis)

API géo **haute performance** : pays, frontières, villes, rivières, monuments, métriques (population/superficie), requêtes spatiales.

## ⚙️ Prérequis
- PostgreSQL + extension **PostGIS**
- Java 17, Maven 3.9+
- (Optionnel) Redis pour le cache

## 🚀 Démarrage (profil dev)
1. Crée la base et active PostGIS :
   ```sql
   CREATE DATABASE geo;
   \c geo
   CREATE EXTENSION IF NOT EXISTS postgis;
   ```
   *(Flyway fait aussi `CREATE EXTENSION` au démarrage)*
2. Lance en dev :
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=dev
   ```
3. Swagger UI : `http://localhost:8080/swagger-ui.html`

## 📚 Endpoints
- `GET /api/v1/countries` — liste paginée avec détails (top villes, rivières, monuments)
- `GET /api/v1/countries/{code}` — détails par code ISO2/ISO3

> À compléter: recherches géospatiales (dans un rayon / polygone), filtres par population/superficie/type de monument, etc.

## 🗺️ Données seed (profil dev)
- Pays: MU, FR, CM, CA, US (population, superficie, devise…)
- Villes (coordonnées), Rivières (LineString), Monuments (Point)
- Fichiers CSV: `src/main/resources/seed/dev/*.csv`

## 🔍 Endpoints géospatiaux & recherche

- **Villes proches d’un point (rayon km)**  
  `GET /api/v1/countries/{code}/cities/near?lat=-20.16&lng=57.5&radiusKm=25`

- **Rivières dans une bbox**  
  `GET /api/v1/countries/{code}/rivers?bbox=minLng,minLat,maxLng,maxLat`  
  Exemple: `/api/v1/countries/FR/rivers?minLng=1.0&minLat=48.5&maxLng=2.5&maxLat=49.5`

- **Monuments dans un polygone (WKT)**  
  `POST /api/v1/countries/{code}/monuments/search-in-polygon`  
  Body: `{ "wkt": "POLYGON((2.25 48.8, 2.4 48.8, 2.4 48.9, 2.25 48.9, 2.25 48.8))" }`

- **Full-text search**  
  `GET /api/v1/countries/{code}/cities/search?q=par`  
  `GET /api/v1/countries/{code}/monuments/search?q=liberty`
