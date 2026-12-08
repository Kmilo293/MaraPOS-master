/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

import Model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JTable;
import static Connection.MyConnection.getConnection;

/**
 *
 * @author camil
 */
public class UsersConnection {
    
    //////////////////////USUARIOS//////////////////////////////////////////////
    //Btw, IdUser hace referencia al campo de la tabla de datos que se llama "IdUsuarios"
    //Uso Username para la ubicar usuarios en algunas consultas porque el Username es UNIQUE
    
    public User getUserData(String Username, String Password){
        
        String sql= "SELECT id, rol FROM usuarios WHERE Username= ? AND Password=?";
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            stmt.setString(1,Username);
            stmt.setString(2,Password);
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                
                //lo retorna como un objeto de tipo user para tener un mejor acceso a los datos del usuario
                return new User(rs.getInt("id"), rs.getInt("rol"), Username);
            } else{
                return null;
            }
        } catch (SQLException ex) {
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return null;
    }
    
    public boolean VerifyUsers(String Username){
        
        String sql= "SELECT id FROM usuarios WHERE Username= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Username);
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                return true;
            } else{
                return false;
            }
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
        
    }
    
    public void getUsersData(JTable table, ArrayList<Integer> IdList){
        String sql= "SELECT id, Username, rol FROM usuarios";
        IdList.clear();
        ArrayList<Object[]> UserList= new ArrayList();
        String rol;
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){
                IdList.add(rs.getInt("id"));
                
                rol= rs.getInt("rol")==1 ? "Administrador": rs.getInt("rol")==2 ? "Encargado del almacen": "Cajero";
                
                UserList.add(new Object[]{rs.getString("Username"), rol });
            }
            
            Scripts.TableManagement.fillTable(table, UserList);
            
            
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public int getRole(int id){
        
        String sql= "SELECT Rol FROM usuarios WHERE id= ?";
        
        try(Connection conn= getConnection();
            PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, id);
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
              return rs.getInt("Rol");
            }
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return -1;
    }
    
    public void InsertUser(String Username, String Password, int Rol, String FCharacter,
                           String FCity, int IdUser){
        
        String sql= "INSERT INTO usuarios(Username, Password, Rol, Personaje, Ciudad, IdUsuarios) VALUES "
                + "(?, ?, ?, ?, ?, ?)";
        
        try(Connection conn= getConnection();
            PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Username);
            stmt.setString(2, Password);
            stmt.setInt(3, Rol);
            stmt.setString(4, FCharacter);
            stmt.setString(5, FCity);
            stmt.setInt(6, IdUser);
            
            stmt.executeUpdate();  
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void ReasignRoleUser(int Rol, int id, int IdUser){
        
        String sql= "UPDATE usuarios SET Rol= ?, IdUsuarios= ? WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, Rol);
            stmt.setInt(2, IdUser);
            stmt.setInt(3, id);
            
            stmt.executeUpdate();            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public void ChangePassword(int IdUser,String Password){
        
        String sql= "UPDATE usuarios SET Password= ?, IdUsuarios= ? WHERE Id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Password);
            stmt.setInt(2, IdUser);
            stmt.setInt(3, IdUser);
            
            stmt.executeUpdate();            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    
    public void PreDeleteUser(int IdUsers, int Id){
        
        String sql= "UPDATE Usuarios SET IdUsuarios= ?, Eliminacion= true WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdUsers);
            stmt.setInt(2, Id);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void DeleteUser(int id){
        String sql= "DELETE FROM Usuarios WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, id);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public Integer VerifyUserIdentity(String Username, String FCharacter, String FCity){
        
        String sql= "SELECT Id FROM Usuarios WHERE Username= ? AND Personaje= ? AND Ciudad= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Username);
            stmt.setString(2, FCharacter);
            stmt.setString(3, FCity);
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                return rs.getInt("Id");
            } else{
                return null;
            }
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return null;
    }
    
    
    public void SearchUsers(JTable table, ArrayList<Integer> IdList, String text){
        
        IdList.clear();
        String sql= "SELECT id, Username, rol FROM usuarios WHERE Username LIKE ?"
                + " ORDER BY Username DESC";
        String[] Roles= {"Administrador", "Encargado del almacen", "Cajero"};
        ArrayList<Object[]> UserModel = new ArrayList();
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, text + "%");
            
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){
                IdList.add(rs.getInt("id"));
                UserModel.add(new Object[] {rs.getString("Username"), Roles[rs.getInt("rol")-1]});
            }
            
            
            Scripts.TableManagement.fillTable(table, UserModel);
            
        } catch (SQLException ex) {
            Logger.getLogger(UsersConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
        
        
    }
    
    
}
