package cl.duoc.inventario;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class InventarioController {
  private final SupabaseGateway gateway;
  public InventarioController(SupabaseGateway gateway) { this.gateway = gateway; }
  @GetMapping("/health") public String health() { return "OK - inventario-api"; }
  @GetMapping("/productos") public JsonNode listar(@RequestHeader("Authorization") String jwt) { return gateway.productos(jwt); }
  @PostMapping("/productos") public JsonNode crear(@RequestHeader("Authorization") String jwt,
    @Valid @RequestBody ProductoInput p) { return gateway.crear(jwt, p); }
  @PatchMapping("/productos/{id}") public JsonNode editar(@RequestHeader("Authorization") String jwt,
    @PathVariable @Positive long id, @Valid @RequestBody ProductoInput p) { return gateway.editar(jwt, id, p); }
  @DeleteMapping("/productos/{id}") public ResponseEntity<Void> eliminar(@RequestHeader("Authorization") String jwt,
    @PathVariable @Positive long id) { gateway.eliminar(jwt, id); return ResponseEntity.noContent().build(); }
  @GetMapping("/movimientos") public JsonNode movimientos(@RequestHeader("Authorization") String jwt) { return gateway.movimientos(jwt); }
  @PostMapping("/movimientos") public ResponseEntity<Void> movimiento(@RequestHeader("Authorization") String jwt,
    @Valid @RequestBody MovimientoInput input) { gateway.movimiento(jwt, input); return ResponseEntity.noContent().build(); }
}
