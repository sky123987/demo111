package org.example.demo111.Config.Filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.demo111.Config.JWT.JWTUtil;

import java.io.IOException;
@WebFilter("/*")
@Slf4j
public class LoginFilter implements Filter {
    JWTUtil jwtUtil;
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        HttpServletRequest request =(HttpServletRequest) servletRequest;
        log.info("X-Real-IP={}, X-Forwarded-For={}, remoteAddr={}",
                request.getHeader("X-Real-IP"),
                request.getHeader("X-Forwarded-For"),
                request.getRemoteAddr());
        String token=request.getHeader("Authorization");
        String url = request.getRequestURI();
        if(url.contains("/login")||url.contains("/register")){
            filterChain.doFilter(servletRequest,servletResponse);
            return;
        }
        try{
            if(token==null){
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            Claims claims=JWTUtil.parseToken(token);
            request.setAttribute("userId", claims.getSubject());
            filterChain.doFilter(servletRequest,servletResponse);
        }catch (Exception e){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
    }

    @Override
    public void destroy() {
        Filter.super.destroy();
    }
}
