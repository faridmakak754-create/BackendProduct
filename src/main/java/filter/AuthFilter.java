package filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import util.JwtUtil;
import java.io.IOException;

@WebFilter("/api/*")
public class AuthFilter implements Filter {

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // CORS
        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");

        // Allow preflight
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            res.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        String path = req.getRequestURI();

        // public endpoints
        if (path.endsWith("/login") ||
            path.endsWith("/register") ||
            path.endsWith("/logout")) {

            chain.doFilter(request, response);
            return;
        }

        // allow public product fetch
        if (path.endsWith("/products") && req.getMethod().equals("GET")) {
            chain.doFilter(request, response);
            return;
        }

        // read header
        String authHeader = req.getHeader("Authorization");

   
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.getWriter().write("{\"message\":\"Missing Token\"}");
            return;
        }

        String token = authHeader.substring(7);

        if (!JwtUtil.validateToken(token)) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.getWriter().write("{\"message\":\"Invalid Token\"}");
            return;
        }

        String email = JwtUtil.getEmail(token);
        String role = JwtUtil.getRole(token);

        req.setAttribute("email", email);
        req.setAttribute("role", role);

        chain.doFilter(request, response);
    }
}