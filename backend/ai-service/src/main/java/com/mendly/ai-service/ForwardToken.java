package com.mendly.ai;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

// Sends the caller's own JWT to repair-service.
@Component
public class ForwardToken implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate template) {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes a) {
            String header = a.getRequest().getHeader("Authorization");
            if (header != null) template.header("Authorization", header);
        }
    }
}
