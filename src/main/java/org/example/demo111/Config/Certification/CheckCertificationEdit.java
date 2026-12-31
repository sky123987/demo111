package org.example.demo111.Config.Certification;

import org.example.demo111.Pojo.Certificate.AddOrUpdateCertificationPojo;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CheckCertificationEdit {
    public void checkCertificationEdit(Integer rows, AddOrUpdateCertificationPojo addOrUpdateCertificationPojo) {
        if(rows<=0)
            throw new RuntimeException("修改证书失败");
        if(addOrUpdateCertificationPojo.getId()==null)
            throw new RuntimeException("修改成功但未获取到主键");
    }
    public void checkCertificationEdit(Integer rows) {
        if(rows<=0)
            throw new RuntimeException("修改证书失败");
    }
}
