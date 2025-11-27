-- Full-text search (FTS) on cities and monuments (French/English simple config)
ALTER TABLE cities ADD COLUMN IF NOT EXISTS fts tsvector;
ALTER TABLE monuments ADD COLUMN IF NOT EXISTS fts tsvector;

CREATE INDEX IF NOT EXISTS idx_cities_fts ON cities USING GIN (fts);
CREATE INDEX IF NOT EXISTS idx_monuments_fts ON monuments USING GIN (fts);

CREATE OR REPLACE FUNCTION cities_fts_trigger() RETURNS trigger AS $$
BEGIN
  NEW.fts := to_tsvector('simple', coalesce(NEW.name,''));
  RETURN NEW;
END
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION monuments_fts_trigger() RETURNS trigger AS $$
BEGIN
  NEW.fts := to_tsvector('simple', coalesce(NEW.name,'') || ' ' || coalesce(NEW.type,''));
  RETURN NEW;
END
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_cities_fts ON cities;
CREATE TRIGGER trg_cities_fts BEFORE INSERT OR UPDATE ON cities FOR EACH ROW EXECUTE FUNCTION cities_fts_trigger();

DROP TRIGGER IF EXISTS trg_monuments_fts ON monuments;
CREATE TRIGGER trg_monuments_fts BEFORE INSERT OR UPDATE ON monuments FOR EACH ROW EXECUTE FUNCTION monuments_fts_trigger();

-- Backfill existing rows
UPDATE cities SET name = name;
UPDATE monuments SET name = name;