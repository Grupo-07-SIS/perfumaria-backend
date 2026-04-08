# 🗺️ Mapeamento de Endpoints da API - Perfumaria

---

## 🔐 Autenticação

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `POST` | `/auth/login` | Login do usuário |
| `POST` | `/auth/logout` | Logout do usuário |

---

## 👤 Clientes

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/clientes` | Listar todos os clientes |
| `GET` | `/clientes/{id}` | Buscar cliente por ID |
| `POST` | `/clientes` | Criar novo cliente |
| `PUT` | `/clientes/{id}` | Atualizar cliente |
| `DELETE` | `/clientes/{id}` | Remover cliente |

---

## 👷 Funcionários

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/funcionarios` | Listar todos os funcionários |
| `GET` | `/funcionarios/{id}` | Buscar funcionário por ID |
| `POST` | `/funcionarios` | Criar novo funcionário |
| `PUT` | `/funcionarios/{id}` | Atualizar funcionário |
| `DELETE` | `/funcionarios/{id}` | Remover funcionário |

---

## 🏭 Fornecedores

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/fornecedores` | Listar todos os fornecedores |
| `GET` | `/fornecedores/{id}` | Buscar fornecedor por ID |
| `POST` | `/fornecedores` | Criar novo fornecedor |
| `PUT` | `/fornecedores/{id}` | Atualizar fornecedor |
| `DELETE` | `/fornecedores/{id}` | Remover fornecedor |

---

## 🧴 Produtos

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/produtos` | Listar todos os produtos |
| `GET` | `/produtos/{id}` | Buscar produto por ID |
| `POST` | `/produtos` | Criar novo produto |
| `PUT` | `/produtos/{id}` | Atualizar produto |
| `DELETE` | `/produtos/{id}` | Remover produto |
| `GET` | `/produtos/busca?nome={nome}` | Buscar produtos por nome |
| `GET` | `/produtos/categoria/{categoriaId}` | Filtrar produtos por categoria |

---

## 📂 Categorias

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/categorias` | Listar todas as categorias |
| `GET` | `/categorias/{id}` | Buscar categoria por ID |
| `POST` | `/categorias` | Criar nova categoria |
| `PUT` | `/categorias/{id}` | Atualizar categoria |
| `DELETE` | `/categorias/{id}` | Remover categoria |

---

## 🛒 Carrinho de Compras

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/carrinho` | Obter carrinho do usuário logado |
| `POST` | `/carrinho/itens` | Adicionar item ao carrinho |
| `PUT` | `/carrinho/itens/{itemId}` | Atualizar quantidade do item |
| `DELETE` | `/carrinho/itens/{itemId}` | Remover item do carrinho |
| `DELETE` | `/carrinho` | Limpar carrinho |

---

## 📦 Pedidos

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/pedidos` | Listar pedidos do usuário logado |
| `GET` | `/pedidos/{id}` | Buscar pedido por ID |
| `POST` | `/pedidos` | Criar novo pedido (finalizar compra) |
| `PUT` | `/pedidos/{id}/status` | Atualizar status do pedido |
| `GET` | `/pedidos/todos` | Listar todos os pedidos (admin) |

---

## 💳 Pagamentos

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `POST` | `/pagamentos` | Processar pagamento |
| `GET` | `/pagamentos/{pedidoId}` | Consultar status do pagamento |

---

## 📍 Endereços

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/enderecos` | Listar endereços do usuário |
| `POST` | `/enderecos` | Cadastrar novo endereço |
| `PUT` | `/enderecos/{id}` | Atualizar endereço |
| `DELETE` | `/enderecos/{id}` | Remover endereço |

---

## 📊 Resumo

| Recurso | Quantidade de Endpoints |
|---------|------------------------|
| Autenticação | 2 |
| Clientes | 5 |
| Funcionários | 5 |
| Fornecedores | 5 |
| Produtos | 7 |
| Categorias | 5 |
| Carrinho | 5 |
| Pedidos | 5 |
| Pagamentos | 2 |
| Endereços | 4 |
| **Total** | **45 endpoints** |
