package com.sistematiza.pet_sistematiza.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RootController {

    @GetMapping("/")
    public String redirecionarParaHome() {
        return "redirect:/web/animais/home";
    }
}
