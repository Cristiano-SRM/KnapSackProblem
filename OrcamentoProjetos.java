import java.io.*;
import java.util.*;

public class OrcamentoProjetos {

    // estrutura de dados para um projeto
    static class Projeto {
        String nome;
        int custo;
        int retorno;

        Projeto(String nome, int custo, int retorno) {
            this.nome    = nome;
            this.custo   = custo;
            this.retorno = retorno;
        }
    }

//-------------------------------------------------------------------------------------------------------------------
    // leitura do arquivo txt - formato esperado por linha: nome; custo; retorno

    static List<Projeto> lerProjetos(String caminhoArquivo) throws IOException {
        List<Projeto> projetos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            int numeroLinha = 0;

            while ((linha = br.readLine()) != null) { //while percorre o .txt
                numeroLinha++;
                linha = linha.trim();

                // ignora linhas vazias e comentários (#)
                if (linha.isEmpty() || linha.startsWith("#")) continue;

                String[] partes = linha.split(";"); // divide nome custo e retorno em 3 subvetores pelo ;

                if (partes.length != 3) {
                    System.err.printf("Aviso: linha %d ignorada (formato inválido): %s%n", numeroLinha, linha);
                    continue;
                }

                try {
                    String nome    = partes[0].trim();
                    int custo      = Integer.parseInt(partes[1].trim());
                    int retorno    = Integer.parseInt(partes[2].trim());

                    // após formatação valida, cria-se objeto da classe projeto e o adiciona na lista de
                    projetos.add(new Projeto(nome, custo, retorno));

                } catch (NumberFormatException e) {
                    System.err.printf("Aviso: linha %d ignorada (custo/retorno não numérico): %s%n", numeroLinha, linha);
                }
            }
        }

        return projetos;
    }
//-------------------------------------------------------------------------------------------------------------------
    //  algoritmo knapsack/mochila (programação dinâmica)

    static void resolverKnapsack(List<Projeto> projetos, int orcamento) {
        int n = projetos.size(); // n = quantidade de projetos da lista

        // Montagem da tabela dp[i][w] (matrix bidimensional), linhas sao os projetos(n) e colunas valores de orçamento
        // dp[i][w] = melhor retorno usando os primeiros i projetos com orçamento w
        int[][] dp = new int[n + 1][orcamento + 1]; // começa do primeiro projeto

        for (int i = 1; i <= n; i++) { //percorre os projetos, i=0 porque a linha i=0 ja esta preenchida com zeros (sem nenhum projeto disponivel, retorno seria zero)
            Projeto p = projetos.get(i - 1);
             /* -1 existe por causa do deslocamento de indice, a linha i=1 corresponde ao primeiro projeto da lista, que está no indice 0
              então sempre que estiver na linha i da tabela, o projeto correspondente está em i-1 na lista */

            for (int w = 0; w <= orcamento; w++) { //laço interno, para cada projeto ( i ) percorre-se os orçamentos (informado no terminal)
                if (p.custo > w) {
                    // Projeto não cabe no orçamento atual
                    dp[i][w] = dp[i - 1][w];
                } else {
                    // Escolhe o melhor entre incluir ou não incluir o projeto
                    dp[i][w] = Math.max( 
                        dp[i - 1][w],                       // opção A: nao inclui
                        dp[i - 1][w - p.custo] + p.retorno  // opção B: inclui
                    );
                }
            }
        }

        // traceback: descobre quais projetos compõem a solução ótima
        boolean[] selecionados = new boolean[n];
        int w = orcamento;

        for (int i = n; i > 0; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                /* se dp[i][w] é diferente de dp[i-1][w], significa que o valor aumentou ao considerar o projeto i — logo, ele foi incluído */
                selecionados[i - 1] = true;
                // quando se confirma que o projeto i foi incluído, desconta o custo dele do orçamento
                w -= projetos.get(i - 1).custo;

                // o resultado é um array selecionados[] onde true marca os projetos que compoem a melhor solução
            }
        }

        // Exibição dos resultados
        System.out.println("=== Seleção Ótima de Projetos ===\n");
        int custoTotal   = 0;
        int retornoTotal = 0;

        for (int i = 0; i < n; i++) { //percorre o array selecionados[] e imprime os projetos marcados como 'true'
            if (selecionados[i]) {
                Projeto p = projetos.get(i);
                System.out.printf(" %-30s | Custo: R$%dM | Retorno: %d pts%n",
                    p.nome, p.custo, p.retorno);
                custoTotal   += p.custo;
                retornoTotal += p.retorno;
            }
        }

        System.out.println("\n-----------------------------------------");
        System.out.printf("Projetos disponíveis: %d%n", n);
        System.out.printf("Orçamento usado:      R$%dM de R$%dM%n", custoTotal, orcamento);
        System.out.printf("Retorno total:        %d pts%n", retornoTotal);
        System.out.printf("Retorno máximo:       %d pts%n", dp[n][orcamento]); // imprime maior retorno possivel considerando todos projetos
    }
//-------------------------------------------------------------------------------------------------------------------
    // Main
    
    public static void main(String[] args) {
        // Uso: java OrcamentoProjetos <arquivo.txt> <orcamento>
        // Exemplo: java OrcamentoProjetos projetos_10.txt 10
        if (args.length < 2) {
            System.err.println("Uso: java OrcamentoProjetos <arquivo.txt> <orcamento>");
            System.err.println("Ex:  java OrcamentoProjetos projetos_10.txt 10");
            System.exit(1);
        } // if é imprimido caso arquivo txt ou orcamento nao seja especificado no terminal

        String arquivo  = args[0];
        int orcamento;

        try {
            orcamento = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.err.println("Erro: o orçamento deve ser um número inteiro.");
            System.exit(1);
            return;
        }

        try {
            long inicio = System.nanoTime();

            List<Projeto> projetos = lerProjetos(arquivo);

            if (projetos.isEmpty()) {
                System.err.println("Nenhum projeto válido encontrado no arquivo.");
                System.exit(1);
            }

            System.out.printf("Arquivo carregado: %s (%d projetos)%n%n", arquivo, projetos.size());

            resolverKnapsack(projetos, orcamento);

            long fim = System.nanoTime();
            double tempoMs = (fim - inicio) / 1_000_000.0;
            System.out.printf("%nTempo de execução: %.3f ms%n", tempoMs);

        } catch (FileNotFoundException e) {
            System.err.println("Erro: arquivo não encontrado: " + arquivo);
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo: " + e.getMessage());
            System.exit(1);
        }
    }
}
//-------------------------------------------------------------------------------------------------------------------
