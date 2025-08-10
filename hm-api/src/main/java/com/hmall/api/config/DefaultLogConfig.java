package com.hmall.api.config;

import com.hmall.common.utils.UserContext;
import feign.Logger;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;

import static com.hmall.common.domain.RequestHeader.USER_INFO;

public class DefaultLogConfig {
    @Bean
    Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }

    @Bean
    RequestInterceptor userInfoRequestInterceptor(){
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate requestTemplate) {
                String userInfo=null;
                if(UserContext.getUser()==null) {
                    return;
                }
                userInfo = UserContext.getUser().toString();
                requestTemplate.header(USER_INFO,userInfo);
            }
        };
    }

}
