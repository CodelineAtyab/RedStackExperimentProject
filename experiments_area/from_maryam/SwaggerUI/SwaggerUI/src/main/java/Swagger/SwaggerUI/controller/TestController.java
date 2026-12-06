package Swagger.SwaggerUI.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController
public class TestController {

    @GetMapping("/test/secure")
    public String secureTest(){
        return "You are authenticated";

    }

    @GetMapping("/test/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminTest(){
        return "Welcome Admin";
    }

}
