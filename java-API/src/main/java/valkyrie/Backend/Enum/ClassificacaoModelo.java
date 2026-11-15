package valkyrie.Backend.Enum;

public enum ClassificacaoModelo {
    BAIXA_EVIDENCIA(0, 29),
    BAIXA_SUSPEITA(30, 49),
    MODERADA_SUSPEITA(50, 69),
    ALTA_SUSPEITA(70, 89),
    MUITO_ALTA_SUSPEITA(90, 100);

    private final int min;
    private final int max;

    ClassificacaoModelo(int min, int max) {
        this.min = min;
        this.max = max;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    public static ClassificacaoModelo descobreClassificacao(double porcentagem) {
        for (ClassificacaoModelo faixa : values()) {
            if (porcentagem >= faixa.min && porcentagem <= faixa.max) {
                return faixa;
            }
        }
        throw new IllegalArgumentException("Não é porcentagem do modelo");
    }
}
