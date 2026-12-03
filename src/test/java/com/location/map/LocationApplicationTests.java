package com.location.map;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** End to end against the SQLite schema and seed data. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LocationApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void getsCountryWhateverTheCaseOfTheCode() throws Exception {
		mockMvc.perform(get("/country").param("countryCode", " in "))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("India"));
	}

	@Test
	void unknownCountryIsNotFound() throws Exception {
		mockMvc.perform(get("/country").param("countryCode", "XX"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Country with code XX not found"));
	}

	@Test
	void blankCountryCodeIsBadRequest() throws Exception {
		mockMvc.perform(get("/country").param("countryCode", " "))
				.andExpect(status().isBadRequest());
	}

	@Test
	void getsCapitalCity() throws Exception {
		mockMvc.perform(get("/country/capital").param("countryCode", "IN"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("New Delhi"))
				.andExpect(jsonPath("$.capital").value(true));
	}

	@Test
	void missingCapitalIsNotFound() throws Exception {
		mockMvc.perform(get("/country/capital").param("countryCode", "XX"))
				.andExpect(status().isNotFound());
	}

	@Test
	void getsCitiesOfACountry() throws Exception {
		mockMvc.perform(get("/cities/country").param("countryCode", "fr"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].name", hasItem("Paris")));
	}

	@Test
	void visitedCountryAppearsInVisitedList() throws Exception {
		mockMvc.perform(get("/countries/fetch-visited")).andExpect(status().isOk());

		mockMvc.perform(post("/country/visit").param("countryCode", "JP"))
				.andExpect(status().isOk());

		mockMvc.perform(get("/countries/fetch-visited"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].code", hasItem("JP")));
	}

	@Test
	void visitIsNotAGet() throws Exception {
		mockMvc.perform(get("/country/visit").param("countryCode", "JP"))
				.andExpect(status().isMethodNotAllowed());
	}
}
