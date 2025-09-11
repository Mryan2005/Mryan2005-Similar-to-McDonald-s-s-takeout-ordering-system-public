package top.takeoutorderingsystem.backend.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import top.takeoutorderingsystem.backend.util.JwtUtil;
import java.io.IOException;

public class JwtFilter implements Filter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        String requestURI = req.getRequestURI();
        String method = req.getMethod();

        // 放行不需要验证的路径或OPTIONS请求
        if (shouldSkipFilter(requestURI, method)) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = req.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (jwtUtil.validateToken(token)) {
                chain.doFilter(request, response);
                return;
            } else {
                ((HttpServletResponse) response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Token 已过期或无效");
                return;
            }
        }
        ((HttpServletResponse) response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("未提供 Token");
    }

    private boolean shouldSkipFilter(String requestURI, String method) {
        // 放行OPTIONS请求（CORS预检请求）
        if ("OPTIONS".equals(method)) {
            return true;
        }

        // 定义不需要JWT验证的路径
        return requestURI.startsWith("/api/auth/") ||
                requestURI.startsWith("/api/public/") ||
                requestURI.equals("/api/login") ||
                requestURI.equals("/api/register");
    }

}
