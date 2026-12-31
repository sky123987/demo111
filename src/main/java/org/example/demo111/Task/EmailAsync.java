package org.example.demo111.Task;

import org.example.demo111.Pojo.Schedule.CheckExpiringPojo;
import org.example.demo111.Service.Schedule.Mail.EmailService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class EmailAsync {
    private EmailService emailService;
    @Async("mainThreadExecutor")
    public void sendExpiryAsync(CheckExpiringPojo checkExpiringPojo){
        emailService.sendMain(checkExpiringPojo);
    }
}
