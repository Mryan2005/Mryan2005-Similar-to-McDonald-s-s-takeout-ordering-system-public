package top.takeoutorderingsystem.backend.filter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import top.takeoutorderingsystem.backend.Controller.*;
import top.takeoutorderingsystem.backend.repository.EmployeeRepository;
import top.takeoutorderingsystem.backend.util.JwtUtil;

@Component
public class JwtFilter implements HandlerInterceptor {
    private final JwtUtil jwt;
    private final EmployeeRepository accounts;

    public JwtFilter(JwtUtil jwt, EmployeeRepository accounts) {
        this.jwt = jwt;
        this.accounts = accounts;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
        if (!(handler instanceof HandlerMethod method)) return true;
        Class<?> type = method.getBeanType();
        if (!type.getPackageName().equals(HomeController.class.getPackageName())) return true;
        if (type == Ping.class || type == HomeController.class) return true;
        if (type == FrontDeskLoginController.class && method.getMethod().getName().equals("login")) return true;
        String auth = req.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        int id = jwt.getEmployeeId(auth.substring(7));
        var employee = id > 0 ? accounts.findById(id).orElse(null) : null;
        if (employee == null || employee.getDeleted()) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        boolean manageStaff = type == EmployeeController.class ||
                (type == FrontDeskLoginController.class && method.getMethod().getName().equals("register"));
        if (manageStaff && !employee.isAdmin()) {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }
}
