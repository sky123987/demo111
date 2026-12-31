package org.example.demo111.Service.Notification;

import org.example.demo111.Pojo.Notification.NotificationDetailPojo;
import org.example.demo111.Pojo.Notification.NotificationPagePojo;
import org.example.demo111.Pojo.Notification.NotificationVOPojo;

public interface NotificationService {
    /**
     * 查询当前用户的通知列表（仅摘要，按创建时间倒序）。
     */
    NotificationPagePojo getNotifications(Long userId, NotificationVOPojo notificationVOPojo);

    /**
     * 查看当前用户的一条通知详情，并把未读通知标为已读。
     */
    NotificationDetailPojo getNotificationDetail(Long id, Long userId);

    /**
     * 把当前用户的全部未读通知标为已读，返回本次实际更新的条数。
     */
    int markAllRead(Long userId);
}
