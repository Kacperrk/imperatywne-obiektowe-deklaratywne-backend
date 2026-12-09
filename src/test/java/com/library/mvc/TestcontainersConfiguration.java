package com.library.mvc;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

// Public so that repository tests in feature packages can import it.
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

  // Keep Postgres version in sync with `compose.yaml`.
  private static final String POSTGRES_IMAGE = "postgres:18-alpine";

  @Bean
  @ServiceConnection
  PostgreSQLContainer postgresContainer() {
    return new PostgreSQLContainer(DockerImageName.parse(POSTGRES_IMAGE));
  }
}
