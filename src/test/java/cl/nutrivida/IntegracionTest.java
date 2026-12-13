package cl.nutrivida;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK, properties = {
    "spring.datasource.url=jdbc:h2:mem:pruebas;DB_CLOSE_DELAY=-1", "spring.jpa.hibernate.ddl-auto=create-drop"
})
class IntegracionTest {
    @Autowired WebApplicationContext contexto;
    @Autowired FilterChainProxy seguridad;
    private final ObjectMapper json = new ObjectMapper();
    private MockMvc api;
    private record Respuesta(int statusCode, String body) {}

    @BeforeEach
    void preparar() {
        api = MockMvcBuilders.webAppContextSetup(contexto).addFilters(seguridad).build();
    }

    private Respuesta enviar(String metodo, String ruta, String token, Object cuerpo) throws Exception {
        var peticion = request(HttpMethod.valueOf(metodo), "/api/v1" + ruta);
        if (token != null) peticion.header("Authorization", "Bearer " + token);
        if (cuerpo != null) peticion.contentType("application/json").content(json.writeValueAsString(cuerpo));
        var respuesta = api.perform(peticion).andReturn().getResponse();
        return new Respuesta(respuesta.getStatus(), respuesta.getContentAsString());
    }

    private String campo(Respuesta respuesta, String nombre) {
        return json.readTree(respuesta.body()).get(nombre).asText();
    }

    private Respuesta ingresar(String correo) throws Exception {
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
        assertEquals(0, stock("CUPOTEST"));
        assertEquals(409, enviar("POST", "/solicitudes", null, datos).statusCode());
    }

    @Test
    void clienteSeRegistraYVeSoloSolicitudesVinculadasASuCuenta() throws Exception {
        String correo = "clientefinal@gmail.com";
        String token = altaCliente(correo);
        String otro = campo(ingresar("cliente@gmail.com"), "accessToken");
        var creada = enviar("POST", "/solicitudes", token, solicitud("PL001"));
        assertEquals(201, creada.statusCode(), creada.body());
        assertEquals(correo, campo(creada, "correo"));
        String id = campo(creada, "id");
        assertEquals(200, enviar("GET", "/solicitudes/mias/" + id, token, null).statusCode());
        assertEquals(404, enviar("GET", "/solicitudes/mias/" + id, otro, null).statusCode());
        var propias = enviar("GET", "/solicitudes/mias", token, null);
        assertEquals(200, propias.statusCode());
        assertEquals(1, json.readTree(propias.body()).size());
        assertEquals(403, enviar("GET", "/solicitudes", token, null).statusCode());
        assertEquals(401, enviar("GET", "/solicitudes/mias", null, null).statusCode());
    }

    @Test
    void administradorCreaConsultaEditaYDesactivaUsuario() throws Exception {
        String admin = administrador();
        var datos = new java.util.HashMap<String, String>(Map.of(
                "nombre", "Ana", "apellidos", "Soto", "correo", "gestionfinal@gmail.com",
                "perfil", "Cliente", "clave", "nutrivida"));
        var creada = enviar("POST", "/usuarios", admin, datos);
        assertEquals(201, creada.statusCode(), creada.body());
        String ruta = "/usuarios/" + campo(creada, "id");
        assertEquals(200, enviar("GET", ruta, admin, null).statusCode());
        assertEquals(409, enviar("POST", "/usuarios", admin, datos).statusCode());
        datos.put("nombre", "Andrea");
        assertEquals("Andrea", campo(enviar("PUT", ruta, admin, datos), "nombre"));
        var sesion = ingresar(datos.get("correo"));
        assertEquals(204, enviar("DELETE", ruta, admin, null).statusCode());
        assertEquals("false", campo(enviar("GET", ruta, admin, null), "activo"));
        assertEquals(204, enviar("DELETE", ruta, admin, null).statusCode());
        assertEquals(401, enviar("GET", "/auth/me", campo(sesion, "accessToken"), null).statusCode());
        assertEquals(401, enviar("POST", "/auth/refresh", null,
                Map.of("refreshToken", campo(sesion, "refreshToken"))).statusCode());
        assertEquals(401, enviar("POST", "/auth/login", null, Map.of(
                "username", datos.get("correo"), "password", "nutrivida")).statusCode());
    }

    @Test
    void administradorNoPuedeDesactivarSuPropiaCuenta() throws Exception {
        String admin = administrador();
        String id = campo(enviar("GET", "/auth/me", admin, null), "id");
        assertEquals(409, enviar("DELETE", "/usuarios/" + id, admin, null).statusCode());
    }

    @Test
    void vendedorConsultaSinCrearEditarCambiarEstadoNiEliminar() throws Exception {
        String admin = administrador();
        String vendedor = campo(ingresar("vendedor@duoc.cl"), "accessToken");
        var creada = enviar("POST", "/solicitudes", admin, solicitud("PL001"));
        String ruta = "/solicitudes/" + campo(creada, "id");
        assertEquals(200, enviar("GET", ruta, vendedor, null).statusCode());
        assertEquals(403, enviar("POST", "/solicitudes", vendedor, solicitud("PL001")).statusCode());
        assertEquals(403, enviar("PUT", ruta, vendedor, solicitud("PL001")).statusCode());
        assertEquals(403, enviar("PUT", ruta + "/estado", vendedor, Map.of("estado", "Confirmada")).statusCode());
        assertEquals(403, enviar("DELETE", ruta, vendedor, null).statusCode());
        assertEquals(403, enviar("GET", "/usuarios", vendedor, null).statusCode());
        assertEquals(403, enviar("GET", "/solicitudes/mias", vendedor, null).statusCode());
    }

    @Test
    void rechazoYCancelacionLiberanUnSoloCupoConReintentos() throws Exception {
        String admin = administrador();
        crearProducto(admin, "CUPOSFINAL", 2);
        String rechazo = rutaSolicitud(admin, "CUPOSFINAL");
        assertEquals(1, stock("CUPOSFINAL"));
        assertEquals(200, cambiar(admin, rechazo, "Rechazada").statusCode());
        assertEquals(200, cambiar(admin, rechazo, "Rechazada").statusCode());
        assertEquals(2, stock("CUPOSFINAL"));
        assertEquals(409, cambiar(admin, rechazo, "Confirmada").statusCode());
        String cancelacion = rutaSolicitud(admin, "CUPOSFINAL");
        assertEquals(200, cambiar(admin, cancelacion, "Confirmada").statusCode());
        assertEquals(1, stock("CUPOSFINAL"));
        assertEquals(200, cambiar(admin, cancelacion, "Cancelada").statusCode());
        assertEquals(200, cambiar(admin, cancelacion, "Cancelada").statusCode());
        assertEquals(2, stock("CUPOSFINAL"));
    }

    @Test
    void editarTrasladaLaReservaYEliminarDevuelveElCupo() throws Exception {
        String admin = administrador();
        crearProducto(admin, "CAMBIO1", 1);
        crearProducto(admin, "CAMBIO2", 1);
        String ruta = rutaSolicitud(admin, "CAMBIO1");
        assertEquals(0, stock("CAMBIO1"));
        assertEquals(409, enviar("DELETE", "/productos/CAMBIO1", admin, null).statusCode());
        var editada = enviar("PUT", ruta, admin, solicitud("CAMBIO2"));
        assertEquals(200, editada.statusCode(), editada.body());
        assertEquals("CAMBIO2", campo(editada, "codigoProducto"));
        assertEquals(1, stock("CAMBIO1"));
        assertEquals(0, stock("CAMBIO2"));
        assertEquals(204, enviar("DELETE", ruta, admin, null).statusCode());
        assertEquals(404, enviar("GET", ruta, admin, null).statusCode());
        assertEquals(1, stock("CAMBIO2"));
    }

    @Test
    void unaEdicionSinCuposConservaLaReservaAnterior() throws Exception {
        String admin = administrador();
        crearProducto(admin, "CONSERVA1", 1);
        crearProducto(admin, "CONSERVA2", 0);
        String ruta = rutaSolicitud(admin, "CONSERVA1");
        assertEquals(409, enviar("PUT", ruta, admin, solicitud("CONSERVA2")).statusCode());
        assertEquals("CONSERVA1", campo(enviar("GET", ruta, admin, null), "codigoProducto"));
        assertEquals(0, stock("CONSERVA1"));
        assertEquals(0, stock("CONSERVA2"));
    }

    @Test
    void swaggerIncluyeProductosUsuariosYSolicitudes() throws Exception {
        var respuesta = api.perform(request(HttpMethod.GET, "/v3/api-docs")).andReturn().getResponse();
        assertEquals(200, respuesta.getStatus());
        var spec = json.readTree(respuesta.getContentAsString());
        for (String ruta : new String[]{"/api/v1/productos", "/api/v1/usuarios", "/api/v1/solicitudes"}) {
            assertTrue(spec.path("paths").path(ruta).path("get").has("tags"));
            assertTrue(spec.path("paths").path(ruta).path("post").has("description"));
        }
        assertTrue(spec.path("components").path("schemas").has("ProductoDto"));
        Files.writeString(Path.of("target", "openapi-final.json"), respuesta.getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
    }

    private String administrador() throws Exception {
        return campo(ingresar("admin@duoc.cl"), "accessToken");
    }

    private String altaCliente(String correo) throws Exception {
        var respuesta = enviar("POST", "/auth/register", null, Map.of("username", correo, "password", "nutrivida"));
        assertEquals(201, respuesta.statusCode(), respuesta.body());
        assertEquals("Cliente", campo(respuesta, "rol"));
        return campo(respuesta, "accessToken");
    }

    private int stock(String codigo) throws Exception {
        return json.readTree(enviar("GET", "/productos/" + codigo, null, null).body()).get("stock").asInt();
    }

    private void crearProducto(String token, String codigo, int stock) throws Exception {
        assertEquals(201, enviar("POST", "/productos", token, Map.of(
                "codigo", codigo, "nombre", "Consulta de prueba", "grupo", "consultas", "precio", 1000, "stock", stock)).statusCode());
    }

    private Map<String, String> solicitud(String codigo) {
        return Map.of("codigoProducto", codigo, "nombre", "Ana Soto", "correo", "registro@gmail.com",
                "fecha", LocalDate.now().plusDays(2).toString(), "jornada", "Tarde");
    }

    private String rutaSolicitud(String admin, String codigo) throws Exception {
        var creada = enviar("POST", "/solicitudes", admin, solicitud(codigo));
        assertEquals(201, creada.statusCode(), creada.body());
        return "/solicitudes/" + campo(creada, "id");
    }

    private Respuesta cambiar(String token, String ruta, String estado) throws Exception {
        return enviar("PUT", ruta + "/estado", token, Map.of("estado", estado));
    }
}
