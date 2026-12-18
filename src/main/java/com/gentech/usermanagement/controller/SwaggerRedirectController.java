package com.gentech.usermanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SwaggerRedirectController {

    @GetMapping("/swagger")
    public String swagger() {
        return "redirect:/swagger-ui.html";
    }


    @GetMapping("/docs")
    public String docs() {
        return "redirect:/swagger-ui.html";
    }

    // Custom URL #3
    @GetMapping("/api-docs")
    public String redirectApiDocs() {
        return "redirect:/swagger-ui.html";
    }

}
