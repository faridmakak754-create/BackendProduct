package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UsersDao {
	public static boolean registeruser(Users user) {
		boolean status =false;
		try {
			Connection conn = DBConnection.con();		
			String sql= "INSERT INTO users(name,email, password) "
					+ "VALUES(?,?,?)";
			PreparedStatement ps=conn.prepareStatement(sql);
			ps.setString(1, user.getName());
			ps.setString(2, user.getEmail());
			ps.setString(3, user.getPassword());
			
			return ps.executeUpdate() >0;	
		}
		catch(Exception e){
			e.printStackTrace();
		}
		
		return status;	
	}
	
//login	
	
	public static Users checkLogin(String email) {

	    Users dbUser = null;

	    try {
	        Connection conn = DBConnection.con();

	        String sql = "SELECT * FROM users WHERE email = ?";
	        PreparedStatement ps = conn.prepareStatement(sql);

	        ps.setString(1, email);

	        ResultSet rs = ps.executeQuery();

	        if (rs.next()) {

	            dbUser = new Users();
	            dbUser.setId(rs.getInt("id"));
	            dbUser.setName(rs.getString("name"));
	            dbUser.setEmail(rs.getString("email"));
	            dbUser.setPassword(rs.getString("password"));
	            dbUser.setRole(rs.getString("role"));
	            dbUser.setStatus(rs.getString("status"));

	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return dbUser;
	}
	
	
//	upload product
	public static boolean addProduct(Products p) {
		boolean success=false;
		try {
			Connection conn =DBConnection.con();
			String sql ="INSERT INTO products(category,title,price,discount,rating,description,madeIn,image,user_id) VALUES(?,?,?,?,?,?,?,?,?)";
			PreparedStatement ps=conn.prepareStatement(sql);
			ps.setString(1, p.getCategory());
			ps.setString(2, p.getTitle());
			ps.setDouble(3, p.getPrice());
			ps.setDouble(4, p.getDiscount());
			ps.setDouble(5,p.getRating());
			ps.setString(6, p.getDescription());
			ps.setString(7, p.getMadeIn());
			ps.setString(8, p.getImage());
			ps.setInt(9,p.getUser_id());
			
			return ps.executeUpdate() >0;
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		return success;
	}
		
//	Search id using email
		public static int getUserIdByEmail(String email) {

		    int id = 0;

		    try {

		        Connection conn = DBConnection.con();

		        String sql = "SELECT id FROM users WHERE email=?";

		        PreparedStatement ps = conn.prepareStatement(sql);
		        ps.setString(1, email);

		        ResultSet rs = ps.executeQuery();

		        if (rs.next()) {
		            id = rs.getInt("id");
		        }

		    } catch (Exception e) {
		        e.printStackTrace();
		    }

		    return id;
		
		
	}
		
		
//		fetch all products
		
		public static List<Products> getAllProducts(){
			List<Products> list= new ArrayList();
			try {
				Connection conn= DBConnection.con();
				String sql="SELECT * FROM products ORDER BY created_at DESC";
				PreparedStatement ps =conn.prepareStatement(sql);
				ResultSet rs =ps.executeQuery();
				
				while(rs.next()) {
					Products p= new Products();
					p.setId(rs.getInt("id"));
					p.setCategory(rs.getString("category"));
					p.setTitle(rs.getString("title"));
					p.setPrice(rs.getDouble("price"));
					p.setDiscount(rs.getDouble("discount"));
					p.setRating(rs.getDouble("rating"));
					p.setDescription(rs.getString("description"));
					p.setMadeIn(rs.getString("madeIn"));
					p.setImage(rs.getString("image"));
					p.setUser_id(rs.getInt("user_id"));
					
					list.add(p);
				}
			}
			
			catch(Exception e) {
				e.printStackTrace();
				
			}
			return list;
			
		}
		
		
//		fetch by id
		public static Products getProductById(int id){

		    Products p = null;

		    try{

		        Connection conn = DBConnection.con();

		        String sql = "SELECT * FROM products WHERE id=?";

		        PreparedStatement ps = conn.prepareStatement(sql);

		        ps.setInt(1, id);

		        ResultSet rs = ps.executeQuery();

		        if(rs.next()){

		            p = new Products();

		            p.setId(rs.getInt("id"));
		            p.setCategory(rs.getString("category"));
		            p.setTitle(rs.getString("title"));
		            p.setPrice(rs.getDouble("price"));
		            p.setDiscount(rs.getDouble("discount"));
		            p.setRating(rs.getDouble("rating"));
		            p.setDescription(rs.getString("description"));
		            p.setMadeIn(rs.getString("madeIn"));
		            p.setImage(rs.getString("image"));
		            p.setUser_id(rs.getInt("user_id"));

		        }

		    }catch(Exception e){
		        e.printStackTrace();
		    }

		    return p;
		}
		
		
//		fetch using user_id
		public static List<Products> getProductsByUserId(int userId) {

		    List<Products> list = new ArrayList<>();

		    try {

		        Connection conn = DBConnection.con();

		        String sql = "SELECT * FROM products WHERE user_id=? ORDER BY created_at DESC";

		        PreparedStatement ps = conn.prepareStatement(sql);

		        ps.setInt(1, userId);

		        ResultSet rs = ps.executeQuery();

		        while (rs.next()) {

		            Products p = new Products();

		            p.setId(rs.getInt("id"));
		            p.setCategory(rs.getString("category"));
		            p.setTitle(rs.getString("title"));
		            p.setPrice(rs.getDouble("price"));
		            p.setDiscount(rs.getDouble("discount"));
		            p.setRating(rs.getDouble("rating"));
		            p.setDescription(rs.getString("description"));
		            p.setMadeIn(rs.getString("madeIn"));
		            p.setImage(rs.getString("image"));
		            p.setUser_id(rs.getInt("user_id"));

		            list.add(p);
		        }

		    } catch (Exception e) {
		        e.printStackTrace();
		    }

		    return list;
		}

}
