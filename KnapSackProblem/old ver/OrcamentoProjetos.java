public class OrcamentoProjetos {

    static int[] custos   = {2, 3, 4, 5, 1, 6, 3, 7};
    static int[] retornos = {3, 4, 5, 7, 2, 9, 4, 8};
    static String[] nomes = {
        "Reforma de escola",
        "Posto de saúde",
        "Ciclovia",
        "Hospital regional",
        "Praça pública",
        "Rede de saneamento",
        "Biblioteca",
        "Metrô expresso"
    };
    static int orcamento = 10; // em milhões

    public static void main(String[] args) {
        int n = custos.length;

        // 1. Montar a tabela de programação dinâmica
        int[][] dp = new int[n + 1][orcamento + 1];

        for (int i = 1; i <= n; i++) {
            for (int w = 0; w <= orcamento; w++) {
                // Projeto i não cabe no orçamento atual
                if (custos[i - 1] > w) {
                    dp[i][w] = dp[i - 1][w];
                } else {
                    // Escolhe o melhor entre incluir ou não incluir
                    dp[i][w] = Math.max(
                        dp[i - 1][w],
                        dp[i - 1][w - custos[i - 1]] + retornos[i - 1]
                    );
                }
            }
        }

        // 2. Rastrear quais projetos foram selecionados (traceback)
        System.out.println("=== Seleção Ótima de Projetos ===\n");
        boolean[] selecionados = new boolean[n];
        int w = orcamento;

        for (int i = n; i > 0; i--) {
            // Se o valor mudou em relação à linha anterior, esse projeto foi incluído
            if (dp[i][w] != dp[i - 1][w]) {
                selecionados[i - 1] = true;
                w -= custos[i - 1];
            }
        }

        // 3. Exibir resultado
        int custoTotal   = 0;
        int retornoTotal = 0;

        for (int i = 0; i < n; i++) {
            if (selecionados[i]) {
                System.out.printf("%-25s | Custo: R$%dM | Retorno: %d pts%n",
                    nomes[i], custos[i], retornos[i]);
                custoTotal   += custos[i];
                retornoTotal += retornos[i];
            }
        }

        System.out.println("\n-----------------------------------------");
        System.out.printf("Orçamento usado:  R$%dM de R$%dM%n", custoTotal, orcamento);
        System.out.printf("Retorno total:    %d pts%n", retornoTotal);
        System.out.printf("Retorno máximo:   %d pts%n", dp[n][orcamento]);
    }
}