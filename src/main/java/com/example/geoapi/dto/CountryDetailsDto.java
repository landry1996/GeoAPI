package com.example.geoapi.dto;

import java.util.List;

public record CountryDetailsDto(
        String iso2,
        String iso3,
        String name,
        String officialName,
        String capital,
        Long population,
        Double areaSqKm,
        CurrencyDto currency,
        String callingCode,
        String region,
        String subRegion,
        String flagSvgUrl,
        List<CityLiteDto> majorCities,
        List<RiverDto> rivers,
        List<MonumentDto> monuments
) {}