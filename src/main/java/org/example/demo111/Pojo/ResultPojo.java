package org.example.demo111.Pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultPojo {
    private Integer code;
    private String message;
    private Object data;

    public static ResultPojo success(){
        return new ResultPojo(200, "success", null);
    }

    public static ResultPojo success(Object data){
        return new ResultPojo(200, "success", data);
    }

    private static ResultPojo error(){
        return new ResultPojo(500, "error", null);
    }

    public static ResultPojo error(Object data){
        return new ResultPojo(500, "error", data);
    }
}
