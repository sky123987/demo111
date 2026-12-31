package org.example.demo111.Pojo.Attachment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadFailed {

    private int index;
    private String fileName;
    private int errorCode;
    private String errorMessage;
}
