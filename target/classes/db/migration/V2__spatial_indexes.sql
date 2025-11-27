-- GIST spatial indexes for performance
CREATE INDEX IF NOT EXISTS idx_countries_boundary_gist ON countries USING GIST (boundary);
CREATE INDEX IF NOT EXISTS idx_regions_boundary_gist   ON regions   USING GIST (boundary);
CREATE INDEX IF NOT EXISTS idx_cities_location_gist    ON cities    USING GIST (location);
CREATE INDEX IF NOT EXISTS idx_rivers_path_gist        ON rivers    USING GIST (path);
CREATE INDEX IF NOT EXISTS idx_monuments_location_gist ON monuments USING GIST (location);