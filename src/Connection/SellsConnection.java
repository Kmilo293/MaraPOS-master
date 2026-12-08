/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

import static Connection.MyConnection.getConnection;
import java.security.Timestamp;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.sql.ResultSet;
import java.util.ArrayList;
import javax.swing.JTable;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


/**
 *
 * @author camil
 */
public class SellsConnection {
    
    
    public boolean VerifyClient(String DocumentType,String DocumentNumber){
        
        String sql= "SELECT Id FROM Clientes WHERE TipoDocumento=? AND NumeroDocumento=?";

        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            
            stmt.setString(1, DocumentType);
            stmt.setString(2, DocumentNumber);
            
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
    
    public Object[] getProduct(String BarCode){
        
        String sql= "SELECT Id, Nombre, PrecioVenta FROM productos WHERE Id= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, BarCode);
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                return new Object[]{rs.getString("Id"), rs.getString("Nombre"), 1,
                    rs.getDouble("PrecioVenta")};
            } else{
                return null;
            }
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
        
        return null;
    }
    
    
    public Object[] getClientInformation(String DocumentType,String ClientId){
        
        String sql= "SELECT id ,Nombres, Apellidos, Telefono, Direccion FROM Clientes WHERE TipoDocumento= ? "
                + "AND NumeroDocumento= ?";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            
            stmt.setString(1, DocumentType);
            stmt.setString(2, ClientId);
            
            ResultSet rs= stmt.executeQuery();
            
            if(rs.next()){
                
                return new Object[] {rs.getInt("id") ,rs.getString("Nombres"), rs.getString("Apellidos"), rs.getString("Telefono"),
                rs.getString("Direccion")};
            } else{
                return null;
            }
            
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return null;
    }
    
    
    public Integer InsertSellAndGetID(int idClient, int idUser){
        String sql= "{CALL InsertSellAndGetID(?, ?, ?)}";
        
        try(Connection conn= getConnection();
                java.sql.CallableStatement stmt= conn.prepareCall(sql)){
            
            stmt.registerOutParameter(1, Types.INTEGER);
            stmt.setInt(2, idClient);
            stmt.setInt(3, idUser);
            
            stmt.execute();
            
            return stmt.getInt(1);
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
       
        return null;
    }
    
    
    public void InsertProductCatalog(int IdNota_Catalogo, ArrayList<Integer> Quantity,
            ArrayList<Double> PriceSell, ArrayList<String> IdProduct){
        
        String sql= "INSERT INTO Producto_Catalogo(Cantidad, PrecioVenta, IdNota_Catalogo, IdProductos) "
                + "VALUES (?,?,?,?)";
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){

            for(int i=0; i<IdProduct.size(); i++){
                
                stmt.setInt(1, Quantity.get(i));
                stmt.setDouble(2, PriceSell.get(i));
                stmt.setInt(3, IdNota_Catalogo);
                stmt.setString(4, IdProduct.get(i));
                
                stmt.addBatch();
            }
            
            stmt.executeBatch();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public void getSellData(JTable table, ArrayList<Integer> IdList){
        IdList.clear();
        
        String sql= "SELECT * FROM View_nota_Catalogo";
        ArrayList<Object[]> SellList= new ArrayList();
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            
            ResultSet rs= stmt.executeQuery();
            
            
            while(rs.next()){
                IdList.add(rs.getInt("Id"));
                
                java.sql.Timestamp Date= rs.getTimestamp("Fecha");
                LocalDateTime dateTime = Date.toLocalDateTime();

                // Definir el formato deseado
                DateTimeFormatter FormattedDateTime = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

                // Aplicar formato
                String DateS = dateTime.format(FormattedDateTime);
                
                SellList.add( new Object[] {rs.getInt("Id"), rs.getString("Comprador"),
                    DateS, rs.getDouble("Monto")});                
            }
            
            
            Scripts.TableManagement.fillTable(table, SellList);
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public Object[] getSellData(int IdSell){
        
        String sql= "SELECT * FROM view_Nota_Catalogo_ext WHERE id=?"; 
                
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setInt(1, IdSell);
            
            ResultSet rs= stmt.executeQuery();
            
            
            if(rs.next()){
                return new Object[] {rs.getString("TipoDocumento") + "-" + rs.getString("NumeroDocumento") ,
                rs.getString("Nombres") + " " + rs.getString("Apellidos"),
                rs.getString("Direccion"),
                rs.getString("Telefono"),
                rs.getDouble("Monto")};    
            }else {
                return null;
            }   
        
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return null;
    }
    
    
    public int InsertClientsAndGetID(char TipoDocumento, String NumeroDocumento, String Nombres, String Apellidos,
            String Telefono, String Direccion, int IdUsuarios){
        
        String sql= "{CALL InsertClientAndGetId(?, ?, ?, ?, ?, ?, ?, ?)}";
        
        try(Connection conn= getConnection();
                java.sql.CallableStatement stmt= conn.prepareCall(sql)){
            
            stmt.setString(1, String.valueOf(TipoDocumento));
            stmt.setString(2, NumeroDocumento);
            stmt.setString(3, Nombres);
            stmt.setString(4, Apellidos);
            stmt.setString(5, Telefono);
            stmt.setString(6, Direccion);
            stmt.setInt(7, IdUsuarios);
            stmt.registerOutParameter(8, Types.INTEGER);
            
            stmt.execute();
            
            return stmt.getInt(8);
            
        }catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return -1;
    }

    public void getProducts(JTable table, int idSells, ArrayList<String> BarCodeList,
            ArrayList<String> NamesList, ArrayList<Integer> QuantityList
            , ArrayList<Double> PriceList, StringBuilder DateTime){
        
        String sql= "SELECT * FROM view_producto_catalogo WHERE IdNota_Catalogo= ?";
        ArrayList<Object[]> ProductsList= new ArrayList();
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareCall(sql)){
            
            stmt.setInt(1, idSells);
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next()){
                
                SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

                // Obtener la fecha desde el ResultSet
                java.sql.Timestamp fechaRaw = rs.getTimestamp("Fecha"); // o rs.getDate(...) si es DATE
                
                DateTime.setLength(0);
                DateTime.append(formatter.format(fechaRaw));
                
                System.out.println(DateTime);
                BarCodeList.add(rs.getString("IdProductos"));
                NamesList.add(rs.getString("Nombre"));
                QuantityList.add(rs.getInt("Cantidad"));
                PriceList.add(rs.getDouble("PrecioVenta"));
                
                ProductsList.add(new Object[]{ rs.getString("IdProductos"),
                    rs.getString("Nombre"),
                    rs.getInt("Cantidad"),
                    rs.getDouble("PrecioVenta")});
            }
            
            Scripts.TableManagement.fillTable(table, ProductsList);
            
        }catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
    }
    
    public void SearchSells(JTable table, ArrayList<Integer> IdList, String Text){
        IdList.clear();
        String sql= "SELECT * FROM View_nota_Catalogo WHERE Id LIKE ? OR "
                + "Comprador LIKE ? OR "
                + "DATE_FORMAT(Fecha, '%d/%m/%Y %H:%i:%s') LIKE ?";
        
        
        ArrayList<Object[]> SellList= new ArrayList();
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Text + "%");
            stmt.setString(2, Text + "%");
            stmt.setString(3, Text + "%");
            
            ResultSet rs= stmt.executeQuery();
            
            
            while(rs.next()){
                IdList.add(rs.getInt("Id"));
                
                java.sql.Timestamp Date= rs.getTimestamp("Fecha");
                LocalDateTime dateTime = Date.toLocalDateTime();

                // Definir el formato deseado
                DateTimeFormatter FormattedDateTime = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

                // Aplicar formato
                String DateS = dateTime.format(FormattedDateTime);
                
                SellList.add( new Object[] {rs.getInt("Id"), rs.getString("Comprador"),
                    DateS, rs.getDouble("Monto")});                
            }
            
            
            Scripts.TableManagement.fillTable(table, SellList);
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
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
    
    
}
