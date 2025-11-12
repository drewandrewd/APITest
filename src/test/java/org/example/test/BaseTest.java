package org.example.test;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.aeonbits.owner.ConfigFactory;
import org.example.util.Configuration;
import org.junit.jupiter.api.BeforeAll;

public abstract class BaseTest {

    static RequestSpecification spec;

    @BeforeAll
    static void setUp() {
        Configuration configuration = ConfigFactory.create(Configuration.class);
        String baseUrl = System.getenv().getOrDefault("BASE_URL", configuration.getUrl());
        String basePath = configuration.getPath();
        spec = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setBasePath(basePath)
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON)
                .build()
                .header("Content-Type", "application/json");
    }
}
