# Knapsack — Seleção Ótima de Projetos Municipais

Projeto acadêmico de graduação demonstrando a aplicação do algoritmo **Knapsack (Mochila)** usando **Programação Dinâmica** em um problema de alocação de orçamento público.

---

## O Problema

Uma prefeitura possui um **orçamento limitado** (em R$ milhões) e uma lista de projetos candidatos a aprovação. Cada projeto tem um **custo** e um **retorno social esperado** (pontuação). O objetivo é selecionar quais projetos aprovar para **maximizar o retorno social total sem estourar o orçamento**.

| Conceito do Knapsack | Equivalente no problema     |
|----------------------|-----------------------------|
| Capacidade da mochila | Orçamento disponível        |
| Itens                | Projetos                    |
| Peso do item         | Custo do projeto            |
| Valor do item        | Retorno social esperado     |

---

## O Algoritmo Knapsack

O Knapsack 0/1 é um problema de otimização combinatória: dado um conjunto de itens, cada um com peso e valor, selecione um subconjunto que **maximize o valor total** sem exceder uma capacidade máxima. Cada item só pode ser incluído uma vez (por isso "0/1" — ou inclui ou não inclui).

A solução por **Programação Dinâmica** resolve o problema construindo uma tabela `dp[i][w]` que registra a melhor resposta para cada subproblema menor, evitando recalcular os mesmos casos repetidamente. Complexidade: **O(n × W)** em tempo e espaço.

---

## Como Executar

**Compilar:**
```bash
javac OrcamentoProjetos.java
```

**Rodar com os arquivos de teste:**
```bash
java OrcamentoProjetos projetos_10.txt 10
java OrcamentoProjetos projetos_100.txt 50
java OrcamentoProjetos projetos_1000.txt 100
```

**Formato:** `java OrcamentoProjetos <arquivo.txt> <orcamento>`

O segundo argumento é o orçamento disponível em R$ milhões (número inteiro).

**Formato dos arquivos `.txt`:**
```
# Comentários começam com #, são ignorados
nome do projeto; custo; retorno
Reforma de escola; 2; 3
Posto de saúde; 3; 4
```

---

## Estrutura do Código

O código está dividido em três partes principais:

### Parte 1 — Leitura do arquivo (`lerProjetos`)

Lê o arquivo `.txt` linha a linha via `BufferedReader`, ignorando linhas vazias e comentários (`#`). Cada linha válida é separada pelo delimitador `;` em três campos: nome, custo e retorno. Após validação, um objeto `Projeto` é criado e adicionado à lista. Linhas mal formatadas geram um aviso e são ignoradas sem interromper a execução.

---

### Parte 2 — Algoritmo Knapsack (`resolverKnapsack`)

Esta é a parte central do projeto. O algoritmo opera em duas etapas: **montagem da tabela** e **traceback**.

#### 2.1 Tabela de Programação Dinâmica

É criada uma matriz `dp[i][w]` onde cada célula responde à pergunta:

> *"Usando apenas os primeiros `i` projetos e com orçamento `w`, qual é o maior retorno possível?"*

- **Linhas** (`i`): de `0` a `n` projetos
- **Colunas** (`w`): de `0` a `orcamento` (R$ milhões)
- A linha `i=0` e a coluna `w=0` são sempre zero (casos base)

**Regra de preenchimento de cada célula:**

```
Se custo do projeto i > w:
    dp[i][w] = dp[i-1][w]              → projeto não cabe, mantém resultado anterior

Senão:
    dp[i][w] = max(
        dp[i-1][w],                    → Opção A: não inclui o projeto i
        dp[i-1][w - custo] + retorno   → Opção B: inclui o projeto i
    )
```

#### 2.2 Exemplo com 4 projetos e orçamento = 6

| # | Projeto      | Custo | Retorno |
|---|--------------|-------|---------|
| 1 | Praça        | 1     | 2       |
| 2 | Escola       | 3     | 5       |
| 3 | Ciclovia     | 2     | 4       |
| 4 | Posto saúde  | 4     | 7       |

**Tabela dp preenchida** (linhas = projetos, colunas = orçamento de 0 a 6):

```
         w=0  w=1  w=2  w=3  w=4  w=5  w=6
i=0        0    0    0    0    0    0    0
i=1 Praça  0    2    2    2    2    2    2
i=2 Escola 0    2    2    5    7    7    7
i=3 Ciclov 0    2    4    6    7    9    11
i=4 Posto  0    2    4    6    7    9    11
```

**Como a tabela é lida — célula por célula (linha i=3, Ciclovia, custo=2, retorno=4):**

```
w=1 → custo(2) > w(1), não cabe → dp[3][1] = dp[2][1] = 2
w=2 → cabe → max( dp[2][2], dp[2][0] + 4 ) = max(2, 0+4) = 4
w=3 → cabe → max( dp[2][3], dp[2][1] + 4 ) = max(5, 2+4) = 6
w=4 → cabe → max( dp[2][4], dp[2][2] + 4 ) = max(7, 2+4) = 7
w=5 → cabe → max( dp[2][5], dp[2][3] + 4 ) = max(7, 5+4) = 9
w=6 → cabe → max( dp[2][6], dp[2][4] + 4 ) = max(7, 7+4) = 11
```

O valor ótimo está sempre na célula `dp[n][orcamento]` — canto inferior direito.
Neste exemplo: **`dp[4][6] = 11`** (Praça + Escola + Ciclovia = custo 6, retorno 11).

#### 2.3 Traceback

A tabela revela **qual é** o valor ótimo, mas não **quais projetos** o compõem. O traceback resolve isso percorrendo a tabela de baixo para cima:

```
Para i de n até 1:
    Se dp[i][w] != dp[i-1][w]:
        → projeto i foi incluído → marca como selecionado
        → desconta o custo: w = w - custo[i]
```

**Lógica:** se o valor de uma célula é diferente da célula acima (mesmo `w`, linha anterior), significa que o projeto `i` foi o responsável pelo aumento — logo, ele está na solução. Ao confirmar a inclusão, o orçamento `w` é reduzido pelo custo do projeto, porque nas linhas anteriores aquele orçamento já estava "ocupado".

**Traceback do exemplo:**

```
i=4, w=6 → dp[4][6]=11, dp[3][6]=11 → igual, projeto 4 (Posto) NÃO incluído
i=3, w=6 → dp[3][6]=11, dp[2][6]=7  → diferente! projeto 3 (Ciclovia) incluído → w = 6-2 = 4
i=2, w=4 → dp[2][4]=7,  dp[1][4]=2  → diferente! projeto 2 (Escola) incluído   → w = 4-3 = 1
i=1, w=1 → dp[1][1]=2,  dp[0][1]=0  → diferente! projeto 1 (Praça) incluída    → w = 1-1 = 0
```

Resultado: **Praça + Escola + Ciclovia** → custo total R$6M, retorno 11 pts ✔

---

### Parte 3 — Main e tratamento de exceções

O `main` recebe dois argumentos via terminal (`args[0]` = arquivo, `args[1]` = orçamento), valida os tipos com `try/catch` e chama os métodos na ordem: `lerProjetos` → `resolverKnapsack`. O tempo de execução é medido com `System.nanoTime()` (mais preciso que `currentTimeMillis()` para intervalos curtos) e exibido ao final em milissegundos. Erros como arquivo não encontrado ou orçamento não numérico são capturados e exibem mensagens claras sem lançar stack trace para o usuário.

---

## Arquivos de Teste

| Arquivo            | Projetos | Orçamento sugerido |
|--------------------|----------|--------------------|
| `projetos_10.txt`  | 10       | 10                 |
| `projetos_100.txt` | 100      | 50                 |
| `projetos_1000.txt`| 1000     | 100                |

Os arquivos de 100 e 1000 entradas foram gerados com semente fixa (`seed=42`), garantindo resultados reproduzíveis entre execuções para fins de análise de tempo.