package com.mendly.repair_service.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;
import java.lang.reflect.Type;

// A new repair always belongs to the signed-in customer.
@ControllerAdvice
public class CustomerIdAdvice extends RequestBodyAdviceAdapter {
    private final HttpServletRequest request;

    public CustomerIdAdvice(HttpServletRequest request) {
        this.request = request;
    }

    @Override
    public boolean supports(MethodParameter parameter, Type type, Class<? extends HttpMessageConverter<?>> converter) {
        return true;
    }

    @Override
    public Object afterBodyRead(Object body, HttpInputMessage input, MethodParameter parameter, Type type,
                                Class<? extends HttpMessageConverter<?>> converter) {
        var bean = new BeanWrapperImpl(body);
        if (bean.isWritableProperty("customerId")) bean.setPropertyValue("customerId", request.getAttribute("uid"));
        return body;
    }
}
