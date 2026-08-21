package com.interactivemap.world_travel_stats.config;

import java.util.ArrayList;
import java.util.List;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.interactivemap.world_travel_stats.entity.Country;
import com.interactivemap.world_travel_stats.repository.CountryRepository;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Value("${RESTCOUNTRY_API}")
    private String apiKey;

    private final CountryRepository countryRepository;

    public DatabaseInitializer(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    /**
     * Initializes the country database by fetching data from the REST Countries API.
     * 
     * Checks if the database is empty or if the stored data 
     *    is older than 3 days to avoid unnecessary API calls.
     * Retrieves all countries sequentially using a limit 
     *    of 100 items per request, handling API pagination rules efficiently.
     * Filters out dependent territories, polar regions, and non-sovereign entities
     *    to maintain a clean pool of independent, travelable countries.
     */
    @Override
    public void run(String... args) throws Exception {
        // If countries already exist in the database, avoid hitting the API repeatedly.
        boolean update = countryRepository.count() == 0;

        if(!update){
            Country sampleCountry = countryRepository.findAll().get(0);
            long daysBetween = ChronoUnit.DAYS.between(sampleCountry.getLastUpdated(), LocalDateTime.now());
            
            if (daysBetween >= 3) {
                update = true;
                System.out.println("Datas are old! Updating...");
                countryRepository.deleteAll();
            } else {
                System.out.println("Datas are up to date.");
            }
        }
        int i = 0;      // Pagination Counter
        // Fetching Data Page by Page
        while (update && i < 3) {
            System.out.println("Getting data from API...");

            HttpClient client = HttpClient.newHttpClient();

            String offset = String.valueOf(i++ * 100);
            String uri = "https://api.restcountries.com/countries/v5?limit=100&offset=" + offset;
            
            // Configuring the HTTP GET request.
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Authorization", "Bearer " + apiKey)
                .GET()
                .build();

            // Sending the request synchronously and waiting for the response.
            HttpResponse<String> apiResponse = client.send(request, HttpResponse.BodyHandlers.ofString());
            String rawJson = apiResponse.body();

            // Parsing the raw JSON response body into a traversable JsonNode tree using Jackson.
            ObjectMapper mapper = new ObjectMapper();
            JsonNode response = mapper.readTree(rawJson).path("data").path("objects");

            if (response != null && response.isArray()) {
                List<Country> countriesToSave = new ArrayList<>();

                // Filtering each retrieved record
                for (JsonNode node : response) {
                    String parentCode = node.path("parent").path("alpha_2").asText("");
                    String code = node.path("codes").path("alpha_2").asText("");
                    String name = node.path("names").path("common").asText("None");
                    double area = node.path("area").path("kilometers").asDouble(0.0);

                    if (!code.equals("") && parentCode.equals("")) {
                        countriesToSave.add(new Country(code, name, area));
                    }
                }
                // Persist all filtered countries.
                countryRepository.saveAll(countriesToSave);
                System.out.println(countriesToSave.size() + " countries added to the table!");
            }
        }
    }
}