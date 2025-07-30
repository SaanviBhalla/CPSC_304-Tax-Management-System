package com.govtax.taxmanager.controller;

import com.govtax.taxmanager.repository.DatabaseConnectionHandler;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class HelloController {
    @GetMapping("/")
    public String hello() {
        Dotenv dotenv = Dotenv.configure().directory("./src/main/java/com/govtax/taxmanager/.env").load();
        return dotenv.get("DB_USER");
    }
}
