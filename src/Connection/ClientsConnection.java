/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

import static Connection.MyConnection.getConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JTable;

/**
 *
 * @author camil
 */
public class ClientsConnection {
        ////////////////////////CLIENTES////////////////////////////////////////////
    
    public boolean VerifyClients(char TipoDocumento, String NumeroDocumento){
        
        String sql= "SELECT id FROM clientes WHERE (TipoDocumento= ? AND NumeroDocumento= ?)";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, String.valueOf(TipoDocumento));
            stmt.setString(2, NumeroDocumento);
            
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
    
    public void getClientsData(JTable table, ArrayList<Integer> IdList){
        String sql= "SELECT id, TipoDocumento, NumeroDocumento, Nombres, Apellidos, Telefono, Direccion FROM Clientes";
        IdList.clear();
        ArrayList<Object[]> ClientList= new ArrayList();
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){
                IdList.add(rs.getInt("id"));
                
                ClientList.add(new Object[]{
                    rs.getString("TipoDocumento"),
                    rs.getString("NumeroDocumento"), 
                    rs.getString("Nombres"), 
                    rs.getString("Apellidos"), 
                    rs.getString("Telefono"), 
                    rs.getString("Direccion"), 
                });
            }
            
            Scripts.TableManagement.fillTable(table, ClientList);
    
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    
    public void InsertClients(char TipoDocumento, String NumeroDocumento, String Nombres, String Apellidos,
            String Telefono, String Direccion, int IdUsuarios){
        
        String sql= "INSERT INTO Clientes(TipoDocumento, NumeroDocumento, Nombres, Apellidos, Telefono,"
                + "Direccion, IdUsuarios) VALUES(?,?,?,?,?,?,?)";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, String.valueOf(TipoDocumento));
            stmt.setString(2, NumeroDocumento);
            stmt.setString(3, Nombres);
            stmt.setString(4, Apellidos);
            stmt.setString(5, Telefono);
            stmt.setString(6, Direccion);
            stmt.setInt(7, IdUsuarios);
            
            stmt.executeUpdate();
            
            
        }catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void UpdateClients(int Id, String Nombres, String Apellidos, String Telefono, String Direccion,
                            int IdUsuarios){
        
        String sql= "UPDATE Clientes SET Nombres= ?, Apellidos= ?, Telefono= ?, Direccion= ?, IdUsuarios= ? "
                + "WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Nombres);
            stmt.setString(2, Apellidos);
            stmt.setString(3, Telefono);
            stmt.setString(4, Direccion);
            stmt.setInt(5, IdUsuarios);
            stmt.setInt(6, Id);
            
            stmt.executeUpdate();
            
        }catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);                    
        }
        
    }

    public void SearchClients(JTable table, ArrayList<Integer> IdList, String DatoBusqueda) {
        String sql =
            "SELECT id, TipoDocumento, NumeroDocumento, Nombres, Apellidos,"
                    + " Telefono, Direccion"
                    + " FROM Clientes WHERE NumeroDocumento LIKE ? OR CONCAT(Nombres, ' ',Apellidos)"
                + " LIKE ? OR"
                    + " CONCAT(TipoDocumento, '-', NumeroDocumento) LIKE ?";
        IdList.clear();
        ArrayList<Object[]> ClientList = new ArrayList<>();

        try (Connection conn = getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Set the parameters for the prepared statement
            String searchPattern = DatoBusqueda + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);

            // Execute the query
            ResultSet rs = stmt.executeQuery();

            // Process the results
            while (rs.next()) {
                IdList.add(rs.getInt("id"));

                ClientList.add(new Object[]{
                    rs.getString("TipoDocumento"),
                    rs.getString("NumeroDocumento"),
                    rs.getString("Nombres"),
                    rs.getString("Apellidos"),
                    rs.getString("Telefono"),
                    rs.getString("Direccion"),
                });
            }

                // Fill the table with the search results
                Scripts.TableManagement.fillTable(table, ClientList);

        } catch (SQLException ex) {
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    
    public Object[] getClientData(int id){
        
        String sql= 
                    "SELECT id, TipoDocumento, NumeroDocumento, Nombres, Apellidos,"
                    + " Telefono, Direccion"
                    + " FROM Clientes WHERE Id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, id);
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                return new Object[] {rs.getString("Nombres"), rs.getString("Apellidos"),
                    rs.getString("Telefono"), rs.getString("Direccion")};
            } else{
                return null;
            }
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return null;
    }
}
