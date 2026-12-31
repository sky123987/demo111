package org.example.demo111.Task;

import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Service.Schedule.CheckExpiring.CheckExpiringService;
import lombok.RequiredArgsConstructor;
import org.example.demo111.Service.Schedule.Expired.ExpiredService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class ScheduleCheckExpiring {
    private final CheckExpiringService checkExpiringService;
    private final ExpiredService expiredService;
    /**这是检查到期七天和30天一次提醒*/
    /**每10秒执行一次，固定延迟*/
    @Scheduled(fixedDelay = 10000)//每10秒执行一次，固定延迟
    public void checkExpiring() {
        /**开始检查到期提醒任务*/
        log.debug("开始检查到期提醒任务");
        String workerOwner = LocalDateTime.now().toString() + "#" + UUID.randomUUID().toString();
        if(workerOwner.length() >100){
            workerOwner = workerOwner.substring(0,100);
        }
        checkExpiringService.checkExpiring(workerOwner);

    }

    /**每天检测是否有到期的证书*/
    @Scheduled(cron = "0 0 0 * * ?" , zone = "Asia/Shanghai")
    public void checkExpiringDay() {
        log.debug("开始检查到期提醒任务");
        String workerOwner = LocalDateTime.now().toString() + "#" + UUID.randomUUID().toString();
        if(workerOwner.length() >100){
            workerOwner = workerOwner.substring(0,100);
        }
        expiredService.expired();
    }
}
