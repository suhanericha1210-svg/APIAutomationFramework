package com.api.test.util;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;

import java.io.InputStream;
import java.util.function.Consumer;

import static io.restassured.RestAssured.given;

public class StreamingUtil {

    //Using jackson streaming api


        public static <T> void processLargeJson(Response response,
                                                Class<T> clazz,
                                                Consumer<T> processor) throws Exception {

            InputStream is = response.asInputStream();

            ObjectMapper mapper = new ObjectMapper();
            JsonFactory factory = mapper.getFactory();

            try (JsonParser parser = factory.createParser(is)) {

                while (parser.nextToken() != null) {

                    if (parser.currentToken() == JsonToken.START_OBJECT) {
                        T obj = mapper.readValue(parser, clazz);

                        // Let caller decide what to do
                        processor.accept(obj);
                    }
                }
            }
        }
    }


