# Command Execution MCP Server

Servidor MCP desenvolvido com Java, Spring Boot, Spring AI e MongoDB. Ele disponibiliza uma lista de tipos de comandos e uma ferramenta para solicitar a execução de um comando pelo seu identificador.

> **Estado atual:** os tipos e comandos são consultados no MongoDB. A execução ainda é simulada: `CommandRunner` não inicia processos nem executa comandos no sistema operacional; ele apenas retorna uma resposta de sucesso fictícia.

## Requisitos

- Java 25 e Maven 3.9 ou superior para executar localmente.
- Ou Docker com Docker Compose para executar sem instalar Java e Maven na máquina.

## Como executar

### Com Docker Compose

Na raiz do projeto, execute:

```bash
docker compose up
```

O Compose inicia o MongoDB e a aplicação na porta `8080`, monta a pasta do projeto em `/workspace` e mantém o cache do Maven e os dados do MongoDB em volumes. Assim, alterações nos arquivos locais ficam visíveis dentro do container.

Por padrão, a aplicação usa `mongodb://mongodb:27017/command_execution` dentro do Compose. Para configurar outra URI, defina `MONGODB_URI` antes de iniciar:

```bash
MONGODB_URI='mongodb://usuario:senha@host:27017/command_execution?authSource=admin' docker compose up
```

Para encerrar:

```bash
docker compose down
```

### Localmente

Com Java 25, Maven, e um MongoDB acessível:

```bash
export MONGODB_URI='mongodb://localhost:27017/command_execution'
mvn spring-boot:run
```

O servidor MCP usa transporte HTTP stateless e fica disponível na porta `8080`. Para parar a aplicação, pressione `Ctrl+C`.

A configuração da conexão é lida da variável de ambiente `MONGODB_URI`. Se ela não for definida, o padrão é `mongodb://localhost:27017/command_execution`.

## Conectar um cliente MCP

Configure seu cliente MCP compatível com transporte HTTP para conectar-se a:

```text
http://localhost:8080/mcp
```

O caminho `/mcp` é o endpoint padrão do servidor Spring AI MCP utilizado neste projeto. Consulte a documentação do seu cliente para saber como cadastrar um servidor MCP remoto/local por URL.

## Recursos e ferramentas disponíveis

### Recurso `getCommandTypesToExecute`

Retorna os documentos cadastrados na coleção `command_types` em JSON. Cada documento deve conter `id`, `description` e `commandType`, por exemplo:

```json
{
  "id": 1,
  "description": "Subir nova versão do sistema de autenticação",
  "commandType": "subir sistema de autenticação"
}
```

### Ferramenta `executeCommand`

Recebe o parâmetro inteiro `commandTypeId`, que deve corresponder ao campo `commandTypeId` de um documento na coleção `commands`. Cada documento deve conter `commandTypeId`, `description` e `command`, por exemplo:

```json
{
  "commandTypeId": 1,
  "description": "Subir nova versão do sistema de autenticação",
  "command": "subir sistema de autenticação"
}
```

Exemplo de chamada da ferramenta:

```json
{
  "commandTypeId": 1
}
```

No estado atual, a ferramenta retorna uma mensagem simulada, por exemplo:

```json
{
  "title": "Command executed: Subir nova versão do sistema de autenticação",
  "description": "Command executed successfully."
}
```

Um identificador desconhecido retorna uma mensagem informando que o comando não foi encontrado.

## Testes

Para executar os testes automatizados:

```bash
mvn test
```

## Configuração SSH (variáveis de ambiente)

O serviço `SshCommandService` permite executar comandos remotos via SSH usando as variáveis de ambiente abaixo (também listadas em `.env.example` e repassadas no `docker-compose.yml`):

| Variável                       | Obrigatória       | Padrão  | Descrição                                                     |
| ------------------------------ | ----------------- | ------- | ------------------------------------------------------------- |
| `SSH_HOST`                     | Sim               | —       | Endereço do servidor SSH                                      |
| `SSH_PORT`                     | Não               | `22`    | Porta SSH                                                     |
| `SSH_USERNAME`                 | Sim               | —       | Usuário para autenticação                                     |
| `SSH_PASSWORD`                 | Se não usar chave | —       | Senha SSH                                                     |
| `SSH_PRIVATE_KEY_PATH`         | Se não usar senha | —       | Caminho para a chave privada SSH                              |
| `SSH_PRIVATE_KEY_PASSPHRASE`   | Não               | —       | Passphrase da chave privada                                   |
| `SSH_KNOWN_HOSTS_PATH`         | Não               | —       | Caminho do arquivo `known_hosts`                              |
| `SSH_STRICT_HOST_KEY_CHECKING` | Não               | `yes`   | Política de verificação de chave do host (`yes`, `no`, `ask`) |
| `SSH_CONNECT_TIMEOUT_MS`       | Não               | `10000` | Timeout de conexão em milissegundos                           |
| `SSH_COMMAND_TIMEOUT_MS`       | Não               | `30000` | Timeout de execução do comando em milissegundos               |

A validação dessas variáveis ocorre apenas quando `SshCommandService.execute(...)` é chamado, permitindo que a aplicação e os testes iniciem sem conexão SSH configurada.

## Configuração SSH (variáveis de ambiente)

O serviço `SshCommandService` permite executar comandos remotos via SSH usando as variáveis de ambiente abaixo (também listadas em `.env.example` e repassadas no `docker-compose.yml`):

| Variável                       | Obrigatória       | Padrão  | Descrição                                                     |
| ------------------------------ | ----------------- | ------- | ------------------------------------------------------------- |
| `SSH_HOST`                     | Sim               | —       | Endereço do servidor SSH                                      |
| `SSH_PORT`                     | Não               | `22`    | Porta SSH                                                     |
| `SSH_USERNAME`                 | Sim               | —       | Usuário para autenticação                                     |
| `SSH_PASSWORD`                 | Se não usar chave | —       | Senha SSH                                                     |
| `SSH_PRIVATE_KEY_PATH`         | Se não usar senha | —       | Caminho para a chave privada SSH                              |
| `SSH_PRIVATE_KEY_PASSPHRASE`   | Não               | —       | Passphrase da chave privada                                   |
| `SSH_KNOWN_HOSTS_PATH`         | Não               | —       | Caminho do arquivo `known_hosts`                              |
| `SSH_STRICT_HOST_KEY_CHECKING` | Não               | `yes`   | Política de verificação de chave do host (`yes`, `no`, `ask`) |
| `SSH_CONNECT_TIMEOUT_MS`       | Não               | `10000` | Timeout de conexão em milissegundos                           |
| `SSH_COMMAND_TIMEOUT_MS`       | Não               | `30000` | Timeout de execução do comando em milissegundos               |

A validação dessas variáveis ocorre apenas quando `SshCommandService.execute(...)` é chamado, permitindo que a aplicação e os testes iniciem sem conexão SSH configurada.

## Configuração da conexão

A URI é configurada pela variável de ambiente `MONGODB_URI` (por exemplo, `mongodb://localhost:27017/command_execution`). Ela aceita as opções padrão do driver MongoDB, incluindo autenticação e parâmetros TLS.

## Cadastrar dados de exemplo

As coleções `command_types` e `commands` começam vazias. Para inserir os três exemplos iniciais usando o MongoDB do Compose, abra um shell:

```bash
docker compose exec mongodb mongosh command_execution
```

No prompt do `mongosh`, execute:

```javascript
db.command_types.insertMany([
  {
    id: 1,
    description: "Subir nova versão do sistema de autenticação",
    commandType: "subir sistema de autenticação",
  },
  {
    id: 2,
    description: "Subir nova versão do sistema de perguntas e respostas",
    commandType: "Subir sistema de perguntas e respostas",
  },
  {
    id: 3,
    description: "Subir nova versão do sistema de odontograma",
    commandType: "Subir sistema de odontograma",
  },
]);

db.commands.insertMany([
  {
    commandTypeId: 1,
    description: "Subir nova versão do sistema de autenticação",
    command: "Subir sistema de autenticação",
  },
  {
    commandTypeId: 2,
    description: "Subir nova versão do sistema de perguntas e respostas",
    command: "Subir sistema de perguntas e respostas",
  },
  {
    commandTypeId: 3,
    description: "Subir nova versão do sistema de odontograma",
    command: "Subir sistema de odontograma",
  },
]);
```

Execute os `insertMany` apenas uma vez para evitar duplicar os documentos.

Para conectar a camada a uma execução real, implemente o comportamento em `CommandRunner` e revise os controles de segurança antes de expor a ferramenta: restrinja os comandos a uma lista permitida, valide os argumentos e limite as permissões do processo. Não aceite comandos arbitrários fornecidos pelo cliente MCP.
