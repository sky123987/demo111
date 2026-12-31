package org.example.demo111.Pojo.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserVOPojo {
    private String token;
    private String username;
    private Long id;
    private String nickName;
    private String role;
    private Integer deptId;
    private String deptName;
}
