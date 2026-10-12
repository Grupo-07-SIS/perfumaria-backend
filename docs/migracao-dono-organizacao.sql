ALTER TABLE Organizacao ADD COLUMN fkDono UUID NULL;

ALTER TABLE Organizacao ADD CONSTRAINT fk_organizacao_dono
    FOREIGN KEY (fkDono) REFERENCES Usuario (idUsuario) ON DELETE RESTRICT;

UPDATE Organizacao
SET fkDono = (
    SELECT usuario.idUsuario
    FROM Usuario usuario
    JOIN TipoUsuario tipo ON tipo.idTipoUsuario = usuario.fkTipoUsuario
    WHERE usuario.email = 'admin@perfumaria.com'
      AND UPPER(tipo.funcao) = 'ADMIN'
      AND usuario.status = 1
)
WHERE fkDono IS NULL
  AND idOrganizacao = (
    SELECT usuario.fkOrganizacao
    FROM Usuario usuario
    JOIN TipoUsuario tipo ON tipo.idTipoUsuario = usuario.fkTipoUsuario
    WHERE usuario.email = 'admin@perfumaria.com'
      AND UPPER(tipo.funcao) = 'ADMIN'
      AND usuario.status = 1
);

SELECT organizacao.idOrganizacao, organizacao.nome, usuario.email AS dono
FROM Organizacao organizacao
LEFT JOIN Usuario usuario ON usuario.idUsuario = organizacao.fkDono;