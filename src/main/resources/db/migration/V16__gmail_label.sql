-- La etiqueta de Gmail que marca qué conversaciones lee GresK. Sin etiqueta no se lee ningún correo: las cuentas ya conectadas tienen que elegirla.
ALTER TABLE promoter_gmail_tokens ADD COLUMN label_id VARCHAR(100);
ALTER TABLE promoter_gmail_tokens ADD COLUMN label_name VARCHAR(300);
