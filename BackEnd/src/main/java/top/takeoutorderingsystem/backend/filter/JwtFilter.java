package top.takeoutorderingsystem.backend.filter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import top.takeoutorderingsystem.backend.Controller.*;
import top.takeoutorderingsystem.backend.repository.UserRepo;
import top.takeoutorderingsystem.backend.util.JwtUtil;

@Component
public class JwtFilter implements HandlerInterceptor {
    private final JwtUtil jwt;
    private final UserRepo accounts;

    public JwtFilter(JwtUtil jwt, UserRepo accounts) {
        this.jwt = jwt;
        this.accounts = accounts;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        if (!(handler instanceof HandlerMethod method)) return true;
        Class<?> type = method.getBeanType();
        if (!type.getPackageName().equals(HomeController.class.getPackageName())) return true;
        if (type == Ping.class || type == HomeController.class) return true;
        if (type == FrontDeskLoginController.class || type == ProductController.class
                || type == IndexController.class) return true;
        if (type == ImageController.class) {
            if ("GET".equals(req.getMethod()) || "HEAD".equals(req.getMethod())) return true;
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        String auth = req.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        String username = jwt.getUsername(auth.substring(7));
        var user = username == null ? null : accounts.findByUsername(username);
        if (user == null || !Integer.valueOf(0).equals(user.getDeleted())) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        req.setAttribute("customerId", user.getId());
        return true;
    }
}
