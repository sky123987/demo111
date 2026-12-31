package org.example.demo111.Pojo.Notification;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPagePojo {
    private List<NotificationSummaryPojo> records;
    private Long total;
    private Integer page;
    private Integer size;
}
