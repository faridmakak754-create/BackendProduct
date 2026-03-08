package controller;

import jakarta.servlet.http.*;
import model.Users;
import model.UsersDao;
import jakarta.servlet.annotation.WebServlet;
import java.io.BufferedReader;
import java.io.IOException;
import org.mindrot.jbcrypt.BCrypt;
import com.google.gson.Gson;

@WebServlet("/api/user/register")
public class UserRegisterServlet extends HttpServlet {


    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
 
    	response.setContentType("application/json");
    	
    	try {		
    	//Read Json 
    	BufferedReader reader =request.getReader();
    	StringBuilder sb =new StringBuilder();
    	String line;
    	
    	while ((line = reader.readLine()) !=null) {
    		sb.append(line);
    	}
    	String json = sb.toString();

    	if(json == null || json.trim().isEmpty()) {
    	    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
    	    response.getWriter().write("{\"message\":\"Request body is empty\"}");
    	    return;
    	}

//    	check Invalid
    	Users user;
    	try {
    		Gson gson = new Gson();
    		user = gson.fromJson(json, Users.class);
    	}
    	catch(Exception e) {
    		response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
    		response.getWriter().write("{\"message\": \"Invalid JSON\"}");
    		return;
    		
    	}
 
    	String name=user.getName();
    	String email=user.getEmail();
    	String password=user.getPassword();
    	
    	//validation
    	if( name ==null || name.isEmpty() ||
    		email ==null || email.isEmpty() ||
    		password == null || password.isEmpty()){
    		
    		response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
    		response.getWriter().write("{\"message\": \"All fields are required\"}");
    		return;	
    	}
    	
//    	hashed password
    	
    	String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
    	user.setPassword(hashedPassword);
    	
    		boolean success = UsersDao.registeruser(user);		
    		if(success) {
    			response.setStatus(HttpServletResponse.SC_CREATED);
    			response.getWriter().write("{\"message\": \"Registered Success\"}");
    		}
    		else {
    			response.setStatus(HttpServletResponse.SC_CONFLICT);
    			response.getWriter().write("{\"message\": \"Email already exist\"}");
    		}
    		
    	}
    	catch(Exception e) {
    		
    		e.printStackTrace();
    		response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    		response.getWriter().write("{\"message\": \"Plesse Wait Server Error\"}");
    		return;
    	}
    	
    }
}