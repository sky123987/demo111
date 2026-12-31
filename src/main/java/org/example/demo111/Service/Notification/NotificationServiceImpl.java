package org.example.demo111.Service.Notification;

import com.github.pagehelper.PageHelper;
import lombok.RequiredArgsConstructor;
import org.example.demo111.Config.Exception.BizException;
import org.example.demo111.Mapper.NotificationMapper;
import org.example.demo111.Pojo.Notification.NotificationDetailPojo;
import org.example.demo111.Pojo.Notification.NotificationPagePojo;
import org.example.demo111.Pojo.Notification.NotificationPojo;
import org.example.demo111.Pojo.Notification.NotificationSummaryPojo;
import org.example.demo111.Pojo.Notification.NotificationVOPojo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 100;
    private static final int PREVIEW_MAX_LENGTH = 60;

    private final NotificationMapper notificationMapper;
    /**
     * 获取通知列表
     */
    @Override
    @Transactional(readOnly = true)
    public NotificationPagePojo getNotifications(Long userId, NotificationVOPojo notificationVOPojo) {
        requireUser(userId);
        NotificationVOPojo query = notificationVOPojo == null ? new NotificationVOPojo() : notificationVOPojo;

        int page = query.getPage() == null ? DEFAULT_PAGE : query.getPage();
        int size = query.getSize() == null ? DEFAULT_SIZE : query.getSize();
        if (page < 1) {
            throw new BizException(40001, "page 必须大于等于 1");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new BizException(40001, "size 必须在 1 到 100 之间");
        }

        // unread=true 只看未读（is_read=0）；unread=false 只看已读（is_read=1）；不传则看全部。
        Integer readFlag = query.getUnread() == null ? null : (query.getUnread() ? 0 : 1);
//        long total = notificationMapper.countByUser(userId, readFlag);
//        long offset = (long) (page - 1) * size;
        PageHelper.startPage(page, size);
        List<NotificationPojo> rows = notificationMapper.selectPageByUser(userId, readFlag);
        List<NotificationSummaryPojo> records = rows.stream().map(this::toSummary).toList();
        long total = PageHelper.getLocalPage().getTotal();
        return new NotificationPagePojo(records, total, page, size);
    }
    /**
     * 获取通知详情
     */
    @Override
    @Transactional
    public NotificationDetailPojo getNotificationDetail(Long id, Long userId) {
        requireUser(userId);
        if (id == null || id <= 0) {
            throw new BizException(40001, "通知ID不合法");
        }
        NotificationPojo notification = notificationMapper.selectByIdAndUser(id, userId);
        if (notification == null) {
            throw new BizException(40400, "通知不存在");
        }
        if (!Boolean.TRUE.equals(notification.getIsRead())) {
            notificationMapper.markReadByIdAndUser(id, userId);
            notification.setIsRead(true);
        }
        return new NotificationDetailPojo(notification.getId(), notification.getTitle(),
                notification.getContent(), notification.getType(), notification.getIsRead(),
                notification.getCreatedAt());
    }
    /**
     * 标记所有通知为已读
     */
    @Override
    public int markAllRead(Long userId) {
        requireUser(userId);
        return notificationMapper.markAllReadByUser(userId);
    }
    /**
     * 将 NotificationPojo 转换为 NotificationSummaryPojo
     */
    private NotificationSummaryPojo toSummary(NotificationPojo notification) {
        return new NotificationSummaryPojo(notification.getId(), notification.getTitle(),
                buildPreview(notification.getContent()), notification.getType(),
                notification.getIsRead(), notification.getCreatedAt());
    }

    /**
     * 列表摘要最多 60 个字符：超出时保留前 59 个字符并追加省略号。
     * 使用 codePoint 计算长度，避免把 emoji 等代理对从中间截断。
     */
    static String buildPreview(String content) {
        if (content == null) {
            return null;
        }
        int length = content.codePointCount(0, content.length());
        if (length <= PREVIEW_MAX_LENGTH) {
            return content;
        }
        int end = content.offsetByCodePoints(0, PREVIEW_MAX_LENGTH - 1);
        return content.substring(0, end) + "…";
    }
    /**
     * 确保用户已登录
     */
    private void requireUser(Long userId) {
        if (userId == null) {
            throw new BizException(40100, "未登录");
        }
    }
}
