package com.location.map.service;

import com.location.map.entity.City;
import com.location.map.entity.Country;
import com.location.map.exception.NotFoundException;
import com.location.map.repository.CountryRepository;
import com.location.map.utils.SimulatedLatency;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CountryService {

    public static final String COUNTRIES_VISITED_CACHE = "countries-visited";

    private final CountryRepository countryRepository;
    private final CityService cityService;
    private final SimulatedLatency simulatedLatency;

    /** Visited countries keyed by code: thread-safe, no duplicates, and listed in a stable order. */
    private final Map<String, Country> countriesVisited = new ConcurrentSkipListMap<>();

    @Cacheable("all-countries")
    public List<Country> getAllCountries() {
        log.info("Fetching all countries using DB");
        simulatedLatency.pause();
        return countryRepository.findAll();
    }

    /** Cached for every country except the US, to show {@code unless}, which is evaluated on the result. */
    @Cacheable(value = "country", unless = "#result.code == 'US'")
    public Country getCountryByCode(String countryCode) {
        log.info("Fetching country by code: {} using DB", countryCode);
        return findCountry(countryCode);
    }

    /** Cached for India only, to show {@code condition}, which is evaluated on the arguments before the call. */
    @Cacheable(value = "addresses", condition = "#countryCode == 'IN'")
    public City getCapitalCity(String countryCode) {
        return cityService.getCapitalCityByCountryCode(countryCode);
    }

    /**
     * Records a visit and evicts the cached visited list, so the next read rebuilds it. {@code @CachePut} would
     * not work here: it would store this method's return value under this method's key, not refresh the list.
     */
    @CacheEvict(value = COUNTRIES_VISITED_CACHE, allEntries = true)
    public String visitCountry(String countryCode) {
        Country country = findCountry(countryCode);
        countriesVisited.putIfAbsent(country.getCode(), country);
        return "Visited " + country.getName() + " successfully";
    }

    @Cacheable(COUNTRIES_VISITED_CACHE)
    public List<Country> countriesVisited() {
        simulatedLatency.pause();
        return List.copyOf(countriesVisited.values());
    }

    private Country findCountry(String countryCode) {
        return countryRepository.findById(countryCode)
                .orElseThrow(() -> new NotFoundException("Country with code " + countryCode + " not found"));
    }
}
