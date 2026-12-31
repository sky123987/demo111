package org.example.demo111.Pojo.Notification;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class NotificationVOPojo {
    // 查询参数：page 默认 1；size 默认 10（1~100）；unread 可选（true 只看未读，false 只看已读）。
    private Integer page;
    private Integer size;
    private Boolean unread;

}
