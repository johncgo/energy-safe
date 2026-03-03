# Restricoes Atuais e Sugestoes de Resolucao

Este documento resume as restricoes que impactaram a evolucao da esteira de testes e o que fazer para destravar tudo com menor esforco (foco academico).

## 1) Restricoes encontradas nesta instancia

### 1.1 Ambiente Java local (JBR) com limitacao para agent

Sinal observado:
- `JaCoCo` falhou com erro de inicializacao de agent.

Impacto:
- testes funcionais rodam normalmente;
- cobertura automatica via agent fica instavel neste runtime.

Como resolver:
1. instalar JDK completo (Temurin/Oracle JDK 17);
2. configurar `JAVA_HOME` para esse JDK;
3. validar com `java -version` e `.\mvnw.cmd test`.

---

### 1.2 Mockito inline nao suportado no runtime atual

Sinal observado:
- falhas para criar mocks com `MockMaker` inline.

Impacto:
- testes com Mockito quebravam inicialmente.

Acao aplicada:
- configurado `mock-maker-subclass` em `src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker`.

Observacao:
- com JDK completo, tambem e possivel voltar para inline se houver necessidade especifica.

---

### 1.3 Projeto fora de repositorio Git nesta pasta

Sinal observado:
- `git status` retornou "not a git repository".

Impacto:
- sem historico de alteracoes por commit;
- sem PR/checks locais.

Como resolver:
1. inicializar git (`git init`) ou abrir a pasta correta do repositorio;
2. conectar remoto quando desejar (`git remote add origin ...`).

---

### 1.4 Pipeline CI/CD ainda inexistente no projeto local

Impacto:
- sem execucao automatica de testes em push/PR;
- sem gate de qualidade.

Como resolver:
- criar workflow de CI (ex.: GitHub Actions) com build + test + relatorios.

## 2) Precisa subir no GitHub para eu implementar pipeline com GitHub Actions?

Resposta curta: **sim**, para GitHub Actions real.

Sem GitHub eu consigo:
- criar o arquivo de workflow (`.github/workflows/ci.yml`) localmente;
- deixar tudo pronto para voce subir depois.

Com repositorio no GitHub eu consigo:
- ajustar pipeline no formato ideal de PR/push;
- validar estrutura de branch alvo;
- orientar sobre badges e regras de protecao de branch.

## 3) Recomendacao pragmatica para projeto academico

Ordem sugerida (baixo custo, alto ganho):

1. usar JDK 17 completo e fixar `JAVA_HOME`;
2. manter testes locais verdes com `.\mvnw.cmd test`;
3. subir no GitHub;
4. adicionar CI simples (build + testes);
5. adicionar cobertura (`jacoco`) como relatorio informativo (sem bloquear de inicio);
6. depois, se quiser nota extra, ativar gate minimo de cobertura.

## 4) Exemplo de escopo minimo de pipeline (academico)

Etapas recomendadas:
1. checkout;
2. setup Java 17;
3. cache Maven;
4. `./mvnw test`;
5. publicar artefato de relatorio (`surefire-reports` e `jacoco` quando estabilizado).

Isso ja resolve 80% do valor academico de engenharia (qualidade e repetibilidade).

## 5) O que eu sugiro fazer agora

1. Confirmar/instalar JDK 17 completo.
2. Subir o projeto para GitHub (publico ou privado).
3. Me pedir: "cria o workflow de GitHub Actions".

Quando voce fizer isso, eu implemento:
- `ci.yml` com build e testes;
- cache maven;
- upload de artefatos de teste;
- versao opcional com gate de cobertura.

## 6) Observacao final

Como o projeto e academico, minha sugestao e evitar complexidade desnecessaria:
- nao precisa CD;
- nao precisa ambiente cloud;
- CI simples + testes robustos + documentacao tecnica ja e excelente entrega.
