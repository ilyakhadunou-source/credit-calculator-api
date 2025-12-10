package ru.pointschool.creditcalculator.asserts;

import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Dennis Tikhomirov
 */


public class RestAsserts {

Response response;
    public RestAsserts(Response response){
        this.response = response;
    }

    public static RestAsserts assertThat(Response response){
        return new RestAsserts(response);
    }

    public RestAsserts isCorrectCode(int expectedCode){
        assertEquals(expectedCode,this.response.getStatusCode(),"");
        return this;
    }

    public RestAsserts isCorrectHeader(int expectedCode){
        assertEquals(expectedCode,this.response.getStatusCode(),"");
        return this;
    }
}
