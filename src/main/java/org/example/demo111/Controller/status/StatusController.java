package org.example.demo111.Controller.status;

import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Pojo.Certificate.PageVOPojo;
import org.example.demo111.Pojo.ResultPojo;
import org.example.demo111.Service.Status.StatusService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class StatusController {
    private StatusService statusService;
    @GetMapping("/api/stats/overview")
    public ResultPojo getOverView(){
        return ResultPojo.success(statusService.getOverView());
    }

    @GetMapping("/api/stats/expiring")
    public ResultPojo getExpiring(PageVOPojo pageVO){
        return ResultPojo.success(statusService.getExpiring(pageVO));
    }
}
