package com.example.tradinghelper.Controller;

import com.example.tradinghelper.Service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExecutionController {

    @Autowired
    private EmailService emailService;

    @RequestMapping("/trader/test")
    public String test(){
        emailService.sendSimpleEmail("Test trader", "If you received this letter then your program is working.");

        return "Wait for e-mail";
    }

    @RequestMapping("/trader/check-sends")
    public String unclosedSends(){
        return "Unclosed email sends: " + emailService.getUnclosedSends();
    }
}
