-- Datos iniciales (se puede ejecutar varias veces sin duplicar)
INSERT INTO categorias (nombre) VALUES ('Novela'), ('Tecnología'), ('Ciencia')
ON CONFLICT DO NOTHING;

INSERT INTO libros (titulo, autor, categoria_id)
SELECT 'Cien años de soledad', 'Gabriel García Márquez', id FROM categorias WHERE nombre = 'Novela'
ON CONFLICT DO NOTHING;
INSERT INTO ejemplares (codigo, estado, libro_id)
SELECT 'L001-1', 'DISPONIBLE', id FROM libros WHERE titulo = 'Cien años de soledad'
ON CONFLICT DO NOTHING;
INSERT INTO ejemplares (codigo, estado, libro_id)
SELECT 'L001-2', 'DISPONIBLE', id FROM libros WHERE titulo = 'Cien años de soledad'
ON CONFLICT DO NOTHING;
INSERT INTO libros (titulo, autor, categoria_id)
SELECT 'La vorágine', 'José Eustasio Rivera', id FROM categorias WHERE nombre = 'Novela'
ON CONFLICT DO NOTHING;
INSERT INTO ejemplares (codigo, estado, libro_id)
SELECT 'L002-1', 'DISPONIBLE', id FROM libros WHERE titulo = 'La vorágine'
ON CONFLICT DO NOTHING;
INSERT INTO ejemplares (codigo, estado, libro_id)
SELECT 'L002-2', 'DISPONIBLE', id FROM libros WHERE titulo = 'La vorágine'
ON CONFLICT DO NOTHING;
INSERT INTO libros (titulo, autor, categoria_id)
SELECT 'Código limpio', 'Robert C. Martin', id FROM categorias WHERE nombre = 'Tecnología'
ON CONFLICT DO NOTHING;
INSERT INTO ejemplares (codigo, estado, libro_id)
SELECT 'L003-1', 'DISPONIBLE', id FROM libros WHERE titulo = 'Código limpio'
ON CONFLICT DO NOTHING;
INSERT INTO ejemplares (codigo, estado, libro_id)
SELECT 'L003-2', 'DISPONIBLE', id FROM libros WHERE titulo = 'Código limpio'
ON CONFLICT DO NOTHING;
INSERT INTO libros (titulo, autor, categoria_id)
SELECT 'Breve historia del tiempo', 'Stephen Hawking', id FROM categorias WHERE nombre = 'Ciencia'
ON CONFLICT DO NOTHING;
INSERT INTO ejemplares (codigo, estado, libro_id)
SELECT 'L004-1', 'DISPONIBLE', id FROM libros WHERE titulo = 'Breve historia del tiempo'
ON CONFLICT DO NOTHING;
INSERT INTO ejemplares (codigo, estado, libro_id)
SELECT 'L004-2', 'DISPONIBLE', id FROM libros WHERE titulo = 'Breve historia del tiempo'
ON CONFLICT DO NOTHING;
