package com;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {
        "app.jwt.secret=test-secret-nur-fuer-tests-mind-32-zeichen-lang",
        "app.jwt.cookie-secure=false"
})
public abstract class BaseIntegrationTest {

    @Autowired
    protected ObjectMapper objectMapper;
    
    @ServiceConnection 
    static PostgreSQLContainer<?> postgresContainer = 
            new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        postgresContainer.start();
    }

}
