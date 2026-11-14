# Senhas, contatos unicos e erros

## Regras

- Cadastro de funcionario e troca de senha: minimo de 6 caracteres, sem combinacao obrigatoria de tipos de caractere; maximo de 72 bytes UTF-8 por compatibilidade com BCrypt.
- Login continua aceitando senhas legadas. Nao registrar senhas em logs nem devolver hashes nas respostas.
- Emails sao normalizados com trim/lowercase; comparacoes de duplicidade ignoram caixa. Telefones nacionais usam DDD e 10 ou 11 digitos, sem mascara.
- A unicidade e por tabela, mantendo o contrato existente: clientes (email/telefone), fornecedores (email/telefone/CNPJ), usuarios (email). Nao ha telefone no modelo de usuario.
- Contatos opcionais de fornecedor vazios viram NULL. Na edicao de funcionario, omitir a senha para mante-la; senha explicitamente vazia e invalida.
- Nao ha integracao ou dependencia Twilio nos repositorios verificados. Credenciais e webhooks eventualmente configurados fora deles devem ser revogados/removidos no provedor e na hospedagem.

## Erros de conta e cadastro

Os endpoints de auth, clientes, fornecedores e funcionarios retornam erros de validacao com HTTP 400 e `fields` (campo -> mensagem); duplicidade com HTTP 409; acesso anonimo com 401; falta de permissao com 403. Falhas inesperadas retornam 500 com mensagem generica, sem SQL ou stack trace na resposta.

O frontend preserva erros por campo nos repositories de pessoas e destaca email/telefone duplicados. Conflitos de banco concorrentes podem retornar uma mensagem geral de conflito, sem atribuir incorretamente o erro a um campo. Falhas de conexao e servidor conservam o formulario para nova tentativa.

## Banco MySQL existente

Os schemas de criacao MySQL/H2 e o mapeamento JPA incluem `uq_fornecedor_telefone`. Isso NAO migra um banco existente. Fazer backup e interromper gravacoes antes de migrar; validar primeiro em uma copia descartavel. Este procedimento nao foi executado no banco real.

1. Auditar duplicatas normalizadas. Todas as consultas devem retornar zero linhas. Resolver cada duplicata manualmente, sem excluir clientes ou historico automaticamente.

```sql
SELECT LOWER(TRIM(email)) contato, COUNT(*) quantidade FROM Cliente
GROUP BY LOWER(TRIM(email)) HAVING COUNT(*) > 1;
SELECT LOWER(TRIM(email)) contato, COUNT(*) quantidade FROM Usuario
GROUP BY LOWER(TRIM(email)) HAVING COUNT(*) > 1;
SELECT LOWER(TRIM(email)) contato, COUNT(*) quantidade FROM Fornecedor
WHERE NULLIF(TRIM(email), '') IS NOT NULL
GROUP BY LOWER(TRIM(email)) HAVING COUNT(*) > 1;
SELECT REGEXP_REPLACE(telefone, '[[:space:]().-]', '') contato, COUNT(*) quantidade FROM Cliente
WHERE NULLIF(TRIM(telefone), '') IS NOT NULL
GROUP BY REGEXP_REPLACE(telefone, '[[:space:]().-]', '') HAVING COUNT(*) > 1;
SELECT REGEXP_REPLACE(numero, '[[:space:]().-]', '') contato, COUNT(*) quantidade FROM Fornecedor
WHERE NULLIF(TRIM(numero), '') IS NOT NULL
GROUP BY REGEXP_REPLACE(numero, '[[:space:]().-]', '') HAVING COUNT(*) > 1;
```

2. Depois de resolver conflitos e formatos invalidos, normalizar os dados e criar a restricao. DDL MySQL faz commit implicito; nao depender de rollback para desfazer o indice. Executar o ALTER somente se o indice equivalente ainda nao existir (`SHOW INDEX FROM Fornecedor`).

```sql
UPDATE Cliente SET email = LOWER(TRIM(email)),
  telefone = NULLIF(REGEXP_REPLACE(telefone, '[[:space:]().-]', ''), '');
UPDATE Usuario SET email = LOWER(TRIM(email));
UPDATE Fornecedor SET email = NULLIF(LOWER(TRIM(email)), ''),
  numero = NULLIF(REGEXP_REPLACE(numero, '[[:space:]().-]', ''), '');
ALTER TABLE Fornecedor ADD CONSTRAINT uq_fornecedor_telefone UNIQUE (numero);
```

3. Confirmar que os indices unicos existentes de email/telefone de Cliente e email de Usuario/Fornecedor estao presentes. A collation dos emails deve ser case-insensitive ou os dados devem permanecer canonicos em todos os escritores. Repetir as consultas de auditoria e testar criacao/edicao com contato repetido (409), senha fraca (400) e dados validos.

Senhas legadas nao devem ser regravadas ou invalidadas automaticamente. A nova politica e aplicada quando uma senha e criada ou alterada.