package org.example.demo111.Config.Note;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog  {
    public String module();//模块
    public String operation();//操作
    public String description() default "";//描述
    public boolean saveParams() default true;
}
