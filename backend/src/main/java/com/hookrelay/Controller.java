package com.hookrelay;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController

public class Controller {

    @GetMapping("/hi")
    public String test(){
        return "getting started";
    }
}
