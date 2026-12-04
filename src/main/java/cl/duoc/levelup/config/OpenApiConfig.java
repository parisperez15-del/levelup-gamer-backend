package cl.duoc.levelup.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI levelUpOpenApi() {
        final String esquema = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("Level-Up Gamer · API REST")
                        .version("3.0.0")
                        .description("""
                                API de la tienda online Level-Up Gamer (EP3 · Desarrollo Fullstack II, Duoc UC).

                                **Cómo probar endpoints protegidos:**
                                1. Ejecuta `POST /api/v1/auth/login` con `admin@duoc.cl` / `admin123`.
                                2. Copia el `token` de la respuesta.
                                3. Pulsa **Authorize** (arriba a la derecha) y pégalo.

                                **Roles:** Administrador (todo), Vendedor (ver productos críticos y órdenes), Cliente (comprar y ver sus órdenes).""")
                        .contact(new Contact().name("Paris Pérez").email("parisperez15@gmail.com")))
                .addSecurityItem(new SecurityRequirement().addList(esquema))
                .components(new Components().addSecuritySchemes(esquema,
                        new SecurityScheme().name(esquema).type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
