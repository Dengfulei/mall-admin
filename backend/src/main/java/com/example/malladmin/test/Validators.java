package com.example.malladmin.test;

import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class Validators {
    private final List<Validator> validators;

    public Validators(List<Validator> validators) {
        this.validators = validators;
    }

    public void validate(String email, String password, String name) {
        for (var validator : this.validators) {
            validator.validate(email, password, name);
        }
    }
}
