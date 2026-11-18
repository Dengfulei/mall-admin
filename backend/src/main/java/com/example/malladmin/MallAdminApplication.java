package com.example.malladmin;

import com.example.malladmin.test.Validators;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MallAdminApplication {

    public static void main(String[] args) {

        var context = SpringApplication.run(MallAdminApplication.class, args);

//        Validators validators = context.getBean(Validators.class);
//        validators.validate("demo@example.com", "demo1234", "Demo");
    }
}
