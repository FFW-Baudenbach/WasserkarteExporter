package wasserkarteexporter.service;

import wasserkarteexporter.pojo.WasserkarteInfoResponse;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class HydrantService {

    /**
     * Get Hydrants from Wasserkarte.Info
     * @param latitude
     * @param longitude
     * @param numItems
     * @param range in km
     * @param token
     * @return Optional response. Might be empty if no token present or on any other error.
     */
    public Optional<WasserkarteInfoResponse> GetHydrants(double latitude, double longitude, int numItems, double range, String token)
    {
        String baseUrl = "https://api.wasserkarte.info/2.0/getSurroundingWaterSources/";
        String url = baseUrl + "?source=alamosam";

        url += buildProperParameter("token", token);
        url += buildProperParameter("lat", String.valueOf(latitude));
        url += buildProperParameter("lng", String.valueOf(longitude));
        url += buildProperParameter("range", String.valueOf(range));
        url += buildProperParameter("numItems", String.valueOf(numItems));

        return call(url);
    }

    private Optional<WasserkarteInfoResponse> call(String url)
    {
        try (HttpClient client = HttpClient.newHttpClient())
        {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                return Optional.empty();
            }

            String body = response.body();

            ObjectMapper mapper = new ObjectMapper();
            WasserkarteInfoResponse result =
                    mapper.readValue(body, WasserkarteInfoResponse.class);

            return Optional.of(result);

        }
        catch (Exception e) {
            System.out.println(e.getMessage());
            return Optional.empty();
        }
    }

    private static String buildProperParameter(String param, String value) {
        if (value == null || value.isEmpty())
            return "";
        return "&" + param + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
