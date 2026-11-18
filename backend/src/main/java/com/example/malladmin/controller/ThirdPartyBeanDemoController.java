package com.example.malladmin.controller;

import com.example.malladmin.common.ApiResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ThirdPartyBeanDemoController {

    private final ObjectWriter jsonWriter;

    public ThirdPartyBeanDemoController(@Qualifier("demoJsonWriter") ObjectWriter jsonWriter) {
        this.jsonWriter = jsonWriter;
    }

    @GetMapping(value = "/api/demo/third-party-bean", produces = MediaType.APPLICATION_JSON_VALUE)
    public String showBean() throws JsonProcessingException {
        return jsonWriter.writeValueAsString(ApiResponse.success(Map.of("bean", "demoJsonWriter")));
    }
}
