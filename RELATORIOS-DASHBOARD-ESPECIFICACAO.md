# Especificação da Dashboard e Relatórios

## Integrantes
- Beatriz Carvalho
- Giovanne Pagano
- João Vitor Carlos
- Lorenzo Meni
- Thiago Prates

## 1. Objetivo
Este documento tem como objetivo definir os indicadores de desempenho (KPIs), métricas analíticas, visualizações gráficas e relatórios operacionais do sistema, com base na modelagem de dados existente. A finalidade é fornecer suporte à tomada de decisão, monitoramento do desempenho comercial e controle operacional, evitando o uso de métricas de vaidade e priorizando indicadores acionáveis.

## 2. Indicadores-Chave de Desempenho (KPIs)

### 2.1 Vendas no Período
Definição: Quantidade total de vendas realizadas em um determinado intervalo de tempo.

Cálculo: Contagem do número de registros de vendas.

Filtros disponíveis: diário, últimos 7 dias, últimos 30 dias e semestre.

Observação: Considera-se como venda cada pedido registrado no sistema.

### 2.2 Faturamento no Período
Definição: Valor total gerado pelas vendas em um período específico.

Cálculo: Soma dos valores totais das vendas.

Comparativo: Deve apresentar variação em relação ao período anterior equivalente.

Objetivo: Avaliar crescimento ou retração da receita.

### 2.3 Ticket Médio
Definição: Valor médio gasto por venda realizada.

Cálculo: Faturamento total dividido pela quantidade de vendas.

Objetivo: Identificar o comportamento de consumo dos clientes.

### 2.4 Estoque Crítico
Definição: Quantidade de produtos cujo estoque está abaixo de um limite mínimo definido.

Critério: Quantidade atual menor ou igual ao estoque mínimo.

Objetivo: Prevenir rupturas de estoque e apoiar decisões de reposição.

### 2.5 KPIs de Pedidos (Tela de Pedidos Online)
#### Pedidos Pendentes
Quantidade de pedidos ainda não processados.

#### Pedidos Enviados
Quantidade de pedidos já concluídos e enviados.

#### Total de Pedidos
Quantidade total de pedidos no sistema.

#### Taxa de Conversão de Pedidos
Relação entre pedidos enviados e total de pedidos.

## 3. Métricas Analíticas Adicionais

### 3.1 Margem de Lucro
Definição: Diferença entre receita obtida e custo dos produtos vendidos.

Objetivo: Avaliar a rentabilidade das operações.

### 3.2 Giro de Estoque
Definição: Relação entre produtos vendidos e estoque disponível.

Objetivo: Identificar produtos com alta ou baixa rotatividade.

### 3.3 Clientes Ativos
Definição: Número de clientes que realizaram compras no período.

Objetivo: Medir engajamento e recorrência de clientes.

### 3.4 Produtos Parados
Definição: Produtos que não registraram vendas em um determinado período.

Objetivo: Identificar estoque obsoleto ou de baixa demanda.

### 3.5 Receita por Marca
Definição: Faturamento agrupado por marca de produto.

Objetivo: Identificar marcas mais lucrativas.

### 3.6 Distribuição por Categoria
Definição: Participação de cada categoria no total de vendas.

Objetivo: Analisar o desempenho por segmento de produto.

## 4. Visualizações Gráficas

### 4.1 Faturamento no Período
Tipo: Gráfico de linha

Descrição: Apresenta a evolução do faturamento ao longo do tempo.

### 4.2 Quantidade de Vendas
Tipo: Gráfico de linha

Descrição: Exibe o volume de vendas realizadas no período.

### 4.3 Volume de Produtos Vendidos
Tipo: Gráfico de pizza ou barras

Descrição: Distribuição das vendas por volume (ex.: 2ml, 5ml, 10ml).

### 4.4 Top 5 Produtos Mais Vendidos
Tipo: Ranking (barra horizontal)

Descrição: Lista dos produtos com maior volume de vendas.

### 4.5 Distribuição por Categoria
Tipo: Gráfico de pizza ou barras

Descrição: Representação percentual das vendas por categoria.

### 4.6 Receita por Marca
Tipo: Gráfico de barras

Descrição: Comparação de faturamento entre marcas.

### 4.7 Evolução de Clientes
Tipo: Gráfico de linha

Descrição: Crescimento da base de clientes ao longo do tempo.

## 5. Relatórios Operacionais

### 5.1 Relatório de Vendas
- Período analisado
- Quantidade de vendas
- Faturamento total
- Ticket médio
- Produtos mais vendidos

### 5.2 Relatório de Estoque
- Produtos em estoque crítico
- Produtos sem movimentação
- Quantidade total em estoque

### 5.3 Relatório de Clientes
- Número de novos clientes
- Clientes ativos no período
- Frequência de compras

### 5.4 Relatório Financeiro
- Receita total
- Custo total
- Margem de lucro

## 6. Considerações sobre a Modelagem de Dados
Para viabilizar corretamente as métricas propostas, são necessários alguns ajustes na modelagem atual:

- Inclusão de um campo de status da venda, permitindo identificar pedidos pendentes, enviados ou cancelados.
- Criação de uma tabela intermediária para representar múltiplos produtos por venda.
- Inclusão de um campo de estoque mínimo para controle adequado de estoque crítico.
- Inclusão de atributo para representar o volume dos produtos.

Essas melhorias são essenciais para garantir a precisão das análises e a escalabilidade do sistema.

## 7. Métricas do Funil de Vendas
O funil de vendas tem como objetivo representar as etapas do processo comercial, permitindo analisar o desempenho desde a geração de pedidos até a conversão em vendas concluídas. As métricas associadas ao funil possibilitam identificar gargalos, perdas de oportunidade e eficiência operacional.

### 7.1 Pedidos (Entrada do Funil)
Definição: Representa o volume total de pedidos registrados no sistema em determinado período, independentemente de sua conclusão.

Cálculo: Contagem total de registros de pedidos.

Objetivo: Medir a demanda gerada e o fluxo inicial do funil de vendas.

Essa métrica indica o nível de atividade comercial e serve como base para as demais análises do funil.

### 7.2 Ganhos (Saída do Funil)
Definição: Corresponde à quantidade de pedidos que foram efetivamente concluídos, ou seja, aqueles que resultaram em vendas finalizadas.

Cálculo: Contagem de pedidos com status de concluído ou enviado.

Objetivo: Avaliar o volume de vendas efetivamente realizadas.

Essa métrica representa o resultado final do funil, sendo diretamente relacionada à geração de receita.

### 7.3 Taxa de Conversão
Definição: Indica a eficiência do processo de vendas ao medir a proporção de pedidos que se converteram em vendas concluídas.

Cálculo:

Taxa de Conversão = (Quantidade de ganhos / Quantidade de pedidos) x 100

Objetivo: Identificar a eficácia do funil de vendas e possíveis pontos de melhoria no processo.

Uma taxa de conversão baixa pode indicar problemas como falhas no atendimento, indisponibilidade de produtos ou ineficiência na gestão dos pedidos.

### 7.4 Análise Integrada do Funil
A análise conjunta dessas métricas permite compreender o desempenho do processo comercial de forma estruturada:

- Um alto volume de pedidos com baixa conversão pode indicar gargalos operacionais ou problemas no fechamento das vendas.
- Um baixo volume de pedidos pode sinalizar necessidade de ações para aumento da demanda.
- A relação entre pedidos e ganhos permite identificar a eficiência da operação e orientar melhorias contínuas.

## 8. Conclusão
A implementação dos indicadores, gráficos e relatórios descritos neste documento permitirá uma visão abrangente e estratégica do negócio, apoiando decisões baseadas em dados concretos. A priorização de métricas operacionais e financeiras garante maior eficiência na gestão e evita análises superficiais ou pouco relevantes.
