package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.AdminDao;
import model.Users;

import java.io.BufferedReader;
import java.io.IOException;

import org.mindrot.jbcrypt.BCrypt;

import com.google.gson.Gson;


@WebServlet("/api/admin/register")
public class AdminRegisterServlet extends HttpServlet {
	
       
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		response.setContentType("application/json");
		
//   read json
		try {
			BufferedReader reader=request.getReader();
			StringBuilder sb= new StringBuilder();
			String line;
			
			while((line =reader.readLine()) !=null) {
				sb.append(line);
			}
			String json =sb.toString();

//			json empty status
			if(json == null || json.trim().isEmpty()) {
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				response.getWriter().write("{\"message\": \"Request body is Empty\" }");
				return;		
			}
			
			Users admin;
			try {
				Gson gson =new Gson ();
				admin =gson.fromJson(json, Users.class);
				
			}
			catch(Exception e) {
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				response.getWriter().write("{\"message\": \"Invalid Json\"}");
				return;
				
			}
			String name= admin.getName();
			String email =admin.getEmail();
			String password =admin.getPassword();
			
//			validation
			if( name ==null ||name.isEmpty() ||
				email ==null || email.isEmpty() ||
				password ==null || password.isEmpty()) {
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				response.getWriter().write("{\"message\": \"All fields are required\"}");
				return;
			}
			
//		hashed password 
			String hashedPassword =BCrypt.hashpw(password, BCrypt.gensalt());
			admin.setPassword(hashedPassword);
			
//			to database
			boolean success =AdminDao.registerAdmin(admin);
			if(success) {
				response.setStatus(HttpServletResponse.SC_CREATED);
				response.getWriter().write("{\"message\": \"Wait for MAIN_ADMIN approved\"}");
				
			}	
			else {
				response.setStatus(HttpServletResponse.SC_CONFLICT);
				response.getWriter().write("{\"message\": \"Email already Exist.\"}");
				
			}
		}
		catch(Exception e) {
			e.printStackTrace();
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getWriter().write("{\"message\": \"Server Error\"}");
			
		}
	}

}
