# Command Execution MCP Server

Servidor MCP desenvolvido com Java, Spring Boot e Spring AI. Ele disponibiliza uma lista de tipos de comandos e uma ferramenta para solicitar a execução de um comando pelo seu identificador.

> **Estado atual:** a execução ainda é simulada. `CommandRunner` não inicia processos nem executa comandos no sistema operacional; ele apenas retorna uma resposta de sucesso fictícia. Os tipos disponíveis também estão definidos em memória em `CommandsRepository`.

## Requisitos

- Java 25 e Maven 3.9 ou superior para executar localmente.
- Ou Docker com Docker Compose para executar sem instalar Java e Maven na máquina.

## Como executar

### Com Docker Compose

Na raiz do projeto, execute:

```bash
docker compose up
```

O Compose inicia a aplicação na porta `8080`, monta a pasta do projeto em `/workspace` e mantém o cache do Maven em um volume. Assim, alterações nos arquivos locais ficam visíveis dentro do container.

Para encerrar:

```bash
docker compose down
```

### Localmente

Com Java 25 e Maven instalados:

```bash
mvn spring-boot:run
```

O servidor MCP usa transporte HTTP stateless e fica disponível na porta `8080`. Para parar a aplicação, pressione `Ctrl+C`.

## Conectar um cliente MCP

Configure seu cliente MCP compatível com transporte HTTP para conectar-se a:

```text
http://localhost:8080/mcp
```

O caminho `/mcp` é o endpoint padrão do servidor Spring AI MCP utilizado neste projeto. Consulte a documentação do seu cliente para saber como cadastrar um servidor MCP remoto/local por URL.

## Recursos e ferramentas disponíveis

### Recurso `getCommandTypesToExecute`

Retorna os tipos de comando disponíveis em JSON. Atualmente, a lista contém:

| ID | Descrição |
| --- | --- |
| `1` | Subir nova versão do sistema de autenticação |
| `2` | Subir nova versão do sistema de perguntas e respostas |
| `3` | Subir nova versão do sistema de odontograma |

### Ferramenta `executeCommand`

Recebe o parâmetro inteiro `commandTypeId`, que deve corresponder a um dos IDs listados acima. Exemplo de chamada:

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

## Alterar os tipos disponíveis

Os tipos e seus identificadores são cadastrados em memória no construtor de `CommandsRepository`. `CommandService` localiza o comando pelo ID e encaminha a solicitação para `CommandRunner`.

Para conectar essa camada a uma execução real, implemente o comportamento em `CommandRunner` e revise os controles de segurança antes de expor a ferramenta: restrinja os comandos a uma lista permitida, valide os argumentos e limite as permissões do processo. Não aceite comandos arbitrários fornecidos pelo cliente MCP.
