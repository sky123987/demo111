package org.example.demo111.Service.Login;

import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Mapper.UserMapper;
import org.example.demo111.Pojo.Login.LoginPojo;
import org.example.demo111.Pojo.User.UserVOPojo;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LoginServiceImpl implements LoginService {
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    private UserMapper userMapper;
    @Override
    public UserVOPojo login(LoginPojo loginPojo) {
        String username=loginPojo.getUsername();
        String password=bCryptPasswordEncoder.encode(loginPojo.getPasswordHash());
        if((!password.isEmpty())&&password!=null&&password.equals(userMapper.login(username).getPasswordHash())){
            return userMapper.getUserVOPojo(username);
        }else{
            return null;
        }
    }
}
