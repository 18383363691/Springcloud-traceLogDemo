package com.example.userservice.test;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName：TestController
 * @Author: xuli
 * @Date: 2025/8/26 17:28
 * @Description: 必须描述类做什么事情, 实现什么功能
 */
@RestController
@RequestMapping("/user")
public class TestController {
    private Logger logger= LoggerFactory.getLogger(TestController.class);

    @GetMapping("/sayHello")
    public String sayHello(){
        //todo
        logger.info("调用user-service/user/sayHello接口成功！");
        return "welcome User service";
    }
}
