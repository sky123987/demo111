package org.example.demo111.Controller.Login;

import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Config.Note.OperationLog;
import org.example.demo111.Config.JWT.JWTUtil;
import org.example.demo111.Pojo.ResultPojo;
import org.example.demo111.Pojo.User.UserVOPojo;
import org.example.demo111.Service.Login.LoginService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.example.demo111.Pojo.Login.LoginPojo;
@RestController("/api/auth/login")
@Slf4j
public class loginController {
    private LoginService loginService;
    private UserVOPojo userVOPojo;
    @OperationLog(module = "认证", operation = "登录", description = "用户登录", saveParams = false)
    @PostMapping
    public ResultPojo login(@RequestBody LoginPojo loginPojo) {
        userVOPojo = loginService.login(loginPojo);
        if(userVOPojo != null) {
            log.info("登录成功");
            String token = JWTUtil.createToken(loginPojo);
            userVOPojo.setToken(token);
            return ResultPojo.success(userVOPojo);
        }
        else {
            log.info("登录失败");
            return ResultPojo.error("账号或密码错误");
        }
    }
}
