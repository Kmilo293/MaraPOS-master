/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import static Connection.MyConnection.getConnection;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.PreparedStatement;
import org.apache.poi.ss.usermodel.Sheet;
import java.sql.ResultSet;
import java.util.ArrayList;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import java.sql.ResultSetMetaData;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;


/**
 *
 * @author camil
 */
public class ReportsConnection {
    
    
    
    //Hacer reporte de stock
    public void DoStockReport(String Directory) throws FileNotFoundException, IOException{
        
        String sql= "SELECT * FROM view_productos";
        
        //Creacion del archivo de excel
        XSSFWorkbook workbook = new XSSFWorkbook();
        
        //Hoja de excel
        Sheet sheet = workbook.createSheet("Productos");
        
        //Model de producto
        Object[] Product; 
        
        //Contador de filas
        int i=2;
        
        //Contador de columnas
        int j=1;
        
        //Contenido de la fila
        Row row;
        
        Row HeaderRow;
        
        org.apache.poi.ss.usermodel.Cell HeaderCell;
        
        String[] StatusList= {"OK", "Hace falta", "Inconsistencia"};
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            
            ResultSet rs= stmt.executeQuery();
            
            
            //Cabecera
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.BLACK.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Estilo general para celdas de contenido
            CellStyle contentStyle = workbook.createCellStyle();
            Font contentFont = workbook.createFont();
            contentFont.setFontHeightInPoints((short)11);
            contentFont.setFontName("Calibri");
            contentStyle.setFont(contentFont);
            contentStyle.setAlignment(HorizontalAlignment.LEFT);
            contentStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            contentStyle.setWrapText(true);

            // Bordes para separar visualmente
            contentStyle.setBorderBottom(BorderStyle.THIN);
            contentStyle.setBorderTop(BorderStyle.THIN);
            contentStyle.setBorderLeft(BorderStyle.THIN);
            contentStyle.setBorderRight(BorderStyle.THIN);
            
            HeaderRow= sheet.createRow(1);
            //CABECERA//
            HeaderCell= HeaderRow.createCell(1);
            HeaderCell.setCellValue("Codigo de barras");
            HeaderCell.setCellStyle(headerStyle);
            
            
            HeaderCell= HeaderRow.createCell(2);
            HeaderCell.setCellValue("Nombre");
            HeaderCell.setCellStyle(headerStyle);
            
            HeaderCell= HeaderRow.createCell(3);
            HeaderCell.setCellValue("Categoria");
            HeaderCell.setCellStyle(headerStyle);
            
            HeaderCell= HeaderRow.createCell(4);
            HeaderCell.setCellValue("Cantidad");
            HeaderCell.setCellStyle(headerStyle);
            
            HeaderCell= HeaderRow.createCell(5);
            HeaderCell.setCellValue("Precio de venta");
            HeaderCell.setCellStyle(headerStyle);
            
            HeaderCell= HeaderRow.createCell(6);
            HeaderCell.setCellValue("Valor Total");
            HeaderCell.setCellStyle(headerStyle);
            
            HeaderCell= HeaderRow.createCell(7);
            HeaderCell.setCellValue("Estado");
            HeaderCell.setCellStyle(headerStyle);
            /////////////////////////////
            
            while(rs.next()){
                
                String Status= StatusList[rs.getInt("Status")];
                
                int Cantidad= rs.getInt("Cantidad");
                
                double PrecioVenta= rs.getDouble("PrecioVenta");
                
                double PrecioTotal= Cantidad*PrecioVenta;
                
                Product= new Object[]{rs.getString("Id"), rs.getString("Nombre"), rs.getString("Categoria") 
                , Cantidad , ""+PrecioVenta + "$", ""+PrecioTotal+"$" , Status};
                
                row= sheet.createRow(i);
                
                for (Object element : Product) {
                    org.apache.poi.ss.usermodel.Cell cell = row.createCell(j);

                    if (element instanceof String) {
                        cell.setCellValue((String) element);
                    } else if (element instanceof Integer) {
                        cell.setCellValue((Integer) element);
                    } else if (element instanceof Double) {
                        cell.setCellValue((Double) element);
                    } else {
                        cell.setCellValue(element.toString()); // Fallback general
                    }
                    
                    cell.setCellStyle(contentStyle);
                    
                    j++;
                }   
                j=1;
                
                i++;
            }
            
            
            for(int col=0; col<8 ; col++){
                sheet.autoSizeColumn(col);
            }
            
            
            //Se define la salida del archivo
            
            FileOutputStream out = new FileOutputStream(new File(Directory));
            
            //Se crea el archivo
            workbook.write(out);
            out.close();
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
    }
    
    //Hacer """"Facturas""""
    public void DoNote_Catalog(String filePath,int SellId
            , String IdDocument, String DateTime,
            ArrayList<String> BarCodeList, ArrayList<String> NamesList,
            ArrayList<Double> PriceList, ArrayList<Integer> QuantityList,
            double TotalPrice) throws DocumentException {

        com.itextpdf.text.Document document = new com.itextpdf.text.Document() {};
        String rutaRelativa = filePath;
        Paragraph SellIdParagraph;
        Paragraph IdDocumentParagraph;
        Paragraph DateTimeParagraph;
        Paragraph SpaceParagraph;
        
        // Obtener un objeto Path a partir de la ruta relativa
        Path rutaRelativaPath = Paths.get(rutaRelativa);

        // Convertir a ruta absoluta
        Path rutaAbsolutaPath = rutaRelativaPath.toAbsolutePath();

        // Obtener la representación en cadena de la ruta absoluta
        System.out.println(rutaAbsolutaPath);
        
        
        try {
            // Crear carpeta si no existe
            File archivoDestino = new File(filePath);
            File carpetaPadre = archivoDestino.getParentFile();
            if (carpetaPadre != null && !carpetaPadre.exists()) {
                carpetaPadre.mkdirs();
            }
            
            // Inicializar PdfWriter
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();
            
            SellIdParagraph= new Paragraph("ID de la compra: "+String.valueOf(SellId));
            
            document.add(SellIdParagraph);
            
            IdDocumentParagraph= new Paragraph("Documento de identidad: "+IdDocument);
            
            document.add(IdDocumentParagraph);
            
            DateTimeParagraph= new Paragraph("Fecha y hora: "+DateTime);
            
            document.add(DateTimeParagraph);
            
            SpaceParagraph= new Paragraph(" ");
            
            document.add(SpaceParagraph);
            
            // Crear tabla con 4 columnas
            PdfPTable table = new PdfPTable(4);
            float[] columnWidths = {100F, 250F, 100F, 100F};
            table.setWidths(columnWidths);

            // Cabecera
            table.addCell("ID");
            table.addCell("Producto");
            table.addCell("Cantidad");
            table.addCell("Precio");

            // Filas
            for (int i = 0; i < BarCodeList.size(); i++) {
                table.addCell(BarCodeList.get(i));
                table.addCell(NamesList.get(i));
                table.addCell(QuantityList.get(i).toString());
                table.addCell(PriceList.get(i).toString());
            }

            // Fila Total
            table.addCell("");
            table.addCell("");
            table.addCell("Total:");
            table.addCell(String.valueOf(TotalPrice));

            // Agregar tabla al documento
            document.add(table);

        } catch (IOException e) {
            e.printStackTrace();
        } finally{
            document.close();
        }
    }
    
    
    
    public void DoFinancialReport(String Directory, java.util.Date date1, java.util.Date date2) throws FileNotFoundException, IOException{
        
        //Ganancias
        String sql= "SELECT Nombre, COALESCE(SUM(Cantidad * PrecioVenta), 0) AS Entradas"
                + " FROM view_producto_Catalogo"
                + " WHERE Fecha BETWEEN ? AND ? GROUP BY IdProductos";
        
        //Creacion del archivo de excel
        XSSFWorkbook workbook = new XSSFWorkbook();
        
        //Hoja de excel
        Sheet sheet = workbook.createSheet("Reporte financiero");
        
        //Model de las ventas
        Object[] SellsModel; 
        
        //Contador de filas
        int i=3;
        
        //Contador de columnas
        int j=1;
        
        //Contenido de la fila
        Row row;
        
        Row HeaderRow;
        
        org.apache.poi.ss.usermodel.Cell HeaderCell;
        
        org.apache.poi.ss.usermodel.Cell cell;
        
        double total= 0;
        
        //Cabecera
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Estilo general para celdas de contenido
        CellStyle contentStyle = workbook.createCellStyle();
        Font contentFont = workbook.createFont();
        contentFont.setFontHeightInPoints((short)11);
        contentFont.setFontName("Calibri");
        contentStyle.setFont(contentFont);
        contentStyle.setAlignment(HorizontalAlignment.LEFT);
        contentStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        contentStyle.setWrapText(true);

        // Bordes para separar visualmente
        contentStyle.setBorderBottom(BorderStyle.THIN);
        contentStyle.setBorderTop(BorderStyle.THIN);
        contentStyle.setBorderLeft(BorderStyle.THIN);
        contentStyle.setBorderRight(BorderStyle.THIN);
        
        
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            
            java.sql.Date sqlDate1 = new java.sql.Date(date1.getTime());
            java.sql.Date sqlDate2 = new java.sql.Date(date2.getTime());
            
            
            stmt.setDate(1, sqlDate1);
            stmt.setDate(2, sqlDate2);
            

            //Fila de titulo
            ResultSet rs= stmt.executeQuery();
            
            HeaderRow= sheet.createRow(1);
            
            HeaderCell= HeaderRow.createCell(1);
            HeaderCell.setCellValue("Entradas");
            HeaderCell.setCellStyle(headerStyle);
            
            //Fila de cabecera
            HeaderRow= sheet.createRow(2);
            
            HeaderCell= HeaderRow.createCell(1);
            HeaderCell.setCellValue("Nombre del Producto");
            HeaderCell.setCellStyle(headerStyle);
            
            HeaderCell= HeaderRow.createCell(2);
            HeaderCell.setCellValue("Monto");
            HeaderCell.setCellStyle(headerStyle);
            
            while(rs.next()){
                
                double Inputs= rs.getDouble("Entradas");
                
                total+= Inputs;
                
                SellsModel= new Object[]{rs.getString("Nombre"), Inputs};
                
                        
                row= sheet.createRow(i);
                
                for(Object Element : SellsModel){
                    
                    cell= row.createCell(j);
                    if (Element instanceof String) {
                        cell.setCellValue((String) Element);
                    } else if (Element instanceof Double) {
                        cell.setCellValue(String.valueOf(Element) + "$");
                    } else {
                        cell.setCellValue(Element.toString()); // Fallback general
                    }
                    
                    cell.setCellStyle(contentStyle);
                    
                    j++;
                }
                
                j=1;
                
                i++;
            }
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
        //Perdidas
        
        sql= "SELECT NombreProducto, Sum(Monto) AS Monto FROM view_Compras WHERE FechaHora "
                + "BETWEEN ? AND ? GROUP BY IdProductos";
        
        Object[] BuysModel;
        
        try(Connection conn= getConnection();
                PreparedStatement stmt= conn.prepareStatement(sql)){
            
            java.sql.Date sqlDate1 = new java.sql.Date(date1.getTime());
            java.sql.Date sqlDate2 = new java.sql.Date(date2.getTime());
            
            stmt.setDate(1, sqlDate1);
            stmt.setDate(2, sqlDate2);
            
            ResultSet rs= stmt.executeQuery();
            
            HeaderRow= sheet.createRow(i++);
            HeaderCell= HeaderRow.createCell(1);
            HeaderCell.setCellValue("Salidas");
            HeaderCell.setCellStyle(headerStyle);
            
            
            HeaderRow= sheet.createRow(i++);
            HeaderCell= HeaderRow.createCell(1);
            HeaderCell.setCellValue("Nombre");
            HeaderCell.setCellStyle(headerStyle);
            
            
            HeaderCell= HeaderRow.createCell(2);
            HeaderCell.setCellValue("Monto");
            HeaderCell.setCellStyle(headerStyle);
            
            
            while(rs.next()){
                
                double Outputs= rs.getDouble("Monto");
                
                total-= Outputs;
                
                BuysModel= new Object[]{rs.getString("NombreProducto"), Outputs};
                
                row= sheet.createRow(i);
                
                for(Object Element : BuysModel){
                    
                    cell= row.createCell(j);
                    
                    if (Element instanceof String) {
                        cell.setCellValue((String) Element);
                    } else if (Element instanceof Double) {
                        cell.setCellValue(String.valueOf(Element) + "$");
                    } else {
                        cell.setCellValue(Element.toString());
                    }
                    
                    cell.setCellStyle(contentStyle);
                    j++;
                }
                
                j=1;
                
                i++;
            }
            
        } catch(SQLException ex){
            Logger.getLogger(MyConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        ///////////////////////
        row= sheet.createRow(i);
        cell= row.createCell(1);
        cell.setCellValue("Total:");
        cell.setCellStyle(headerStyle);
        
        
        cell= row.createCell(2);
        cell.setCellValue(String.valueOf(total) + "$");
        cell.setCellStyle(contentStyle);
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet.autoSizeColumn(2);
        
        i++;
        
        double TotalWithoutTax= 0.00d;
        
        if(total>0){
            TotalWithoutTax= total*(1-0.16);
        } else{
            TotalWithoutTax= total;
        }
        
        row= sheet.createRow(i);
        cell= row.createCell(1);
        cell.setCellValue("Total sin impuestos:");
        cell.setCellStyle(headerStyle);
        
        
        cell= row.createCell(2);
        cell.setCellValue(String.valueOf(TotalWithoutTax) + "$");
        cell.setCellStyle(contentStyle);
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
        sheet.autoSizeColumn(2);
        
        //Se define la salida del archivo
        FileOutputStream out = new FileOutputStream(new File(Directory));
            
        //Se crea el archivo
        workbook.write(out);
        out.close();
    }
    
    public void DoGeneralReport(String rutaArchivo) {
        Map<String, String[]> columnasPermitidasPorTabla = new LinkedHashMap<>();
        
        columnasPermitidasPorTabla.put("usuarios", new String[]{"Id", "Username", "Rol"});
        
        columnasPermitidasPorTabla.put("auditoria", new String[]{"Id", "TablaAfectada",
        "Operacion", "FechaHora", "Detalles", "IdUsuarios"});
        
        columnasPermitidasPorTabla.put("productos", new String[]{"Id", "Nombre",
        "PrecioVenta", "Status", "IdCategoria"});
        
        columnasPermitidasPorTabla.put("proveedores", new String[]{"Id", "Nombre", "Direccion",
        "Telefono", "FechaIngreso"});
        
        columnasPermitidasPorTabla.put("Proveedores_Productos", new String[]{"IdProveedores",
            "IdProductos"});
        
        columnasPermitidasPorTabla.put("compras", new String[]{"Id", "Monto", "CantidadProducto",
        "CantidadLotes", "FechaHora", "IdProveedores", "IdProductos"});
        
        columnasPermitidasPorTabla.put("lotes", new String[]{"Id", "Cantidad", "FechaIngreso",
        "FechaExpiracion", "IdProductos", "IdCompras"});
        
        columnasPermitidasPorTabla.put("nota_catalogo", new String[]{"Id", "IdClientes", "Fecha"});
        
        columnasPermitidasPorTabla.put("producto_catalogo", new String[]{"Id",
            "Cantidad", "PrecioVenta", "IdNota_Catalogo"});
        
        
        
        
        // Agrega más tablas según lo necesites

        try (
            Connection conn = getConnection();
            Workbook workbook = new XSSFWorkbook();           
        ) {
            
            //Cabecera
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.BLACK.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Estilo general para celdas de contenido
            CellStyle contentStyle = workbook.createCellStyle();
            Font contentFont = workbook.createFont();
            contentFont.setFontHeightInPoints((short)11);
            contentFont.setFontName("Calibri");
            contentStyle.setFont(contentFont);
            contentStyle.setAlignment(HorizontalAlignment.LEFT);
            contentStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            contentStyle.setWrapText(true);

            // Bordes para separar visualmente
            contentStyle.setBorderBottom(BorderStyle.THIN);
            contentStyle.setBorderTop(BorderStyle.THIN);
            contentStyle.setBorderLeft(BorderStyle.THIN);
            contentStyle.setBorderRight(BorderStyle.THIN);
            
            for (Map.Entry<String, String[]> entrada : columnasPermitidasPorTabla.entrySet()) {
                String tabla = entrada.getKey();
                String[] columnas = entrada.getValue();

                String sql = "SELECT " + String.join(",", columnas) + " FROM " + tabla;
                try (
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    ResultSet rs = stmt.executeQuery()
                ) {
                    Sheet hoja = workbook.createSheet(tabla);
                    ResultSetMetaData meta = rs.getMetaData();

                    // Encabezado
                    Row encabezado = hoja.createRow(0);
                    for (int i = 0; i < columnas.length; i++) {
                        Cell celda = encabezado.createCell(i+1);
                        celda.setCellValue(columnas[i]);
                        celda.setCellStyle(headerStyle);
                        
                    }

                    // Datos
                    int fila = 1;
                    while (rs.next()) {
                        Row filaDatos = hoja.createRow(fila++);
                        for (int i = 1; i <= columnas.length; i++) {
                            Object valor = rs.getObject(i);
                            Cell celda = filaDatos.createCell(i);
                            if (valor instanceof Integer) {
                                celda.setCellValue((Integer) valor);
                                
                            } else if(valor instanceof java.sql.Date){
                                java.sql.Date sqlDate= (java.sql.Date) valor;
                                
                                SimpleDateFormat sdf= new SimpleDateFormat("dd/MM/yyyy");
                                
                                String OutputDate= sdf.format(sqlDate);
                                
                                celda.setCellValue(OutputDate);
                                
                            } else if (valor instanceof java.time.LocalDateTime) {
                                
                                java.time.LocalDateTime Date= (java.time.LocalDateTime) valor;
                                
                                //Aplicacion del formato dd/MM/yyyy
                                DateTimeFormatter Formatter= DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                                
                                String FormattedDate= Date.format(Formatter);
                                
                                celda.setCellValue(FormattedDate);
                                
                            } else if(valor instanceof Double){
                                celda.setCellValue(String.valueOf(valor) + "$");
                            } else if(valor instanceof java.math.BigDecimal){
                                celda.setCellValue(((java.math.BigDecimal) valor).doubleValue());
                            }else {
                               celda.setCellValue((String) valor);
                            }
                           
                           celda.setCellStyle(contentStyle);
                       }
                    }

                    // Autoajuste
                    for (int i = 0; i < columnas.length; i++) {
                        hoja.autoSizeColumn(i+1);
                    }
                }
            }
            
            // Guardar Excel
            try (FileOutputStream out = new FileOutputStream(rutaArchivo)) {
                workbook.write(out);
            
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
