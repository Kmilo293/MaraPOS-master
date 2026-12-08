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
import javax.swing.JComboBox;
import javax.swing.JList;

/**
 *
 * @author camil
 */
public class ProvidersConnection {
    ////////////////////////PROVEEDORES/////////////////////////////////////////
    public void GetProviderNames(JList List, ArrayList<Integer> IdList){
        IdList.clear();
        ArrayList<String> Names= new ArrayList();
        String sql= "SELECT Id ,Nombre FROM Proveedores";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            ResultSet rs=stmt.executeQuery();
            
            
            while(rs.next()){
                IdList.add(rs.getInt("Id"));
                Names.add(rs.getString("Nombre"));
            }
            
            Scripts.TableManagement.FillJList(List, Names);
            
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);            
        }
        
        
    }
    
    
    
    public void InsertProveedores(String Nombre, String Direccion, String Telefono,
                                    int IdUsuarios){
        
        String sql= "INSERT INTO proveedores(Nombre, Direccion, Telefono,FechaIngreso, Eliminacion, IdUsuarios) "
                + "VALUES (?, ? ,? , NOW(), true,?)";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Nombre);
            stmt.setString(2, Direccion);
            stmt.setString(3, Telefono);
            stmt.setInt(4, IdUsuarios);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex); 
        }                
    }
    
    
    public void UpdateProviders(int Id ,String Nombre, String Direccion, String Telefono, int IdUsuarios){
        
        String sql= "UPDATE proveedores SET Nombre=?, Direccion= ?, Telefono=?, "
                + "IdUsuarios= ? WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Nombre);
            stmt.setString(2, Direccion);
            stmt.setString(3, Telefono);
            stmt.setInt(4, IdUsuarios);
            stmt.setInt(5, Id);
            
            stmt.executeUpdate();
            
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public boolean VerifyProviders(String Nombre){
        
        String sql= "SELECT id FROM Proveedores WHERE Nombre=?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Nombre);
            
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
    
    public boolean VerifyProviderById(int id){
        //Parece una estupidez pero solo necesito cualquier dato de la tabla para verificar
        String sql= "SELECT id FROM Proveedores WHERE id=?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, id);
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                return true;
            }
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return false;
    }
    
    public Object[] getProviderData(int id){
        String sql= "SELECT Nombre, Telefono, Direccion FROM Proveedores WHERE id=? ";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, id);
            
            ResultSet rs=stmt.executeQuery();
            
            if(rs.next()){
                return new Object[]{rs.getString("Nombre"), rs.getString("Telefono"),
                    rs.getString("Direccion")};
            }
            
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return null;
    }
    
    public void PreDeleteProvider(int id, int idUsers){
        
        String sql= "UPDATE proveedores SET Eliminacion= true ,IdUsuarios= ? WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            
            stmt.setInt(1, idUsers);
            stmt.setInt(2, id);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public void DeleteProvider(int id){
        
        String sql= "DELETE FROM proveedores WHERE Id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, id);
            
            stmt.executeUpdate();
            
            
        }catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public void ShowAsignedProducts(int IdProveedor, JList List, ArrayList<String> IdList){
        String sql= "SELECT IdProductos, NombreProductos  FROM View_Proveedores_Productos WHERE IdProveedores= ?";
        ArrayList<String> NameList= new ArrayList();
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdProveedor);
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){                
                NameList.add(rs.getString("NombreProductos"));
                IdList.add(rs.getString("IdProductos"));
            }
            
            Scripts.TableManagement.FillJList(List, NameList);
            
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public void ShowUnasignedProducts(int IdProvider, JList List, ArrayList<String> IdList){
        String sql= "SELECT p.Id AS Id, p.Nombre AS Nombre " +
                    "FROM Productos p " +
                    "LEFT JOIN Proveedores_Productos pp ON p.Id = pp.IdProductos " +
                    "WHERE pp.IdProveedores IS NULL OR p.Id NOT IN " +
                    "(SELECT IdProductos FROM Proveedores_Productos WHERE IdProveedores = ?);";
        
        ArrayList<String> NameList= new ArrayList();
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdProvider);

            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){
                IdList.add(rs.getString("Id"));
                NameList.add(rs.getString("Nombre"));
            }
            
            Scripts.TableManagement.FillJList(List, NameList);
           
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public void AssignProducts(int IdProvider, String IdProducts, int IdUsuarios){
        
        String sql= "INSERT INTO Proveedores_Productos(IdProveedores, IdProductos, IdUsuarios) "
                + "VALUES(?,?,?)";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdProvider);
            stmt.setString(2, IdProducts);
            stmt.setInt(3, IdUsuarios);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void PreUnassignProducts(int IdProvider, String IdProducts, int IdUsers){
        
        String sql= "UPDATE Proveedores_Productos SET IdUsuarios= ? WHERE IdProveedores= ? "
                + "AND IdProductos= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdUsers);
            stmt.setInt(2, IdProvider);
            stmt.setString(3, IdProducts);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }    
    
    public void UnassignProducts(int IdProvider, String IdProducts){
        
        String sql= "DELETE FROM Proveedores_Productos WHERE IdProveedores= ?"
                + " AND IdProductos= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdProvider);
            stmt.setString(2, IdProducts);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public void SearchProviders(JList<String> lista, ArrayList<Integer> IdList, String DatoBusqueda) {
        String sql = "SELECT Id, Nombre, Telefono, Direccion FROM proveedores"
                + " WHERE Nombre LIKE ?";
            IdList.clear();
            ArrayList<String> ProvidersList = new ArrayList<>();

            try (Connection conn = getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                // Set the parameters for the prepared statement
                String searchPattern = DatoBusqueda + "%";
                stmt.setString(1, searchPattern);

                // Execute the query
                ResultSet rs = stmt.executeQuery();

                // Process the results
                while (rs.next()) {
                    IdList.add(rs.getInt("id"));

                    ProvidersList.add(rs.getString("Nombre"));
                }
                
                
                // Fill the table with the search results
                Scripts.TableManagement.FillJList(lista, ProvidersList);

            } catch (SQLException ex) {
                Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

    public boolean VerifyUnasignedProducts(int IdProvider){
        String sql= "SELECT COUNT(*) "
                + "FROM View_Proveedores_Productos WHERE IdProveedores= ? GROUP BY IdProveedores";
        

        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdProvider);

            ResultSet rs= stmt.executeQuery();
            
            
            if(rs.next()){
                if(rs.getInt("COUNT(*)") >=1){
                    return true;
                } else{
                    return false;
                }
            }
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
        return false;
    }

    public boolean VerifyasignedProducts(int IdProvider){
        String sql= "SELECT COUNT(*) FROM Productos p WHERE NOT EXISTS "
                + "(SELECT 1 FROM Proveedores_Productos pp WHERE "
                + "pp.IdProductos = p.Id AND pp.IdProveedores = ?)";
        
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdProvider);

            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                if(rs.getInt("COUNT(*)") >=1){
                    return true;
                } else{
                    return false;
                }
            }
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
        return false;
    }
}
