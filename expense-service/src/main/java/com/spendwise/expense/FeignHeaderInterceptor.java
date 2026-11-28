package com.spendwise.expense;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/** Passes the caller's identity headers on to the next service in the chain. */
@Component
public class FeignHeaderInterceptor implements RequestInterceptor {

    private static final List<String> HEADERS =
            List.of("X-User-Id", "X-User-Name", "X-User-Fullname", "X-User-Role", "X-User-Dept");

    @Override
    public void apply(RequestTemplate template) {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest request = attrs.getRequest();
            for (String h : HEADERS) {
                String v = request.getHeader(h);
                if (v != null) {
                    template.header(h, v);
                }
            }
        }
    }
}
