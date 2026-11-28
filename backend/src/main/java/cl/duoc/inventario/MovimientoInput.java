package cl.duoc.inventario;
import jakarta.validation.constraints.*;

public record MovimientoInput(
  @NotNull @Positive Long producto_id,
  @NotBlank String tipo,
  @Positive int cantidad
) {
  public MovimientoInput {
    if (tipo == null || (!tipo.equals("entrada") && !tipo.equals("salida")))
      throw new IllegalArgumentException("tipo debe ser entrada o salida");
  }
}
