package cl.duoc.levelup;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegracionTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String token(String correo, String clave) throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"contrasena\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(body).get("token").asText();
    }

    @Test
    void catalogoEsPublico() throws Exception {
        mvc.perform(get("/api/v1/productos")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(14));
        mvc.perform(get("/api/v1/categorias")).andExpect(status().isOk());
    }

    @Test
    void loginIncorrectoDevuelve401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@duoc.cl\",\"contrasena\":\"mala1\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Correo o contraseña incorrectos"));
    }

    @Test
    void sinTokenNoSePuedeCrearProducto() throws Exception {
        mvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenAlteradoEsRechazado() throws Exception {
        String[] partes = token("admin@duoc.cl", "admin123").substring(7).split("\\.");
        char c = partes[1].charAt(10);
        String payload = partes[1].substring(0, 10) + (c == 'a' ? 'b' : 'a') + partes[1].substring(11);
        String alterado = "Bearer " + partes[0] + "." + payload + "." + partes[2];
        mvc.perform(get("/api/v1/usuarios").header("Authorization", alterado)).andExpect(status().isUnauthorized());
    }

    @Test
    void vendedorNoPuedeVerUsuariosPeroSiOrdenes() throws Exception {
        String t = token("vendedor@gmail.com", "vend123");
        mvc.perform(get("/api/v1/usuarios").header("Authorization", t)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/ordenes").header("Authorization", t)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/productos/criticos").header("Authorization", t)).andExpect(status().isOk());
    }

    @Test
    void adminHaceCrudCompletoDeProducto() throws Exception {
        String t = token("admin@duoc.cl", "admin123");
        String nuevo = """
                {"codigo":"TS999","nombre":"Producto test","precio":1000,"stock":5,"stockCritico":1,"categoria":"Mouse"}""";
        mvc.perform(post("/api/v1/productos").header("Authorization", t).contentType(MediaType.APPLICATION_JSON).content(nuevo))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.codigo").value("TS999"));
        mvc.perform(put("/api/v1/productos/TS999").header("Authorization", t).contentType(MediaType.APPLICATION_JSON)
                        .content(nuevo.replace("1000", "1500")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.precio").value(1500));
        mvc.perform(delete("/api/v1/productos/TS999").header("Authorization", t)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/productos/TS999")).andExpect(status().isNotFound());
    }

    @Test
    void checkoutCalculaPrecioEnServidorYDescuentaStock() throws Exception {
        String orden = """
                {"cliente":{"nombre":"Ana","apellidos":"Test","correo":"ana@gmail.com"},
                 "direccion":{"calle":"Calle 1","region":"Región de Ñuble","comuna":"Chillán"},
                 "items":[{"codigo":"MS001","cantidad":2}],"simularRechazo":false}""";
        String body = mvc.perform(post("/api/v1/ordenes").contentType(MediaType.APPLICATION_JSON).content(orden))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("Pagada"))
                .andExpect(jsonPath("$.total").value(99980))
                .andReturn().getResponse().getContentAsString();
        JsonNode r = json.readTree(body);
        mvc.perform(get("/api/v1/productos/MS001")).andExpect(jsonPath("$.stock").value(28));
        mvc.perform(post("/api/v1/ordenes").contentType(MediaType.APPLICATION_JSON)
                        .content(orden.replace("\"cantidad\":2", "\"cantidad\":999")))
                .andExpect(jsonPath("$.estado").value("Rechazada"));
        mvc.perform(get("/api/v1/productos/MS001")).andExpect(jsonPath("$.stock").value(28));
        String cliente = token("cliente@gmail.com", "cli123");
        mvc.perform(get("/api/v1/ordenes/" + r.get("numero").asText()).header("Authorization", cliente))
                .andExpect(status().isForbidden());
    }

    @Test
    void registroSiempreCreaCliente() throws Exception {
        String req = """
                {"run":"111111111","nombre":"Nuevo","apellidos":"Usuario","correo":"nuevo@gmail.com","contrasena":"abcd",
                 "tipoUsuario":"Administrador","region":"Región de Ñuble","comuna":"Chillán","direccion":"Calle 2"}""";
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(req))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.tipoUsuario").value("Cliente"))
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void renovarTokenDevuelveUnoNuevoYSinTokenEs401() throws Exception {
        mvc.perform(post("/api/v1/auth/renovar")).andExpect(status().isUnauthorized());
        String t = token("cliente@gmail.com", "cli123");
        mvc.perform(post("/api/v1/auth/renovar").header("Authorization", t))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.usuario.correo").value("cliente@gmail.com"));
    }
}
