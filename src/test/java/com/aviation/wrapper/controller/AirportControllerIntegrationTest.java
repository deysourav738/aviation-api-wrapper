package com.aviation.wrapper.controller;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AirportControllerIntegrationTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("aviation-weather.base-url", wireMock::baseUrl);
        registry.add("aviation-weather.cache-ttl-minutes", () -> 1L);
    }

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate restTemplate;

    @Test
    void shouldReturnMappedAirportDetails() {
        wireMock.stubFor(get(urlPathEqualTo("/api/data/airport"))
                .withQueryParam("ids", equalTo("KJFK"))
                .withQueryParam("format", equalTo("json"))
                .willReturn(okJson("""
                        [
                          {
                            "icaoId": "KJFK",
                            "iataId": "JFK",
                            "faaId": "JFK",
                            "name": "NEW YORK/JOHN F KENNEDY INTL ",
                            "state": "NY",
                            "country": "US",
                            "source": "FAA",
                            "type": "ARP",
                            "lat": 40.6399,
                            "lon": -73.7787,
                            "elev": 4,
                            "magdec": "13W",
                            "tower": "T",
                            "runways": [
                              {
                                "id": "04L/22R",
                                "dimension": "12079x200",
                                "surface": "C"
                              }
                            ]
                          }
                        ]
                        """)));

        var response = restTemplate.getForEntity("http://localhost:" + port + "/api/v1/airports/KJFK", String.class);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).contains("\"icao\":\"KJFK\"");
        assertThat(response.getBody()).contains("\"iata\":\"JFK\"");
        assertThat(response.getBody()).contains("\"city\":\"NEW YORK\"");
        assertThat(response.getBody()).contains("\"hasTower\":true");

        wireMock.verify(1, getRequestedFor(urlPathEqualTo("/api/data/airport")));
    }

    @Test
    void shouldReturnNotFoundWhenUpstreamReturnsEmptyArray() {
        wireMock.stubFor(get(urlPathEqualTo("/api/data/airport"))
                .withQueryParam("ids", equalTo("ZZZZ"))
                .withQueryParam("format", equalTo("json"))
                .willReturn(okJson("[]")));

        var response = restTemplate.getForEntity("http://localhost:" + port + "/api/v1/airports/ZZZZ", String.class);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody()).contains("\"code\":\"AIRPORT_NOT_FOUND\"");
    }

    @Test
    void shouldRejectInvalidIcaoCode() {
        var response = restTemplate.getForEntity("http://localhost:" + port + "/api/v1/airports/jfk", String.class);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).contains("\"code\":\"INVALID_ICAO_CODE\"");
    }
}
