package org.example.demo111.Config.ThreadPool;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
@EnableScheduling
public class SchedulingConfigurer {
    // 配置任务调度器
    @Bean
    // 创建一个线程池任务调度器
    public TaskScheduler setTaskScheduler() {
        // 创建一个线程池任务调度器
        ThreadPoolTaskScheduler pool=new ThreadPoolTaskScheduler();
        // 设置线程池大小
        pool.setPoolSize(10);//同时执行的任务数量
        // 设置线程名称前缀
        pool.setThreadNamePrefix("biz-schedule-");
        // 设置等待任务完成
        pool.setWaitForTasksToCompleteOnShutdown(true);
        // 设置等待时间
        pool.setAwaitTerminationSeconds(30);
        return pool;
    }
}
