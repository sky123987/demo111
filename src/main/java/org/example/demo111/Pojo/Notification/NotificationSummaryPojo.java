package org.example.demo111.Pojo.Notification;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationSummaryPojo {
    private Long id;
    private String title;
    /**
     * 列表只返回正文摘要，完整正文通过通知详情接口获取。
     */
    private String preview;
    private String type;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
