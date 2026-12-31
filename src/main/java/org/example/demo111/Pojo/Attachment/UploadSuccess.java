package org.example.demo111.Pojo.Attachment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadSuccess {
    private int index;          // 第几个文件，从 0 开始
    private String fileName;
    private Long id;            // 入库后的附件 id
    private Long fileSize;
    private String scanStatus;
}
