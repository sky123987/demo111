package org.example.demo111.Pojo.Certificate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageVOPojo {
    private String keyWord;//模糊查询
    private Long typeId;
    private String status;
    private String holderType;
    private Long deptId;
    private Integer page;
    private Integer size;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate expireDate;//查询在某一天过期
    private Integer expiringDays;//查询在多少天内将要过期
}