-- Ejecutar UNA sola vez desde Supabase SQL Editor con rol postgres.
-- No permitir escrituras directas a movimientos: solo vía RPC transaccional.
-- Si hay registros anteriores que incumplan estas reglas, corregirlos primero.
ALTER TABLE public.productos
  DROP CONSTRAINT IF EXISTS productos_stock_no_negativo;
ALTER TABLE public.productos
  ADD CONSTRAINT productos_stock_no_negativo CHECK (stock >= 0 AND stock_minimo >= 0);
ALTER TABLE public.movimientos
  DROP CONSTRAINT IF EXISTS movimientos_cantidad_positiva;
ALTER TABLE public.movimientos
  ADD CONSTRAINT movimientos_cantidad_positiva CHECK (cantidad > 0);
ALTER TABLE public.movimientos
  DROP CONSTRAINT IF EXISTS movimientos_tipo_valido;
ALTER TABLE public.movimientos
  ADD CONSTRAINT movimientos_tipo_valido CHECK (tipo IN ('entrada', 'salida'));

ALTER TABLE public.movimientos ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS "usuarios autenticados ven movimientos" ON public.movimientos;
CREATE POLICY "usuarios autenticados ven movimientos"
ON public.movimientos FOR SELECT TO authenticated USING (true);

REVOKE INSERT, UPDATE, DELETE ON public.movimientos FROM anon, authenticated;
-- Definimos una función RPC expuesta que usa auth.uid() y una transacción implícita.
CREATE OR REPLACE FUNCTION public.registrar_movimiento(
  producto_id bigint, tipo text, cantidad integer
) RETURNS void
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = ''
AS $$
DECLARE
  v_stock integer;
  v_usuario uuid := auth.uid();
BEGIN
  IF v_usuario IS NULL OR NOT EXISTS (
    SELECT 1 FROM public.perfiles p WHERE p.id = v_usuario
      AND p.rol IN ('administrador', 'operador')
  ) THEN RAISE EXCEPTION 'Usuario no autorizado'; END IF;
  IF cantidad IS NULL OR cantidad <= 0 THEN RAISE EXCEPTION 'Cantidad invalida'; END IF;
  IF tipo IS NULL OR tipo NOT IN ('entrada', 'salida') THEN RAISE EXCEPTION 'Tipo invalido'; END IF;
  SELECT p.stock INTO v_stock FROM public.productos p WHERE p.id = producto_id FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Producto no existe'; END IF;
  IF tipo = 'salida' AND v_stock < cantidad THEN RAISE EXCEPTION 'Stock insuficiente'; END IF;
  IF tipo = 'entrada' AND v_stock::bigint + cantidad::bigint > 2147483647
  THEN RAISE EXCEPTION 'Stock supera limite'; END IF;
  UPDATE public.productos SET stock = CASE WHEN tipo = 'entrada'
    THEN v_stock + cantidad ELSE v_stock - cantidad END WHERE id = producto_id;
  INSERT INTO public.movimientos(producto_id, usuario_id, tipo, cantidad)
    VALUES (producto_id, v_usuario, tipo, cantidad);
END;
$$;
REVOKE ALL ON FUNCTION public.registrar_movimiento(bigint,text,integer) FROM PUBLIC, anon;
GRANT EXECUTE ON FUNCTION public.registrar_movimiento(bigint,text,integer) TO authenticated;
-- Nota: cuando un producto tiene movimientos, FK NO ACTION impide borrado físico.
-- Para mantener trazabilidad se recomienda implementar una columna 'activo' y borrado lógico.
