package Connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;



public class MyConnection {
    
    public static Connection getConnection(){
        String url = "jdbc:mysql://localhost:3306/marapos";
        String username = "root";
        String password = "";
        Connection connection= null;
        try {
            
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(url, username, password);
            System.out.println("Conectado");
        } catch(ClassNotFoundException | SQLException e){
            System.out.println("Error al conectarse a la base de datos");
        }
        
        return connection;
    }
    
}