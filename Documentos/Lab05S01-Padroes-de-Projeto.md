# Laboratório 5 — Release 3 — Lab05S01

Sistema de Moeda Estudantil · Disciplina: Laboratório de Desenvolvimento de Software

Funcionalidades escolhidas: **2.3 — Controle do ciclo de vida dos resgates** e **2.2 — Diferentes políticas de concessão de benefícios**.

---

## 1. Funcionalidade 2.3 — Controle do ciclo de vida dos resgates

### 1.1 Problema de projeto

Um resgate de vantagem (`Transacao` com `vantagem != null`) passa por vários estados — *Solicitado*, *Aguardando utilização*, *Confirmado*, *Cancelado*, *Expirado* — e cada estado só permite um subconjunto de transições (ex.: um resgate `Confirmado` nunca pode voltar a `Solicitado`). Implementar isso com atributos booleanos ou um `switch` sobre o estado atual dentro de `TransacaoService` faria o serviço acumular uma condicional por ação (`confirmar`, `cancelar`, `expirar`) multiplicada pelos 5 estados, violando **Alta Coesão** (o serviço concentraria regras que não são sobre orquestrar o resgate, e sim sobre o que cada estado individualmente permite) e dificultando a extensão (acrescentar o estado "Em análise", por exemplo, exigiria tocar em todos os métodos existentes).

### 1.2 Responsabilidades e padrão escolhido

Aplicado o padrão **State (GoF)**, apoiado nos princípios GRASP:

- **Especialista na Informação (Information Expert):** cada classe de estado (`SolicitadoState`, `AguardandoUtilizacaoState`, `ConfirmadoState`, `CanceladoState`, `ExpiradoState`) é quem sabe, por si só, se uma transição é válida a partir dela — ela tem a informação necessária para essa decisão.
- **Baixo Acoplamento / Protected Variations:** `TransacaoService` depende apenas da interface `EstadoResgate` e da fábrica `EstadoResgateFactory`; não conhece as classes concretas nem decide a lógica de transição.
- **Fabricação Pura (Pure Fabrication):** `EstadoResgateFactory` não é um conceito do domínio — é uma classe criada para resolver o `EstadoResgateTipo` persistido (enum simples, serializável no banco) para o objeto de comportamento (State) correspondente, mantendo o mapeamento num único lugar.

Classes: `EstadoResgate` (interface, pacote `com.moedaestudantil.service.resgate`), implementações concretas por estado, `EstadoResgateFactory`. A `Transacao` guarda apenas o `EstadoResgateTipo` (enum); `TransacaoService.confirmarResgate/cancelarResgate/expirarResgate` buscam o estado atual via fábrica e delegam a ação.

### 1.3 Diagrama de Estados

```mermaid
stateDiagram-v2
    [*] --> Solicitado: aluno resgata vantagem
    Solicitado --> AguardandoUtilizacao: cupom gerado e enviado ao aluno
    Solicitado --> Cancelado: cancelamento antes do cupom

    AguardandoUtilizacao --> Confirmado: empresa parceira confirma utilização do cupom
    AguardandoUtilizacao --> Cancelado: aluno/admin cancela o resgate
    AguardandoUtilizacao --> Expirado: prazo de utilização do cupom termina

    Confirmado --> [*]
    Cancelado --> [*]
    Expirado --> [*]
```

### 1.4 Diagrama de Visão Geral (atividades) — Resgate de vantagem

```mermaid
flowchart TD
    A([Início: aluno seleciona vantagem]) --> B{Saldo de moedas suficiente?}
    B -- Não --> B1[Exibe erro: saldo insuficiente] --> Z1([Fim])
    B -- Sim --> C[Calcular custo final\nvia política de benefício - Strategy]
    C --> D[Debitar moedas do saldo do aluno]
    D --> E[Criar Transacao de resgate\nestado = SOLICITADO]
    E --> F[Gerar código do cupom]
    F --> G[Transição de estado:\nSOLICITADO -> AGUARDANDO_UTILIZACAO]
    G --> H[Publicar evento VantagemResgatadaEvent\nnotificação ao aluno]
    H --> I{Ação da empresa parceira / prazo}
    I -- Empresa confirma uso --> J[Transição: -> CONFIRMADO]
    I -- Cancelamento --> K[Transição: -> CANCELADO]
    I -- Prazo expira sem confirmação --> L[Transição: -> EXPIRADO]
    J --> Z([Fim])
    K --> Z
    L --> Z
```

---

## 2. Funcionalidade 2.2 — Diferentes políticas de concessão de benefícios

### 2.1 Problema de projeto

Empresas parceiras precisam oferecer regras de desconto distintas para a mesma `Vantagem`: percentual fixo, desconto fixo em moedas, benefício progressivo pelo saldo acumulado, ou benefício por meta de moedas recebidas. Resolver isso com um `if/else` dentro de `TransacaoService.resgatarVantagem` faria o cálculo do custo depender de um campo "tipo" verificado em cascata, violando o princípio **Aberto/Fechado**: toda nova política exigiria editar o método existente, arriscando quebrar as políticas já testadas.

### 2.2 Responsabilidades e padrão escolhido

Aplicado o padrão **Strategy (GoF)**, apoiado nos princípios GRASP:

- **Polimorfismo:** a variação de comportamento (como calcular o custo final) é tratada por polimorfismo — cada `PoliticaBeneficio` implementa `calcularCustoFinal` à sua maneira — em vez de testar o tipo explicitamente.
- **Baixo Acoplamento / Protected Variations:** `TransacaoService` conhece apenas a interface `PoliticaBeneficio`; a regra concreta de cada política fica isolada em sua própria classe (`DescontoPercentualPolicy`, `DescontoFixoPolicy`, `BeneficioProgressivoPolicy`, `BeneficioMetaMoedasPolicy`).
- **Fabricação Pura:** `PoliticaBeneficioFactory` resolve o `TipoPoliticaBeneficio` (enum cadastrado na `Vantagem` pela empresa parceira) para a estratégia correspondente.

A `Vantagem` passa a ter `tipoPolitica`, `valorPolitica` (percentual ou valor fixo) e `limitePolitica` (limiar de saldo/moedas recebidas), preenchidos pela empresa parceira ao cadastrar a vantagem. Uma vantagem sem política cadastrada (`tipoPolitica == null`) mantém o comportamento legado (custo integral), preservando compatibilidade com o que já existia.

### 2.3 Diagrama de Estados do objeto relevante (política aplicada a um resgate)

O objeto relevante aqui não tem um ciclo de vida com múltiplos estados persistidos — a política é selecionada e aplicada atomicamente no momento do cálculo. O diagrama abaixo representa esse ciclo de decisão como estados momentâneos do cálculo:

```mermaid
stateDiagram-v2
    [*] --> SelecionandoPolitica: resgate solicitado
    SelecionandoPolitica --> SemPolitica: vantagem.tipoPolitica == null
    SelecionandoPolitica --> PoliticaResolvida: PoliticaBeneficioFactory.from(tipo)

    SemPolitica --> CustoCalculado: custo = custoMoedas (integral)
    PoliticaResolvida --> CustoCalculado: custo = strategy.calcularCustoFinal(...)

    CustoCalculado --> [*]
```

### 2.4 Diagrama de Visão Geral (atividades) — Aplicação da política de benefício

```mermaid
flowchart TD
    A([Início: calcular custo final do resgate]) --> B{Vantagem possui\ntipoPolitica cadastrado?}
    B -- Não --> C[custoFinal = custoMoedas]
    B -- Sim --> D[PoliticaBeneficioFactory.from tipoPolitica]
    D --> E{Qual estratégia?}
    E -- DESCONTO_PERCENTUAL --> F1[custoFinal = custoMoedas - percentual%]
    E -- DESCONTO_FIXO --> F2[custoFinal = custoMoedas - valorFixo]
    E -- PROGRESSIVO_POR_SALDO --> F3{saldo do aluno >= limite?}
    F3 -- Sim --> F3a[aplica desconto percentual]
    F3 -- Não --> F3b[custoFinal = custoMoedas]
    E -- META_MOEDAS_RECEBIDAS --> F4{total recebido >= limite?}
    F4 -- Sim --> F4a[aplica desconto percentual]
    F4 -- Não --> F4b[custoFinal = custoMoedas]
    C --> G([Fim: retorna custoFinal])
    F1 --> G
    F2 --> G
    F3a --> G
    F3b --> G
    F4a --> G
    F4b --> G
```

---

## 3. Mapeamento com a implementação

| Item do laboratório | Classe/arquivo |
|---|---|
| Interface State | `src/back/servicos/resgate/EstadoResgate.java` |
| Estados concretos | `src/back/servicos/resgate/{Solicitado,AguardandoUtilizacao,Confirmado,Cancelado,Expirado}State.java` |
| Fábrica de estados | `src/back/servicos/resgate/EstadoResgateFactory.java` |
| Enum de estado persistido | `src/back/modelos/EstadoResgateTipo.java` |
| Interface Strategy | `src/back/servicos/beneficio/PoliticaBeneficio.java` |
| Políticas concretas | `src/back/servicos/beneficio/{DescontoPercentual,DescontoFixo,BeneficioProgressivo,BeneficioMetaMoedas}Policy.java` |
| Fábrica de políticas | `src/back/servicos/beneficio/PoliticaBeneficioFactory.java` |
| Enum de política persistido | `src/back/modelos/TipoPoliticaBeneficio.java` |
| Orquestração (sem condicionais) | `src/back/servicos/TransacaoService.java` |
| Endpoints de transição de estado | `src/back/controllers/TransacaoController.java` (`POST /api/transacoes/{id}/confirmar`, `POST /api/transacoes/{id}/cancelar`) |
