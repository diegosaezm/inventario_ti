package cl.duoc.inventario;

import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SupabaseGateway {
  private final HttpClient client = HttpClient.newHttpClient();
  private final ObjectMapper mapper;
  private final String url;
  private final String key;
  public SupabaseGateway(ObjectMapper mapper, @Value("${supabase.url}") String url,
                         @Value("${supabase.key}") String key) {
    this.mapper = mapper;
    this.url = url.replaceAll("/+$", "");
    this.key = key;
  }
  public JsonNode request(String verb, String path, String bearer, Object body, boolean representation) {
    if (url.isBlank() || key.isBlank()) throw new ResponseStatusException(
      HttpStatusCode.valueOf(503), "Configura SUPABASE_URL y SUPABASE_PUBLISHABLE_KEY");
    if (bearer == null || !bearer.startsWith("Bearer ") || bearer.length() < 20)
      throw new ResponseStatusException(HttpStatusCode.valueOf(401), "Falta token Bearer");
    // No aceptamos roles en cabeceras ni claves privilegiadas: Supabase verifica el JWT y aplica RLS.
    try {
      String json = body == null ? "" : mapper.writeValueAsString(body);
      HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url + path))
        .header("apikey", key)
        .header("Authorization", bearer)
        .header("Accept", "application/json")
        .header("Content-Type", "application/json")
        .header("Prefer", representation ? "return=representation" : "return=minimal");
      HttpRequest.BodyPublisher publisher = body == null ? HttpRequest.BodyPublishers.noBody()
        : HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8);
      HttpResponse<String> result = client.send(builder.method(verb, publisher).build(),
        HttpResponse.BodyHandlers.ofString());
      int status = result.statusCode();
      if (status >= 400) {
        // Devolvemos el error de PostgREST sin ocultar que proviene del servidor.
        throw new ResponseStatusException(HttpStatusCode.valueOf(status), result.body());
      }
      if (result.body() == null || result.body().isBlank()) return mapper.createArrayNode();
      return mapper.readTree(result.body());
    } catch (ResponseStatusException e) { throw e; }
      catch (Exception e) { throw new ResponseStatusException(HttpStatusCode.valueOf(502), "Error comunicando con Supabase", e); }
  }
  public JsonNode productos(String jwt) { return request("GET", "/rest/v1/productos?select=*&order=id.asc", jwt, null, false); }
  public JsonNode movimientos(String jwt) { return request("GET", "/rest/v1/movimientos?select=*&order=created_at.desc", jwt, null, false); }
  public JsonNode crear(String jwt, ProductoInput p) { return first(request("POST", "/rest/v1/productos", jwt, productoJson(p), true)); }
  public JsonNode editar(String jwt, long id, ProductoInput p) { return first(request("PATCH", "/rest/v1/productos?id=eq."+id, jwt, productoJson(p), true)); }
  public void eliminar(String jwt, long id) { request("DELETE", "/rest/v1/productos?id=eq."+id, jwt, null, false); }
  public void movimiento(String jwt, MovimientoInput m) {
    request("POST", "/rest/v1/rpc/registrar_movimiento", jwt, m, false);
  }
  private ObjectNode productoJson(ProductoInput p) {
    ObjectNode node = mapper.createObjectNode();
    node.put("nombre", p.nombre()); node.put("categoria", p.categoria());
    node.put("stock", p.stock()); node.put("stock_minimo", p.stockMinimo());
    return node;
  }
  private JsonNode first(JsonNode result) {
    if (!result.isArray() || result.isEmpty())
      throw new ResponseStatusException(HttpStatusCode.valueOf(404), "Producto no encontrado o no autorizado");
    return result.get(0);
  }
}
