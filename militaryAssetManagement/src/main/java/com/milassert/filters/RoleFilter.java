package com.milassert.filters;
import java.io.IOException;
import java.util.Set;
import com.milassert.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter({"/api/dashboard/*", "/api/purchases/*", "/api/transfers/*", "/api/assignments/*"})
public class RoleFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        if (session == null) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        Set<String> roles = user.getRoles();
        String path = req.getRequestURI();

        boolean allowed;
        if (path.contains("/dashboard")) {
            allowed = roles.contains("ADMIN") || roles.contains("BASE_COMMANDER") || roles.contains("LOGISTICS_OFFICER");
        } else if (path.contains("/purchases")) {
            allowed = roles.contains("ADMIN") || roles.contains("LOGISTICS_OFFICER");
        } else if (path.contains("/transfers")) {
            allowed = roles.contains("ADMIN") || roles.contains("BASE_COMMANDER") || roles.contains("LOGISTICS_OFFICER");
        } else if (path.contains("/assignments")) {
            allowed = roles.contains("ADMIN") || roles.contains("BASE_COMMANDER");
        } else {
            allowed = true;
        }

        if (!allowed) {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }
}
