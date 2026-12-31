package org.example.demo111.Mapper;

import org.apache.ibatis.annotations.*;
import org.example.demo111.Pojo.Attachment.AttachmentPojo;
import org.springframework.web.bind.annotation.DeleteMapping;

@Mapper
public interface AttachmentMapper {
    @Select("SELECT id, certificate_id, file_name, file_path AS url, file_size, content_type, " +
            "scan_status, uploaded_by, uploaded_at " +
            "FROM certificate_attachment WHERE id = #{id} AND deleted = 0")
    AttachmentPojo selectById(Long id);

    @Insert("INSERT INTO certificate_attachment " +
            "(certificate_id, file_name, file_path, file_size, content_type, scan_status, uploaded_by, uploaded_at) " +
            "VALUES (#{certificateId}, #{fileName}, #{url}, #{fileSize}, #{contentType}, " +
            "#{scanStatus}, #{uploadedBy}, #{uploadedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AttachmentPojo attachment);
    @Update("UPDATE certificate_attachment SET deleted = 1 WHERE id = #{id} AND deleted = 0")
    void deleteById(Long id);
    @Select("SELECT COUNT(*) FROM certificate_attachment WHERE certificate_id = #{certificateId} AND deleted = 0")
    int countNum(long certificateId);
}
