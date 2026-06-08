import java.io.*;
import java.util.*;

public class OrcamentoProjetos {

    // --- Estrutura de dados para um projeto ---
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

    // --- Leitura do arquivo txt ---
    // Formato esperado por linha: nome; custo; retorno
    static List<Projeto> lerProjetos(String caminhoArquivo) throws IOException {
        List<Projeto> projetos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            int numeroLinha = 0;

            while ((linha = br.readLine()) != null) {
                numeroLinha++;
                linha = linha.trim();

                // Ignora linhas vazias e comentários (#)
                if (linha.isEmpty() || linha.startsWith("#")) continue;

                String[] partes = linha.split(";");

                if (partes.length != 3) {
                    System.err.printf("Aviso: linha %d ignorada (formato inválido): %s%n", numeroLinha, linha);
                    continue;
                }

                try {
                    String nome    = partes[0].trim();
                    int custo      = Integer.parseInt(partes[1].trim());
                    int retorno    = Integer.parseInt(partes[2].trim());
                    projetos.add(new Projeto(nome, custo, retorno));
                } catch (NumberFormatException e) {
                    System.err.printf("Aviso: linha %d ignorada (custo/retorno não numérico): %s%n", numeroLinha, linha);
                }
            }
        }

        return projetos;
    }

    // --- Algoritmo Knapsack (Programação Dinâmica) ---
    static void resolverKnapsack(List<Projeto> projetos, int orcamento) {
        int n = projetos.size();

        // Montagem da tabela dp[i][w]
        // dp[i][w] = melhor retorno usando os primeiros i projetos com orçamento w
        int[][] dp = new int[n + 1][orcamento + 1];

        for (int i = 1; i <= n; i++) {
            Projeto p = projetos.get(i - 1);

            for (int w = 0; w <= orcamento; w++) {
                if (p.custo > w) {
                    // Projeto não cabe no orçamento atual
                    dp[i][w] = dp[i - 1][w];
                } else {
                    // Escolhe o melhor entre incluir ou não incluir o projeto
                    dp[i][w] = Math.max(
                        dp[i - 1][w],
                        dp[i - 1][w - p.custo] + p.retorno
                    );
                }
            }
        }

        // Traceback: descobre quais projetos compõem a solução ótima
        boolean[] selecionados = new boolean[n];
        int w = orcamento;

        for (int i = n; i > 0; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                selecionados[i - 1] = true;
                w -= projetos.get(i - 1).custo;
            }
        }

        // Exibição dos resultados
        System.out.println("=== Seleção Ótima de Projetos ===\n");
        int custoTotal   = 0;
        int retornoTotal = 0;

        for (int i = 0; i < n; i++) {
            if (selecionados[i]) {
                Projeto p = projetos.get(i);
                System.out.printf("✔ %-30s | Custo: R$%dM | Retorno: %d pts%n",
                    p.nome, p.custo, p.retorno);
                custoTotal   += p.custo;
                retornoTotal += p.retorno;
            }
        }

        System.out.println("\n-----------------------------------------");
        System.out.printf("Projetos disponíveis: %d%n", n);
        System.out.printf("Orçamento usado:      R$%dM de R$%dM%n", custoTotal, orcamento);
        System.out.printf("Retorno total:        %d pts%n", retornoTotal);
        System.out.printf("Retorno máximo:       %d pts%n", dp[n][orcamento]);
    }

    // --- Main ---
    public static void main(String[] args) {
        // Uso: java OrcamentoProjetos <arquivo.txt> <orcamento>
        // Exemplo: java OrcamentoProjetos projetos_10.txt 10
        if (args.length < 2) {
            System.err.println("Uso: java OrcamentoProjetos <arquivo.txt> <orcamento>");
            System.err.println("Ex:  java OrcamentoProjetos projetos_10.txt 10");
            System.exit(1);
        }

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
