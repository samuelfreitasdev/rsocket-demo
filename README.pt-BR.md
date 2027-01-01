[English](README.md) | **Português**

# RSocket Demo

[![CI](https://github.com/samuelfreitasdev/rsocket-demo/actions/workflows/ci.yml/badge.svg)](https://github.com/samuelfreitasdev/rsocket-demo/actions/workflows/ci.yml)
[![Licença: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

Uma prova de conceito dos quatro modelos de interação do [RSocket](https://rsocket.io), escrita em Kotlin com
[rsocket-java](https://github.com/rsocket/rsocket-java) e Reactor.

> Este é um projeto de estudo, não código de produção: TCP puro em `localhost`, sem autenticação, sem TLS e sem
> retomada de conexão.

## Modelos de interação

| Modelo            | O que a demo faz                                         | Cliente                                                                         |
|-------------------|----------------------------------------------------------|---------------------------------------------------------------------------------|
| Request-Response  | O servidor devolve o payload recebido                    | [`ReqResClient`](src/main/kotlin/br/com/sf/rsocket/client/ReqResClient.kt)       |
| Fire-and-Forget   | O cliente envia leituras de velocidade sem resposta      | [`FireNForgetClient`](src/main/kotlin/br/com/sf/rsocket/client/FireNForgetClient.kt) |
| Request-Stream    | Um cliente assina as leituras que o servidor recebe      | [`ReqStreamClient`](src/main/kotlin/br/com/sf/rsocket/client/ReqStreamClient.kt) |
| Channel           | Cliente e servidor jogam, atirando um no outro           | [`ChannelClient`](src/main/kotlin/br/com/sf/rsocket/client/ChannelClient.kt)     |

O lado do servidor dos quatro está em [`Server`](src/main/kotlin/br/com/sf/rsocket/server/Server.kt).

## Requisitos

JDK 21. O Gradle vem com o wrapper.

## Como rodar

Compile e rode os testes, que exercitam cada modelo de interação contra um servidor de verdade:

```shell
./gradlew build
```

Suba só o servidor, em `localhost:7101`, e pare com `Ctrl+C`:

```shell
./gradlew run
```

## Como contribuir

Veja o [CONTRIBUTING.md](CONTRIBUTING.md).

## Licença

[MIT](LICENSE)
