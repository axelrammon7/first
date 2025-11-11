package com.axelrammon.first;

import org.springframework.web.bind.annotation.*;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Aplicação Spring Boot funcionando! Acesse /users/ para ver os usuários.";
    }

}

