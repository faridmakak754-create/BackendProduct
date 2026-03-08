package model;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class AdminDao {

	public static boolean registerAdmin(Users admin) {
		
		boolean success=false;
		try {
			Connection conn=DBConnection.con();
			String sql ="INSERT INTO users (name,email,password,role,status) VALUES(?,?,?,?,?)";
			PreparedStatement ps=conn.prepareStatement(sql);
			ps.setString(1, admin.getName());
			ps.setString(2, admin.getEmail());
			ps.setString(3, admin.getPassword());
			ps.setString(4, "ADMIN");
			ps.setString(5, "PENDING");
			
			return ps.executeUpdate() >0;
			
			
		}
		catch(Exception e) {
			e.printStackTrace();
			
		}
		return success;
	}
	
}
