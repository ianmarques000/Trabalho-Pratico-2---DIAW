# 🚗 Sistema Web de Aluguel de Automóveis

> [!NOTE]
> Sistema web para controlar pedidos de aluguel de automóveis. O cliente faz o pedido e um agente (empresa ou banco) analisa a parte financeira e define o status.

![Java](https://img.shields.io/badge/Java-17-007ec6?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.5-007ec6?style=for-the-badge&logo=springboot&logoColor=white) ![MongoDB](https://img.shields.io/badge/MongoDB-007ec6?style=for-the-badge&logo=mongodb&logoColor=white) ![Versão](https://img.shields.io/badge/Versão-v0.2.0-blue?style=for-the-badge)

---

## 🚧 Status do Projeto

| Sprint | O que entra | Situação |
| :--- | :--- | :--- |
| 1 | Casos de uso, histórias de usuário, diagrama de classes e diagrama de pacotes (pasta `Sprint1`) | Concluída |
| 2 | Diagrama de componentes (pasta `Sprint2`), CRUD de clientes, MongoDB, estrutura MVC e login por perfil | Concluída |
| 3 | Automóveis, pedidos, avaliação financeira, contrato de crédito e cadastro de agentes | Não iniciada |

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Instalação e Execução](#-instalação-e-execução)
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
* Diagrama da Sprint 2: [Componentes](./Sprint2/Diagramas/Diagrama%20de%20Componentes.png)
* Demo online: ainda não existe deploy.

---

## 📝 Sobre o Projeto

Este é o trabalho prático da disciplina DIAW. A ideia é ter um sistema para organizar pedidos de aluguel de automóveis, onde quem aluga e quem avalia o crédito usam o mesmo sistema, cada um com o seu perfil.

O cliente se cadastra, informa até três empregadores com o rendimento de cada um e acompanha os próprios pedidos. O agente, que pode ser uma empresa ou um banco, olha os pedidos pendentes, registra a análise financeira e atualiza o status. Quando o agente é um banco, ele também pode ligar um contrato de crédito ao pedido.

O trabalho é feito em três sprints, misturando modelagem UML e um protótipo funcional. Por enquanto estão prontas a modelagem e a parte de clientes e login.

Projeto desenvolvido por Ian Poty Arandu de Albuquerque Marques. O modelo deste README é do Prof. Dr. João Paulo Aramuni.

---

## ✨ Funcionalidades Principais

Já funcionando (Sprint 2):

- Login com e-mail e senha, com acesso diferente para Cliente e Agente (HU01).
- Cadastro de cliente com até 3 vínculos de rendimento, em `/clientes/novo` (HU03 e HU04).
- Consulta e edição do próprio cadastro, em `/clientes/{id}` e `/clientes/{id}/editar` (HU05).
- Exclusão do próprio cadastro, com confirmação (HU06).
- Lista de clientes para o agente, só para leitura, em `/clientes`.

Regras de negócio já aplicadas:

- Só usuários cadastrados entram no sistema.
- O CPF precisa ser válido e único. O e-mail também é único.
- A senha tem no mínimo 6 caracteres e é guardada com BCrypt.
- Um cliente tem no máximo 3 vínculos de rendimento.
- O cliente só vê, edita e exclui os próprios dados.
- Depois de excluir o cadastro, o cliente não consegue mais entrar.

Fica para a Sprint 3: automóveis, pedidos de aluguel, avaliação financeira, contrato de crédito e cadastro de agentes.

> [!NOTE]
> Os status de pedido (Em análise, Aprovado, Reprovado, Cancelado e Contrato em execução) e as regras de pedido e contrato serão implementados na Sprint 3. Nenhum status extra foi criado.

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
- Controller: `AuthController`, `ClienteController`, `HomeController` e `GlobalControllerAdvice`.
- Service: `ClienteService`, onde ficam as regras (validação do CPF, limite de 3 rendimentos, acesso só aos próprios dados).
- Repository: `UsuarioRepository` e `ClienteRepository`.
- Model: `Usuario`, `Cliente`, `Agente`, `Banco`, `Empresa`, `Rendimento` e `Perfil`.
- Security: `SecurityConfig`, `UsuarioDetailsService` e `UsuarioAutenticado`.
- Apoio: `dto` (`ClienteForm`, `RendimentoForm`), `exception` (`ErroDeNegocio`), `util` (`CpfUtil`) e `config` (`DataSeeder`).

A requisição passa pelo Spring Security e chega ao controller. O controller chama o service, que usa o repository para falar com o MongoDB, e a resposta volta como página Thymeleaf.

No banco, `Cliente`, `Banco` e `Empresa` ficam na mesma coleção, `usuarios`, e o campo `_class` diz qual é o tipo. Os rendimentos ficam dentro do documento do cliente. Os campos `email`, `cpf` e `cnpj` têm índice único.

### Diagramas

| Casos de Uso (Sprint 1) | Classes (Sprint 1) |
| :---: | :---: |
| <img src="./Sprint1/Diagramas/Diagrama%20de%20Casos%20de%20Uso.png" alt="Diagrama de Casos de Uso" width="400"> | <img src="./Sprint1/Diagramas/Diagrama%20de%20Classes.png" alt="Diagrama de Classes" width="400"> |
| **Pacotes (Sprint 1)** | **Componentes (Sprint 2)** |
| <img src="./Sprint1/Diagramas/Diagrama%20de%20Pacotes.png" alt="Diagrama de Pacotes" width="400"> | <img src="./Sprint2/Diagramas/Diagrama%20de%20Componentes.png" alt="Diagrama de Componentes" width="400"> |

### Diferenças entre os diagramas e o código

Os diagramas da Sprint 1 ainda não foram revisados. O código segue o diagrama de classes, com estas diferenças:

| Item | No diagrama | No código | Motivo |
| :--- | :--- | :--- | :--- |
| `Rendimento.valor` | `double` | `BigDecimal` | Precisão com dinheiro |
| `id` | `ObjectId` | `String` | Mapeamento do Spring Data |
| `Usuario.autenticar()` | `autenticar(): boolean` | `autenticar(senha, encoder)` | O login em si é feito pelo Spring Security |
| `Perfil`, `getTipo()`, `getRendaTotal()` | não existem | existem | Usados na autorização e nas telas |
| Pacote `security` | `AutenticacaoMiddleware` e `AutorizacaoPorPerfil` | `SecurityConfig`, `UsuarioDetailsService` e `UsuarioAutenticado` | Os nomes do diagrama não correspondem ao Spring |
| Pacote `model` | subpacotes `usuarios`, `aluguel` e `tipos` | um pacote só | Estrutura simplificada |
| Pacotes `dto`, `exception`, `util` e `config` | não aparecem | existem | Criados durante a implementação |
| Lista de clientes para o agente | não aparece | `/clientes`, só leitura | Dá ao agente acesso aos dados para a análise futura |
| `PedidoAluguel`, `Automovel`, `AvaliacaoFinanceira`, `ContratoCredito` e `Proprietario` | existem | ainda não implementadas | Sprint 3 |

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

Na primeira execução o `DataSeeder` cria dois agentes de teste, os dois com senha `123456`:

- `banco@exemplo.com` (Banco)
- `empresa@exemplo.com` (Empresa)

Clientes se cadastram em `/clientes/novo`.

---

## 🚀 Deploy

Ainda não há deploy. Para gerar o JAR e rodar:

```bash
./mvnw clean package
java -jar target/aluguel-automoveis-0.2.0.jar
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
│   └── Diagramas/                 # casos de uso, classes e pacotes
├── Sprint2/
│   └── Diagramas/                 # componentes
└── src/
    ├── main/
    │   ├── java/br/com/diaw/aluguel
    │   │   ├── model              # Usuario, Cliente, Agente, Banco, Empresa, Rendimento, Perfil
    │   │   ├── repository         # UsuarioRepository, ClienteRepository
    │   │   ├── service            # ClienteService
    │   │   ├── controller         # AuthController, ClienteController, HomeController, GlobalControllerAdvice
    │   │   ├── security           # UsuarioAutenticado, UsuarioDetailsService
    │   │   ├── config             # SecurityConfig, DataSeeder
    │   │   ├── dto                # ClienteForm, RendimentoForm
    │   │   ├── exception          # ErroDeNegocio
    │   │   └── util               # CpfUtil
    │   └── resources
    │       ├── templates          # páginas Thymeleaf
    │       ├── static             # css e js
    │       └── application.properties
    └── test/java/br/com/diaw/aluguel   # CpfUtilTest, ClienteServiceTest
```

---

## 🎥 Demonstração

| Tela | Captura de Tela |
| :---: | :---: |
| **Login** | **Cadastro de Cliente** |
| ![Tela de Login](Sprint2/Prints/print-tela-login.PNG) | ![Tela de Cadastro](Sprint2/Prints/print-tela-cadastro.PNG) |
| **Meu Cadastro (Cliente)** | **Lista de Clientes (Agente)** |
| ![Tela Meu Cadastro](Sprint2/Prints/print-tela-meucadastro.PNG) | ![Tela Lista de Clientes](Sprint2/Prints/print-tela-listaclientes.PNG) |

---

## 🧪 Testes

```bash
./mvnw test
```

Os testes usam JUnit 5 e Mockito e não precisam de banco. Hoje cobrem o `CpfUtil` e o `ClienteService`.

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
|---------|--------|----------|--------|
| Ian Poty Arandu de Albuquerque Marques | [ianmarques000](https://github.com/ianmarques000)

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

Projeto acadêmico. <definir a licença e adicionar o arquivo LICENSE, se for o caso>
