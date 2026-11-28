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
    void rotaElTokenDeRenovacionYLoRevocaAlSalir() throws Exception {
        var anterior = Map.of("refreshToken", campo(ingresar("cliente@gmail.com"), "refreshToken"));
        var renovada = enviar("POST", "/auth/refresh", null, anterior);
        assertEquals(200, renovada.statusCode());
        assertEquals(401, enviar("POST", "/auth/refresh", null, anterior).statusCode());
        var actual = Map.of("refreshToken", campo(renovada, "refreshToken"));
        assertEquals(204, enviar("POST", "/auth/logout", null, actual).statusCode());
        assertEquals(401, enviar("POST", "/auth/refresh", null, actual).statusCode());
    }
}
