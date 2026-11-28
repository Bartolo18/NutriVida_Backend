package cl.nutrivida;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.*;
import java.time.LocalDate;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:pruebas;DB_CLOSE_DELAY=-1", "spring.jpa.hibernate.ddl-auto=create-drop"
})
class IntegracionTest {
    @LocalServerPort int puerto;
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient cliente = HttpClient.newHttpClient();

    private HttpResponse<String> enviar(String metodo, String ruta, String token, Object cuerpo) throws Exception {
        var peticion = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + "/api/v1" + ruta));
        if (token != null) peticion.header("Authorization", "Bearer " + token);
        var contenido = HttpRequest.BodyPublishers.noBody();
        if (cuerpo != null) {
            peticion.header("Content-Type", "application/json");
            contenido = HttpRequest.BodyPublishers.ofString(json.writeValueAsString(cuerpo));
        }
        return cliente.send(peticion.method(metodo, contenido).build(), HttpResponse.BodyHandlers.ofString());
    }

    private String campo(HttpResponse<String> respuesta, String nombre) {
        return json.readTree(respuesta.body()).get(nombre).asText();
    }

    private HttpResponse<String> ingresar(String correo) throws Exception {
        var respuesta = enviar("POST", "/auth/login", null, Map.of("username", correo, "password", "nutrivida"));
        assertEquals(200, respuesta.statusCode(), respuesta.body());
        return respuesta;
    }

    @Test
    void administradorMantieneCatalogoYValidaPrecio() throws Exception {
        String token = campo(ingresar("admin@duoc.cl"), "accessToken");
        var producto = new java.util.HashMap<String, Object>(Map.of(
                "codigo", "PLAN99", "nombre", "Plan de prueba", "grupo", "planes", "precio", 1000, "stock", 4));
        assertEquals(201, enviar("POST", "/productos", token, producto).statusCode());
        assertEquals(409, enviar("POST", "/productos", token, producto).statusCode());
        producto.put("precio", -1);
        assertEquals(400, enviar("PUT", "/productos/PLAN99", token, producto).statusCode());
        producto.put("precio", 2000);
        assertEquals(200, enviar("PUT", "/productos/PLAN99", token, producto).statusCode());
        assertEquals(2000, json.readTree(enviar("GET", "/productos/plan99", null, null).body()).get("precio").asInt());
        assertEquals(204, enviar("DELETE", "/productos/PLAN99", token, null).statusCode());
        assertEquals(404, enviar("GET", "/productos/PLAN99", null, null).statusCode());
    }

    @Test
    void vendedorConsultaLaOrdenRegistradaYClienteSoloAccedeAlCatalogo() throws Exception {
        var nueva = Map.of("codigoProducto", "PL001", "nombre", "Ana Soto", "correo", "ana@gmail.com",
                "fecha", LocalDate.now().plusDays(2).toString(), "jornada", "Tarde");
        var creada = enviar("POST", "/solicitudes", null, nueva);
        assertEquals(201, creada.statusCode(), creada.body());
        String ruta = "/solicitudes/" + campo(creada, "id");
        String vendedor = campo(ingresar("vendedor@duoc.cl"), "accessToken");
        String usuario = campo(ingresar("cliente@gmail.com"), "accessToken");
        assertEquals(200, enviar("GET", "/solicitudes", vendedor, null).statusCode());
        assertEquals("Ana Soto", campo(enviar("GET", ruta, vendedor, null), "nombre"));
        assertEquals(403, enviar("DELETE", "/productos/PL001", vendedor, null).statusCode());
        assertEquals(403, enviar("GET", ruta, usuario, null).statusCode());
        assertEquals(401, enviar("GET", ruta, null, null).statusCode());
        assertEquals(200, enviar("GET", "/productos", usuario, null).statusCode());
    }

    @Test
    void rotaElTokenDeRenovacionYLoRevocaAlSalir() throws Exception {
        var anterior = Map.of("refreshToken", campo(ingresar("cliente@gmail.com"), "refreshToken"));
        var renovada = enviar("POST", "/auth/refresh", null, anterior);
        assertEquals(200, renovada.statusCode());
        assertEquals(401, enviar("POST", "/auth/refresh", null, anterior).statusCode());
        var actual = Map.of("refreshToken", campo(renovada, "refreshToken"));
        assertEquals(204, enviar("POST", "/auth/logout", null, actual).statusCode());
        assertEquals(401, enviar("POST", "/auth/refresh", null, actual).statusCode());
    }

    @Test
    void rechazaStockFraccionarioAlCrearYEditar() throws Exception {
        String token = campo(ingresar("admin@duoc.cl"), "accessToken");
        var datos = new java.util.HashMap<String, Object>(Map.of(
                "codigo", "STOCKTEST", "nombre", "Prueba de stock", "grupo", "planes", "precio", 1000.12, "stock", 2.5));
        assertEquals(400, enviar("POST", "/productos", token, datos).statusCode());
        datos.put("stock", 3);
        assertEquals(201, enviar("POST", "/productos", token, datos).statusCode());
        datos.put("stock", 2.5);
        assertEquals(400, enviar("PUT", "/productos/STOCKTEST", token, datos).statusCode());
        assertEquals(3, json.readTree(enviar("GET", "/productos/STOCKTEST", null, null).body()).get("stock").asInt());
    }

    @Test
    void exigeUnNombreConLetrasYCuposParaSolicitarHora() throws Exception {
        String token = campo(ingresar("admin@duoc.cl"), "accessToken");
        var producto = new java.util.HashMap<String, Object>(Map.of(
                "codigo", "CUPOTEST", "nombre", "Consulta", "grupo", "consultas", "precio", 15000, "stock", 1));
        assertEquals(201, enviar("POST", "/productos", token, producto).statusCode());
        var datos = new java.util.HashMap<String, String>(Map.of("codigoProducto", "CUPOTEST", "nombre", "---",
                "correo", "ana@gmail.com", "fecha", LocalDate.now().plusDays(1).toString(), "jornada", "Tarde"));
        assertEquals(400, enviar("POST", "/solicitudes", null, datos).statusCode());
        datos.put("nombre", "François Muñoz-López");
        var creada = enviar("POST", "/solicitudes", null, datos);
        assertEquals(201, creada.statusCode());
        assertEquals("Pendiente", campo(creada, "estado"));
        assertEquals(1, json.readTree(enviar("GET", "/productos/CUPOTEST", null, null).body()).get("stock").asInt());
        producto.put("stock", 0);
        assertEquals(200, enviar("PUT", "/productos/CUPOTEST", token, producto).statusCode());
        assertEquals(409, enviar("POST", "/solicitudes", null, datos).statusCode());
    }
}
