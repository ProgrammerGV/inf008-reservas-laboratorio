# INF008 2026.2: Reservas de equipamentos de laboratório

Aplicação JavaFX sobre o microkernel da disciplina, com dois plugins e banco MariaDB.

**Dupla:** Gabriel Vinicius Santos de Oliveira e Erick Rocha

## Como executar

Pré-requisitos: JDK 21, Maven 3.9 e Docker com Compose v2. O comando `mvn -v` deve mostrar Java 21.

1. Na pasta deste README, suba o banco:

   ```bash
   docker compose up -d --wait
   ```

2. Entre em `microkernel/`, compile e execute:

   ```bash
   cd microkernel
   mvn install
   mvn exec:java -pl app
   ```

O `mvn install` também roda os testes e grava `ReservationsPlugin.jar` e `LabOperationsPlugin.jar` em `microkernel/plugins/`.

## Configuração do banco

A persistência usa **JDBC direto**, com o MariaDB Connector/J. A conexão é aberta na classe `Transaction`.

| Item | Valor |
| --- | --- |
| URL | `jdbc:mariadb://127.0.0.1:3310/lab_reservations` |
| Usuário | `inf008` |
| Senha | `inf008_local` |

Para mudar a porta ou a senha, defina `INF008_DB_PORT` e `INF008_DB_PASSWORD` como variáveis de ambiente antes de subir o banco e antes de executar a aplicação. A aplicação não lê o arquivo `.env` do Compose.

O esquema e a carga inicial em `db/init/` são os fornecidos, sem ajustes. Para voltar aos dados iniciais, **apagando o que foi gravado**:

```bash
docker compose down --volumes
docker compose up -d --wait
```

O cenário das câmeras fica 14 dias depois da criação do banco, das 10h às 12h.

## Organização

| Módulo | Conteúdo |
| --- | --- |
| `interfaces`, `app` | Microkernel fornecido |
| `lab-core` | Código compartilhado pelos plugins |
| `plugins/reservations` | Plugin **Reservas**: RF1 e RF2 |
| `plugins/laboperations` | Plugin **Operação do Laboratório**: RF3, RF4 e RF5 |

O `lab-core` é dependência do `app` porque o carregador trata todo JAR da pasta `plugins/` como plugin. Dentro dele:

| Pacote | Responsabilidade |
| --- | --- |
| `domain` | Regras: períodos, reservas, manutenções e exceções |
| `service` | `LabService`, com um método para cada requisito |
| `persistence` | Comandos SQL e transações |
| `ui` | `LabView`, base das telas dos dois plugins, e `PeriodInput`, o campo de período |

Mudanças na base fornecida: o plugin de exemplo foi removido e, em `UIController`, o título da janela foi alterado, as abas deixaram de ser fecháveis e os textos dos menus passaram a ser comparados com `equals`.

## Modelo de classes

Imagem pronta em `assets/diagrama-classes.png`.

```mermaid
classDiagram
    class Occupancy {
        <<interface>>
        +blocks(TimeInterval requestedPeriod) boolean
    }
    class Reservation {
        -long id
        -String unitTag
        -ReservationStatus status
        +blocks(TimeInterval requestedPeriod) boolean
        +cancel(Instant now)
    }
    class MaintenanceBlock {
        -String reason
        +blocks(TimeInterval requestedPeriod) boolean
    }
    class TimeInterval {
        -Instant start
        -Instant end
        +overlaps(TimeInterval other) boolean
        +startsAfter(Instant moment) boolean
    }
    class ReservationStatus {
        <<enumeration>>
        CONFIRMED
        CANCELLED
    }
    class LabService {
        +findAvailableUnits(type, period)
        +reserve(requester, unit, period)
        +findReservations(requester)
        +cancelReservation(reservationId)
        +blockForMaintenance(unit, reason, period)
    }
    Occupancy <|.. Reservation
    Occupancy <|.. MaintenanceBlock
    Reservation --> TimeInterval
    MaintenanceBlock --> TimeInterval
    Reservation --> ReservationStatus
    LabService ..> Occupancy : chama blocks
    ReservationsPlugin ..> LabService
    LabOperationsPlugin ..> LabService
```
