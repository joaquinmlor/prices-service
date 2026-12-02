package com.example.prices;

import com.intuit.karate.junit5.Karate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PricesKarateIT {

  private final int port;

  PricesKarateIT(@LocalServerPort final int port) {
    this.port = port;
  }

  @Karate.Test
  Karate prices() {
    return Karate.run("classpath:karate/prices.feature")
        .systemProperty("karate.port", String.valueOf(port));
  }
}
