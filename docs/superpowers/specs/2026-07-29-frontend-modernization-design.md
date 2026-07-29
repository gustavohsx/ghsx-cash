# Modernizacao do Frontend - Design

Data: 2026-07-29

## Objetivo

Modernizar o frontend do GHSX Cash sem alterar os fluxos funcionais que ja estao operando. A mudanca deve tornar a interface mais profissional, consistente e adequada para uso financeiro recorrente, preservando o Angular 21 e a arquitetura standalone existente.

## Escopo

O trabalho cobre login, shell principal, navegacao, formularios e listas das telas atuais:

- Pessoas
- Contas
- Transacoes
- Cartoes
- Categorias
- Login

Nao faz parte deste escopo criar novos modulos financeiros, alterar contratos da API, mudar regras de negocio ou redesenhar o backend.

## Decisao Aprovada

Adotar uma modernizacao completa usando PrimeNG gratuito como biblioteca principal de componentes e Tailwind CSS como camada de layout, espacamento, responsividade e acabamento visual.

O caminho recomendado e PrimeNG seletivo com Tailwind estrutural:

- PrimeNG para componentes interativos e acessiveis.
- Tailwind para composicao visual, grids, estados responsivos e ajustes finos.
- SCSS local apenas quando for mais claro ou necessario para comportamentos especificos.

## Dependencias

Adicionar ao frontend:

- `primeng`
- `@primeuix/themes`
- `primeicons`
- `tailwindcss`
- `@tailwindcss/postcss`
- `postcss`
- `tailwindcss-primeui`

O PrimeNG deve ser configurado em `frontend/src/app/app.config.ts` com `providePrimeNG` e o preset Aura. Tailwind deve ser configurado com PostCSS em `frontend/.postcssrc.json`, e `frontend/src/styles.scss` deve importar Tailwind e `tailwindcss-primeui`.

O budget de bundle em `frontend/angular.json` deve ser revisado, pois o limite atual de warning para o bundle inicial e baixo para um app Angular com biblioteca de UI.

## Arquitetura Visual

### Shell

O shell principal deve deixar de parecer uma estrutura basica de prototipo e passar a funcionar como uma aplicacao financeira operacional:

- Sidebar com marca, navegacao clara e item ativo evidente.
- Conteudo principal com largura confortavel, padding responsivo e fundo neutro.
- Navegacao responsiva para telas pequenas, mantendo acesso direto as secoes.
- Tipografia consistente e hierarquia visual clara.

### Formularios

Os formularios devem migrar de controles HTML puros para componentes PrimeNG onde houver ganho visual e funcional:

- `p-button` para acoes principais e secundarias.
- `p-inputText` para textos, e-mails e senhas.
- `p-select` para seletores.
- Componentes PrimeNG adequados para campos numericos e datas quando a compatibilidade com os formularios existentes for simples.

Os formularios devem continuar usando Reactive Forms. Validacoes existentes devem ser preservadas.

### Listas e Tabelas

As tabelas HTML atuais devem migrar para `p-table`, mantendo inicialmente a mesma informacao exibida. O primeiro passo deve priorizar consistencia visual, cabecalhos legiveis, estados vazios e responsividade.

Recursos como ordenacao, filtros e paginacao podem ser adicionados apenas onde couber sem aumentar demais o escopo. A migracao nao deve depender deles.

### Feedback e Estados

Mensagens de erro devem usar componentes PrimeNG como `p-message` ou `p-toast`, mantendo textos em portugues. Estados vazios devem ter tratamento visual consistente e nao devem depender apenas de uma linha de texto solta.

Estados de carregamento devem continuar impedindo envio duplicado. Se possivel, botoes principais devem indicar carregamento usando recursos do PrimeNG.

## Direcao de Estilo

A interface deve parecer um app financeiro moderno e utilitario, nao uma landing page. A composicao deve favorecer leitura, comparacao e lancamentos repetidos.

Diretrizes:

- Paleta neutra com acentos financeiros discretos.
- Paineis limpos, bordas sutis e raio moderado.
- Densidade adequada para desktop, sem espacamento exagerado.
- Boa legibilidade em mobile, evitando tabelas quebradas ou controles apertados.
- Nada de hero section, ilustracoes decorativas ou layout promocional.

## Componentizacao

A primeira implementacao pode manter os componentes de pagina atuais, mas deve evitar duplicacao excessiva. O SCSS compartilhado `features/shared/form-page.scss` pode ser reduzido ou substituido por classes utilitarias e padroes PrimeNG.

Se a repeticao ficar evidente, podem ser criados componentes pequenos e focados, por exemplo:

- Cabecalho de pagina
- Estado vazio
- Wrapper de painel

Esses componentes so devem ser criados se reduzirem duplicacao real nas telas atuais.

## Compatibilidade

O comportamento existente deve permanecer:

- Login e criacao de conta.
- Cadastro e listagem de pessoas.
- Cadastro e listagem de contas.
- Lancamento e listagem de transacoes.
- Cadastro de cartoes.
- Simulacao e salvamento de compras no cartao.
- Cadastro e listagem de categorias.

Nao deve haver mudanca nos DTOs, endpoints ou servicos de API.

## Riscos

- PrimeNG pode aumentar o bundle inicial e exigir ajuste no budget.
- Migracao de selects e inputs pode introduzir incompatibilidade com Reactive Forms se os imports ou bindings forem incompletos.
- Componentes de tabela podem alterar responsividade e exigir ajuste manual em telas pequenas.
- Tailwind e PrimeNG precisam de ordem correta de CSS para evitar conflito de especificidade.

## Verificacao

Antes de considerar a modernizacao concluida:

- Rodar `npm run build` em `frontend`.
- Corrigir erros de TypeScript, imports standalone e build Angular.
- Verificar visualmente as telas principais em desktop.
- Verificar responsividade basica em largura mobile.
- Confirmar que os formularios continuam submetendo e que as listas continuam renderizando os dados retornados.

## Fora do Escopo

- Criar dashboard novo.
- Criar temas claro/escuro alternaveis.
- Criar filtros avancados ou relatorios.
- Alterar autenticacao, interceptors ou guards.
- Alterar backend, banco de dados ou migrations.
