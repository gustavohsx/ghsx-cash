# GHSX Cash - Design do Produto

Data: 2026-07-29

## Objetivo

Construir um app web responsivo/PWA para centralizar a gestao financeira pessoal. O app deve permitir controlar entradas, saidas, contas, cartoes de credito, investimentos, orcamento mensal, importacao de arquivos e dinheiro de pessoas gerenciadas pelo usuario.

A pergunta central do produto e: "qual e minha situacao financeira real agora e nos proximos meses?"

## Decisoes Aprovadas

- Plataforma inicial: web responsivo/PWA.
- Stack: Angular 21, Spring Boot e Postgres.
- Arquitetura: monolito modular.
- Dados: aplicacao online privada, preparada para evoluir para SaaS no futuro sem implementar SaaS agora.
- Lancamentos: manuais com importacao CSV/OFX no MVP.
- Organizacao financeira: pessoas gerenciadas e contas financeiras desde o inicio.
- Investimentos: controle por movimentacoes, com cotacoes/valores atuais manuais.
- Cartao de credito: simulacao de decisao completa, considerando limite, faturas futuras, orcamento, receitas/despesas previstas, metas e alertas.
- Autenticacao: e-mail/senha com 2FA opcional.

## Fora do MVP

- Open Finance e integracoes bancarias automaticas.
- Cotacoes automaticas de investimentos.
- SaaS completo com multi-tenant real, billing e assinatura.
- Colaboracao entre usuarios com permissoes complexas.
- Aplicativo Android nativo.

## Arquitetura

### Frontend

O frontend sera uma aplicacao Angular 21 responsiva e instalavel como PWA. A interface deve ser utilitaria, densa o suficiente para uso financeiro recorrente e adequada para desktop e celular.

Modulos principais:

- Dashboard
- Transacoes
- Cartoes
- Orcamento
- Investimentos
- Importacao
- Relatorios
- Configuracoes

O Angular deve ser responsavel por exibicao, filtros, formularios e experiencia interativa. Regras financeiras criticas devem ficar no backend.

### Backend

O backend sera um monolito modular em Spring Boot, com API REST versionada. O Spring Boot sera a fonte da verdade para calculos financeiros, deduplicacao, geracao de faturas, recorrencias, orcamentos e projecoes.

Modulos internos:

- Autenticacao e seguranca
- Pessoas
- Contas
- Transacoes
- Cartoes
- Orcamento
- Investimentos
- Importacao
- Projecoes
- Relatorios

### Banco de Dados

O banco sera Postgres, com migracoes versionadas por Flyway ou Liquibase. As tabelas devem incluir `user_id` desde o inicio. A evolucao futura para SaaS pode adicionar `workspace_id` ou `tenant_id`, sem exigir essa complexidade no MVP.

Valores monetarios devem usar tipos decimais. O sistema nao deve usar `float` para dinheiro.

## Modulos do MVP

### Autenticacao e Seguranca

O app tera login por e-mail/senha, recuperacao de senha, sessao segura e 2FA opcional. No MVP, o sistema tera um usuario principal por conta, sem compartilhamento entre usuarios.

### Pessoas Gerenciadas

O usuario podera cadastrar pessoas como "Eu", familiares ou terceiros. Cada pessoa podera ter contas, cartoes, transacoes, orcamentos e investimentos. O app deve permitir visao individual e consolidada.

### Contas Financeiras

Contas representam carteira, conta corrente, poupanca, corretora e outros locais onde ha dinheiro. Cada conta pertence a uma pessoa e possui saldo inicial, moeda, instituicao opcional e status ativo/inativo.

### Transacoes

Transacoes representam receitas, despesas e transferencias. Toda transacao pertence a uma pessoa e a uma conta. Transferencias devem movimentar duas contas sem criar receita ou despesa artificial.

Transacoes podem ser previstas, realizadas ou recorrentes. Categorias comecam simples no MVP e podem evoluir para hierarquia depois.

### Cartoes de Credito

O usuario podera cadastrar cartoes com limite, dia de fechamento e dia de vencimento. Compras podem ser a vista ou parceladas. O app deve calcular as parcelas e alocar cada uma na fatura correta.

Compra no cartao nao altera saldo de conta no momento da compra. O saldo da conta muda apenas quando a fatura e paga.

### Orcamento

O orcamento sera mensal, por pessoa e categoria. O app deve comparar receitas previstas, despesas fixas, parcelas futuras, gastos realizados e metas por categoria.

Alertas esperados:

- Categoria estourada
- Fatura critica
- Saldo mensal negativo
- Compra nao recomendada

### Investimentos

Investimentos serao controlados por ativos e movimentacoes. Movimentacoes incluem compra, venda, aporte, resgate, dividendos/rendimentos e taxas. A posicao deve ser calculada a partir do historico de movimentacoes.

O valor atual do ativo sera informado manualmente no MVP.

### Importacao CSV/OFX

O app permitira upload de CSV e OFX. Para CSV, o usuario podera mapear colunas como data, descricao, valor, conta e categoria. Antes de confirmar, o app deve mostrar uma tela de revisao.

A importacao deve criar lotes auditaveis. A prevencao basica de duplicidade deve considerar conta, data, valor, descricao normalizada e proximidade temporal.

### Motor de Projecao

O motor de projecao deve responder se uma compra cabe no orcamento. Ele deve considerar:

- Valor total
- Numero de parcelas
- Faturas afetadas
- Limite do cartao
- Dia de fechamento e vencimento
- Receitas previstas
- Despesas fixas
- Parcelas ja existentes
- Orcamento por categoria
- Metas e reservas cadastradas
- Meses criticos

A simulacao deve poder ser descartada ou salva como compra real.

### Dashboard e Relatorios

A primeira tela apos login sera o dashboard financeiro, com:

- Saldo consolidado e por pessoa
- Fluxo do mes, previsto e realizado
- Faturas abertas e proximas
- Orcamento comprometido
- Patrimonio e investimentos
- Alertas de risco financeiro
- Atalhos para nova despesa, nova receita, compra no cartao e importacao

Relatorios devem incluir fluxo mensal, gastos por categoria, evolucao patrimonial, faturas e investimentos.

## Modelo Inicial de Dados

Tabelas principais:

- `users`
- `persons`
- `accounts`
- `categories`
- `transactions`
- `credit_cards`
- `card_purchases`
- `card_installments`
- `card_statements`
- `budgets`
- `investment_assets`
- `investment_movements`
- `import_batches`
- `import_items`
- `projection_scenarios`

`projection_scenarios` pode ser implementada apenas se houver decisao de persistir simulacoes. Caso contrario, as simulacoes podem ser calculadas sob demanda.

## Fluxos Principais

### Lancar Transacao

O usuario escolhe pessoa, conta, tipo, valor, data, categoria e recorrencia. O backend valida e salva a transacao.

### Comprar no Cartao

O usuario escolhe pessoa, cartao, data, valor, parcelas e categoria. O backend calcula faturas e parcelas, valida limite e salva a compra.

### Simular Compra

O usuario informa os mesmos dados de uma compra no cartao, mas o backend apenas calcula impacto e recomendacao. A resposta deve explicar os meses afetados e o motivo da recomendacao.

### Importar Arquivo

O usuario envia CSV/OFX, revisa itens detectados, ajusta categorias, ignora duplicados e confirma a importacao.

### Planejar Mes

O usuario define orcamento por categoria, revisa compromissos fixos e visualiza projecao mensal.

### Atualizar Investimento

O usuario registra uma movimentacao ou atualiza manualmente o valor atual de um ativo.

## Qualidade e Testes

- Calculos financeiros devem ter testes unitarios no backend.
- APIs principais devem ter testes de integracao.
- Migracoes devem ser versionadas.
- Operacoes financeiras relevantes devem registrar criacao e alteracao.
- Frontend deve ser verificado em desktop e mobile.
- Regras criticas de negocio nao devem existir apenas no Angular.
- Importacao deve preservar rastreabilidade por lote.

## Caminho de Evolucao

Depois do MVP, o produto pode evoluir com:

- App Android nativo ou multiplataforma.
- Open Finance.
- Cotacoes automaticas.
- Regras inteligentes de categorizacao.
- Conciliacao avancada.
- Anexos em transacoes.
- Multiusuario e permissoes.
- SaaS com tenants, billing e assinaturas.
