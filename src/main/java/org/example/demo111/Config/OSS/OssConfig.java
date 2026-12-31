package org.example.demo111.Config.OSS;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.credentials.EnvironmentVariableCredentialsProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OssConfig {

    @Bean(destroyMethod = "close")
    public OSSClient ossClient(@Value("${aliyun.oss.region}") String region,
                               @Value("${aliyun.oss.endpoint}") String endpoint) {
        // 凭证从环境变量 OSS_ACCESS_KEY_ID / OSS_ACCESS_KEY_SECRET 读取，不写进代码或 yml
        return OSSClient.newBuilder()
                .credentialsProvider(new EnvironmentVariableCredentialsProvider())
                .region(region)
                .endpoint(endpoint)
                .build();
    }
}
