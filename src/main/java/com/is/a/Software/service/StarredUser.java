package com.is.a.Software.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class StarredUser {

    private static final String TOKEN = "YOUR_TOKEN";

    public List<String> getAllUser() {
        List<String> users = new ArrayList<>();
        HttpClient client = HttpClient.newHttpClient();
        ObjectMapper mapper = new ObjectMapper();

        int page = 1;

        try {
            while (true) {

                String url = "https://api.github.com/repos/is-a-software/is-a-software/stargazers?per_page=100&page=" + page;

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        // .header("Authorization", "Bearer " + TOKEN)
                        .header("Accept", "application/vnd.github+json")
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                JsonNode jsonArray = mapper.readTree(response.body());

                // stop if empty
                if (jsonArray.size() == 0) break;

                // extract usernames
                for (JsonNode user : jsonArray) {
                    users.add(user.get("login").asText());
                }

                page++;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return users;
    }

}