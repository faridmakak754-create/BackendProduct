package model;
class Hash{
   public static void main(String[] args){	
  
  String hash = org.mindrot.jbcrypt.BCrypt.hashpw("Farid@123", org.mindrot.jbcrypt.BCrypt.gensalt());
System.out.println(hash);
  }
}

	