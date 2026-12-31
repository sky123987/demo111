package org.example.demo111.Pojo.Attachment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadResult {
    private int total;
    private int successCount;
    private int failCount;
    private boolean partialSuccess;
    private List<UploadSuccess> successList = new ArrayList<>();
    private List<UploadFailed> failList = new ArrayList<>();
}
