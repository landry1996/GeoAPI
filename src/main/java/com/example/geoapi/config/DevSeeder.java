package com.example.geoapi.config;

import com.example.geoapi.domain.Country;
import com.example.geoapi.domain.Region;
import com.example.geoapi.repository.CountryRepository;
import com.example.geoapi.repository.RegionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Database seeder for development environment.
 * Populates the database with initial geographical data from CSV files.
 */
@Component
@Profile("dev")
public class DevSeeder implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevSeeder.class);

    // CSV file paths
    private static final String COUNTRIES_CSV = "seed/dev/countries.csv";
    private static final String REGIONS_CSV = "seed/dev/regions.csv";
    private static final String CITIES_CSV = "seed/dev/cities.csv";
    private static final String RIVERS_CSV = "seed/dev/rivers.csv";
    private static final String MONUMENTS_CSV = "seed/dev/monuments.csv";

    // SQL statements
    private static final String CITIES_INSERT_WITH_GEOMETRY = """
        INSERT INTO cities (country_id, region_id, name, population, location)
        SELECT c.id, ?, ?, ?, ST_SetSRID(ST_Point(?, ?), 4326)
        FROM countries c WHERE lower(c.iso2) = lower(?)
        """;

    private static final String CITIES_INSERT_WITHOUT_GEOMETRY = """
        INSERT INTO cities (country_id, region_id, name, population, location)
        SELECT c.id, ?, ?, ?, NULL
        FROM countries c WHERE lower(c.iso2) = lower(?)
        """;

    private static final String RIVERS_INSERT = """
        INSERT INTO rivers (country_id, name, length_km, path)
        SELECT c.id, ?, ?, ST_GeomFromText(?, 4326)
        FROM countries c WHERE lower(c.iso2) = lower(?)
        """;

    private static final String MONUMENTS_INSERT_WITH_GEOMETRY = """
        INSERT INTO monuments (country_id, name, type, wiki_url, location)
        SELECT c.id, ?, ?, ?, ST_SetSRID(ST_Point(?, ?), 4326)
        FROM countries c WHERE lower(c.iso2) = lower(?)
        """;

    private static final String MONUMENTS_INSERT_WITHOUT_GEOMETRY = """
        INSERT INTO monuments (country_id, name, type, wiki_url, location)
        SELECT c.id, ?, ?, ?, NULL
        FROM countries c WHERE lower(c.iso2) = lower(?)
        """;

    private final CountryRepository countryRepository;
    private final RegionRepository regionRepository;
    private final JdbcTemplate jdbcTemplate;
    private final boolean seedEnabled;

    public DevSeeder(CountryRepository countryRepository,
                     RegionRepository regionRepository,
                     JdbcTemplate jdbcTemplate,
                     @Value("${geo.seed.enabled:true}") boolean seedEnabled) {
        this.countryRepository = countryRepository;
        this.regionRepository = regionRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.seedEnabled = seedEnabled;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!shouldSeed()) {
            return;
        }

        logger.info("Starting database seeding process...");
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        try {
            seedCountries();
            Map<String, Long> regionIdByKey = seedRegions();

            seedCities(regionIdByKey);
            seedRivers();
            seedMonuments();

            stopWatch.stop();
            logger.info("Database seeding completed successfully in {} ms", stopWatch.getTotalTimeMillis());

        } catch (Exception e) {
            logger.error("Database seeding failed", e);
            throw new RuntimeException("Seeding process aborted due to errors", e);
        }
    }

    /**
     * Determines if seeding should proceed based on configuration and existing data.
     */
    private boolean shouldSeed() {
        if (!seedEnabled) {
            logger.info("Database seeding is disabled (geo.seed.enabled=false)");
            return false;
        }

        if (countryRepository.count() > 0) {
            logger.info("Database already contains data - skipping seeding");
            return false;
        }

        return true;
    }

    /* =========================
     *          SEEDERS
     * ========================= */

    /**
     * Seeds countries from CSV data.
     */
    private void seedCountries() throws Exception {
        logger.debug("Seeding countries...");
        int count = 0;

        try (BufferedReader reader = createReader(COUNTRIES_CSV)) {
            skipHeader(reader);

            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = parseCsvLine(line);
                Country country = createCountryFromCsv(data);
                countryRepository.save(country);
                count++;
            }
        }

        logger.info("Successfully seeded {} countries", count);
    }

    /**
     * Seeds regions from CSV data and returns a mapping for foreign key relationships.
     */
    private Map<String, Long> seedRegions() throws Exception {
        logger.debug("Seeding regions...");
        Map<String, Long> regionIdByKey = new HashMap<>();
        int count = 0;

        try (BufferedReader reader = createReader(REGIONS_CSV)) {
            skipHeader(reader);

            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = parseCsvLine(line);
                Region region = createRegionFromCsv(data);
                regionRepository.save(region);

                String regionKey = generateRegionKey(data[0], data[1]);
                regionIdByKey.put(regionKey, region.getId());
                count++;
            }
        }

        logger.info("Successfully seeded {} regions", count);
        return regionIdByKey;
    }

    /**
     * Seeds cities with optional region relationships and geographical data.
     */
    private void seedCities(Map<String, Long> regionIdByKey) throws Exception {
        logger.debug("Seeding cities...");

        // Clear existing data in development environment
        jdbcTemplate.execute("TRUNCATE TABLE cities CASCADE");

        int count = 0;
        try (BufferedReader reader = createReader(CITIES_CSV)) {
            skipHeader(reader);

            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = parseCsvLine(line);
                insertCity(data, regionIdByKey);
                count++;
            }
        }

        logger.info("Successfully seeded {} cities", count);
    }

    /**
     * Seeds rivers with geographical paths.
     */
    private void seedRivers() throws Exception {
        logger.debug("Seeding rivers...");
        int count = 0;

        try (BufferedReader reader = createReader(RIVERS_CSV)) {
            skipHeader(reader);

            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = parseCsvLine(line);
                insertRiver(data);
                count++;
            }
        }

        logger.info("Successfully seeded {} rivers", count);
    }

    /**
     * Seeds monuments with optional geographical data.
     */
    private void seedMonuments() throws Exception {
        logger.debug("Seeding monuments...");
        int count = 0;

        try (BufferedReader reader = createReader(MONUMENTS_CSV)) {
            skipHeader(reader);

            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = parseCsvLine(line);
                insertMonument(data);
                count++;
            }
        }

        logger.info("Successfully seeded {} monuments", count);
    }

    /* =========================
     *          FACTORY METHODS
     * ========================= */

    private Country createCountryFromCsv(String[] data) {
        Country country = new Country();
        country.setIso2(data[0]);
        country.setIso3(data[1]);
        country.setName(data[2]);
        country.setOfficialName(data[3]);
        country.setCapital(data[4]);
        country.setPopulation(parseLong(data[5]));
        country.setAreaSqKm(parseDouble(data[6]));
        country.setCurrencyCode(data[7]);
        country.setCurrencyName(data[8]);
        country.setCurrencySymbol(data[9]);
        country.setCallingCode(data[10]);
        country.setRegionGlobal(data[11]);
        country.setSubRegionGlobal(data[12]);
        country.setFlagSvgUrl(data[13]);
        return country;
    }

    private Region createRegionFromCsv(String[] data) throws Exception {
        String countryIso2 = data[0];
        String regionCode = data[1];
        String regionName = data[2];

        Country country = countryRepository.findByIso2IgnoreCase(countryIso2)
                .orElseThrow(() -> new IllegalStateException(
                        String.format("Country not found for ISO2 code: %s", countryIso2)));

        Region region = new Region();
        region.setCountry(country);
        region.setCode(regionCode);
        region.setName(regionName);
        return region;
    }

    /* =========================
     *          DATABASE OPERATIONS
     * ========================= */

    private void insertCity(String[] data, Map<String, Long> regionIdByKey) {
        String countryIso2 = data[0];
        String regionCode = data[1];
        String cityName = data[2];
        String latitudeStr = data[3];
        String longitudeStr = data[4];
        Long population = parseLong(data[5]);

        Long regionId = resolveRegionId(countryIso2, regionCode, regionIdByKey);

        if (hasGeographicalData(latitudeStr, longitudeStr)) {
            Double latitude = parseDouble(latitudeStr);
            Double longitude = parseDouble(longitudeStr);
            jdbcTemplate.update(CITIES_INSERT_WITH_GEOMETRY,
                    regionId, cityName, population, longitude, latitude, countryIso2);
        } else {
            jdbcTemplate.update(CITIES_INSERT_WITHOUT_GEOMETRY,
                    regionId, cityName, population, countryIso2);
        }
    }

    private void insertRiver(String[] data) {
        String countryIso2 = data[0];
        String riverName = data[1];
        Double lengthKm = parseDouble(data[2]);
        String wktGeometry = data[3].replace("\"", ""); // Basic WKT cleaning

        jdbcTemplate.update(RIVERS_INSERT, riverName, lengthKm, wktGeometry, countryIso2);
    }

    private void insertMonument(String[] data) {
        String countryIso2 = data[0];
        String monumentName = data[1];
        String monumentType = data[2];
        String wikiUrl = data[3];
        String latitudeStr = data[4];
        String longitudeStr = data[5];

        if (hasGeographicalData(latitudeStr, longitudeStr)) {
            Double latitude = parseDouble(latitudeStr);
            Double longitude = parseDouble(longitudeStr);
            jdbcTemplate.update(MONUMENTS_INSERT_WITH_GEOMETRY,
                    monumentName, monumentType, wikiUrl, longitude, latitude, countryIso2);
        } else {
            jdbcTemplate.update(MONUMENTS_INSERT_WITHOUT_GEOMETRY,
                    monumentName, monumentType, wikiUrl, countryIso2);
        }
    }

    /* =========================
     *          UTILITY METHODS
     * ========================= */

    private BufferedReader createReader(String classpathResource) throws Exception {
        return new BufferedReader(new InputStreamReader(
                new ClassPathResource(classpathResource).getInputStream(), StandardCharsets.UTF_8));
    }

    private void skipHeader(BufferedReader reader) throws Exception {
        reader.readLine();
    }

    private String[] parseCsvLine(String line) {
        return line.split(",", -1); // Simple CSV parsing - consider using OpenCSV for complex cases
    }

    private String generateRegionKey(String countryIso2, String regionCode) {
        return (countryIso2 + ":" + regionCode).toLowerCase();
    }

    private Long resolveRegionId(String countryIso2, String regionCode, Map<String, Long> regionIdByKey) {
        return Optional.ofNullable(regionCode)
                .filter(code -> !code.isBlank())
                .map(code -> regionIdByKey.get(generateRegionKey(countryIso2, code)))
                .orElse(null);
    }

    private boolean hasGeographicalData(String latitude, String longitude) {
        return !isBlank(latitude) && !isBlank(longitude);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private Long parseLong(String value) {
        return isBlank(value) ? null : Long.valueOf(value.trim());
    }

    private Double parseDouble(String value) {
        return isBlank(value) ? null : Double.valueOf(value.trim());
    }
}