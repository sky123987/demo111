package org.example.demo111.Pojo.Log;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogPojo {
    private Integer id;
    private Integer userId;
    private String action;
    private String targetType;
    private Integer targetId;
    private String detail;
    private String ip;
    private LocalDateTime createAt;
}
