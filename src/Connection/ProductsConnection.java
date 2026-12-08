/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JComboBox;
import javax.swing.JTable;
import static Connection.MyConnection.getConnection;

/**
 *
 * @author camil
 */
public class ProductsConnection {
    
    /////////////////////////PRODUCTOS//////////////////////////////////////////
    /*Status 0 significa sin problemas
    Status 1 significa que falta producto en el almacen
    Status 2 significaria una inconsistencia en el almacen
    por ejemplo: el cliente trae 2 coca-colas y en el sistema hay solo 1, el sistema dejaria pasar la venta,
    pero marcaría que hay una inconscistencia
    */
    
    public void getProducts(JTable ProductsTable, ArrayList<Integer> IdList){
        
        String sql= "SELECT id, Nombre, COALESCE(Cantidad, NULL) as Cantidad, COALESCE(NULL, PrecioVenta) as PrecioVenta, Categoria,Status FROM view_Productos;";
        ArrayList<Object[]> ProductList= new ArrayList();
        String[] StatusList= {"OK", "Hace falta", "Inconsistente"};
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            ResultSet rs= stmt.executeQuery();
            
            
            //Inicia el ciclo de Insercion en la tabla
            while(rs.next()){
                String id= rs.getString("Id");
                System.out.println(id);
                //Condicional para verificar si el id es nulo
                if(id != null){
                    
                    
                    int StatusN= rs.getInt("Status");
                    String Status;
                
                    
                    Status= StatusList[StatusN];
                    
                
                    Integer cantidad = rs.getInt("Cantidad");
                

                    Double precioVenta = rs.getDouble("PrecioVenta");
                
                    String Categoria= rs.getString("Categoria");
                    
                    ProductList.add(new Object[]{rs.getString("id"), rs.getString("Nombre"),
                    cantidad, precioVenta, Categoria, Status});
                    
                }
                
                
            }
            
            Scripts.TableManagement.fillTable(ProductsTable, ProductList);
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    
    public void InsertProducts(String BarCode,String Nombre, double PrecioVenta,
                                int IdCategoria, int IdUsuarios ){
        
        String sql= "INSERT INTO productos(Id, Nombre, PrecioVenta, Status, IdCategoria, IdUsuarios) "
                + "VALUES (?,?,?,1,?,?)";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, BarCode);
            stmt.setString(2, Nombre);
            stmt.setDouble(3, PrecioVenta);
            stmt.setInt(4, IdCategoria);
            stmt.setInt(5, IdUsuarios);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }   
    }
    
    public void UpdateProducts(String Id,String Nombre, double PrecioVenta, int IdCategoria, int IdUsers){
        
        String sql= "UPDATE Productos SET Nombre= ?, PrecioVenta=?, IdCategoria= ?, IdUsuarios=? "
                + "WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Nombre);
            stmt.setDouble(2, PrecioVenta);
            stmt.setInt(3, IdCategoria);
            stmt.setInt(4, IdUsers);
            stmt.setString(5, Id);
            
            stmt.executeUpdate();
            
        }catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void getCategories(JComboBox ComboBox){
        String sql= "SELECT Nombre FROM Categoria";
        ArrayList<String> NameList= new ArrayList();
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){                
                NameList.add(rs.getString("Nombre"));
            }
            
            Scripts.TableManagement.fillComboBox(ComboBox, NameList);
            
        }catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public int getCategoriesWithAInitialElement(JComboBox ComboBox, String InitialElement){
        String sql= "SELECT Nombre FROM Categoria";
        ArrayList<String> NameList= new ArrayList();
        int InitialPosition=-1;
        int i=0;
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            ResultSet rs= stmt.executeQuery();
            
            String Name;
            while(rs.next()){
                
                Name= rs.getString("Nombre");
                NameList.add(Name);
                
                if(Name.equals(InitialElement)){
                    InitialPosition= i;
                }
                
                i++;
            }
            
            Scripts.TableManagement.fillComboBoxWithAInitialElement(ComboBox, NameList, InitialElement);
            
        }catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return InitialPosition;
    }
    
    public boolean VerifyProduct(String id ){
        String sql= "SELECT id FROM productos WHERE id=?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, id);
            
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
        
    public void SearchProducts(JTable ProductsTable, ArrayList<Integer> IdList, String Text){
        
        String sql= "SELECT id, Nombre, COALESCE(Cantidad, NULL) as Cantidad,"
                + " COALESCE(NULL, PrecioVenta) as PrecioVenta, Categoria,Status"
                + " FROM view_Productos WHERE ID LIKE ? OR Nombre LIKE ? OR "
                + "Categoria LIKE ?";
        
        
        ArrayList<Object[]> ProductList= new ArrayList();
        String[] StatusList= {"OK", "Hace falta", "Inconsistente"};
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            
            stmt.setString(1, Text + "%");
            stmt.setString(2, Text + "%");
            stmt.setString(3, Text + "%");
            ResultSet rs= stmt.executeQuery();
            
            
            //Inicia el ciclo de Insercion en la tabla
            while(rs.next()){
                String id= rs.getString("Id");
                //Condicional para verificar si el id es nulo
                if(id != null){
                    
                    
                    int StatusN= rs.getInt("Status");
                    String Status;
                
                    
                    Status= StatusList[StatusN];
                    
                
                    Integer cantidad = rs.getInt("Cantidad");
                

                    Double precioVenta = rs.getDouble("PrecioVenta");
                
                    String Categoria= rs.getString("Categoria");
                    
                    ProductList.add(new Object[]{rs.getString("id"), rs.getString("Nombre"),
                    cantidad, precioVenta, Categoria, Status});
                    
                }
                
                
            }
            
            Scripts.TableManagement.fillTable(ProductsTable, ProductList);
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }   
       
    
}
