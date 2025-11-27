package com.example.geoapi.service;

import com.example.geoapi.domain.Country;
import com.example.geoapi.dto.CityLiteDto;
import com.example.geoapi.dto.CountryDetailsDto;
import com.example.geoapi.dto.MonumentDto;
import com.example.geoapi.dto.RiverDto;
import com.example.geoapi.repository.CityRepository;
import com.example.geoapi.repository.CountryRepository;
import com.example.geoapi.repository.MonumentRepository;
import com.example.geoapi.repository.RiverRepository;
import com.example.geoapi.util.DtoMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GeoService {

    private final CountryRepository countries;
    private final CityRepository cities;
    private final RiverRepository rivers;
    private final MonumentRepository monuments;

    // Liste paginée des pays avec leurs détails de base
    public Page<CountryDetailsDto> listCountries(String q, Pageable pageable) {
        return (q == null || q.isBlank()
                ? countries.findAll(pageable)
                : countries.searchByName(q, pageable))
                .map(c -> getCountryDetails(c.getIso2()));
    }

    // Détails d’un pays (villes, rivières, monuments, etc.)
    @Cacheable("countryDetails")
    public CountryDetailsDto getCountryDetails(String code) {
        Country c = (code.length() == 2
                ? countries.findByIso2IgnoreCase(code)
                : countries.findByIso3IgnoreCase(code))
                .orElseThrow(() -> new EntityNotFoundException("Country not found: " + code));

        var cityDtos = cities.search(c.getIso2(), null, PageRequest.of(0, 10))
                .stream().map(DtoMapper::toCityLite).collect(Collectors.toList());

        var riverDtos = rivers.findByCountry(c.getIso2())
                .stream().map(DtoMapper::toRiverDto).collect(Collectors.toList());

        var monumentDtos = monuments.findByCountry(c.getIso2())
                .stream().map(DtoMapper::toMonumentDto).collect(Collectors.toList());

        return DtoMapper.toDetails(c, cityDtos, riverDtos, monumentDtos);
    }

    // --- ENDPOINTS AVANCÉS ---

    /** Recherche de villes proches d’un point (rayon en km). */
    public List<CityLiteDto> citiesNear(String iso2, double lat, double lng, double radiusKm) {
        return cities.searchNear(iso2, lat, lng, radiusKm).stream()
                .map(DtoMapper::toCityLite)
                .toList();
    }

    /** Recherche de monuments contenus dans un polygone WKT. */
    public List<MonumentDto> monumentsInPolygon(String iso2, String wktPolygon) {
        return monuments.searchInPolygon(iso2, wktPolygon).stream()
                .map(DtoMapper::toMonumentDto)
                .toList();
    }

    /** Recherche de rivières qui intersectent une bounding box (BBOX). */
    public List<RiverDto> riversInBbox(String iso2, double minLng, double minLat, double maxLng, double maxLat) {
        return rivers.findInBbox(iso2, minLng, minLat, maxLng, maxLat).stream()
                .map(DtoMapper::toRiverDto)
                .toList();
    }

    /** Recherche full-text sur les villes (via index FTS). */
    public List<CityLiteDto> searchCitiesFullText(String iso2, String q, int limit, int offset) {
        return cities.fullText(iso2, q, limit, offset).stream()
                .map(DtoMapper::toCityLite)
                .toList();
    }

    /** Recherche full-text sur les monuments. */
    public List<MonumentDto> searchMonumentsFullText(String iso2, String q, int limit, int offset) {
        return monuments.fullText(iso2, q, limit, offset).stream()
                .map(DtoMapper::toMonumentDto)
                .toList();
    }
}
