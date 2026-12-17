# API de agendamento

Validação de dados, proteção de regras de negócio, controlar estados e testar os cenários sem depender do banco real.

Usado:
Java 17;
Spring Boot;
Docker;
JUnit;
Mockito.

## Regras de negócio e testes

| Regra | Como foi implementada | Cenários cobertos |
|---|---|---|
| Horários válidos | O atendimento deve começar às 08:00 ou depois, terminar até 18:00, durar ao menos 30 minutos e ocorrer no mesmo dia. O fim também precisa ser posterior ao início. | Rejeição antes da abertura, após o fechamento, com duração inferior ao mínimo e atravessando dias. |
| Agendamento futuro | A criação exige que o início esteja no futuro e com pelo menos 24 horas de antecedência. | Rejeição de horários passados e de agendamentos com menos de 24 horas. |
| Sem sobreposição | Antes de salvar, o service consulta agendamentos ativos que se sobreponham ao intervalo para o profissional e para o cliente. | Rejeição de conflito para cada um deles; o agendamento não é salvo quando há conflito. |
| Limite por cliente | O cliente pode ter no máximo dois agendamentos com status `AGENDADO`. Cancelados não entram na contagem. | Rejeição quando já existem dois agendamentos ativos. |
| Cancelamento | O cancelamento muda o status para `CANCELADO`; só é permitido para agendamentos ativos e com pelo menos 24 horas de antecedência. | Cancelamento futuro permitido; bloqueio para atendimento iniciado e para prazo inferior a 24 horas. |
| CPF do cliente | O CPF é obrigatório, validado e usado para impedir duplicidade. Ele não faz parte do DTO de resposta. | Validação de CPF inválido e conflito de CPF duplicado; respostas verificadas sem o campo `cpf`. |
| Exclusão de cliente ou profissional | A exclusão é bloqueada quando há agendamentos associados, para não quebrar as referências. | Exclusão permitida sem agendamentos e bloqueada quando existem agendamentos. |

As regras de agendamento ficam no `AgendamentoService`, em vez de depender apenas da validação de entrada. Assim, também são verificadas quando o service é chamado fora do controller.

## Testes

Os testes de service usam JUnit 5 e Mockito para simular os repositories. Isso permite testar decisões e interações sem precisar preencher o banco de dados.

Os testes dos controllers usam `MockMvc` standalone, serviços mockados e o `GlobalExceptionHandler`. Eles verificam os status HTTP, os dados JSON, a validação dos DTOs e o formato das respostas de erro. Não dependem de `@Autowired` nem iniciam o contexto completo da aplicação.

O projeto também tem um teste de carregamento do contexto Spring. Ele usa H2 em memória, assim como qualquer teste que precise inicializar o banco; o MySQL do Docker é reservado para executar a aplicação localmente.

Na última execução da suíte completa, foram aprovados 52 testes.

## Endpoints disponíveis

| Recurso | Operações |
|---|---|
| `/clientes` | `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/profissionais` | `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `DELETE /{id}` |
| `/agendamentos` | `POST`, `GET`, `DELETE /{id}` |

O `DELETE` de agendamentos representa cancelamento lógico: não remove o registro, apenas altera seu status. Não há atualização de agendamento nesta versão.

Os controllers retornam `201 Created` ao cadastrar e `204 No Content` ao excluir/cancelar. As exceções são convertidas pelo tratamento global: entidade inexistente em `404`, argumentos inválidos em `400`, conflitos de estado ou integridade em `409` e erros de validação dos DTOs em `400`.

## Executar localmente

Requisitos: Java 17 ou superior e um banco de dados SQL comum.

O Hibernate está configurado para atualizar o schema (`ddl-auto=update`). Para os testes, `src/test/resources/application.properties` substitui a conexão por H2 em memória e recria o schema a cada execução.

## Escopo atual

O cadastro de profissionais ainda não verifica duplicidade; isso foi deixado para uma etapa futura. Não há autenticação, autorização, pagamentos ou cobrança por cancelamento tardio. Neste momento, o cancelamento fora do prazo é bloqueado.
