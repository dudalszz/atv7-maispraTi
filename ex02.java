import java.math.BigDecimal;

class DescontoInvalidoException extends Exception {
    public DescontoInvalidoException(String mensagem) {
        super(mensagem);
    }
}

public class ex02 {
    private String nome;
    private BigDecimal preco;
    private int quantidadeEmEstoque;

    public ex02() {}

    public ex02(String nome, BigDecimal preco, int quantidadeEmEstoque) {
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

    public void aplicarDesconto(double porcentagem) throws DescontoInvalidoException {
        if (porcentagem < 0 || porcentagem > 50) {
            throw new DescontoInvalidoException("Porcentagem de desconto deve estar entre 0 e 50");
        }

        BigDecimal desconto = preco.multiply(BigDecimal.valueOf(porcentagem / 100));
        preco = preco.subtract(desconto);
    }

    @Override
    public String toString() {
        return String.format("Produto{nome='%s', preco=%s, quantidadeEmEstoque=%d}",
                           nome, preco, quantidadeEmEstoque);
    }

    public static void main(String[] args) {
        System.out.println("=== Exercício 2: Encapsulamento com Validação de Desconto ===\n");

        try {
            ex02 produto = new ex02("Smartphone", new BigDecimal("1500.00"), 5);
            System.out.println("Produto original: " + produto);

            System.out.println("\n--- Aplicando descontos válidos ---");

            produto.aplicarDesconto(10);
            System.out.println("Após 10% de desconto: " + produto);

            produto.aplicarDesconto(25);
            System.out.println("Após 25% de desconto: " + produto);

            produto.aplicarDesconto(50);
            System.out.println("Após 50% de desconto: " + produto);

            ex02 produto2 = new ex02("Tablet", new BigDecimal("800.00"), 3);
            System.out.println("\nProduto 2 original: " + produto2);

            produto2.aplicarDesconto(0);
            System.out.println("Após 0% de desconto: " + produto2);

            System.out.println("\n--- Testando descontos inválidos ---");

            try {
                produto.aplicarDesconto(-5);
            } catch (DescontoInvalidoException e) {
                System.out.println("Erro desconto negativo: " + e.getMessage());
            }

            try {
                produto.aplicarDesconto(60);
            } catch (DescontoInvalidoException e) {
                System.out.println("Erro desconto acima de 50%: " + e.getMessage());
            }

        } catch (DescontoInvalidoException | IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}