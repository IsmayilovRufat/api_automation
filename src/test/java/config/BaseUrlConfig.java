package config;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

public final class BaseUrlConfig {

    private BaseUrlConfig() {
    }

    public static final String BASEURL = "https://dummyjson.com";

    public static RequestSpecification baseSpec() {

        RequestSpecBuilder builder = new RequestSpecBuilder();
        builder.setBaseUri(BASEURL);
        builder.setContentType("application/json");
        return builder.build();
    }

}

