package com.interactivemap.world_travel_stats.config;

import com.interactivemap.world_travel_stats.entity.Country;
import com.interactivemap.world_travel_stats.repository.CountryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @org.springframework.beans.factory.annotation.Value("${RESTCOUNTRY_API}")
    private String apiKey;
    private final CountryRepository countryRepository;

    public DatabaseInitializer(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Override
    public void run(String... args) throws Exception {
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
        int i = 0;
        while (update && i < 3) {
            System.out.println("Getting data from API...");

            HttpClient client = HttpClient.newHttpClient();

            
            String offset = String.valueOf(i*100);
            i++;
            String uri = "https://api.restcountries.com/countries/v5?limit=100&offset=" + offset;
            
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .header("Authorization", "Bearer " + apiKey)
                .GET()
                .build();

            HttpResponse<String> apiResponse = client.send(request, HttpResponse.BodyHandlers.ofString());
            String rawJson = apiResponse.body();

            ObjectMapper mapper = new ObjectMapper();
            JsonNode response = mapper.readTree(rawJson).path("data").path("objects");

            if (response != null && response.isArray()) {
                List<Country> countriesToSave = new ArrayList<>();

                for (JsonNode node : response) {
                    String parentCode = node.path("parent").path("alpha_2").asText("");
                    String code = node.path("codes").path("alpha_3").asText("");
                    String name = node.path("names").path("common").asText("None");
                    double area = node.path("area").path("kilometers").asDouble(0.0);

                    if (!code.equals("") && parentCode.equals("")) {
                        countriesToSave.add(new Country(code, name, area));
                    }
                }

                countryRepository.saveAll(countriesToSave);
                System.out.println(countriesToSave.size() + " countries added to the table!");
            }
        }
    }
}