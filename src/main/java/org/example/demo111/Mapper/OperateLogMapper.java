package org.example.demo111.Mapper;

import org.apache.ibatis.annotations.*;
import org.example.demo111.Pojo.OperateLog.OperateLogPojo;
import org.example.demo111.Pojo.OperateLog.OperateLogVOPojo;

import java.util.List;
@Mapper
public interface OperateLogMapper {
    @Select({
            "<script>",
            "SELECT id, user_id, action, target_type, target_id, detail, ip",
            "FROM operate_log",
            "<where>",
            "  <if test='userId != null'> AND user_id = #{userId} </if>",
            "  <if test='action != null and action != \"\"'> AND action = #{action} </if>",
            "  <if test='targetType != null'> AND target_type = #{targetType} </if>",
            "  <if test='targetId != null'> AND target_id = #{targetId} </if>",
            "</where>",
            "</script>"
    })
    List<OperateLogPojo> getLogs(OperateLogVOPojo operateLogVOPojo);


    @Insert("""
        INSERT INTO audit_log(user_id, action, target_type, target_id, detail, ip, created_at)
        VALUES(#{userId}, #{action}, #{targetType}, #{targetId}, #{detail}, #{ip}, NOW())
        """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OperateLogPojo operateLogPojo);
}
