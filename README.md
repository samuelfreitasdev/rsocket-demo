**English** | [Português](README.pt-BR.md)

# RSocket Demo

[![CI](https://github.com/samuelfreitasdev/rsocket-demo/actions/workflows/ci.yml/badge.svg)](https://github.com/samuelfreitasdev/rsocket-demo/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A proof of concept of the four [RSocket](https://rsocket.io) interaction models, written in Kotlin with
[rsocket-java](https://github.com/rsocket/rsocket-java) and Reactor.

> This is a study project, not production code: plain TCP on `localhost`, no authentication, no TLS and no
> resumption.

## Interaction models

| Model             | What the demo does                                       | Client                                                                          |
|-------------------|----------------------------------------------------------|---------------------------------------------------------------------------------|
| Request-Response  | The server echoes the payload back                       | [`ReqResClient`](src/main/kotlin/br/com/sf/rsocket/client/ReqResClient.kt)       |
| Fire-and-Forget   | The client pushes velocity readings without a reply      | [`FireNForgetClient`](src/main/kotlin/br/com/sf/rsocket/client/FireNForgetClient.kt) |
| Request-Stream    | A client subscribes to the readings the server receives  | [`ReqStreamClient`](src/main/kotlin/br/com/sf/rsocket/client/ReqStreamClient.kt) |
| Channel           | Client and server play a game, shooting at each other    | [`ChannelClient`](src/main/kotlin/br/com/sf/rsocket/client/ChannelClient.kt)     |

The server side of all four is in [`Server`](src/main/kotlin/br/com/sf/rsocket/server/Server.kt).

## Requirements

JDK 21. Gradle comes with the wrapper.

## How to run

Build and run the tests, which exercise each interaction model against a real server:

```shell
./gradlew build
```

Start only the server, on `localhost:7101`, and stop it with `Ctrl+C`:

```shell
./gradlew run
```

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

[MIT](LICENSE)
