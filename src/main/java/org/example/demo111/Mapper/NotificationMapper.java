package org.example.demo111.Mapper;

import org.apache.ibatis.annotations.*;
import org.example.demo111.Pojo.Notification.NotificationPojo;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface NotificationMapper {
    /**
     * 统计当前用户的通知数。
     *
     * @param readFlag 0=未读，1=已读，null=不按已读状态过滤
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM notification WHERE user_id = #{userId}" +
            "<if test='readFlag != null'> AND is_read = #{readFlag}</if>" +
            "</script>")
    long countByUser(@Param("userId") Long userId, @Param("readFlag") Integer readFlag);

    @Select("<script>" +
            "SELECT id, user_id, title, content, type, is_read, created_at FROM notification " +
            "WHERE user_id = #{userId}" +
            "<if test='readFlag != null'> AND is_read = #{readFlag}</if> " +
            "ORDER BY created_at DESC, id DESC" +
            "</script>")
    List<NotificationPojo> selectPageByUser(@Param("userId") Long userId,
                                            @Param("readFlag") Integer readFlag);

    /**
     * 用 user_id 一起作为查询条件：查不到即视为不存在，避免越权读取别人的通知。
     */
    @Select("SELECT id, user_id, title, content, type, is_read, created_at " +
            "FROM notification WHERE id = #{id} AND user_id = #{userId}")
    NotificationPojo selectByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE notification SET is_read = 1 " +
            "WHERE id = #{id} AND user_id = #{userId} AND is_read = 0")
    int markReadByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE notification SET is_read = 1 WHERE user_id = #{userId} AND is_read = 0")
    int markAllReadByUser(@Param("userId") Long userId);

    @Insert("INSERT INTO notification (user_id, title, content, type, is_read, created_at) " +
            "VALUES (#{userId}, #{title}, #{content}, #{type}, #{isRead}, #{createdAt})")
    int insertNotification(@Param("userId") Long userId, @Param("title") String title, @Param("content") String content,
               @Param("type") String type, @Param("isRead") int isRead, @Param("createdAt") String createdAt);

    /**
     * 插入带业务唯一键的通知。biz_key 冲突时数据库不重复插入。
     * 用于证书签发通知、到期提醒等可以由业务键去重的通知。
     */
    @Insert("INSERT INTO notification " +
            "(user_id, title, content, type, biz_key, is_read, created_at) " +
            "VALUES (#{userId}, #{title}, #{content}, #{type}, #{bizKey}, #{isRead}, #{createdAt}) " +
            "ON DUPLICATE KEY UPDATE id = id")
    int insertNotificationWithBizKey(@Param("userId") Long userId,
                                     @Param("title") String title,
                                     @Param("content") String content,
                                     @Param("type") String type,
                                     @Param("bizKey") String bizKey,
                                     @Param("isRead") int isRead,
                                     @Param("createdAt") LocalDateTime createdAt);

    @Select("SELECT id FROM notification WHERE biz_key = #{bizKey}")
    Long selectIdByBizKey(@Param("bizKey") String bizKey);

    @Select("SELECT user_id FROM notification WHERE biz_key = #{bizKey}")
    Long selectUserIdByBizKey(@Param("bizKey") String bizKey);

    /**
     * 部门证书续期时，若没有可用的申请人，则找该部门在职的部门负责人。
     * sys_user 中 dept_id 对应部门，DEPT_MANAGER 表示部门负责人。
     */
    @Select("SELECT id FROM sys_user " +
            "WHERE dept_id = #{deptId} AND role = 'DEPT_MANAGER' AND status = 'ACTIVE' " +
            "ORDER BY id LIMIT 1")
    Long selectActiveDeptManagerId(@Param("deptId") Long deptId);

    /**
     * 删除某张证书产生的签发通知、30 天提醒和 7 天提醒。
     * 通知没有 certificate_id 列，用约定好的 biz_key 反查；同一条通知的唯一键也保证它只属于一张证书。
     */
    @Delete("DELETE FROM notification WHERE " +
            "biz_key = CONCAT('CERT_ISSUED:', #{certificateId}) " +
            "OR biz_key LIKE CONCAT('CERT_EXPIRE_30D:', #{certificateId}, ':%') " +
            "OR biz_key LIKE CONCAT('CERT_EXPIRE_7D:', #{certificateId}, ':%')")
    int deleteByCertificateId(@Param("certificateId") Long certificateId);
}
