package org.example.demo111.Pojo.Certificate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RenewalsVOPojo {
    private LocalDate newExpireDate;
    private String remark;
}
