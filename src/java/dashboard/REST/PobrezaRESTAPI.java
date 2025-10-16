package dashboard.REST;

import Controller.SISEController;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.OPTIONS;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * REST API para el Dashboard SISE - Sistema de Inteligencia Social y Económica
 * Tema: Pobreza en México (2018-2024)
 * @author Eduardo Balderas
 */
@Path("sise")
public class PobrezaRESTAPI {

    private SISEController controller = new SISEController();

    // ========== ENDPOINTS GENERALES ==========
    
    @Path("anios")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAniosDisponibles() {
        try {
            List<Integer> anios = controller.getAniosDisponibles();
            
            JsonObject jsonResponse = new JsonObject();
            JsonArray aniosArray = new JsonArray();
            
            for (Integer anio : anios) {
                aniosArray.add(anio);
            }
            
            jsonResponse.add("anios", aniosArray);
            jsonResponse.addProperty("status", "success");
            
            return Response.ok(jsonResponse.toString())
                    .header("Access-Control-Allow-Origin", "*")
                    .build();
        } catch (Exception e) {
            return createErrorResponse("Error al obtener años disponibles: " + e.getMessage());
        }
    }

    // ========== PUNTO 1: PORCENTAJE DE POBLACIÓN EN SITUACIÓN DE POBREZA ==========
    
    @Path("pobreza/genero/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPobrezaPorGenero(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getPobrezaPorGenero(anio);
            return createSuccessResponse(datos, anio, "Pobreza por Género");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de pobreza por género: " + e.getMessage());
        }
    }
    
    @Path("pobreza/edad/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPobrezaPorEdad(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getPobrezaPorEdad(anio);
            return createSuccessResponse(datos, anio, "Pobreza por Grupo de Edad");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de pobreza por edad: " + e.getMessage());
        }
    }
    
    @Path("pobreza/educacion/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPobrezaPorEducacion(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getPobrezaPorEducacion(anio);
            return createSuccessResponse(datos, anio, "Pobreza por Nivel Educativo");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de pobreza por educación: " + e.getMessage());
        }
    }
    
    @Path("pobreza/estado/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPobrezaPorEstado(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getPobrezaPorEstado(anio);
            return createSuccessResponse(datos, anio, "Pobreza por Entidad Federativa");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de pobreza por estado: " + e.getMessage());
        }
    }

    // ========== PUNTO 2: CARENCIAS SOCIALES EN LA POBLACIÓN ==========
    
    @Path("carencias/salud/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAccesoSalud(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getAccesoSalud(anio);
            return createSuccessResponse(datos, anio, "Acceso a Servicios de Salud");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de acceso a salud: " + e.getMessage());
        }
    }
    
    @Path("carencias/seguridad-social/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAccesoSeguridadSocial(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getAccesoSeguridadSocial(anio);
            return createSuccessResponse(datos, anio, "Acceso a Seguridad Social");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de seguridad social: " + e.getMessage());
        }
    }
    
    @Path("carencias/servicios-basicos/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getServiciosBasicos(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getServiciosBasicos(anio);
            return createSuccessResponse(datos, anio, "Servicios Básicos en Vivienda");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de servicios básicos: " + e.getMessage());
        }
    }
    
    @Path("carencias/alimentacion/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAccesoAlimentacion(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getAccesoAlimentacion(anio);
            return createSuccessResponse(datos, anio, "Acceso a Alimentación");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de acceso a alimentación: " + e.getMessage());
        }
    }

    // ========== PUNTO 3: MEDICIÓN MULTIDIMENSIONAL (CONEVAL) ==========
    
    @Path("multidimensional/rezago-educativo/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRezagoEducativo(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getRezagoEducativo(anio);
            return createSuccessResponse(datos, anio, "Rezago Educativo por Estado");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de rezago educativo: " + e.getMessage());
        }
    }
    
    @Path("multidimensional/calidad-vivienda/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getCalidadVivienda(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getCalidadVivienda(anio);
            return createSuccessResponse(datos, anio, "Calidad de Vivienda");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de calidad de vivienda: " + e.getMessage());
        }
    }
    
    @Path("multidimensional/tipos-pobreza/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTiposPobreza(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getTiposPobreza(anio);
            return createSuccessResponse(datos, anio, "Tipos de Pobreza (Extrema vs Moderada)");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de tipos de pobreza: " + e.getMessage());
        }
    }
    
    @Path("multidimensional/concentracion-geografica/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getConcentracionGeografica(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getConcentracionGeografica(anio);
            return createSuccessResponse(datos, anio, "Concentración Geográfica (Sur-Sureste vs Resto)");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de concentración geográfica: " + e.getMessage());
        }
    }

    // ========== PUNTO 4: INGRESOS Y GASTOS DE HOGARES (ENIGH) ==========
    
    @Path("ingresos/deciles/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDistribucionDeciles(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getDistribucionDeciles(anio);
            return createSuccessResponse(datos, anio, "Distribución de Ingresos por Deciles");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener distribución por deciles: " + e.getMessage());
        }
    }
    
    @Path("ingresos/fuentes/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getFuentesIngreso(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getFuentesIngreso(anio);
            return createSuccessResponse(datos, anio, "Fuentes de Ingreso");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener fuentes de ingreso: " + e.getMessage());
        }
    }
    
    @Path("ingresos/gasto-familiar/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGastoFamiliar(@PathParam("anio") int anio) {
        try {
            Map<String, Object> datos = controller.getGastoFamiliar(anio);
            return createSuccessResponseSingle(datos, anio, "Gasto Familiar Promedio");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener gasto familiar: " + e.getMessage());
        }
    }
    
    @Path("ingresos/per-capita-estado/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getIngresoPerCapitaPorEstado(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getIngresoPerCapitaPorEstado(anio);
            return createSuccessResponse(datos, anio, "Ingreso Per Cápita por Estado");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener ingreso per cápita por estado: " + e.getMessage());
        }
    }

    // ========== PUNTO 5: POBREZA LABORAL ==========
    
    @Path("laboral/ingreso-insuficiente/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getIngresoLaboralInsuficiente(@PathParam("anio") int anio) {
        try {
            Map<String, Object> datos = controller.getIngresoLaboralInsuficiente(anio);
            return createSuccessResponseSingle(datos, anio, "Ingreso Laboral Insuficiente");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de ingreso laboral insuficiente: " + e.getMessage());
        }
    }
    
    @Path("laboral/formal-informal/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getEmpleoFormalVsInformal(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getEmpleoFormalVsInformal(anio);
            return createSuccessResponse(datos, anio, "Empleo Formal vs Informal");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos de empleo formal vs informal: " + e.getMessage());
        }
    }
    
    @Path("laboral/evolucion-linea-pobreza/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getEvolucionBajoLineaPobreza(@PathParam("anio") int anio) {
        try {
            Map<String, Object> datos = controller.getEvolucionBajoLineaPobreza(anio);
            return createSuccessResponseSingle(datos, anio, "Evolución Bajo Línea de Pobreza");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener evolución bajo línea de pobreza: " + e.getMessage());
        }
    }
    
    @Path("laboral/rural-urbana/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPobrezaLaboralRuralUrbana(@PathParam("anio") int anio) {
        try {
            List<Map<String, Object>> datos = controller.getPobrezaLaboralRuralUrbana(anio);
            return createSuccessResponse(datos, anio, "Pobreza Laboral Rural vs Urbana");
        } catch (Exception e) {
            return createErrorResponse("Error al obtener datos rural vs urbana: " + e.getMessage());
        }
    }

    // ========== ENDPOINT CONSOLIDADO ==========
    
    @Path("dashboard-completo/{anio}")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDashboardCompleto(@PathParam("anio") int anio) {
        try {
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("anio", anio);
            jsonResponse.addProperty("status", "success");
            
            // PUNTO 1: Pobreza
            JsonObject pobreza = new JsonObject();
            pobreza.add("por_genero", convertListToJsonArray(controller.getPobrezaPorGenero(anio)));
            pobreza.add("por_edad", convertListToJsonArray(controller.getPobrezaPorEdad(anio)));
            pobreza.add("por_educacion", convertListToJsonArray(controller.getPobrezaPorEducacion(anio)));
            pobreza.add("por_estado", convertListToJsonArray(controller.getPobrezaPorEstado(anio)));
            jsonResponse.add("pobreza", pobreza);
            
            // PUNTO 2: Carencias Sociales
            JsonObject carencias = new JsonObject();
            carencias.add("acceso_salud", convertListToJsonArray(controller.getAccesoSalud(anio)));
            carencias.add("seguridad_social", convertListToJsonArray(controller.getAccesoSeguridadSocial(anio)));
            carencias.add("servicios_basicos", convertListToJsonArray(controller.getServiciosBasicos(anio)));
            carencias.add("alimentacion", convertListToJsonArray(controller.getAccesoAlimentacion(anio)));
            jsonResponse.add("carencias_sociales", carencias);
            
            // PUNTO 3: Medición Multidimensional
            JsonObject multidimensional = new JsonObject();
            multidimensional.add("rezago_educativo", convertListToJsonArray(controller.getRezagoEducativo(anio)));
            multidimensional.add("calidad_vivienda", convertListToJsonArray(controller.getCalidadVivienda(anio)));
            multidimensional.add("tipos_pobreza", convertListToJsonArray(controller.getTiposPobreza(anio)));
            multidimensional.add("concentracion_geografica", convertListToJsonArray(controller.getConcentracionGeografica(anio)));
            jsonResponse.add("multidimensional", multidimensional);
            
            // PUNTO 4: Ingresos y Gastos
            JsonObject ingresos = new JsonObject();
            ingresos.add("deciles", convertListToJsonArray(controller.getDistribucionDeciles(anio)));
            ingresos.add("fuentes_ingreso", convertListToJsonArray(controller.getFuentesIngreso(anio)));
            ingresos.add("gasto_familiar", convertMapToJsonObject(controller.getGastoFamiliar(anio)));
            ingresos.add("per_capita_estado", convertListToJsonArray(controller.getIngresoPerCapitaPorEstado(anio)));
            jsonResponse.add("ingresos_gastos", ingresos);
            
            // PUNTO 5: Pobreza Laboral
            JsonObject laboral = new JsonObject();
            laboral.add("ingreso_insuficiente", convertMapToJsonObject(controller.getIngresoLaboralInsuficiente(anio)));
            laboral.add("formal_informal", convertListToJsonArray(controller.getEmpleoFormalVsInformal(anio)));
            laboral.add("evolucion_linea_pobreza", convertMapToJsonObject(controller.getEvolucionBajoLineaPobreza(anio)));
            laboral.add("rural_urbana", convertListToJsonArray(controller.getPobrezaLaboralRuralUrbana(anio)));
            jsonResponse.add("pobreza_laboral", laboral);
            
            return Response.ok(jsonResponse.toString())
                    .header("Access-Control-Allow-Origin", "*")
                    .build();
        } catch (Exception e) {
            return createErrorResponse("Error al obtener dashboard completo: " + e.getMessage());
        }
    }

    // ========== MÉTODOS AUXILIARES ==========
    
    private Response createSuccessResponse(List<Map<String, Object>> datos, int anio, String descripcion) {
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("anio", anio);
        jsonResponse.addProperty("descripcion", descripcion);
        jsonResponse.addProperty("status", "success");
        jsonResponse.add("datos", convertListToJsonArray(datos));
        
        return Response.ok(jsonResponse.toString())
                .header("Access-Control-Allow-Origin", "*")
                .build();
    }
    
    private Response createSuccessResponseSingle(Map<String, Object> datos, int anio, String descripcion) {
        JsonObject jsonResponse = new JsonObject();
        jsonResponse.addProperty("anio", anio);
        jsonResponse.addProperty("descripcion", descripcion);
        jsonResponse.addProperty("status", "success");
        jsonResponse.add("datos", convertMapToJsonObject(datos));
        
        return Response.ok(jsonResponse.toString())
                .header("Access-Control-Allow-Origin", "*")
                .build();
    }
    
    private Response createErrorResponse(String mensaje) {
        JsonObject errorResponse = new JsonObject();
        errorResponse.addProperty("status", "error");
        errorResponse.addProperty("mensaje", mensaje);
        
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(errorResponse.toString())
                .header("Access-Control-Allow-Origin", "*")
                .build();
    }
    
    private JsonArray convertListToJsonArray(List<Map<String, Object>> list) {
        JsonArray jsonArray = new JsonArray();
        for (Map<String, Object> item : list) {
            jsonArray.add(convertMapToJsonObject(item));
        }
        return jsonArray;
    }
    
    private JsonObject convertMapToJsonObject(Map<String, Object> map) {
        JsonObject jsonObject = new JsonObject();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            
            if (value == null) {
                jsonObject.add(key, null);
            } else if (value instanceof Number) {
                jsonObject.addProperty(key, (Number) value);
            } else if (value instanceof Boolean) {
                jsonObject.addProperty(key, (Boolean) value);
            } else {
                jsonObject.addProperty(key, value.toString());
            }
        }
        return jsonObject;
    }
    
    @OPTIONS
    @Path("{path:.*}")
    public Response handleCORSRequest() {
        return Response.ok()
                .header("Access-Control-Allow-Origin", "*")
                .header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS")
                .header("Access-Control-Allow-Headers", "Origin, Content-Type, Accept, Authorization, X-Requested-With")
                .build();
    }
}