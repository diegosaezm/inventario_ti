
package cl.duoc.inventario;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InventarioControllerTest {

  // Simulamos el servicio sin llamar a Supabase.
  static class GatewayFalso extends SupabaseGateway {

    String tokenRecibido;

    GatewayFalso() {
      super(new ObjectMapper(), "http://localhost", "clave-prueba");
    }

    @Override
    public JsonNode productos(String token) {
      tokenRecibido = token;
      return new ObjectMapper().createArrayNode();
    }
  }

  @Test
  void healthFunciona() throws Exception {
    var gateway = new GatewayFalso();
    var mvc = MockMvcBuilders
            .standaloneSetup(new InventarioController(gateway))
            .build();

    mvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(content().string("OK - inventario-api"));
  }

  @Test
  void getDelegaAlServicio() throws Exception {
    var gateway = new GatewayFalso();
    var mvc = MockMvcBuilders
            .standaloneSetup(new InventarioController(gateway))
            .build();

    mvc.perform(get("/api/productos")
                    .header("Authorization", "Bearer ejemplo-token-valido"))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));

    assertEquals(
            "Bearer ejemplo-token-valido",
            gateway.tokenRecibido
    );
  }

  @Test
  void movimientoNoAceptaTipoInvalido() {
    assertThrows(
            IllegalArgumentException.class,
            () -> new MovimientoInput(1L, "otro", 5)
    );
  }
}
