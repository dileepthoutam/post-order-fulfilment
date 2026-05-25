package com.dileep;

import com.fasterxml.jackson.databind.ObjectMapper;

public final class JsonSupport {

    private JsonSupport() {
    }

    public static ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}
