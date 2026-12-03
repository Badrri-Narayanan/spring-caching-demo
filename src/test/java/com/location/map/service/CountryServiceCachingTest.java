package com.location.map.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.location.map.entity.City;
import com.location.map.entity.Country;
import com.location.map.repository.CityRepository;
import com.location.map.repository.CountryRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.test.context.ActiveProfiles;

/** Checks each caching rule by counting how often the repository is actually called. */
@SpringBootTest
@ActiveProfiles("test")
class CountryServiceCachingTest {

    private static final Country INDIA = new Country("IN", "India");
    private static final Country USA = new Country("US", "United States");

    @Autowired
    private CountryService countryService;

    @Autowired
    private CityService cityService;

    @Autowired
    private CacheManager cacheManager;

    @MockBean
    private CountryRepository countryRepository;

    @MockBean
    private CityRepository cityRepository;

    @BeforeEach
    void clearCaches() {
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
    }

    @Test
    void usesCaffeine() {
        assertThat(cacheManager).isInstanceOf(CaffeineCacheManager.class);
    }

    @Test
    void allCountriesAreCached() {
        when(countryRepository.findAll()).thenReturn(List.of(INDIA, USA));

        countryService.getAllCountries();
        countryService.getAllCountries();

        verify(countryRepository, times(1)).findAll();
    }

    @Test
    void countryIsCachedUnlessItIsTheUs() {
        when(countryRepository.findById("IN")).thenReturn(Optional.of(INDIA));
        when(countryRepository.findById("US")).thenReturn(Optional.of(USA));

        countryService.getCountryByCode("IN");
        countryService.getCountryByCode("IN");
        countryService.getCountryByCode("US");
        countryService.getCountryByCode("US");

        verify(countryRepository, times(1)).findById("IN");
        verify(countryRepository, times(2)).findById("US");
    }

    @Test
    void capitalIsCachedOnlyForIndia() {
        when(cityRepository.findByCountryCodeAndCapitalIsTrue("IN"))
                .thenReturn(Optional.of(new City("DEL", "New Delhi", "IN", true)));
        when(cityRepository.findByCountryCodeAndCapitalIsTrue("FR"))
                .thenReturn(Optional.of(new City("PAR", "Paris", "FR", true)));

        countryService.getCapitalCity("IN");
        countryService.getCapitalCity("IN");
        countryService.getCapitalCity("FR");
        countryService.getCapitalCity("FR");

        verify(cityRepository, times(1)).findByCountryCodeAndCapitalIsTrue("IN");
        verify(cityRepository, times(2)).findByCountryCodeAndCapitalIsTrue("FR");
    }

    @Test
    void citiesByCountryAreCached() {
        when(cityRepository.findByCountryCode("IN")).thenReturn(List.of(new City("DEL", "New Delhi", "IN", true)));

        cityService.getCitiesByCountryCode("IN");
        cityService.getCitiesByCountryCode("IN");

        verify(cityRepository, times(1)).findByCountryCode("IN");
    }

    @Test
    void visitingEvictsTheCachedVisitedList() {
        when(countryRepository.findById("IN")).thenReturn(Optional.of(INDIA));
        List<Country> before = countryService.countriesVisited();

        countryService.visitCountry("IN");
        countryService.visitCountry("IN");

        assertThat(before).doesNotContain(INDIA);
        assertThat(countryService.countriesVisited()).containsExactly(INDIA);
    }
}
