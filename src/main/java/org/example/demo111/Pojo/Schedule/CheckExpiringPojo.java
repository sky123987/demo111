package org.example.demo111.Pojo.Schedule;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckExpiringPojo {
    private Long id;
    private Long certificateId;
    private LocalDate expireDate;
    private String stage;
    private LocalDateTime availableAt;
    private Integer attempts;
    private Integer maxAttempts;
}
//id, certificate_id, expire_date, stage, available_at
