package com.smartsagar.backend.security;

import com.github.benmanes.caffeine.cache.*;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
public class RateLimits implements WebMvcConfigurer {
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new Limit(15)).addPathPatterns("/api/auth/**");
        registry.addInterceptor(new Limit(60)).addPathPatterns("/api/weather","/api/home/**","/api/fish/predict");
        registry.addInterceptor(new Limit(30)).addPathPatterns("/api/sos/start","/api/vessels/**");
    }

    private static class Limit implements HandlerInterceptor {
        private final Cache<String,AtomicInteger> clients = Caffeine.newBuilder()
                .maximumSize(10000).expireAfterWrite(Duration.ofMinutes(1)).build();
        private final int limit;
        Limit(int limit) { this.limit=limit; }

        public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler) {
            if (!request.getMethod().equals("OPTIONS") &&
                    clients.get(request.getRemoteAddr(), k -> new AtomicInteger()).incrementAndGet()>limit) {
                response.setHeader("Retry-After","60");
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Retry in one minute.");
            }
            return true;
        }
    }
}
