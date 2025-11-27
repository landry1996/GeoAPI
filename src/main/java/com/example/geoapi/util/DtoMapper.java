package com.example.geoapi.util;

import com.example.geoapi.domain.City;
import com.example.geoapi.domain.Country;
import com.example.geoapi.domain.Monument;
import com.example.geoapi.domain.River;
import com.example.geoapi.dto.*;

public class DtoMapper {
    public static CountryDetailsDto toDetails(Country c,
                                              java.util.List<CityLiteDto> cities,
                                              java.util.List<RiverDto> rivers,
                                              java.util.List<MonumentDto> monuments) {
        return new CountryDetailsDto(
                c.getIso2(), c.getIso3(), c.getName(), c.getOfficialName(), c.getCapital(),
                c.getPopulation(), c.getAreaSqKm(),
                new CurrencyDto(c.getCurrencyCode(), c.getCurrencyName(), c.getCurrencySymbol()),
                c.getCallingCode(), c.getRegionGlobal(), c.getSubRegionGlobal(), c.getFlagSvgUrl(),
                cities, rivers, monuments
        );
    }

    public static CityLiteDto toCityLite(City ci) {
        double lat = ci.getLocation() != null ? ci.getLocation().getY() : 0.0;
        double lng = ci.getLocation() != null ? ci.getLocation().getX() : 0.0;
        return new CityLiteDto(ci.getId(), ci.getName(), ci.getPopulation(), lat, lng);
    }

    public static RiverDto toRiverDto(River r) {
        return new RiverDto(r.getId(), r.getName(), r.getLengthKm());
    }

    public static MonumentDto toMonumentDto(Monument m) {
        double lat = m.getLocation() != null ? m.getLocation().getY() : 0.0;
        double lng = m.getLocation() != null ? m.getLocation().getX() : 0.0;
        return new MonumentDto(m.getId(), m.getName(), m.getType(), m.getWikiUrl(), lat, lng);
    }
}