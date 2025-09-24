import java.math.BigDecimal;

public class ex01 {
    private String nome;
    private BigDecimal preco;
    private int quantidadeEmEstoque;

    public ex01() {}

    public ex01(String nome, BigDecimal preco, int quantidadeEmEstoque) {
        setNome(nome);
        setPreco(preco);
        setQuantidadeEmEstoque(quantidadeEmEstoque);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser nulo ou vazio");
        }
        this.nome = nome.trim();
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Preço não pode ser negativo");
        }
        this.preco = preco;
    }

    public int getQuantidadeEmEstoque() {
        return quantidadeEmEstoque;
    }

    public void setQuantidadeEmEstoque(int quantidadeEmEstoque) {
        if (quantidadeEmEstoque < 0) {
            throw new IllegalArgumentException("Quantidade em estoque não pode ser negativa");
        }
        this.quantidadeEmEstoque = quantidadeEmEstoque;
    }

    @Override
    public String toString() {
        return String.format("Produto{nome='%s', preco=%s, quantidadeEmEstoque=%d}",
                           nome, preco, quantidadeEmEstoque);
    }

    public static void main(String[] args) {
        System.out.println("=== Exercício 1: Encapsulamento (Classe Produto) ===\n");

        try {
            ex01 produto1 = new ex01("Notebook", new BigDecimal("2500.00"), 10);
            System.out.println("Produto criado: " + produto1);

            produto1.setPreco(new BigDecimal("2300.00"));
            produto1.setQuantidadeEmEstoque(15);
            System.out.println("Após alteração: " + produto1);

            System.out.println("\n--- Testando validações ---");

            try {
                produto1.setNome("");
            } catch (IllegalArgumentException e) {
                System.out.println("Erro ao definir nome vazio: " + e.getMessage());
            }

            try {
                produto1.setPreco(new BigDecimal("-100.00"));
            } catch (IllegalArgumentException e) {
                System.out.println("Erro ao definir preço negativo: " + e.getMessage());
            }

            try {
                produto1.setQuantidadeEmEstoque(-5);
            } catch (IllegalArgumentException e) {
                System.out.println("Erro ao definir quantidade negativa: " + e.getMessage());
            }

            ex01 produto2 = new ex01();
            produto2.setNome("Mouse");
            produto2.setPreco(new BigDecimal("50.00"));
            produto2.setQuantidadeEmEstoque(20);
            System.out.println("\nSegundo produto: " + produto2);

        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}