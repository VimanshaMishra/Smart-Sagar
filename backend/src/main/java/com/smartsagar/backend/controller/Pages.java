package com.smartsagar.backend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class Pages {
    @GetMapping({"/sos","/research","/fish-detect","/marine-weather","/fishing-zones","/fleet","/account"})
    String dashboard() { return "forward:/index.html"; }
}
