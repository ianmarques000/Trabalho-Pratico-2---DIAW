# 🚗 Sistema Web de Aluguel de Automóveis

![Java](https://img.shields.io/badge/Java-17-007ec6?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.5-007ec6?style=for-the-badge&logo=springboot&logoColor=white) ![MongoDB](https://img.shields.io/badge/MongoDB-007ec6?style=for-the-badge&logo=mongodb&logoColor=white) ![Versão](https://img.shields.io/badge/Versão-v0.3.0-blue?style=for-the-badge)

---

## 🚧 Status do Projeto

| Sprint | O que entra | Situação |
| :--- | :--- | :--- |
| 1 | Casos de uso, histórias de usuário, diagrama de classes e diagrama de pacotes (pasta `Sprint1`) | Concluída |
| 2 | Diagrama de componentes (pasta `Sprint2`), CRUD de clientes, MongoDB, estrutura MVC e login por perfil | Concluída |
| 3 | Protótipo funcional completo (automóveis, agentes, pedidos, avaliação financeira, contrato de crédito) e diagramas revisados (pasta `Sprint3`) | Concluída |

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Pendências e Limitações Conhecidas](#-pendências-e-limitações-conhecidas)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Instalação e Execução](#-instalação-e-execução)
- [Dados de Exemplo](#-dados-de-exemplo)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* Repositório: [ianmarques000/Trabalho-Pratico-2---DIAW](https://github.com/ianmarques000/Trabalho-Pratico-2---DIAW)
* Histórias de usuário: [Sprint1/historias_de_usuarios.md](./Sprint1/historias_de_usuarios.md)
* Diagramas da Sprint 1: [Casos de Uso](./Sprint1/Diagramas/Diagrama%20de%20Casos%20de%20Uso.png), [Classes](./Sprint1/Diagramas/Diagrama%20de%20Classes.png) e [Pacotes](./Sprint1/Diagramas/Diagrama%20de%20Pacotes.png)
* Diagramas da Sprint 2 (revisados): [Casos de Uso](./Sprint2/Diagramas/Diagrama%20de%20Casos%20de%20Uso.png), [Classes](./Sprint2/Diagramas/Diagrama%20de%20Classes.png), [Pacotes](./Sprint2/Diagramas/Diagrama%20de%20Pacotes.png) e [Componentes](./Sprint2/Diagramas/Diagrama%20de%20Componentes.png)
* Diagramas finais (Sprint 3, revisados): [Casos de Uso](./Sprint3/Diagramas/Diagrama%20de%20Casos%20de%20Uso.png), [Classes](./Sprint3/Diagramas/Diagrama%20de%20Classes.png), [Pacotes](./Sprint3/Diagramas/Diagrama%20de%20Pacotes.png) e [Componentes](./Sprint3/Diagramas/Diagrama%20de%20Componentes.png)
* Demo online: ainda não existe deploy.

---

## 📝 Sobre o Projeto

Este é o trabalho prático da disciplina DIAW. A ideia é ter um sistema para organizar pedidos de aluguel de automóveis, onde quem aluga e quem avalia o crédito usam o mesmo sistema, cada um com o seu perfil.

O cliente se cadastra, informa até três empregadores com o rendimento de cada um e acompanha os próprios pedidos. O agente, que pode ser uma empresa ou um banco, olha os pedidos pendentes, registra a análise financeira e atualiza o status. Quando o agente é um banco, ele também pode ligar um contrato de crédito ao pedido.

O trabalho foi feito em três sprints, misturando modelagem UML e um protótipo funcional. As três sprints estão concluídas.

Projeto desenvolvido por Ian Poty Arandu de Albuquerque Marques. O modelo deste README é do Prof. Dr. João Paulo Aramuni.

---

## ✨ Funcionalidades Principais

**Acesso (HU01)**
- Login com e-mail e senha. Cada usuário tem um perfil (Cliente ou Agente) que define o que pode fazer.

**Clientes (HU03 a HU06)**
- Cadastro com nome, CPF, RG, endereço, profissão e até 3 vínculos de rendimento (entidade empregadora + valor), em `/clientes/novo`.
- Consulta e edição do próprio cadastro (`/clientes/{id}`) e exclusão com confirmação.
- O agente tem uma lista de clientes só para leitura (`/clientes`), usada na análise financeira.

**Automóveis (HU02)**
- Cadastro, consulta, edição e exclusão (`/automoveis`). Marca, modelo, ano, placa, matrícula/identificador e proprietário (cliente, empresa ou banco).
- O cliente só cadastra automóveis em seu próprio nome; o agente escolhe o proprietário.

**Agentes (HU11)**
- Cadastro de Empresa ou Banco com nome, e-mail, CNPJ, endereço e senha (`/agentes/novo`). Banco tem código do banco; Empresa tem ramo de atividade.
- Consulta, edição e exclusão do próprio cadastro (`/agentes`).

**Pedidos de aluguel (HU07 a HU10)**
- O cliente cria pedidos escolhendo o automóvel e o período. O pedido nasce **Em análise** com a data de criação.
- Consulta da lista e do status atualizado, com o parecer e a observação do agente quando houver (`/pedidos`).
- Edição (só com status Em análise) e cancelamento dos próprios pedidos.

**Avaliação financeira (HU12 a HU14, HU16)**
- O agente vê os pedidos pendentes (`/pedidos/pendentes`) com a renda total e os rendimentos do cliente.
- Registra o parecer (aprovado ou reprovado) com observação. O sistema guarda o agente, a data e atualiza o status: Aprovado ou Reprovado.
- O agente coloca um pedido aprovado em **Contrato em execução**.

**Contrato de crédito (HU15)**
- Opcional. Só um agente do tipo Banco registra, com valor financiado, prazo em meses e situação (Solicitado, Ativo ou Quitado).

**Regras de negócio aplicadas**

- Só usuários cadastrados entram no sistema.
- O CPF e o CNPJ precisam ser válidos e únicos. O e-mail também é único.
- A senha tem no mínimo 6 caracteres e é guardada com BCrypt.
- Um cliente tem no máximo 3 vínculos de rendimento.
- O cliente só vê, edita e cancela os próprios pedidos e só altera os próprios dados.
- Só agentes fazem avaliação financeira, e a avaliação registra qual agente a fez.
- Pedido cancelado não pode ser aprovado nem colocado em execução. Só pedido Aprovado vai para execução.
- Reprovar exige justificativa.
- Contrato de crédito só é concedido por agente do tipo Banco.
- Todo automóvel tem proprietário identificado.
- Não se exclui um automóvel com pedidos em andamento (Em análise, Aprovado ou Contrato em execução).
- Não se exclui um cliente que seja proprietário de automóveis ou tenha pedidos em andamento. Se restarem só pedidos encerrados (cancelados ou reprovados), eles são removidos junto com o cadastro, para não deixar registros órfãos.
- Não se exclui um agente que seja proprietário de automóveis.

**Status do pedido**

| Status | Significado |
| :--- | :--- |
| Em análise | Criado pelo cliente, aguardando avaliação |
| Aprovado | Aprovado financeiramente pelo agente |
| Reprovado | Recusado na análise financeira |
| Cancelado | Cancelado pelo cliente |
| Contrato em execução | Aprovado e confirmado para execução |

---

## ⚠️ Pendências e Limitações Conhecidas

- Todas as funcionalidades obrigatórias do enunciado foram implementadas.
- O histórico do pedido mostra o status atual e a avaliação feita (agente, data, parecer e observação). Não há um registro de cada mudança de status.
- O cadastro de agente é público, como na história HU11. Em produção seria preciso restringir esse cadastro, pois o agente enxerga os dados dos clientes.
- O sistema não impede dois pedidos para o mesmo automóvel em períodos que se sobrepõem, nem valida se a data inicial está no futuro.
- O contrato de crédito fica dentro do documento do pedido (um por pedido) e só é criado ou atualizado pelo mesmo banco.
- Não há painel administrativo (não exigido) nem deploy online.

---

## 🛠 Tecnologias Utilizadas

### Back-end

* Linguagem: Java 17
* Framework: Spring Boot 3.3.5
* Banco de dados: MongoDB (Atlas ou local), com Spring Data MongoDB
* Autenticação: Spring Security, com sessão e senha em BCrypt
* Build: Maven (o Maven Wrapper já vem no projeto)

### Front-end

As páginas são geradas no servidor com Thymeleaf. Estilo e scripts em CSS e JavaScript puros, nas pastas `static/css` e `static/js`.

### Testes

JUnit 5 e Mockito.

---

## 🏗 Arquitetura

O projeto é uma aplicação Spring Boot única, organizada em camadas no padrão MVC:

- View: templates Thymeleaf em `src/main/resources/templates`.
- Controller: `AuthController`, `HomeController`, `ClienteController`, `AgenteController`, `AutomovelController`, `PedidoController` e `GlobalControllerAdvice`.
- Service: `ClienteService`, `AgenteService`, `AutomovelService` e `PedidoService`, onde ficam as regras de negócio (CPF/CNPJ, limite de 3 rendimentos, acesso só aos próprios dados, status do pedido, avaliação e contrato).
- Repository: `UsuarioRepository`, `ClienteRepository`, `AutomovelRepository` e `PedidoRepository`.
- Model: `Usuario`, `Cliente`, `Agente`, `Banco`, `Empresa`, `Rendimento`, `Automovel`, `PedidoAluguel`, `AvaliacaoFinanceira`, `ContratoCredito` e os enums `StatusPedido`, `SituacaoCredito`, `Parecer` e `Perfil`.
- Security: `UsuarioDetailsService` e `UsuarioAutenticado` (a regra de acesso por rota está em `config/SecurityConfig`).
- Apoio: `dto` (formulários e views), `exception` (`ErroDeNegocio`), `util` (`CpfUtil`, `CnpjUtil`) e `config` (`SecurityConfig`, `DataSeeder`, `DataSeederExemplos`).

A requisição passa pelo Spring Security e chega ao controller. O controller chama o service, que usa o repository para falar com o MongoDB, e a resposta volta como página Thymeleaf.

No banco há três coleções. Em `usuarios` ficam `Cliente`, `Banco` e `Empresa`, e o campo `_class` diz o tipo. Em `automoveis` ficam os veículos, com o `proprietarioId` apontando para um usuário. Em `pedidos` ficam os pedidos de aluguel. Os rendimentos ficam dentro do documento do cliente, e a avaliação financeira e o contrato de crédito ficam dentro do documento do pedido. Os campos `email`, `cpf`, `cnpj`, `placa` e `matricula` têm índice único.

### Diagramas finais (Sprint 3)

Os quatro diagramas foram revisados e agora refletem o código final.

| Casos de Uso | Classes |
| :---: | :---: |
| <img src="./Sprint3/Diagramas/Diagrama%20de%20Casos%20de%20Uso.png" alt="Diagrama de Casos de Uso" width="400"> | <img src="./Sprint3/Diagramas/Diagrama%20de%20Classes.png" alt="Diagrama de Classes" width="400"> |
| **Pacotes** | **Componentes** |
| <img src="./Sprint3/Diagramas/Diagrama%20de%20Pacotes.png" alt="Diagrama de Pacotes" width="400"> | <img src="./Sprint3/Diagramas/Diagrama%20de%20Componentes.png" alt="Diagrama de Componentes" width="400"> |

### Diagramas da Sprint 2 (revisados)

Os diagramas da Sprint 1 foram revisados para ficarem alinhados ao código entregue na Sprint 2 (clientes, login e MongoDB).

| Casos de Uso | Classes |
| :---: | :---: |
| <img src="./Sprint2/Diagramas/Diagrama%20de%20Casos%20de%20Uso.png" alt="Casos de Uso Sprint 2" width="400"> | <img src="./Sprint2/Diagramas/Diagrama%20de%20Classes.png" alt="Classes Sprint 2" width="400"> |
| **Pacotes** | **Componentes** |
| <img src="./Sprint2/Diagramas/Diagrama%20de%20Pacotes.png" alt="Pacotes Sprint 2" width="400"> | <img src="./Sprint2/Diagramas/Diagrama%20de%20Componentes.png" alt="Componentes Sprint 2" width="400"> |

| Diagrama | Mudança da Sprint 1 para a Sprint 2 | Motivo |
| :--- | :--- | :--- |
| Casos de Uso | Incluído "Consultar clientes" (agente) | Lista de clientes somente leitura implementada na Sprint 2 |
| Classes | `id` de `ObjectId` para `String`; `Rendimento.valor` de `double` para `BigDecimal` | Mapeamento do Spring Data e precisão com dinheiro |
| Classes | Entrou o enum `Perfil`; `Usuario` ganhou `autenticar(senha, encoder)`, `getPerfil()` e `getTipo()`; `Cliente` ganhou `getRendaTotal()` | Login por perfil com senha em BCrypt e análise de renda |
| Classes | `criarPedido()` e `avaliarPedido()` saíram de `Cliente` e `Agente` | Não fazem parte das classes implementadas; ficam para os services |
| Pacotes | `model` virou um pacote só de usuários e tipos (mais o pacote `Aluguel` previsto); entraram `dto`, `exception`, `util`, `config` e `security` com as classes reais | Estrutura real do projeto Spring |

### Evolução dos diagramas entre as sprints

| Diagrama | Sprint 1 | Sprint 2 | Sprint 3 (final) |
| :--- | :--- | :--- | :--- |
| Casos de Uso | [versão inicial](./Sprint1/Diagramas/Diagrama%20de%20Casos%20de%20Uso.png) | [revisado](./Sprint2/Diagramas/Diagrama%20de%20Casos%20de%20Uso.png) | [revisado](./Sprint3/Diagramas/Diagrama%20de%20Casos%20de%20Uso.png) |
| Classes | [versão inicial](./Sprint1/Diagramas/Diagrama%20de%20Classes.png) | [revisado](./Sprint2/Diagramas/Diagrama%20de%20Classes.png) | [revisado](./Sprint3/Diagramas/Diagrama%20de%20Classes.png) |
| Pacotes | [versão inicial](./Sprint1/Diagramas/Diagrama%20de%20Pacotes.png) | [revisado](./Sprint2/Diagramas/Diagrama%20de%20Pacotes.png) | [revisado](./Sprint3/Diagramas/Diagrama%20de%20Pacotes.png) |
| Componentes | não existia | [versão inicial](./Sprint2/Diagramas/Diagrama%20de%20Componentes.png) (só clientes e login) | [revisado](./Sprint3/Diagramas/Diagrama%20de%20Componentes.png) |

### O que mudou dos diagramas da Sprint 1 para os finais

| Diagrama | Mudança | Motivo |
| :--- | :--- | :--- |
| Casos de Uso | Incluídos "Consultar clientes" (agente) e "Editar pedido (somente Em análise)"; cadastro de agente passou a CRUD | Refletem as telas e regras implementadas |
| Classes | `Proprietario` (interface) removida; `Automovel.proprietarioId` aponta para `Usuario` (Cliente, Empresa ou Banco) | Cliente, Empresa e Banco já são `Usuario`, então a interface não era necessária |
| Classes | `parecer: boolean` virou o enum `Parecer` | Deixa o parecer explícito (Aprovado ou Reprovado) |
| Classes | `AvaliacaoFinanceira` (0..*, com id) virou um único objeto 0..1 dentro do pedido; `ContratoCredito` também ficou dentro do pedido, sem id | Modelagem em documento do MongoDB; cada pedido tem uma avaliação e um contrato opcional |
| Classes | `Rendimento.valor` e `valorFinanciado` de `double` para `BigDecimal` | Precisão com dinheiro |
| Classes | `id` de `ObjectId` para `String`; datas como `LocalDate`/`LocalDateTime` | Mapeamento do Spring Data |
| Classes | Métodos `criarPedido()`, `avaliarPedido()`, `concederCredito()`, `criar()`, `editar()` e `cancelar()` saíram das classes | Estão em `PedidoService`; o modelo ficou só com as regras de estado (`podeIrPara`, `alterarStatus`) |
| Classes | Entraram os enums `Parecer` e `Perfil`; `Usuario.autenticar(senha, encoder)`, `getPerfil()` e `getTipo()` | Usados na autorização e nas telas |
| Pacotes | `model` virou um pacote só (sem `usuarios`, `aluguel` e `tipos`); nomes de `security` e `service` ajustados; entraram `dto`, `exception`, `util` e `config` | Estrutura real do projeto Spring |
| Pacotes | Removidos `AvaliacaoController`, `ContratoController`, `AvaliacaoService`, `ContratoCreditoService` e `ContratoRepository` | Avaliação e contrato são operações do `PedidoController` e do `PedidoService` |
| Componentes | Incluídos os módulos de agente, automóvel e pedido, `DataSeederExemplos` e as coleções `automoveis` e `pedidos` | Escopo completo da Sprint 3 |

Com essas revisões, os diagramas finais (Sprint 3) seguem o código: não há divergências conhecidas entre eles e a implementação.

---

## 🔧 Instalação e Execução

### Pré-requisitos

* JDK 17 ou mais novo.
* Um banco MongoDB, local ou no Atlas.
* Maven não precisa estar instalado. O projeto usa o Maven Wrapper (`mvnw` no Linux/macOS e `mvnw.cmd` no Windows), que baixa o Maven na primeira execução.

### 🔑 Variáveis de Ambiente

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | URI de conexão com o MongoDB | `mongodb://127.0.0.1:27017/aluguel_automoveis` |
| `PORT` | Porta do servidor (padrão 8080) | `8080` |
| `app.seed.agentes` | Cria os dois agentes de teste na primeira execução (padrão `true`) | `false` para desligar |
| `app.seed.exemplos` | Cria clientes, automóveis e pedidos de exemplo (padrão `true`) | `false` para desligar |

Se nada for configurado, o sistema tenta `mongodb://127.0.0.1:27017/aluguel_automoveis`.

Para usar um cluster, crie o arquivo `config/application.properties` com uma linha:

```
spring.data.mongodb.uri=mongodb+srv://USUARIO:SENHA@SEU-CLUSTER.mongodb.net/aluguel_automoveis?retryWrites=true&w=majority
```

Esse arquivo está no `.gitignore` para a senha não ir para o GitHub.

### 📦 Instalação de Dependências

```bash
git clone https://github.com/ianmarques000/Trabalho-Pratico-2---DIAW.git
cd Trabalho-Pratico-2---DIAW
./mvnw clean install      # no Windows: mvnw.cmd clean install
```

### ⚡ Como Executar a Aplicação

```bash
./mvnw spring-boot:run    # no Windows: mvnw.cmd spring-boot:run
```

O sistema abre em http://localhost:8080.

Clientes se cadastram em `/clientes/novo`. Agentes se cadastram em `/agentes/novo`.

---

## 🗃 Dados de Exemplo

Na primeira execução, com o banco vazio, o sistema se popula sozinho (todas as senhas são `123456`).

**Agentes** (`DataSeeder`, propriedade `app.seed.agentes=true`):

| E-mail | Tipo |
| :--- | :--- |
| `banco@exemplo.com` | Banco |
| `empresa@exemplo.com` | Empresa |

**Clientes, automóveis e pedidos** (`DataSeederExemplos`, propriedade `app.seed.exemplos=true`, precisa dos agentes acima):

| E-mail | Cliente | Rendimentos |
| :--- | :--- | :--- |
| `cliente1@exemplo.com` | Ana Souza | 2 vínculos |
| `cliente2@exemplo.com` | Bruno Lima | 1 vínculo |

São criados 4 automóveis (de empresa, banco e cliente) e 5 pedidos, um em cada situação: 2 Em análise, 1 Aprovado, 1 Reprovado e 1 Contrato em execução (com contrato de crédito ativo).

Para não popular o banco, defina `app.seed.agentes=false` e `app.seed.exemplos=false` (por exemplo, `--app.seed.exemplos=false` ao rodar). Os dados só são criados se ainda não existirem.

---

## 🚀 Deploy

Ainda não há deploy. Para gerar o JAR e rodar:

```bash
./mvnw clean package
java -jar target/aluguel-automoveis-0.3.0.jar
```

Em um servidor, defina `MONGODB_URI` (e `PORT`, se precisar) como variáveis de ambiente.

---

## 📂 Estrutura de Pastas

```
.
├── .gitignore
├── README.md
├── pom.xml                        # build e dependências
├── mvnw / mvnw.cmd                # Maven Wrapper
├── config/
│   └── application.properties     # URI do MongoDB (não versionado)
├── Sprint1/
│   ├── historias_de_usuarios.md
│   └── Diagramas/                 # casos de uso, classes e pacotes (versão inicial)
├── Sprint2/
│   ├── Diagramas/                 # casos de uso, classes e pacotes (revisados) e componentes (versão inicial)
│   │   └── fontes/                # arquivos .svg editáveis dos diagramas revisados
│   └── Prints/                    # capturas de tela da Sprint 2
├── Sprint3/
│   ├── Diagramas/                 # os quatro diagramas revisados (versão final)
│   └── Prints/                    # capturas de tela da Sprint 3
└── src/
    ├── main/
    │   ├── java/br/com/diaw/aluguel
    │   │   ├── model              # Usuario, Cliente, Agente, Banco, Empresa, Rendimento,
    │   │   │                      # Automovel, PedidoAluguel, AvaliacaoFinanceira, ContratoCredito,
    │   │   │                      # StatusPedido, SituacaoCredito, Parecer, Perfil
    │   │   ├── repository         # Usuario, Cliente, Automovel, Pedido
    │   │   ├── service            # Cliente, Agente, Automovel, Pedido
    │   │   ├── controller         # Auth, Home, Cliente, Agente, Automovel, Pedido, GlobalControllerAdvice
    │   │   ├── security           # UsuarioAutenticado, UsuarioDetailsService
    │   │   ├── config             # SecurityConfig, DataSeeder, DataSeederExemplos
    │   │   ├── dto                # formulários e views
    │   │   ├── exception          # ErroDeNegocio
    │   │   └── util               # CpfUtil, CnpjUtil
    │   └── resources
    │       ├── templates          # páginas Thymeleaf (auth, clientes, agentes, automoveis, pedidos)
    │       ├── static             # css e js
    │       └── application.properties
    └── test/java/br/com/diaw/aluguel   # model, service e util
```

---

## 🎥 Demonstração

### Sprint 2

| Tela | Captura de Tela |
| :---: | :---: |
| **Login** | **Cadastro de Cliente** |
| ![Tela de Login](Sprint2/Prints/print-tela-login.PNG) | ![Tela de Cadastro](Sprint2/Prints/print-tela-cadastro.PNG) |
| **Meu Cadastro (Cliente)** | **Lista de Clientes (Agente)** |
| ![Tela Meu Cadastro](Sprint2/Prints/print-tela-meucadastro.PNG) | ![Tela Lista de Clientes](Sprint2/Prints/print-tela-listaclientes.PNG) |

### Sprint 3

| Telas | Captura de Tela |
| :---: | :---: |
| **Meus Pedidos (Cliente)** | **Novo Pedido (Cliente)** |
| ![Meus Pedidos](Sprint3/Prints/print-meus-pedidos.PNG) | ![Novo Pedido](Sprint3/Prints/print-novo-pedido.PNG) |
| **Detalhe do Pedido com status e parecer (Cliente)** | **Automóveis** |
| ![Detalhe do Pedido](Sprint3/Prints/print-detalhe-pedido.PNG) | ![Automóveis](Sprint3/Prints/print-automoveis.PNG) |
| **Pedidos Pendentes (Agente)** | **Avaliação Financeira (Agente)** |
| ![Pedidos Pendentes](Sprint3/Prints/print-pedidos-pendentes.PNG) | ![Avaliação Financeira](Sprint3/Prints/print-avaliacao.PNG) |
| **Cadastro de Agente** |
| ![Cadastro de Agente](Sprint3/Prints/print-cadastro-agente.PNG) |

---

## 🧪 Testes

```bash
./mvnw test
```

Os testes usam JUnit 5 e Mockito e não precisam de banco. Cobrem `CpfUtil`, `CnpjUtil`, a máquina de status do `PedidoAluguel` e os services de cliente, agente, automóvel e pedido (regras de acesso, validações, avaliação, contrato e exclusões protegidas).

---

## 🔗 Documentações utilizadas

* [Spring Boot](https://docs.spring.io/spring-boot/docs/current/reference/html/)
* [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
* [Spring Security](https://docs.spring.io/spring-security/reference/)
* [Thymeleaf](https://www.thymeleaf.org/documentation.html)
* [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)

---

## 👥 Autores

| Nome | GitHub |
|------|--------|
| Ian Poty Arandu de Albuquerque Marques | [ianmarques000](https://github.com/ianmarques000) |

---

## 🤝 Contribuição

1. Faça um fork do projeto.
2. Crie uma branch (`git checkout -b feature/minha-feature`).
3. Faça o commit usando [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/) (`git commit -m 'feat: adiciona X'`).
4. Envie a branch (`git push origin feature/minha-feature`).
5. Abra um Pull Request.

---

## 🙏 Agradecimentos

* [Prof. Dr. João Paulo Aramuni](https://github.com/joaopauloaramuni) pelo modelo de README usado aqui.
* [Engenharia de Software PUC Minas](https://www.instagram.com/engsoftwarepucminas/), pelo apoio acadêmico.

---

## 📄 Licença

Projeto acadêmico desenvolvido para a disciplina DIAW (PUC Minas), para fins educacionais. Sem licença de uso definida.