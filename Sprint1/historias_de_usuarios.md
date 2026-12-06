# Histórias de Usuário — Sistema Web de Aluguel de Automóveis


Sprint 1 · Perfis: Cliente e Agente


## Histórias comuns (Cliente e Agente)


### HU01 — Autenticar-se no sistema
Como usuário cadastrado, quero fazer login com meu e-mail e senha, para acessar as funcionalidades do meu perfil.

- CA1: apenas usuários previamente cadastrados conseguem entrar.
- CA2: após o login, o sistema exibe somente as operações permitidas ao perfil (Cliente ou Agente).
- CA3: credenciais inválidas exibem mensagem de erro e não concedem acesso.

### HU02 — Gerenciar automóveis
Como usuário (Cliente ou Agente), quero cadastrar, consultar, editar e excluir automóveis, para manter atualizada a frota disponível para aluguel.

- CA1: o automóvel exige marca, modelo, ano, placa e matrícula/identificador.
- CA2: todo automóvel deve ter um proprietário identificado: cliente, empresa ou banco.
- CA3: não é possível salvar um automóvel sem proprietário.
- CA4: editar e excluir exibem confirmação antes de aplicar a mudança.

---

## Perfil Cliente

### HU03 — Cadastrar-me como cliente
Como cliente, quero me cadastrar informando nome, CPF, RG, endereço e profissão, para poder utilizar o sistema.

- CA1: todos os campos obrigatórios são validados antes de salvar.
- CA2: não é permitido cadastrar dois clientes com o mesmo CPF.
- CA3: ao concluir, o cliente consegue fazer login.

### HU04 — Informar vínculos empregatícios e rendimentos
Como cliente, quero registrar minhas entidades empregadoras e os rendimentos de cada uma, para que o agente avalie minha capacidade financeira.

- CA1: cada vínculo contém entidade empregadora e rendimento associado.
- CA2: o cliente pode ter no máximo três vínculos.
- CA3: ao tentar adicionar um quarto vínculo, o sistema bloqueia a ação e informa o limite.

### HU05 — Consultar e editar meu cadastro
Como cliente, quero visualizar e alterar meus dados e rendimentos, para mantê-los atualizados.

- CA1: o cliente só acessa e altera os próprios dados.
- CA2: as alterações ficam salvas e visíveis em seguida.

### HU06 — Excluir meu cadastro
Como cliente, quero excluir meu cadastro, para encerrar meu uso do sistema.

- CA1: o sistema pede confirmação antes de excluir.
- CA2: após a exclusão, o cliente não consegue mais fazer login.
- CA3: não é possível excluir o cadastro enquanto o cliente for proprietário de automóveis ou tiver pedidos em andamento (Em análise, Aprovado ou Contrato em execução).

### HU07 — Criar pedido de aluguel
Como cliente, quero criar um pedido de aluguel escolhendo um automóvel e o período, para solicitar o aluguel e passar pela análise financeira.

- CA1: o pedido registra cliente, automóvel, período de aluguel e data de criação.
- CA2: o pedido nasce com o status **Em análise**.
- CA3: o período precisa ter data final posterior à data inicial.

### HU08 — Consultar meus pedidos e status
Como cliente, quero ver a lista de meus pedidos com o status atualizado e o histórico, para acompanhar o andamento de cada um.

- CA1: o cliente vê apenas os próprios pedidos.
- CA2: cada pedido mostra o status atual e, quando houver, o parecer e a observação do agente.

### HU09 — Editar pedido de aluguel
Como cliente, quero alterar o período ou o automóvel de um pedido, para corrigir informações antes da análise.

- CA1: só é possível editar pedidos do próprio cliente.
- CA2: só é possível editar pedidos com status **Em análise**.

### HU10 — Cancelar pedido de aluguel
Como cliente, quero cancelar um pedido meu, para desistir do aluguel.

- CA1: o pedido passa para o status **Cancelado**.
- CA2: um pedido cancelado não pode ser aprovado nem colocado em execução.
- CA3: o cliente não consegue cancelar pedidos de outros clientes.

---

## Perfil Agente

### HU11 — Cadastrar agente
Como agente, quero me cadastrar informando nome, CNPJ, endereço e tipo (Empresa ou Banco), para poder analisar pedidos.

- CA1: o tipo do agente é obrigatório e só aceita Empresa ou Banco.
- CA2: não é permitido cadastrar dois agentes com o mesmo CNPJ.

### HU12 — Consultar pedidos pendentes
Como agente, quero listar os pedidos com status **Em análise**, para decidir quais avaliar.

- CA1: a lista exibe cliente, automóvel, período, data de criação e rendimentos do cliente.
- CA2: pedidos cancelados não aparecem como pendentes.

### HU13 — Avaliar financeiramente um pedido
Como agente, quero registrar um parecer (aprovado ou reprovado) com observação, para formalizar a análise financeira do pedido.

- CA1: a avaliação registra o agente responsável, a data da análise, o parecer e a observação ou justificativa.
- CA2: apenas agentes (Banco ou Empresa) podem avaliar; clientes não têm acesso a essa operação.
- CA3: não é possível avaliar um pedido cancelado.

### HU14 — Atualizar o status do pedido após a avaliação
Como agente, quero que o pedido tenha o status atualizado quando eu registrar a avaliação, para que o cliente veja o resultado.

- CA1: parecer aprovado leva o pedido a **Aprovado**; parecer reprovado leva a **Reprovado**.
- CA2: o cliente passa a ver o novo status e a justificativa.

### HU15 — Registrar contrato de crédito
Como Banco (agente), quero associar um contrato de crédito a um pedido, para formalizar o financiamento do aluguel.

- CA1: o contrato registra pedido, banco responsável, valor financiado, prazo e situação do crédito.
- CA2: apenas Banco pode conceder contrato de crédito; uma Empresa não tem acesso a essa operação.
- CA3: o contrato de crédito é opcional; um pedido pode existir sem ele.

### HU16 — Colocar contrato em execução
Como agente, quero marcar um pedido aprovado como **Contrato em execução**, para indicar que o aluguel foi confirmado.

- CA1: só pedidos com status **Aprovado** podem ir para execução.
- CA2: pedidos cancelados ou reprovados não podem ser colocados em execução.

---

## Premissas adotadas

- O pedido só pode ser editado pelo cliente enquanto estiver **Em análise** (HU09).
- O perfil de acesso é definido pelo tipo do usuário: Cliente ou Agente (Banco ou Empresa).
- Qualquer agente (Empresa ou Banco) pode avaliar, mas apenas Banco concede contrato de crédito.
- Não há painel administrativo nesta sprint, conforme o enunciado.
- Eventuais status adicionais devem ser documentados no README e refletidos nos diagramas.