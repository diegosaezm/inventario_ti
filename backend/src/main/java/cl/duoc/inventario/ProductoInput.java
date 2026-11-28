package cl.duoc.inventario;
import jakarta.validation.constraints.*;

public record ProductoInput(
  @NotBlank String nombre,
  @NotBlank String categoria,
  @Min(0) int stock,
  @Min(0) int stockMinimo
) {}
