
package Connection;

import static Connection.MyConnection.getConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JTable;


/**
 *
 * @author camil
 */
public class AuditsConnection {
    
    ////////////////////////AUDITORIAS////////////////////////////////////////////

    public void getAuditsData(JTable table, ArrayList<Integer> IdList){
        String sql= "SELECT id, TablaAfectada, Operacion, usuario, FechaHora, Detalles FROM view_auditoria ORDER BY FechaHora DESC";
        IdList.clear();
        ArrayList<Object[]> AuditList= new ArrayList();
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next())
            {
                IdList.add(rs.getInt("id"));
                
                String User= rs.getString("Usuario");
                
                if(User == null){
                    User= "[Eliminado]";
                }
                
                Timestamp Date= rs.getTimestamp("FechaHora");
                LocalDateTime dateTime = Date.toLocalDateTime();

                // Definir el formato deseado
                DateTimeFormatter FormattedDateTime = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

                // Aplicar formato
                String DateS = dateTime.format(FormattedDateTime);
                
                AuditList.add(new Object[]
                {
                    rs.getString("TablaAfectada"),
                    rs.getString("Operacion"), 
                    User, 
                    DateS, 
                    rs.getString("Detalles"), 
                });
            }
            
            Scripts.TableManagement.fillTable(table, AuditList);
    
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void SearchAudits(JTable table, ArrayList<Integer> IdList, String Text) {
        
        String sql = "SELECT id, TablaAfectada, Operacion, usuario, FechaHora,"
                + " Detalles FROM view_auditoria WHERE TablaAfectada LIKE ? OR"
                + " usuario LIKE ? OR Operacion LIKE ? "
                + "OR DATE_FORMAT(FechaHora, '%d/%m/%Y %H:%i:%s') LIKE ?"
                + " ORDER BY FechaHora DESC";          
        
        IdList.clear();
        ArrayList<Object[]> AuditList= new ArrayList();
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            stmt.setString(1, Text+ "%");
            stmt.setString(2, Text+ "%");
            stmt.setString(3, Text+ "%");
            stmt.setString(4, Text+ "%");
            ResultSet rs= stmt.executeQuery();
            
            while(rs.next())
            {
                IdList.add(rs.getInt("id"));
                
                
                String User= rs.getString("Usuario");
                
                if(User == null){
                    User= "[Eliminado]";
                }
                
                
                Timestamp Date= rs.getTimestamp("FechaHora");
                LocalDateTime dateTime = Date.toLocalDateTime();

                // Definir el formato deseado
                DateTimeFormatter FormattedDateTime = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

                // Aplicar formato
                String DateS = dateTime.format(FormattedDateTime);
                
                AuditList.add(new Object[]
                {
                    rs.getString("TablaAfectada"),
                    rs.getString("Operacion"), 
                    User, 
                    DateS, 
                    rs.getString("Detalles"), 
                });
            }
            
            Scripts.TableManagement.fillTable(table, AuditList);

        } catch (SQLException ex) {
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
