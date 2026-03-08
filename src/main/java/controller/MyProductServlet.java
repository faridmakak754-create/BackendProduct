package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletException;

import model.Products;
import model.UsersDao;
import util.JwtUtil;

import java.io.IOException;
import java.util.List;

import com.google.gson.Gson;

@WebServlet("/api/my-products")
public class MyProductServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");

        try {

            // 1️⃣ Get token from Authorization header
            String authHeader = request.getHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"message\":\"Unauthorized\"}");
                return;
            }

            String token = authHeader.substring(7);

            // 2️⃣ Validate token
            if (!JwtUtil.validateToken(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"message\":\"Invalid Token\"}");
                return;
            }

            // 3️⃣ Get email from JWT
            String email = JwtUtil.getEmail(token);

            // 4️⃣ Get user id
            int userId = UsersDao.getUserIdByEmail(email);

            // 5️⃣ Fetch products uploaded by user
            List<Products> products = UsersDao.getProductsByUserId(userId);

            Gson gson = new Gson();
            String json = gson.toJson(products);

            response.getWriter().write(json);

        } catch (Exception e) {

            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"message\":\"Server Error\"}");
        }
    }
}