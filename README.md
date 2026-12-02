# 🛠️ API Help Desk — Gestão de Chamados e Suporte Técnico

Solução backend completa desenvolvida em **Java 21** e **Spring Boot** para centralizar, rastrear e gerenciar chamados de suporte técnico. Projetada com foco em **segurança corporativa**, **isolamento de dados por usuário**, **controle de acesso por perfis (RBAC)** e **documentação interativa via Swagger / OpenAPI**.

> **Status do Projeto:** ✅ Concluído (Backend RESTful pronto para integração com Frontend Web/Mobile ou implantação corporativa).

---

## 💼 Problema Resolvido & Valor de Negócio

Equipes de TI e empresas de prestação de serviços frequentemente perdem o controle de solicitações feitas por e-mail ou mensagens informais. Esta API oferece uma base sólida e escalável para:

* **Centralização e Rastreabilidade:** Registro histórico completo de abertura, atribuição técnica, prioridade e encerramento automático de chamados.
* **Segurança e Privacidade de Dados:** Garantia de que cada cliente visualize e interaja apenas com os seus próprios chamados e dados cadastrais, enquanto técnicos e administradores possuem visão gerencial completa.
* **Pronta para Integração:** Contratos REST padronizados com DTOs e documentação OpenAPI, permitindo conectar facilmente interfaces Web (React, Angular, Vue) ou aplicativos Mobile.

---

## 🚀 Stack Tecnológica

* **Java 21**
* **Spring Boot 4.1.1**
* **Spring Web** (Arquitetura RESTful)
* **Spring Data JPA** (Persistência e mapeamento objeto-relacional)
* **Spring Security + JWT** (Autenticação *stateless* e autorização granular)
* **Bean Validation** (Validação de integridade na camada de entrada)
* **PostgreSQL** (Banco de dados relacional)
* **Springdoc OpenAPI / Swagger UI** (Documentação interativa e testes de endpoints)
* **Lombok** & **Maven**

---

## 🏗️ Arquitetura e Engenharia de Software

O sistema foi estruturado em camadas desacopladas para facilitar manutenção, testes e evolução de novas regras de negócio:

* **`controller`**: Exposição dos endpoints REST, validação de payloads (`@Valid`) e restrições de acesso por perfil (`@PreAuthorize`).
* **`service`**: Núcleo das regras de negócio, isolamento de dados baseado no contexto de segurança (`SecurityContextHolder`) e validações de domínio.
* **`repository`**: Abstração de acesso ao banco de dados via Spring Data JPA e *query methods*.
* **`model`**: Entidades persistentes (`Usuario`, `Chamado`) e enums de negócio (`Perfil`, `Status`, `Prioridade`).
* **`dto`**: Objetos de transferência de dados para proteção das entidades internas e padronização de contratos JSON.
* **`config`**: Configuração da cadeia de filtros de segurança (`SecurityConfig`, `JwtAuthenticationFilter`) e especificação OpenAPI (`OpenApiConfig`).
* **`exceptions`**: Interceptador global de exceções (`ResourceExceptionHandler`) garantindo respostas uniformes (`StandardError`) para erros `400`, `401`, `403` e `404`.

---

## 🔐 Regras de Negócio e Segurança Implementadas

* **Controle de Acesso Baseado em Perfis (RBAC):**
    * **`ADMIN`**: Controle total sobre usuários (criação, edição, listagem e desativação) e chamados.
    * **`TECNICO`**: Gerenciamento completo dos chamados e visualização de usuários para atendimento.
    * **`CLIENTE`**: Isolamento estrito — acessa e edita apenas o próprio cadastro e abre/acompanha exclusivamente os seus chamados.
* **Soft Delete de Usuários:** A exclusão de registros (`DELETE /usuarios/{id}`) realiza inativação lógica (`ativo = false`), mantendo a integridade referencial e o histórico de auditoria dos chamados antigos.
* **Automação de Ciclo de Vida:** A atualização de um chamado para o status `RESOLVIDO` registra automaticamente a `dataFechamento`; em caso de reabertura, o registro é limpo.

---

## 📌 Documentação dos Endpoints

### Autenticação
| Método | Rota | Descrição | Acesso |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/login` | Autentica credenciais e retorna o token Bearer JWT | Público |

### Usuários
| Método | Rota | Descrição | Acesso |
| :--- | :--- | :--- | :--- |
| `GET` | `/usuarios` | Lista todos os usuários ativos | `ADMIN`, `TECNICO` |
| `GET` | `/usuarios/{id}` | Consulta detalhes de um usuário | `ADMIN`, `TECNICO` ou próprio usuário |
| `POST` | `/usuarios` | Cadastra um novo usuário | `ADMIN`, `TECNICO` |
| `PUT` | `/usuarios/{id}` | Atualiza dados cadastrais | `ADMIN`, `TECNICO` ou próprio usuário |
| `DELETE` | `/usuarios/{id}` | Desativa um usuário (*Soft Delete*) | `ADMIN` |

### Chamados
| Método | Rota | Descrição | Acesso |
| :--- | :--- | :--- | :--- |
| `GET` | `/chamados` | Lista chamados (geral para equipe técnica; filtrado para clientes) | Autenticado |
| `GET` | `/chamados/{id}` | Consulta detalhes de um chamado específico | Autenticado (com validação de dono) |
| `POST` | `/chamados` | Registra um novo chamado técnico | Autenticado |
| `PUT` | `/chamados/{id}` | Atualiza status, prioridade, descrição ou técnico responsável | Autenticado (com validação de dono) |
| `DELETE` | `/chamados/{id}` | Remove um chamado | `ADMIN`, `TECNICO` |

---

## ⚙️ Como Executar Localmente (Ambiente de Avaliação)

### Pré-requisitos
* **JDK 21**
* **PostgreSQL**
* **Maven** (ou `./mvnw` incluso)

### Passo a passo

1. **Clone o repositório:**
   ```bash
   git clone https://github.com/ryaneduardoo/helpdesk-api.git
   cd helpdesk-api
   
2. **Configure as variáveis de banco e segurança no src/main/resources/application.properties:**

```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/helpdesk
   spring.datasource.username=seu_usuario
   spring.datasource.password=sua_senha
   spring.jpa.hibernate.ddl-auto=update

   jwt.secret=sua_chave_secreta_jwt
   jwt.expiration=86400000
   ```
3. **Inicie a aplicação:**

```Bash
./mvnw spring-boot:run
```
4. **Explore e teste pelo Swagger UI:**
      Acesse `http://localhost:8080/swagger-ui.html`, gere um token em `POST /auth/login` e utilize o botão **Authorize** para autenticar suas requisições.
---
## 📄 Licenciamento e Uso Comercial
© 2026 **Ryan Eduardo Oliveira Tavares dos Santos.** Todos os direitos reservados.

Este código-fonte está disponível publicamente **exclusivamente para fins de avaliação técnica e portfólio.** Não é permitida a cópia, redistribuição ou utilização comercial sem autorização prévia do autor.
**Interessado em implantar este sistema na sua empresa, solicitar customizações ou contratar desenvolvimento sob medida? Entre em contato pelos canais abaixo.**
---
## 👨‍💻 Autor
Ryan Eduardo Oliveira Tavares dos Santos

Engenheiro de Software | Backend Java & Spring Boot

[LinkedIn](https://www.linkedin.com/in/ryansantos-ti) • [GitHub](https://github.com/ryaneduardoo)