package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

import org.apache.catalina.connector.Response;

@WebServlet("/api/test")
public class TestServlet extends HttpServlet {

 protected void doGet(HttpServletRequest req, HttpServletResponse res)
 throws IOException {
	 res.setContentType("application/json");

	try {
		 String email = (String) req.getAttribute("email");
		   String role = (String) req.getAttribute("role");

		   res.getWriter().write("Hello " + email + " Role: " + role);
	}
	catch(Exception e) {
		
	
		res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		res.getWriter().write("{\"message\": \"Unauthorized\"}");
		
	}
  
 }
}