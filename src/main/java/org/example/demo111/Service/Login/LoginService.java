package org.example.demo111.Service.Login;

import org.example.demo111.Pojo.Login.LoginPojo;
import org.example.demo111.Pojo.User.UserVOPojo;

public interface LoginService {
    public UserVOPojo login(LoginPojo loginPojo);
}
