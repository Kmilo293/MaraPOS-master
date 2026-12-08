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
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JComboBox;
import javax.swing.JTable;

/**
 *
 * @author camil
 */
public class LotBuysConnection {
    
    ///////////////////////////////COMPRAS//////////////////////////////////////
    
    public void ShowBuys(JTable table){
        
        String sql= "SELECT * FROM view_compras";
        ArrayList<Object[]> BuysList= new ArrayList();
        
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){
                
                
                String Provider= rs.getString("Proveedor");
                
                if(Provider == null){
                    Provider= "[Eliminado]";
                }
                
                Timestamp BuysDate= rs.getTimestamp("FechaHora");
                LocalDateTime dateTime = BuysDate.toLocalDateTime();
                
                // Definir el formato deseado
                DateTimeFormatter FormattedDateTime = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

                // Aplicar formato
                String BuysDateFormatted = dateTime.format(FormattedDateTime);
                
                    
                BuysList.add(new Object[]{rs.getInt("Id"),
                    rs.getString("NombreProducto"),
                    rs.getInt("CantidadProducto"),
                    rs.getInt("CantidadLotes"),
                    Provider,
                    rs.getDouble("Monto"),
                    BuysDateFormatted});
                
            }
            
            Scripts.TableManagement.fillTable(table, BuysList);
            
            
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    
    public void SearchBuys(JTable table, String Text){
        
        String sql= "SELECT * FROM view_compras WHERE Id LIKE ? OR NombreProducto LIKE ?"
                + " OR DATE_FORMAT(FechaHora, '%d/%m/%Y %H:%i:%s') LIKE ? OR Proveedor "
                + "LIKE ?";
        
        
        ArrayList<Object[]> BuysList= new ArrayList();
        
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Text + "%");
            stmt.setString(2, Text + "%");
            stmt.setString(3, Text + "%");
            stmt.setString(4, Text + "%");
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){
                String Provider= rs.getString("Proveedor");
                
                if(Provider == null){
                    Provider= "[Eliminado]";
                }
                
                Timestamp BuysDate= rs.getTimestamp("FechaHora");
                LocalDateTime dateTime = BuysDate.toLocalDateTime();

                // Definir el formato deseado
                DateTimeFormatter FormattedDateTime = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

                // Aplicar formato
                String BuysDateFormatted = dateTime.format(FormattedDateTime);
                
                    
                BuysList.add(new Object[]{rs.getInt("Id"),
                    rs.getString("NombreProducto"),
                    rs.getInt("CantidadProducto"),
                    rs.getInt("CantidadLotes"),
                    Provider,
                    rs.getDouble("Monto"),
                    BuysDateFormatted});
                
            }
            
            Scripts.TableManagement.fillTable(table, BuysList);
            
            
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
}
