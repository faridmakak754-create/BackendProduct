package controller;

import com.google.gson.Gson;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import model.Users;
import model.UsersDao;
import util.JwtUtil;

import java.io.BufferedReader;
import java.io.IOException;

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");

        try {

            // Read JSON body
            BufferedReader reader = request.getReader();
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            Gson gson = new Gson();
            Users user = gson.fromJson(sb.toString(), Users.class);

            String email = user.getEmail();
            String password = user.getPassword();

            // Validation
            if (email == null || password == null ||
                    email.isEmpty() || password.isEmpty()) {

                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"message\":\"All fields are required\"}");
                return;
            }

            // Check DB
            Users dbUser = UsersDao.checkLogin(email);

            if (dbUser == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"message\":\"Invalid Email or Password\"}");
                return;
            }

            // Check password
            boolean match = org.mindrot.jbcrypt.BCrypt.checkpw(password, dbUser.getPassword());

            if (!match) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"message\":\"Invalid Email or Password\"}");
                return;
            }

            // Check account status
            if (!"ACTIVE".equals(dbUser.getStatus())) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"message\":\"Account pending approval\"}");
                return;
            }

            // Generate JWT
            String token = JwtUtil.generateToken(dbUser.getEmail(), dbUser.getRole());

            // Response JSON
            response.setStatus(HttpServletResponse.SC_OK);

            String jsonResponse = gson.toJson(
                new Object() {
                    String message = "Login Success";
                    String tokenValue = token;
                    String role = dbUser.getRole();
                }
            );

            response.getWriter().write(
                "{\"message\":\"Login Success\",\"token\":\"" + token + "\",\"role\":\"" + dbUser.getRole() + "\"}"
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"message\":\"Server Error\"}");
        }
    }
}