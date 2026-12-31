package org.example.demo111.Mapper;

import org.apache.ibatis.annotations.Mapper;
import org.example.demo111.Pojo.Login.LoginPojo;
import org.example.demo111.Pojo.User.UserVOPojo;

@Mapper
public interface UserMapper {
    LoginPojo login(String user);
    UserVOPojo getUserVOPojo(String user);
}
