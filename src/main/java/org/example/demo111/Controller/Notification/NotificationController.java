package org.example.demo111.Controller.Notification;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Config.Exception.BizException;
import org.example.demo111.Config.Note.OperationLog;
import org.example.demo111.Pojo.Notification.NotificationVOPojo;
import org.example.demo111.Pojo.ResultPojo;
import org.example.demo111.Service.Notification.NotificationService;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    /**
     * 通知列表只返回摘要（preview），不返回完整正文.
     */
    @GetMapping("/api/notifications")
    public ResultPojo getNotifications(NotificationVOPojo notificationVOPojo, HttpServletRequest request) {
        Long userId = currentUserId(request);
        log.info("查询通知列表，用户：{}", userId);
        return ResultPojo.success(notificationService.getNotifications(userId, notificationVOPojo));
    }
    /**
     * 查看详情时返回完整 content，并自动标为已读。
     */
    @OperationLog(module = "通知", operation = "查看通知详情", description = "查看通知详情并自动标为已读", saveParams = false)
    @GetMapping("/api/notifications/{id}")
    public ResultPojo getNotificationDetail(@PathVariable String id, HttpServletRequest request) {
        Long userId = currentUserId(request);
        Long notificationId = parseId(id);
        log.info("查看通知详情，用户：{}，通知：{}", userId, notificationId);
        return ResultPojo.success(notificationService.getNotificationDetail(notificationId, userId));
    }

    @OperationLog(module = "通知", operation = "全部标记已读", description = "将当前用户的全部通知标为已读", saveParams = false)
    @PutMapping("/api/notifications/read-all")
    public ResultPojo markAllRead(HttpServletRequest request) {
        Long userId = currentUserId(request);
        log.info("用户 {} 将全部通知标为已读", userId);
        notificationService.markAllRead(userId);
        return ResultPojo.success();
    }
    /**
     * 解析通知ID
     */
    private Long parseId(String id) {
        try {
            long value = Long.parseLong(id);
            if (value <= 0) {
                throw new NumberFormatException("通知ID必须大于 0");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new BizException(40001, "通知ID不合法");
        }
    }

    /**
     * 从请求中获取当前用户ID
     */
    private Long currentUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new BizException(40100, "未登录");
        }
        try {
            return Long.valueOf(userId.toString());
        } catch (NumberFormatException e) {
            throw new BizException(40100, "登录用户信息无效");
        }
    }
}
