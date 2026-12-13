-- Datos iniciales (se puede ejecutar varias veces sin duplicar)
INSERT INTO lectores (nombre, documento, email, tipo) VALUES
  ('Laura Gómez', '1001', 'laura@uni.edu', 'ESTUDIANTE'),
  ('Carlos Ruiz', '1002', 'carlos@uni.edu', 'PROFESOR'),
  ('Marta Díaz',  '1003', 'marta@uni.edu', 'ESTUDIANTE')
ON CONFLICT DO NOTHING;
