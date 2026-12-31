package org.example.demo111.Pojo.Notification;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDetailPojo {
    private Long id;
    private String title;
    /**
     * 完整正文，仅在查看通知详情时返回。
     */
    private String content;
    private String type;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
