package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import model.Products;
import model.UsersDao;
import util.JwtUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

import com.google.gson.Gson;

@WebServlet("/api/products")
public class ProductServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");

        try {

            // Read JWT token from Authorization header
            String authHeader = request.getHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"message\":\"Unauthorized\"}");
                return;
            }

            // Extract token
            String token = authHeader.substring(7);

            // Get email from JWT
            String email = JwtUtil.getEmail(token);

            if (email == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"message\":\"Invalid Token\"}");
                return;
            }

            // Read JSON from frontend
            BufferedReader reader = request.getReader();
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            Gson gson = new Gson();
            Products products = gson.fromJson(sb.toString(), Products.class);

            // Get user id from database
            int userId = UsersDao.getUserIdByEmail(email);

            // Set user_id
            products.setUser_id(userId);

            // Insert product
            boolean success = UsersDao.addProduct(products);

            if (success) {
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write("{\"message\":\"Product Added Successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"message\":\"Failed to add product\"}");
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"message\":\"Server Error\"}");
        }
    }

    // Fetch products
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");

        try {

            String id = request.getParameter("id");

            Gson gson = new Gson();

            if (id != null) {

                int productId = Integer.parseInt(id);

                Products product = UsersDao.getProductById(productId);

                String json = gson.toJson(product);

                response.getWriter().write(json);

            } else {

                List<Products> products = UsersDao.getAllProducts();

                String json = gson.toJson(products);

                response.getWriter().write(json);
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.getWriter().write("{\"message\":\"Failed to fetch products\"}");
        }
    }

}