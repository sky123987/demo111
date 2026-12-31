package org.example.demo111.Pojo.Status;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatusPojo {
    private Long total;
    private Long valid;
    private Long expiring;
    private Long expired;
    private Long voided;
}
//{
//  "total": 120,
//  "valid": 100,
//  "expiring": 15,
//  "expired": 3,
//  "void": 2
//}