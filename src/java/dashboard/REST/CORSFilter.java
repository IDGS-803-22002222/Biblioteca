package dashboard.REST;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;

@Provider
public class CORSFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext, 
                      ContainerResponseContext responseContext) throws IOException {
        
        // Permitir peticiones desde cualquier origen (para desarrollo)
        responseContext.getHeaders().add("Access-Control-Allow-Origin", "*");
        
        // Métodos HTTP permitidos
        responseContext.getHeaders().add("Access-Control-Allow-Methods", 
            "GET, POST, PUT, DELETE, OPTIONS");
        
        // Headers permitidos
        responseContext.getHeaders().add("Access-Control-Allow-Headers", 
            "Origin, Content-Type, Accept, Authorization, X-Requested-With");
        
        // Credenciales permitidas
        responseContext.getHeaders().add("Access-Control-Allow-Credentials", "true");
        
        // Tiempo de cache para preflight requests
        responseContext.getHeaders().add("Access-Control-Max-Age", "86400");
    }
}