package org.example.demo111.Config.ThreadPool;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class ExecutorPool {
    @Bean("mainThreadExecutor")//括号里面的内容是bean的名称，用于在其他地方注入
    public ThreadPoolTaskExecutor mainThreadExecutor() {
        ThreadPoolTaskExecutor pool=new ThreadPoolTaskExecutor();
        pool.setCorePoolSize(2);//核心线程数
        pool.setMaxPoolSize(5);//最大线程数
        pool.setQueueCapacity(100);//队列容量
        pool.setThreadNamePrefix("mail-");//线程名称前缀
        // 队列满时不丢任务：由调用线程自己执行（会拖慢调度线程，但保证不丢邮件）
        pool.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        pool.setWaitForTasksToCompleteOnShutdown(true);
        pool.setAwaitTerminationSeconds(60);//等待任务完成时间
        pool.initialize();//初始化
        return pool;
    }

    @Bean("AuditThreadExecutor")
    public ThreadPoolTaskExecutor auditThreadExecutor() {
        ThreadPoolTaskExecutor pool=new ThreadPoolTaskExecutor();
        pool.setCorePoolSize(2);//核心线程数
        pool.setMaxPoolSize(4);//最大线程数
        pool.setQueueCapacity(200);//队列容量
        pool.setThreadNamePrefix("audit-");
        pool.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardOldestPolicy());
        //队列满时丢弃最老的任务
        pool.setWaitForTasksToCompleteOnShutdown(true);//等待任务完成
        pool.setAwaitTerminationSeconds(30);//等待任务完成时间
        pool.initialize();//初始化
        return pool;
    }
}
