package org.example.demo111.Pojo.Certificate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddOrUpdateCertificationPojo {
    private Integer id;
    private String name;
    private Integer certNo;
    private Integer typeId;
    private String holderType;
    private Integer holderId;
    private String issueOrg;
    private Date issueDate;
    private Date expireDate;
    private String remark;
}
//{
//  "name": "营业执照",
//  "certNo": "9137xxxx",
//  "typeId": 1,
//  "holderType": "COMPANY",
//  "holderId": 1,
//  "issueOrg": "XX 市市场监督管理局",
//  "issueDate": "2020-01-01",
//  "expireDate": "2030-01-01",
//  "remark": ""
//}