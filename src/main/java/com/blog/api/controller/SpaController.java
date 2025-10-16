package com.blog.api.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class SpaController {

    @RequestMapping(value = "/{path:^(?!api|uploads).*$}/**")
    public String forward() {
        // Forward to home page so that route is preserved.
        return "forward:/index.html";
    }
}