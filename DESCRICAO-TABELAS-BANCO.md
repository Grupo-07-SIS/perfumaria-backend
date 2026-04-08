# Descrição das Tabelas do Banco de Dados

## TipoUsuario
Tabela responsável por definir os tipos de usuários do sistema.

- idTipoUsuario (INT): Identificador do tipo de usuário
- funcao (VARCHAR(45)): Função exercida pelo usuário

## Usuario
Armazena os dados dos usuários do sistema.

- idUsuario (INT): Identificador do usuário
- nome (VARCHAR(45)): Nome do usuário
- email (VARCHAR(45)): Email do usuário
- senha (VARCHAR(45)): Senha de acesso
- fkTipoUsuario (INT): Referência ao tipo de usuário
- fkOrganizacao (INT): Organização vinculada
- status (TINYINT): Situação do usuário
- organizacaoId (INT): Identificador da organização

## Organizacao
Representa as organizações cadastradas no sistema.

- idOrganizacao (INT): Identificador da organização
- nome (VARCHAR(45)): Nome da organização
- parametroIdeal (INT): Parâmetro ideal definido

## CodigoRecuperacao
Tabela para controle de recuperação de acesso.

- idCodigoRecuperacao (INT): Identificador
- codigo (INT): Código de recuperação

## Fornecedor
Armazena informações dos fornecedores.

- idFornecedor (INT): Identificador do fornecedor
- fkOrganizacao (INT): Organização associada
- nome (VARCHAR(45)): Nome do fornecedor
- email (VARCHAR(45)): Email do fornecedor

## Endereco
Guarda os endereços associados.

- idEndereco (INT): Identificador do endereço
- rua (VARCHAR(45)): Nome da rua
- cep (VARCHAR(45)): CEP
- numero (VARCHAR(45)): Número
- complemento (VARCHAR(45)): Complemento
- fkFornecedor (INT): Fornecedor relacionado
- fkUsuario (INT): Usuário relacionado
- cidade (VARCHAR(45)): Cidade
- estado (VARCHAR(45)): Estado

## Categoria
Define categorias de produtos.

- idCategoria (INT): Identificador
- nome (VARCHAR(45)): Nome da categoria
- status (TINYINT): Situação da categoria

## Produto
Armazena os produtos disponíveis.

- idProduto (INT): Identificador do produto
- nome (VARCHAR(45)): Nome do produto
- marca (VARCHAR(45)): Marca
- preco (DOUBLE): Preço
- dataCadastro (DATE): Data de cadastro
- fkCategoria (INT): Categoria do produto
- status (TINYINT): Situação
- volume (DOUBLE): Volume do produto
- codigo (VARCHAR(45)): Código do produto
- fkOrganizacao (INT): Organização vinculada

## DescontoPreco
Tabela de descontos aplicados aos produtos.

- idDesconto (INT): Identificador
- fkProduto (INT): Produto associado
- precoMin (DECIMAL): Preço mínimo
- precoMax (DECIMAL): Preço máximo
- precoDesconto (DECIMAL): Valor do desconto
- precoUni (DECIMAL): Preço unitário

## Venda
Registra as vendas realizadas.

- idVenda (INT): Identificador da venda
- fkCliente (INT): Cliente associado
- dataVenda (DATE): Data da venda
- valorTotal (DOUBLE): Valor total
- forma (VARCHAR(45)): Forma de pagamento
- desconto (DOUBLE): Desconto aplicado
- tipo (VARCHAR(45)): Tipo de venda
- dataHora (DATETIME): Data e hora
- valorFinal (DOUBLE): Valor final da venda

## ItensVenda
Relaciona produtos vendidos em cada venda.

- idItensVenda (INT): Identificador
- fkProduto (INT): Produto vendido
- fkVenda (INT): Venda associada
- quantidade (INT): Quantidade vendida
- precoTotal (DOUBLE): Preço total do item

## Cliente
Armazena os dados dos clientes.

- idCliente (INT): Identificador
- nome (VARCHAR(45)): Nome do cliente
- genero (VARCHAR(45)): Gênero
- dataCadastro (DATE): Data de cadastro
- telefone (CHAR(11)): Telefone
- status (TINYINT): Situação do cliente
