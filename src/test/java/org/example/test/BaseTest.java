package org.example.test;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.aeonbits.owner.ConfigFactory;
import org.example.util.Configuration;

public abstract class BaseTest {

    Configuration configuration = ConfigFactory.create(Configuration.class);

    final RequestSpecification spec = new RequestSpecBuilder()
            .setBaseUri(configuration.getUrl())
            .setBasePath(configuration.getPath())
            .setContentType(ContentType.JSON)
            .build()
            .header("Content-Type", "application/json");
}
