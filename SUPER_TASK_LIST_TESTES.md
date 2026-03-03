# Super Task List de Testes Automatizados

Objetivo: criar um plano de trabalho completo para elevar a confiabilidade da API `energy-safe` com foco exclusivo em testes automatizados.  
Regra do plano: nenhuma tarefa inclui desenvolvimento de feature de negocio; somente testes, infraestrutura de testes e instrumentacao de qualidade.

## Status de execucao nesta instancia

- Ultimo comando validado: `.\mvnw.cmd test "-Djacoco.skip=true"` -> `BUILD SUCCESS` (38 testes).
- Bloqueio tecnico atual para cobertura com JaCoCo ativo: runtime Java local (JBR) sem suporte completo para agent attachment; por isso a task T9 esta implementada no `pom.xml`, mas a execucao de cobertura esta pendente de JDK full.

## Como usar este backlog

- Cada item e uma atividade implementavel manualmente por dev.
- As tasks podem ser quebradas em subtasks no board da sprint.
- Ordem recomendada: Fundacao -> Unitarios -> Integracao -> Seguranca -> Contrato/E2E -> Nao-funcionais -> Governanca.

## Criterios globais de pronto (Definition of Done de testes)

- Testes reproduziveis local e CI.
- Sem dependencias externas nao-controladas.
- Sem flakiness.
- Dados de teste isolados entre cenarios.
- Assertions de comportamento, status HTTP, payload e efeitos colaterais.
- Nomes de teste descritivos (`given_when_then`).
- Cobertura de codigo e cobertura de cenarios reportadas.

---

## EPIC 1 - Fundacao e infraestrutura de testes

### [ ] T1 - Estruturar piramide de testes do projeto
Implementacao manual: criar documentacao tecnica de estrategia (unitario, integracao, e2e), mapear quais classes entram em cada camada e configurar convencao de pastas/pacotes de teste.
Critérios de aceite: documento versionado no repo; dev novo consegue saber onde criar cada tipo de teste sem duvida.

### [x] T2 - Padronizar stack de testes Spring
Implementacao manual: consolidar uso de `JUnit 5`, `Spring Boot Test`, `MockMvc`, `Mockito`, `AssertJ`, `spring-security-test`.
Critérios de aceite: dependencias de teste consistentes e sem duplicidade desnecessaria.

### [ ] T3 - Definir estrategia de banco para teste de integracao
Implementacao manual: decidir e implementar ambiente de teste com banco Oracle compatibilizado (Testcontainers, container dedicado ou schema efemero) sem uso de base compartilhada.
Critérios de aceite: rodar suite de integracao sem depender de ambiente manual.

### [x] T4 - Configurar profile `test`
Implementacao manual: criar configuracoes de teste separadas (porta randomica, datasource de teste, Flyway habilitado para teste, logs controlados).
Critérios de aceite: execucao `test` nao usa credenciais de producao.

### [ ] T5 - Criar factories/builders de dados de teste
Implementacao manual: padronizar criacao de usuarios, tokens e registros de consumo com objetos builders reaproveitaveis.
Critérios de aceite: eliminacao de fixtures duplicadas e melhora de legibilidade.

### [ ] T6 - Introduzir utilitario para token JWT de teste
Implementacao manual: criar helper para gerar tokens validos/invalidos/expirados durante testes.
Critérios de aceite: cenarios de seguranca cobertos sem duplicar logica em cada classe.

### [ ] T7 - Isolamento de estado entre testes
Implementacao manual: garantir limpeza de banco/contexto entre cenarios (rollback transacional, truncate controlado, contexto isolado quando necessario).
Critérios de aceite: ordem de execucao nao altera resultado.

### [ ] T8 - Definir convencao de nomes e tags de teste
Implementacao manual: aplicar tags (`unit`, `integration`, `security`, `contract`, `slow`) e nomenclatura padrao.
Critérios de aceite: selecao de suites por tag funcionando local/CI.

### [ ] T9 - Instrumentar relatorio de cobertura
Implementacao manual: configurar Jacoco com relatorio HTML/XML e agregacao por pacote.
Critérios de aceite: cobertura visivel por classe/metodo no pipeline.

### [ ] T10 - Gate minimo de qualidade em CI
Implementacao manual: bloquear merge se testes falharem ou cobertura cair abaixo do limiar definido por sprint.
Critérios de aceite: pipeline falha automaticamente quando gate nao atendido.

---

## EPIC 2 - Testes unitarios de dominio e servicos

### [x] T11 - Cobrir `RegistroConsumoService.listar`
Implementacao manual: mockar repository e validar mapeamento completo para DTO, inclusive lista vazia e multiplos elementos.
Critérios de aceite: asserts de tamanho, ordem e campos.

### [x] T12 - Cobrir `RegistroConsumoService.buscarPorId` sucesso
Implementacao manual: validar retorno DTO quando repository encontra entidade.
Critérios de aceite: todos os campos mapeados corretamente.

### [x] T13 - Cobrir `RegistroConsumoService.buscarPorId` erro
Implementacao manual: testar lancamento de `ResourceNotFoundException` quando ID inexistente.
Critérios de aceite: mensagem e tipo de excecao validados.

### [x] T14 - Cobrir `RegistroConsumoService.cadastrar`
Implementacao manual: validar que `id` e ignorado na entrada e definido no retorno apos `save`.
Critérios de aceite: repository chamado uma vez; DTO final consistente.

### [x] T15 - Cobrir `RegistroConsumoService.atualizar` sucesso
Implementacao manual: garantir atualizacao de `local`, `consumoKwh`, `dataHora`, `alerta`.
Critérios de aceite: entidade persistida com novos valores.

### [x] T16 - Cobrir `RegistroConsumoService.atualizar` id inexistente
Implementacao manual: validar excecao quando repository nao encontra registro.
Critérios de aceite: nenhum `save` executado.

### [x] T17 - Cobrir `RegistroConsumoService.deletar` sucesso
Implementacao manual: validar fluxo `existsById -> deleteById`.
Critérios de aceite: delete chamado apenas quando existe.

### [x] T18 - Cobrir `RegistroConsumoService.deletar` inexistente
Implementacao manual: validar excecao ao deletar registro ausente.
Critérios de aceite: `deleteById` nao chamado.

### [x] T19 - Cobrir `AuthenticationService.register`
Implementacao manual: mockar encoder, repository e jwt; validar hash de senha e role.
Critérios de aceite: token retornado e usuario persistido com senha criptografada.

### [x] T20 - Cobrir `AuthenticationService.authenticate` sucesso
Implementacao manual: validar chamada ao `AuthenticationManager`, carga do usuario e emissao de token.
Critérios de aceite: ordem logica do fluxo validada com mocks.

### [x] T21 - Cobrir `AuthenticationService.authenticate` usuario ausente
Implementacao manual: simular autenticacao aceita e repository sem usuario; validar excecao.
Critérios de aceite: tipo e mensagem esperados.

### [x] T22 - Cobrir `CustomUserDetailsService.loadUserByUsername` sucesso
Implementacao manual: validar retorno de `UserDetails` com authorities corretas.
Critérios de aceite: role transformada em `ROLE_*`.

### [x] T23 - Cobrir `CustomUserDetailsService.loadUserByUsername` erro
Implementacao manual: validar `UsernameNotFoundException`.
Critérios de aceite: mensagem inclui username consultado.

---

## EPIC 3 - Testes unitarios de seguranca/JWT

### [x] T24 - Cobrir `JwtService.init` com chave valida
Implementacao manual: injetar secret base64 >= 256 bits e validar criacao de key.
Critérios de aceite: nao lanca excecao.

### [x] T25 - Cobrir `JwtService.init` com chave curta
Implementacao manual: validar `IllegalArgumentException` para secret invalido.
Critérios de aceite: mensagem de erro validada.

### [x] T26 - Cobrir `JwtService.generateToken`
Implementacao manual: validar `subject`, expiracao, claim `roles` e assinatura HS256.
Critérios de aceite: token decodificavel com dados esperados.

### [x] T27 - Cobrir `JwtService.extractUsername`
Implementacao manual: gerar token valido e extrair subject.
Critérios de aceite: username correto retornado.

### [x] T28 - Cobrir `JwtService.isTokenValid` token valido
Implementacao manual: comparar token + userDetails correspondentes.
Critérios de aceite: retorna `true`.

### [x] T29 - Cobrir `JwtService.isTokenValid` token de outro usuario
Implementacao manual: validar retorno `false` quando subject difere.
Critérios de aceite: mismatch detectado.

### [x] T30 - Cobrir `JwtService.isTokenValid` token expirado
Implementacao manual: gerar token com expiracao curta/retroativa.
Critérios de aceite: retorna `false`.

### [x] T31 - Cobrir `JwtAuthenticationFilter` sem header
Implementacao manual: garantir continuidade da cadeia sem autenticar contexto.
Critérios de aceite: `SecurityContext` permanece vazio.

### [x] T32 - Cobrir `JwtAuthenticationFilter` header sem prefixo Bearer
Implementacao manual: validar bypass do filtro.
Critérios de aceite: cadeia segue sem autenticar.

### [x] T33 - Cobrir `JwtAuthenticationFilter` token invalido
Implementacao manual: simular token malformado e validar limpeza de contexto.
Critérios de aceite: sem excecao propagada, request segue.

### [x] T34 - Cobrir `JwtAuthenticationFilter` token valido
Implementacao manual: simular token valido e user existente; validar autenticacao no contexto com authorities.
Critérios de aceite: principal e authorities preenchidos.

### [x] T35 - Cobrir `SecurityConfig` beans principais
Implementacao manual: testar criacao de `PasswordEncoder`, `AuthenticationProvider`, `AuthenticationManager`.
Critérios de aceite: tipos corretos e wiring funcional.

---

## EPIC 4 - Testes de controller (slice tests com MockMvc)

### [x] T36 - `AuthController /auth/register` payload valido
Implementacao manual: validar status 200 e retorno de `token`.
Critérios de aceite: service chamado com payload esperado.

### [x] T37 - `AuthController /auth/register` payload invalido
Implementacao manual: cenarios de campos obrigatorios ausentes.
Critérios de aceite: status 400 e mensagens de validacao.

### [x] T38 - `AuthController /auth/login` sucesso
Implementacao manual: validar retorno token.
Critérios de aceite: contrato JSON correto.

### [x] T39 - `AuthController /auth/login` payload invalido
Implementacao manual: testar username/password em branco.
Critérios de aceite: 400 e sem chamada de autenticacao.

### [ ] T40 - `WhoiamController /whoiam` publico
Implementacao manual: garantir acesso sem token.
Critérios de aceite: status 200 e body `"whoiam"`.

### [x] T41 - `RegistroConsumoController GET /consumo` autorizado
Implementacao manual: simular usuario `USER` e `ADMIN`.
Critérios de aceite: 200 nos dois perfis.

### [x] T42 - `RegistroConsumoController GET /consumo` sem token
Implementacao manual: requisicao anonima.
Critérios de aceite: 401.

### [x] T43 - `RegistroConsumoController POST /consumo` como ADMIN
Implementacao manual: payload valido com role permitida.
Critérios de aceite: 200 e body com DTO criado.

### [x] T44 - `RegistroConsumoController POST /consumo` como USER
Implementacao manual: role insuficiente.
Critérios de aceite: 403.

### [x] T45 - `RegistroConsumoController PUT /consumo/{id}` autorizado
Implementacao manual: `USER` e `ADMIN` podem atualizar.
Critérios de aceite: 200 em ambos.

### [x] T46 - `RegistroConsumoController DELETE /consumo/{id}` controle de role
Implementacao manual: validar `ADMIN=204`, `USER=403`, anonimo=401.
Critérios de aceite: matriz de autorizacao completa.

### [x] T47 - Validacao de payload de consumo
Implementacao manual: testar `local` vazio, `consumoKwh` nulo, `dataHora` nulo.
Critérios de aceite: 400 e mensagens de erro.

---

## EPIC 5 - Testes de integracao (app + seguranca + banco + flyway)

### [x] T48 - Subida completa do contexto com profile test
Implementacao manual: teste de smoke com app completa e dependencias reais de teste.
Critérios de aceite: contexto sobe com Flyway aplicado.

### [ ] T49 - Verificar execucao das migracoes Flyway em base limpa
Implementacao manual: iniciar banco vazio e validar criacao de tabelas/sequences.
Critérios de aceite: schema final esperado.

### [x] T50 - Integracao `/auth/register` persiste usuario
Implementacao manual: chamada real HTTP + verificacao no banco.
Critérios de aceite: senha persistida em hash e role correta.

### [x] T51 - Integracao `/auth/login` com credencial valida
Implementacao manual: seed de usuario + login real.
Critérios de aceite: token valido retornado.

### [x] T52 - Integracao `/auth/login` com senha invalida
Implementacao manual: validar resposta de nao autorizado.
Critérios de aceite: status coerente com politica de seguranca.

### [x] T53 - Integracao `/consumo` fluxo CRUD completo
Implementacao manual: criar -> buscar -> listar -> atualizar -> deletar -> confirmar ausencia.
Critérios de aceite: estado do banco consistente em todas as etapas.

### [x] T54 - Integracao de autorizacao por perfil em rotas de consumo
Implementacao manual: matriz real `ADMIN`, `USER`, anonimo em todos os metodos.
Critérios de aceite: status 200/204/401/403 conforme esperado.

### [ ] T55 - Integracao de token expirado
Implementacao manual: usar token com expiracao vencida.
Critérios de aceite: acesso negado nas rotas protegidas.

### [x] T56 - Integracao de token malformado
Implementacao manual: enviar bearer invalido.
Critérios de aceite: request rejeitado sem quebrar app.

### [x] T57 - Integracao de `ResourceNotFoundException` em busca por ID
Implementacao manual: chamar `GET /consumo/{id}` para ID inexistente.
Critérios de aceite: confirmar comportamento atual de erro e documentar gap de handler global.

### [ ] T58 - Integracao de concorrencia em atualizacao/delecao
Implementacao manual: simular requests concorrentes no mesmo recurso.
Critérios de aceite: sistema responde de forma deterministica (mesmo sem lock otimista).

### [ ] T59 - Integracao de serializacao `LocalDateTime`
Implementacao manual: validar formatos JSON aceitos/rejeitados e timezone.
Critérios de aceite: contrato temporal definido e validado.

---

## EPIC 6 - Testes de contrato e regressao de API

### [ ] T60 - Snapshot de contrato OpenAPI
Implementacao manual: validar que `v3/api-docs` nao sofre quebra acidental de contrato.
Critérios de aceite: diff de contrato detecta mudancas.

### [ ] T61 - Testes de contrato dos payloads de autenticacao
Implementacao manual: schema tests para request/response de login e registro.
Critérios de aceite: tipos e campos obrigatorios validados.

### [ ] T62 - Testes de contrato dos payloads de consumo
Implementacao manual: schema tests para DTO de leitura e escrita.
Critérios de aceite: campos obrigatorios e tipos cobertos.

### [ ] T63 - Regressao de codigos HTTP por endpoint
Implementacao manual: suite que fixa matriz endpoint x status esperado.
Critérios de aceite: qualquer alteracao involuntaria quebra teste.

### [ ] T64 - Regressao de regras de autorizacao
Implementacao manual: suite dedicada para impedir afrouxamento de seguranca.
Critérios de aceite: cobertura de todas as rotas/methods sensiveis.

---

## EPIC 7 - Testes negativos e bordas de entrada

### [ ] T65 - Fuzz leve em campos string (`username`, `local`)
Implementacao manual: entradas vazias, longas, com caracteres especiais e unicode.
Critérios de aceite: API responde sem 500 e com validacao adequada.

### [ ] T66 - Borda numerica em `consumoKwh`
Implementacao manual: testar `0`, negativo, muito alto, decimal extremo, `NaN` textual.
Critérios de aceite: comportamento definido/documentado por teste.

### [ ] T67 - Borda temporal em `dataHora`
Implementacao manual: datas antigas/futuras/extremas/formato invalido.
Critérios de aceite: parser e validacoes sob controle.

### [ ] T68 - JSON invalido e content-type incorreto
Implementacao manual: enviar payload malformado e `Content-Type` inesperado.
Critérios de aceite: status coerente, sem stacktrace exposto.

### [ ] T69 - Header Authorization com variacoes invalidas
Implementacao manual: `Bearer` sem token, token com espaco extra, prefixo lower-case.
Critérios de aceite: regra de parsing consistente.

### [ ] T70 - Path variable invalida em `/consumo/{id}`
Implementacao manual: id nao numerico, negativo, zero, muito grande.
Critérios de aceite: respostas previsiveis.

---

## EPIC 8 - Testes de resiliencia e confiabilidade

### [ ] T71 - Comportamento com indisponibilidade de banco
Implementacao manual: simular falha de conexao e validar resposta/erro.
Critérios de aceite: falha controlada sem travamento.

### [ ] T72 - Recuperacao apos reconexao de banco
Implementacao manual: derrubar/subir dependencia de banco durante testes controlados.
Critérios de aceite: app retoma funcionamento sem restart quando aplicavel.

### [ ] T73 - Testar idempotencia observavel de operacoes seguras
Implementacao manual: repetir GET e DELETE em cenarios previsiveis.
Critérios de aceite: efeitos esperados sem inconsistencias.

### [ ] T74 - Testar comportamento sob carga funcional basica
Implementacao manual: smoke de carga para endpoints principais com volume moderado.
Critérios de aceite: sem erros 5xx inesperados.

### [ ] T75 - Testar estabilidade da suite (repeat runs)
Implementacao manual: executar suite N vezes consecutivas em CI.
Critérios de aceite: taxa de falha intermitente zero.

---

## EPIC 9 - Performance de API (automatizada)

### [ ] T76 - Baseline de latencia por endpoint critico
Implementacao manual: medir p50/p95/p99 em cenarios controlados de teste.
Critérios de aceite: baseline registrada e versionada.

### [ ] T77 - Regressao de performance em autenticacao
Implementacao manual: teste automatizado de throughput/login com limites acordados.
Critérios de aceite: alertar quando degradar acima do threshold.

### [ ] T78 - Regressao de performance em CRUD de consumo
Implementacao manual: testes de leitura e escrita com dados representativos.
Critérios de aceite: limites de resposta definidos por ambiente.

---

## EPIC 10 - Seguranca ofensiva automatizada (escopo API)

### [ ] T79 - Teste de bypass de autorizacao por manipulacao de role no token
Implementacao manual: gerar token adulterado ou assinado com chave errada.
Critérios de aceite: acesso negado.

### [ ] T80 - Teste de replay de token
Implementacao manual: reutilizar mesmo token em multiplas chamadas e janelas de tempo.
Critérios de aceite: comportamento documentado conforme politica atual.

### [ ] T81 - Teste de forca bruta controlada em login
Implementacao manual: sequencia de tentativas invalidas automatizadas.
Critérios de aceite: identificar e registrar ausencia/presenca de mecanismo de rate limit.

### [ ] T82 - Testes de injecao em campos de entrada
Implementacao manual: payloads com tentativa de SQL/script injection.
Critérios de aceite: sem execucao indevida e sem falha 500.

### [ ] T83 - Teste de exposicao de erro sensivel
Implementacao manual: provocar excecoes e validar se resposta nao vaza detalhes internos.
Critérios de aceite: erro sanitizado no payload.

---

## EPIC 11 - Qualidade semantica de dados

### [ ] T84 - Validar persistencia correta de boolean `alerta`
Implementacao manual: testar true/false/null e round-trip banco -> API.
Critérios de aceite: sem conversao inesperada.

### [ ] T85 - Validar consistencia de mapeamento Entity <-> DTO
Implementacao manual: suite dedicada a verificar todos os campos em cada metodo de mapeamento.
Critérios de aceite: nenhuma perda ou troca de valor.

### [ ] T86 - Validar comportamento com lista grande em `GET /consumo`
Implementacao manual: seed massivo e verificacao de resposta completa.
Critérios de aceite: sem truncamento silencioso.

---

## EPIC 12 - Testes de pipeline e governanca de qualidade

### [ ] T87 - Separar estagios CI por tipo de teste
Implementacao manual: `unit` rapido, `integration` medio, `security/contract` dedicado.
Critérios de aceite: feedback rapido sem perder cobertura.

### [ ] T88 - Publicar artefatos de teste no CI
Implementacao manual: anexar relatorios JUnit, cobertura, logs e snapshots de contrato.
Critérios de aceite: investigacao de falha feita direto no pipeline.

### [ ] T89 - Automatizar retentativa controlada para testes flaky (temporario)
Implementacao manual: aplicar retry somente em testes marcados e monitorar remocao.
Critérios de aceite: politica documentada para nao mascarar defeito real.

### [ ] T90 - Relatorio semanal de lacunas de cobertura de cenario
Implementacao manual: gerar dashboard com matriz endpoint x casos positivos/negativos/autorizacao.
Critérios de aceite: backlog de lacunas atualizado automaticamente.

---

## EPIC 13 - Testes orientados a mutacao

### [ ] T91 - Configurar mutation testing (PIT ou equivalente)
Implementacao manual: rodar mutacao nos pacotes de service/security.
Critérios de aceite: relatorio de mutantes mortos vs vivos disponivel.

### [ ] T92 - Aumentar kill rate de mutantes em servicos
Implementacao manual: criar testes faltantes para operadores logicos e condicoes de excecao.
Critérios de aceite: meta de kill rate definida e atingida por sprint.

### [ ] T93 - Aumentar kill rate de mutantes em seguranca
Implementacao manual: reforcar testes que detectam alteracoes indevidas na validacao JWT e autorizacao.
Critérios de aceite: mutantes criticos de seguranca eliminados.

---

## EPIC 14 - Backlog de cobertura total por classe

### [ ] T94 - Cobertura total de `controller/*`
Implementacao manual: garantir testes para todos os metodos publicos e cenarios de erro/autorizacao.
Critérios de aceite: 100% linhas/metodos em controllers.

### [ ] T95 - Cobertura total de `service/*`
Implementacao manual: cobrir fluxo feliz e excecoes para cada metodo.
Critérios de aceite: 100% linhas/metodos em services.

### [ ] T96 - Cobertura total de `security/*`
Implementacao manual: cobrir filtro, servico JWT e configuracao.
Critérios de aceite: 100% linhas/metodos no pacote.

### [ ] T97 - Cobertura total de `exception/*`
Implementacao manual: testar construtores/comportamento de excecoes customizadas.
Critérios de aceite: pacote com cobertura completa.

### [ ] T98 - Cobertura total de `config/*`
Implementacao manual: validar beans e contratos expostos por configuracao (ex.: OpenAPI).
Critérios de aceite: cobertura integral do pacote.

### [ ] T99 - Cobertura de repositorios com testes de consulta
Implementacao manual: testar `findByUsername` e operacoes basicas em ambiente real de teste.
Critérios de aceite: queries funcionando como esperado.

### [ ] T100 - Cobertura de contrato OpenAPI final
Implementacao manual: validar endpoints, seguranca e schemas publicados batem com implementacao.
Critérios de aceite: contrato versionado sem drift.

---

## EPIC 15 - Encerramento e hardening final

### [ ] T101 - Rodada final de matriz de cenarios 360 graus
Implementacao manual: executar matriz completa (positivo, negativo, seguranca, regressao, performance basica).
Critérios de aceite: sem falhas pendentes bloqueantes.

### [ ] T102 - Revisao tecnica de legibilidade da suite
Implementacao manual: refatorar nomes, remover duplicacoes, padronizar fixtures e asserts.
Critérios de aceite: suite facil de manter por qualquer dev do time.

### [ ] T103 - Guia de contribuicao de testes
Implementacao manual: criar documento com padroes de escrita, tags, setup, anti-patterns e exemplos.
Critérios de aceite: onboarding de novo dev em menos de 1 hora.

### [ ] T104 - Congelar baseline de qualidade
Implementacao manual: registrar baseline de cobertura, kill rate, tempo de suite e taxa de flakiness.
Critérios de aceite: metricas historicas comparaveis sprint a sprint.

---

## Matriz de cobertura esperada (referencia rapida)

- Unitarios: regras de negocio, mapeamento, excecoes.
- Integracao: app real, banco real de teste, flyway, seguranca.
- Seguranca: authn/authz, JWT valido/invalido/expirado, bypass attempts.
- Contrato: OpenAPI e schemas JSON.
- Regressao: codigos HTTP, papeis e efeitos no banco.
- Performance basica: latencia e throughput minimo.
- Resiliencia: falhas de dependencia e recuperacao.
- Mutacao: efetividade real dos testes.

## Observacao final de escopo

Se uma tarefa exigir alteracao de codigo de producao para habilitar testabilidade (ex.: extrair dependencia, melhorar injeção), essa alteracao deve ser tratada apenas como facilitador de teste e nao como entrega de regra de negocio.
