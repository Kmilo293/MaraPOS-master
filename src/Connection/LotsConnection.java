/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

import static Connection.MyConnection.getConnection;
import com.mysql.cj.jdbc.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JComboBox;
import javax.swing.JTable;

/**
 *
 * @author camil
 */
public class LotsConnection {
    
    /////////////////////////////////LOTES//////////////////////////////////////
    
    public void ShowLots(JTable table, ArrayList<Integer> IdList){
        IdList.clear();
        String sql= "SELECT * FROM view_lotes";
        ArrayList<Object[]> LotsList= new ArrayList();
        
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){
                
                Timestamp EntryDate= rs.getTimestamp("FechaIngreso");
                LocalDateTime dateTime = EntryDate.toLocalDateTime();

                // Definir el formato deseado
                DateTimeFormatter FormattedDateTime = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

                // Aplicar formato
                String EntryDateFormatted = dateTime.format(FormattedDateTime);
                
                Date ExpirationDate= rs.getDate("FechaExpiracion");
                
                SimpleDateFormat SDF= new SimpleDateFormat("dd/MM/yyyy");
                
                String ExpirationDateS= SDF.format(ExpirationDate);
                
                
                IdList.add(rs.getInt("Id"));
                LotsList.add(new Object[]{rs.getInt("Id"), rs.getString("Nombre"), rs.getInt("Cantidad"),
                rs.getDouble("Monto"), rs.getDouble("PrecioVenta"), EntryDateFormatted,
                ExpirationDateS});
                
            }
            
            Scripts.TableManagement.fillTable(table, LotsList);
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void AddLots(int Quantity, Date ExpirationDate, String IdProducts,
            int IdUsers, int IdBuys, int LotsQuantity){
        
        String sql= "INSERT INTO Lotes(Cantidad, FechaIngreso, FechaExpiracion, Eliminacion, IdProductos,"
                + " IdUsuarios, IdCompras) VALUES(?, NOW(), ?, false, ?, ?, ?)";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            for(int i=0; i< LotsQuantity; i++){
                stmt.setInt(1, Quantity);
                
                //Parseamos la fecha de util.Date a sql.Date porque MySQL solo acepta ese tipo de dato
                java.sql.Date ExpirationDatesql= new java.sql.Date(ExpirationDate.getTime());
                
                stmt.setDate(2, ExpirationDatesql);
                stmt.setString(3, IdProducts);
                stmt.setInt(4, IdUsers);
                stmt.setInt(5, IdBuys);
                stmt.addBatch();
            }
            
            stmt.executeBatch();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public void ShowProductsProviders(JComboBox ComboBox, ArrayList<Integer> IdProviderList ,
            String BarCode){
        IdProviderList.clear();
        String sql= "SELECT * FROM View_Proveedores_Productos Where IdProductos= ?";
        ArrayList<String> NameList= new ArrayList();
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, BarCode);
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){
                NameList.add(rs.getString("NombreProveedores"));
                IdProviderList.add(rs.getInt("IdProveedores"));
            }
            
            Scripts.TableManagement.fillComboBoxWithoutSpace(ComboBox, NameList);
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    
    public int InsertBuyAndGetId(double Monto, int CantidadProducto, int CantidadLotes, int IdProveedores,
                                String IdProductos){
        
        String sql= "{CALL InsertBuysAndGetID(?, ?, ?, ?, ?, ?)}";
        
        try(Connection conn= getConnection();
                java.sql.CallableStatement stmt= conn.prepareCall(sql)){
                
            stmt.setDouble(1, Monto);
            stmt.setInt(2, CantidadProducto);
            stmt.setInt(3, CantidadLotes);
            stmt.setInt(4, IdProveedores);
            stmt.setString(5, IdProductos);
            
            stmt.registerOutParameter(6, java.sql.Types.INTEGER);
            
            stmt.execute();
                    
            return stmt.getInt(6);
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return -1;
        
    }
    
    public String getProductName(int IdLot){
        
        String sql= "SELECT Nombre FROM view_lotes WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdLot);
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                return rs.getString("Nombre");
            } else{
                return null;
            }
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return null;
    }
    
    public int getProductQuantity(int IdLot){
        
        String sql= "SELECT Cantidad FROM view_lotes WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdLot);
            
            ResultSet rs= stmt.executeQuery();
            
            
            if(rs.next()){
                return rs.getInt("Cantidad");
            } else{
                return -1;
            }
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return -1;
    }
    
    public void DeleteUnitsLots(int IdLot, int Quantity, int IdUsers){
        String sql= "UPDATE Lotes SET Cantidad=?, IdUsuarios=? WHERE Id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, Quantity);
            stmt.setInt(2, IdUsers);
            stmt.setInt(3, IdLot);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public void DeleteLots(int IdLot){
        
        String sql= "DELETE FROM lotes WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdLot);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public void PreDeleteLots(int IdLot, int IdUsers){        
        String sql= "UPDATE lotes SET IdUsuarios= ?, Eliminacion= true WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdUsers);
            stmt.setInt(2, IdLot);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void UpdateLots(int IdLots, Date ExpirationDate, int Quantity, int IdUsers){
        
        String sql= "UPDATE lotes SET IdUsuarios= ?, Cantidad= ?, FechaExpiracion= ? WHERE id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdUsers);
            stmt.setInt(2, Quantity);
            
            //Parseamos la fecha de util.Date a sql.Date porque MySQL solo acepta ese tipo de dato
            java.sql.Date ExpirationDatesql= new java.sql.Date(ExpirationDate.getTime());
            
            stmt.setDate(3, ExpirationDatesql);
            stmt.setInt(4, IdLots);
            
            stmt.executeUpdate();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void SearchLots(JTable table, ArrayList<Integer> IdList, String Text){
        IdList.clear();
        
        String sql= "SELECT * FROM view_lotes WHERE Id LIKE ? OR Nombre LIKE ? OR"
                + " DATE_FORMAT(FechaIngreso, '%d/%m/%Y %H:%i:%s') LIKE ? OR "
                + "DATE_FORMAT(FechaExpiracion, '%d/%m/%Y') LIKE ?";
        

        ArrayList<Object[]> LotsList= new ArrayList();
        
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Text + "%");
            stmt.setString(2, Text + "%");
            stmt.setString(3, Text + "%");
            stmt.setString(4, Text + "%");
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){
                
                Timestamp EntryDate= rs.getTimestamp("FechaIngreso");
                LocalDateTime dateTime = EntryDate.toLocalDateTime();

                // Definir el formato deseado
                DateTimeFormatter FormattedDateTime = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

                // Aplicar formato
                String EntryDateFormatted = dateTime.format(FormattedDateTime);
                
                Date ExpirationDate= rs.getDate("FechaExpiracion");
                
                SimpleDateFormat SDF= new SimpleDateFormat("dd/MM/yyyy");
                
                String ExpirationDateS= SDF.format(ExpirationDate);
                
                
                IdList.add(rs.getInt("Id"));
                LotsList.add(new Object[]{rs.getInt("Id"), rs.getString("Nombre"), rs.getInt("Cantidad"),
                rs.getDouble("Monto"), rs.getDouble("PrecioVenta"), EntryDateFormatted,
                ExpirationDateS});
                
            }
            
            Scripts.TableManagement.fillTable(table, LotsList);
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public boolean VerifyProviders(String BarCode){
        
        String sql= "SELECT COUNT(*) FROM Proveedores_Productos WHERE IdProductos= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, BarCode);
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                //Verificar si hay por lo menos una relación
                if( rs.getInt("COUNT(*)") >= 1 ){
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
    
    public boolean VerifyProductsQuantity(){
        
        String sql= "SELECT COUNT(*) FROM Productos";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                //Verificar si hay productos
                if( rs.getInt("COUNT(*)") > 0 ){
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
    
    public boolean VerifyProvidersQuantity(){
        
        String sql= "SELECT COUNT(*) FROM Proveedores";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                //Verificar si hay proveedores
                if( rs.getInt("COUNT(*)") > 0){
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
