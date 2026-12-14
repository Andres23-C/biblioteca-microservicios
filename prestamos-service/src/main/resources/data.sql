-- Datos de demostración: solo se insertan si la tabla está vacía (no se duplican al reiniciar).
-- lector_id y libro_id apuntan a los datos iniciales de usuarios-service y catalogo-service.
INSERT INTO prestamos (lector_id, libro_id, fecha_salida, fecha_limite, fecha_devolucion)
SELECT * FROM (VALUES
  (1, 1, CURRENT_DATE - 25, CURRENT_DATE - 10, NULL::date),
  (2, 3, CURRENT_DATE - 3,  CURRENT_DATE + 12, NULL::date),
  (3, 2, CURRENT_DATE - 20, CURRENT_DATE - 6,  CURRENT_DATE - 8)
) AS v(lector_id, libro_id, fecha_salida, fecha_limite, fecha_devolucion)
WHERE NOT EXISTS (SELECT 1 FROM prestamos);
