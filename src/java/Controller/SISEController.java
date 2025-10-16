package Controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Controlador para el Dashboard SISE - Sistema de Inteligencia Social y Económica
 * Tema: Pobreza en México (2018-2024)
 * @author Eduardo Balderas
 */
public class SISEController {
    
    // ========== PUNTO 1: PORCENTAJE DE POBLACIÓN EN SITUACIÓN DE POBREZA ==========
    
    // 1.1 Segmentación por género
    public List<Map<String, Object>> getPobrezaPorGenero(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "d.genero, " +
                      "COUNT(*) as total_personas, " +
                      "SUM(CASE WHEN h.en_pobreza = TRUE THEN 1 ELSE 0 END) as personas_en_pobreza, " +
                      "ROUND((SUM(CASE WHEN h.en_pobreza = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_pobreza " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "JOIN dim_demographics d ON h.id_demographics = d.id_demographics " +
                      "WHERE t.anio = ? " +
                      "GROUP BY d.genero " +
                      "ORDER BY d.genero";
        
        return executeQueryForList(query, anio);
    }
    
    // 1.2 Segmentación por grupo de edad
    public List<Map<String, Object>> getPobrezaPorEdad(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "d.grupo_edad, " +
                      "COUNT(*) as total_personas, " +
                      "SUM(CASE WHEN h.en_pobreza = TRUE THEN 1 ELSE 0 END) as personas_en_pobreza, " +
                      "ROUND((SUM(CASE WHEN h.en_pobreza = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_pobreza " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "JOIN dim_demographics d ON h.id_demographics = d.id_demographics " +
                      "WHERE t.anio = ? " +
                      "GROUP BY d.grupo_edad " +
                      "ORDER BY d.grupo_edad";
        
        return executeQueryForList(query, anio);
    }
    
    // 1.3 Segmentación por nivel educativo
    public List<Map<String, Object>> getPobrezaPorEducacion(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "e.nivel_educativo, " +
                      "COUNT(*) as total_personas, " +
                      "SUM(CASE WHEN h.en_pobreza = TRUE THEN 1 ELSE 0 END) as personas_en_pobreza, " +
                      "ROUND((SUM(CASE WHEN h.en_pobreza = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_pobreza " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "JOIN dim_educacion e ON h.id_educacion = e.id_educacion " +
                      "WHERE t.anio = ? " +
                      "GROUP BY e.nivel_educativo " +
                      "ORDER BY e.nivel_educativo";
        
        return executeQueryForList(query, anio);
    }
    
    // 1.4 Segmentación por entidad federativa
    public List<Map<String, Object>> getPobrezaPorEstado(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "g.nombre_estado, " +
                      "g.region, " +
                      "COUNT(*) as total_personas, " +
                      "SUM(CASE WHEN h.en_pobreza = TRUE THEN 1 ELSE 0 END) as personas_en_pobreza, " +
                      "ROUND((SUM(CASE WHEN h.en_pobreza = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_pobreza " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "JOIN dim_geografia g ON h.id_geografia = g.id_geografia " +
                      "WHERE t.anio = ? " +
                      "GROUP BY g.nombre_estado, g.region " +
                      "ORDER BY porcentaje_pobreza DESC";
        
        return executeQueryForList(query, anio);
    }
    
    // ========== PUNTO 2: CARENCIAS SOCIALES EN LA POBLACIÓN ==========
    
    // 2.1 Acceso a servicios de salud
    public List<Map<String, Object>> getAccesoSalud(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "CASE WHEN h.acceso_salud = TRUE THEN 'Con acceso' ELSE 'Sin acceso' END as acceso_salud, " +
                      "COUNT(*) as total_personas, " +
                      "ROUND((COUNT(*) * 100.0 / (SELECT COUNT(*) FROM hechos_pobreza h2 JOIN dim_tiempo t2 ON h2.id_tiempo = t2.id_tiempo WHERE t2.anio = ?)), 2) as porcentaje " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? " +
                      "GROUP BY h.acceso_salud " +
                      "ORDER BY h.acceso_salud";
        
        return executeQueryForListTwoParams(query, anio, anio);
    }
    
    // 2.2 Acceso a seguridad social
    public List<Map<String, Object>> getAccesoSeguridadSocial(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "CASE WHEN h.acceso_seguridad_social = TRUE THEN 'Empleo formal' ELSE 'Empleo informal/sin acceso' END as tipo_empleo, " +
                      "COUNT(*) as total_personas, " +
                      "ROUND((COUNT(*) * 100.0 / (SELECT COUNT(*) FROM hechos_pobreza h2 JOIN dim_tiempo t2 ON h2.id_tiempo = t2.id_tiempo WHERE t2.anio = ?)), 2) as porcentaje " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? " +
                      "GROUP BY h.acceso_seguridad_social " +
                      "ORDER BY h.acceso_seguridad_social";
        
        return executeQueryForListTwoParams(query, anio, anio);
    }
    
    // 2.3 Servicios básicos en vivienda
    public List<Map<String, Object>> getServiciosBasicos(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "'Agua potable' as servicio, " +
                      "SUM(CASE WHEN h.servicios_agua = TRUE THEN 1 ELSE 0 END) as con_servicio, " +
                      "SUM(CASE WHEN h.servicios_agua = FALSE THEN 1 ELSE 0 END) as sin_servicio, " +
                      "ROUND((SUM(CASE WHEN h.servicios_agua = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_cobertura " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? " +
                      "UNION ALL " +
                      "SELECT " +
                      "'Drenaje' as servicio, " +
                      "SUM(CASE WHEN h.servicios_drenaje = TRUE THEN 1 ELSE 0 END) as con_servicio, " +
                      "SUM(CASE WHEN h.servicios_drenaje = FALSE THEN 1 ELSE 0 END) as sin_servicio, " +
                      "ROUND((SUM(CASE WHEN h.servicios_drenaje = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_cobertura " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? " +
                      "UNION ALL " +
                      "SELECT " +
                      "'Electricidad' as servicio, " +
                      "SUM(CASE WHEN h.servicios_electricidad = TRUE THEN 1 ELSE 0 END) as con_servicio, " +
                      "SUM(CASE WHEN h.servicios_electricidad = FALSE THEN 1 ELSE 0 END) as sin_servicio, " +
                      "ROUND((SUM(CASE WHEN h.servicios_electricidad = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_cobertura " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? " +
                      "ORDER BY servicio";
        
        return executeQueryForListThreeParams(query, anio, anio, anio);
    }
    
    // 2.4 Acceso a alimentación
    public List<Map<String, Object>> getAccesoAlimentacion(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "CASE WHEN h.acceso_alimentacion = TRUE THEN 'Seguridad alimentaria' ELSE 'Inseguridad alimentaria' END as situacion_alimentaria, " +
                      "COUNT(*) as total_personas, " +
                      "ROUND((COUNT(*) * 100.0 / (SELECT COUNT(*) FROM hechos_pobreza h2 JOIN dim_tiempo t2 ON h2.id_tiempo = t2.id_tiempo WHERE t2.anio = ?)), 2) as porcentaje " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? " +
                      "GROUP BY h.acceso_alimentacion " +
                      "ORDER BY h.acceso_alimentacion";
        
        return executeQueryForListTwoParams(query, anio, anio);
    }
    
    // ========== PUNTO 3: MEDICIÓN MULTIDIMENSIONAL (CONEVAL) ==========
    
    // 3.1 Rezago educativo por entidad federativa
    public List<Map<String, Object>> getRezagoEducativo(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "g.nombre_estado, " +
                      "COUNT(*) as total_personas, " +
                      "SUM(CASE WHEN h.rezago_educativo = TRUE THEN 1 ELSE 0 END) as con_rezago, " +
                      "ROUND((SUM(CASE WHEN h.rezago_educativo = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_rezago " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "JOIN dim_geografia g ON h.id_geografia = g.id_geografia " +
                      "WHERE t.anio = ? " +
                      "GROUP BY g.nombre_estado " +
                      "ORDER BY porcentaje_rezago DESC";
        
        return executeQueryForList(query, anio);
    }
    
    // 3.2 Calidad de vivienda
    public List<Map<String, Object>> getCalidadVivienda(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "h.calidad_vivienda, " +
                      "COUNT(*) as total_personas, " +
                      "ROUND((COUNT(*) * 100.0 / (SELECT COUNT(*) FROM hechos_pobreza h2 JOIN dim_tiempo t2 ON h2.id_tiempo = t2.id_tiempo WHERE t2.anio = ?)), 2) as porcentaje " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? AND h.calidad_vivienda IS NOT NULL " +
                      "GROUP BY h.calidad_vivienda " +
                      "ORDER BY h.calidad_vivienda";
        
        return executeQueryForListTwoParams(query, anio, anio);
    }
    
    // 3.3 Pobreza extrema vs moderada
    public List<Map<String, Object>> getTiposPobreza(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "h.tipo_pobreza, " +
                      "COUNT(*) as total_personas, " +
                      "ROUND((COUNT(*) * 100.0 / (SELECT COUNT(*) FROM hechos_pobreza h2 JOIN dim_tiempo t2 ON h2.id_tiempo = t2.id_tiempo WHERE t2.anio = ?)), 2) as porcentaje " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? " +
                      "GROUP BY h.tipo_pobreza " +
                      "ORDER BY h.tipo_pobreza";
        
        return executeQueryForListTwoParams(query, anio, anio);
    }
    
    // 3.4 Concentración geográfica
    public List<Map<String, Object>> getConcentracionGeografica(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "CASE WHEN g.region = 'Sur-Sureste' THEN 'Sur-Sureste' ELSE 'Resto del país' END as zona, " +
                      "COUNT(*) as total_personas, " +
                      "SUM(CASE WHEN h.en_pobreza = TRUE THEN 1 ELSE 0 END) as personas_en_pobreza, " +
                      "ROUND((SUM(CASE WHEN h.en_pobreza = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_pobreza " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "JOIN dim_geografia g ON h.id_geografia = g.id_geografia " +
                      "WHERE t.anio = ? " +
                      "GROUP BY CASE WHEN g.region = 'Sur-Sureste' THEN 'Sur-Sureste' ELSE 'Resto del país' END " +
                      "ORDER BY zona";
        
        return executeQueryForList(query, anio);
    }
    
    // ========== PUNTO 4: INGRESOS Y GASTOS DE HOGARES (ENIGH) ==========
    
    // 4.1 Distribución del ingreso por deciles
    public List<Map<String, Object>> getDistribucionDeciles(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "hig.decil_ingreso, " +
                      "COUNT(*) as total_hogares, " +
                      "ROUND(AVG(hig.ingreso_total), 2) as promedio_ingreso, " +
                      "ROUND(AVG(hig.ingreso_per_capita), 2) as promedio_per_capita, " +
                      "ROUND((COUNT(*) * 100.0 / (SELECT COUNT(*) FROM hechos_ingresos_gastos hig2 JOIN dim_tiempo t2 ON hig2.id_tiempo = t2.id_tiempo WHERE t2.anio = ?)), 2) as porcentaje_hogares " +
                      "FROM hechos_ingresos_gastos hig " +
                      "JOIN dim_tiempo t ON hig.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? " +
                      "GROUP BY hig.decil_ingreso " +
                      "ORDER BY hig.decil_ingreso";
        
        return executeQueryForListTwoParams(query, anio, anio);
    }
    
    // 4.2 Fuentes de ingreso
    public List<Map<String, Object>> getFuentesIngreso(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "'Ingreso Laboral' as fuente_ingreso, " +
                      "ROUND(AVG(hig.ingreso_laboral), 2) as promedio_monto, " +
                      "ROUND((AVG(hig.ingreso_laboral) * 100.0 / AVG(hig.ingreso_total)), 2) as porcentaje_del_total " +
                      "FROM hechos_ingresos_gastos hig " +
                      "JOIN dim_tiempo t ON hig.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? " +
                      "UNION ALL " +
                      "SELECT " +
                      "'Transferencias' as fuente_ingreso, " +
                      "ROUND(AVG(hig.ingreso_transferencias), 2) as promedio_monto, " +
                      "ROUND((AVG(hig.ingreso_transferencias) * 100.0 / AVG(hig.ingreso_total)), 2) as porcentaje_del_total " +
                      "FROM hechos_ingresos_gastos hig " +
                      "JOIN dim_tiempo t ON hig.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? " +
                      "UNION ALL " +
                      "SELECT " +
                      "'Otros Ingresos' as fuente_ingreso, " +
                      "ROUND(AVG(hig.ingreso_otros), 2) as promedio_monto, " +
                      "ROUND((AVG(hig.ingreso_otros) * 100.0 / AVG(hig.ingreso_total)), 2) as porcentaje_del_total " +
                      "FROM hechos_ingresos_gastos hig " +
                      "JOIN dim_tiempo t ON hig.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? " +
                      "ORDER BY fuente_ingreso";
        
        return executeQueryForListThreeParams(query, anio, anio, anio);
    }
    
    // 4.3 Gasto familiar
    public Map<String, Object> getGastoFamiliar(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "ROUND(AVG(hig.gasto_total), 2) as promedio_gasto_total, " +
                      "ROUND(AVG(hig.gasto_alimentacion), 2) as promedio_gasto_alimentacion, " +
                      "ROUND(AVG(hig.gasto_vivienda), 2) as promedio_gasto_vivienda, " +
                      "ROUND(AVG(hig.gasto_salud), 2) as promedio_gasto_salud, " +
                      "ROUND(AVG(hig.gasto_educacion), 2) as promedio_gasto_educacion, " +
                      "ROUND((AVG(hig.gasto_alimentacion) * 100.0 / AVG(hig.gasto_total)), 2) as porcentaje_alimentacion, " +
                      "ROUND((AVG(hig.gasto_vivienda) * 100.0 / AVG(hig.gasto_total)), 2) as porcentaje_vivienda " +
                      "FROM hechos_ingresos_gastos hig " +
                      "JOIN dim_tiempo t ON hig.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ?";
        
        return executeQueryForSingleResult(query, anio);
    }
    
    // 4.4 Ingreso per cápita por entidad federativa
    public List<Map<String, Object>> getIngresoPerCapitaPorEstado(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "g.nombre_estado, " +
                      "g.region, " +
                      "COUNT(*) as total_hogares, " +
                      "ROUND(AVG(hig.ingreso_per_capita), 2) as promedio_ingreso_per_capita, " +
                      "ROUND(AVG(hig.ingreso_total), 2) as promedio_ingreso_total, " +
                      "ROUND(AVG(hig.num_integrantes), 1) as promedio_integrantes " +
                      "FROM hechos_ingresos_gastos hig " +
                      "JOIN dim_tiempo t ON hig.id_tiempo = t.id_tiempo " +
                      "JOIN dim_geografia g ON hig.id_geografia = g.id_geografia " +
                      "WHERE t.anio = ? " +
                      "GROUP BY g.nombre_estado, g.region " +
                      "ORDER BY promedio_ingreso_per_capita DESC";
        
        return executeQueryForList(query, anio);
    }
    
    // ========== PUNTO 5: POBREZA LABORAL ==========
    
    // 5.1 Ingreso laboral insuficiente
    public Map<String, Object> getIngresoLaboralInsuficiente(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "COUNT(*) as total_personas, " +
                      "SUM(CASE WHEN h.bajo_linea_pobreza = TRUE THEN 1 ELSE 0 END) as bajo_linea_pobreza, " +
                      "ROUND((SUM(CASE WHEN h.bajo_linea_pobreza = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_bajo_linea, " +
                      "ROUND(AVG(h.ingreso_laboral), 2) as promedio_ingreso_laboral " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? AND h.ingreso_laboral IS NOT NULL";
        
        return executeQueryForSingleResult(query, anio);
    }
    
    // 5.2 Empleo formal vs informal
    public List<Map<String, Object>> getEmpleoFormalVsInformal(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "CASE WHEN h.empleo_formal = TRUE THEN 'Empleo Formal' ELSE 'Empleo Informal' END as tipo_empleo, " +
                      "COUNT(*) as total_personas, " +
                      "ROUND((COUNT(*) * 100.0 / (SELECT COUNT(*) FROM hechos_pobreza h2 JOIN dim_tiempo t2 ON h2.id_tiempo = t2.id_tiempo WHERE t2.anio = ?)), 2) as porcentaje, " +
                      "ROUND(AVG(h.ingreso_laboral), 2) as promedio_ingreso_laboral " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? AND h.ingreso_laboral IS NOT NULL " +
                      "GROUP BY h.empleo_formal " +
                      "ORDER BY h.empleo_formal";
        
        return executeQueryForListTwoParams(query, anio, anio);
    }
    
    // 5.3 Evolución de ingresos bajo línea de pobreza
    public Map<String, Object> getEvolucionBajoLineaPobreza(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "COUNT(*) as poblacion_total, " +
                      "SUM(CASE WHEN h.bajo_linea_pobreza = TRUE THEN 1 ELSE 0 END) as personas_bajo_linea, " +
                      "ROUND((SUM(CASE WHEN h.bajo_linea_pobreza = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_bajo_linea, " +
                      "ROUND(AVG(CASE WHEN h.bajo_linea_pobreza = TRUE THEN h.ingreso_laboral END), 2) as promedio_ingreso_bajo_linea, " +
                      "ROUND(AVG(CASE WHEN h.bajo_linea_pobreza = FALSE THEN h.ingreso_laboral END), 2) as promedio_ingreso_sobre_linea " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "WHERE t.anio = ? AND h.ingreso_laboral IS NOT NULL";
        
        return executeQueryForSingleResult(query, anio);
    }
    
    // 5.4 Concentración rural-urbana de pobreza laboral
    public List<Map<String, Object>> getPobrezaLaboralRuralUrbana(int anio) throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT " +
                      "g.tipo_zona, " +
                      "COUNT(*) as total_personas, " +
                      "SUM(CASE WHEN h.bajo_linea_pobreza = TRUE THEN 1 ELSE 0 END) as bajo_linea_pobreza, " +
                      "ROUND((SUM(CASE WHEN h.bajo_linea_pobreza = TRUE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_bajo_linea, " +
                      "SUM(CASE WHEN h.empleo_formal = FALSE THEN 1 ELSE 0 END) as empleo_informal, " +
                      "ROUND((SUM(CASE WHEN h.empleo_formal = FALSE THEN 1 ELSE 0 END) * 100.0 / COUNT(*)), 2) as porcentaje_informal, " +
                      "ROUND(AVG(h.ingreso_laboral), 2) as promedio_ingreso_laboral " +
                      "FROM hechos_pobreza h " +
                      "JOIN dim_tiempo t ON h.id_tiempo = t.id_tiempo " +
                      "JOIN dim_geografia g ON h.id_geografia = g.id_geografia " +
                      "WHERE t.anio = ? AND h.ingreso_laboral IS NOT NULL " +
                      "GROUP BY g.tipo_zona " +
                      "ORDER BY g.tipo_zona";
        
        return executeQueryForList(query, anio);
    }
    
    // ========== MÉTODOS AUXILIARES ==========
    
    // Obtener años disponibles
    public List<Integer> getAniosDisponibles() throws ClassNotFoundException, SQLException, IOException {
        String query = "SELECT DISTINCT anio FROM dim_tiempo ORDER BY anio DESC";
        
        ConexionMySQL connMySQL = new ConexionMySQL();
        Connection conn = connMySQL.abrirConexion();
        PreparedStatement pstmt = conn.prepareStatement(query);
        ResultSet rs = pstmt.executeQuery();
        
        List<Integer> anios = new ArrayList<>();
        while (rs.next()) {
            anios.add(rs.getInt("anio"));
        }
        
        rs.close();
        pstmt.close();
        connMySQL.cerrarConexion(conn);
        
        return anios;
    }
    
    // Método para ejecutar query con un parámetro y devolver lista
    private List<Map<String, Object>> executeQueryForList(String query, int param) throws ClassNotFoundException, SQLException, IOException {
        ConexionMySQL connMySQL = new ConexionMySQL();
        Connection conn = connMySQL.abrirConexion();
        PreparedStatement pstmt = conn.prepareStatement(query);
        pstmt.setInt(1, param);
        ResultSet rs = pstmt.executeQuery();
        
        List<Map<String, Object>> results = new ArrayList<>();
        while (rs.next()) {
            Map<String, Object> item = new HashMap<>();
            for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                item.put(rs.getMetaData().getColumnName(i), rs.getObject(i));
            }
            results.add(item);
        }
        
        rs.close();
        pstmt.close();
        connMySQL.cerrarConexion(conn);
        
        return results;
    }
    
    // Método para ejecutar query con dos parámetros y devolver lista
    private List<Map<String, Object>> executeQueryForListTwoParams(String query, int param1, int param2) throws ClassNotFoundException, SQLException, IOException {
        ConexionMySQL connMySQL = new ConexionMySQL();
        Connection conn = connMySQL.abrirConexion();
        PreparedStatement pstmt = conn.prepareStatement(query);
        pstmt.setInt(1, param1);
        pstmt.setInt(2, param2);
        ResultSet rs = pstmt.executeQuery();
        
        List<Map<String, Object>> results = new ArrayList<>();
        while (rs.next()) {
            Map<String, Object> item = new HashMap<>();
            for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                item.put(rs.getMetaData().getColumnName(i), rs.getObject(i));
            }
            results.add(item);
        }
        
        rs.close();
        pstmt.close();
        connMySQL.cerrarConexion(conn);
        
        return results;
    }
    
    // Método para ejecutar query con tres parámetros y devolver lista
    private List<Map<String, Object>> executeQueryForListThreeParams(String query, int param1, int param2, int param3) throws ClassNotFoundException, SQLException, IOException {
        ConexionMySQL connMySQL = new ConexionMySQL();
        Connection conn = connMySQL.abrirConexion();
        PreparedStatement pstmt = conn.prepareStatement(query);
        pstmt.setInt(1, param1);
        pstmt.setInt(2, param2);
        pstmt.setInt(3, param3);
        ResultSet rs = pstmt.executeQuery();
        
        List<Map<String, Object>> results = new ArrayList<>();
        while (rs.next()) {
            Map<String, Object> item = new HashMap<>();
            for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                item.put(rs.getMetaData().getColumnName(i), rs.getObject(i));
            }
            results.add(item);
        }
        
        rs.close();
        pstmt.close();
        connMySQL.cerrarConexion(conn);
        
        return results;
    }
    
    // Método para ejecutar query con un parámetro y devolver un solo resultado
    private Map<String, Object> executeQueryForSingleResult(String query, int param) throws ClassNotFoundException, SQLException, IOException {
        ConexionMySQL connMySQL = new ConexionMySQL();
        Connection conn = connMySQL.abrirConexion();
        PreparedStatement pstmt = conn.prepareStatement(query);
        pstmt.setInt(1, param);
        ResultSet rs = pstmt.executeQuery();
        
        Map<String, Object> result = new HashMap<>();
        if (rs.next()) {
            for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                result.put(rs.getMetaData().getColumnName(i), rs.getObject(i));
            }
        }
        
        rs.close();
        pstmt.close();
        connMySQL.cerrarConexion(conn);
        
        return result;
    }
}