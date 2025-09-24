import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

enum Moeda {
    BRL("R$"), 
    USD("US$"), 
    EUR("€");

    private final String simbolo;

    Moeda(String simbolo) {
        this.simbolo = simbolo;
    }

    public String getSimbolo() {
        return simbolo;
    }
}

final class Dinheiro {
    private final BigDecimal valor;
    private final Moeda moeda;

    public Dinheiro(BigDecimal valor, Moeda moeda) {
        if (valor == null || moeda == null) {
            throw new IllegalArgumentException("Valor e moeda são obrigatórios");
        }
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor não pode ser negativo");
        }
        this.valor = valor.setScale(2, RoundingMode.HALF_EVEN);
        this.moeda = moeda;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public Moeda getMoeda() {
        return moeda;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Dinheiro dinheiro = (Dinheiro) o;
        return valor.compareTo(dinheiro.valor) == 0 && moeda == dinheiro.moeda;
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor, moeda);
    }

    @Override
    public String toString() {
        return String.format("%s %.2f", moeda.getSimbolo(), valor);
    }
}

final class Produto {
    private final String nome;
    private final Dinheiro preco;

    public Produto(String nome, Dinheiro preco) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        this.nome = nome.trim();
        this.preco = Objects.requireNonNull(preco, "Preço é obrigatório");
    }

    public String getNome() {
        return nome;
    }

    public Dinheiro getPreco() {
        return preco;
    }

    @Override
    public String toString() {
        return String.format("%s - %s", nome, preco);
    }
}

final class ItemCarrinho {
    private final Produto produto;
    private final int quantidade;

    public ItemCarrinho(Produto produto, int quantidade) {
        this.produto = Objects.requireNonNull(produto, "Produto é obrigatório");
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        this.quantidade = quantidade;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public Dinheiro calcularSubtotal() {
        return new Dinheiro(
            produto.getPreco().getValor().multiply(BigDecimal.valueOf(quantidade)),
            produto.getPreco().getMoeda()
        );
    }

    @Override
    public String toString() {
        return String.format("%d x %s = %s", quantidade, produto.getNome(), calcularSubtotal());
    }
}

final class Carrinho {
    private final List<ItemCarrinho> itens;
    private final BigDecimal descontoPercentual;

    private Carrinho(List<ItemCarrinho> itens, BigDecimal descontoPercentual) {
        this.itens = new ArrayList<>(itens);
        this.descontoPercentual = descontoPercentual;
    }

    public Carrinho() {
        this(Collections.emptyList(), BigDecimal.ZERO);
    }

    public Carrinho adicionarItem(ItemCarrinho item) {
        List<ItemCarrinho> novosItens = new ArrayList<>(itens);
        novosItens.add(item);
        return new Carrinho(novosItens, descontoPercentual);
    }

    public Carrinho removerItem(int indice) {
        if (indice < 0 || indice >= itens.size()) {
            throw new IndexOutOfBoundsException("Índice inválido");
        }
        List<ItemCarrinho> novosItens = new ArrayList<>(itens);
        novosItens.remove(indice);
        return new Carrinho(novosItens, descontoPercentual);
    }

    public Carrinho aplicarCupom(BigDecimal percentual) {
        if (percentual.compareTo(BigDecimal.ZERO) < 0 || percentual.compareTo(new BigDecimal("30")) > 0) {
            throw new IllegalArgumentException("Desconto deve estar entre 0% e 30%");
        }
        return new Carrinho(itens, percentual);
    }

    public Dinheiro calcularTotal() {
        Dinheiro subtotal = itens.stream()
            .map(ItemCarrinho::calcularSubtotal)
            .reduce(
                new Dinheiro(BigDecimal.ZERO, Moeda.BRL),
                (a, b) -> new Dinheiro(a.getValor().add(b.getValor()), a.getMoeda())
            );

        BigDecimal fatorDesconto = BigDecimal.ONE.subtract(descontoPercentual.divide(new BigDecimal("100"), 4, RoundingMode.HALF_EVEN));
        BigDecimal valorComDesconto = subtotal.getValor().multiply(fatorDesconto);

        return new Dinheiro(valorComDesconto, subtotal.getMoeda());
    }

    public List<ItemCarrinho> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public BigDecimal getDescontoPercentual() {
        return descontoPercentual;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Carrinho de Compras\n");
        sb.append("==================\n");
        
        for (int i = 0; i < itens.size(); i++) {
            sb.append(String.format("%d. %s%n", i + 1, itens.get(i)));
        }
        
        sb.append("------------------\n");
        sb.append(String.format("Subtotal: %s%n", calcularSubtotal()));
        
        if (descontoPercentual.compareTo(BigDecimal.ZERO) > 0) {
            sb.append(String.format("Desconto: %s%%%n", descontoPercentual));
            sb.append(String.format("Total: %s%n", calcularTotal()));
        }
        
        return sb.toString();
    }

    private Dinheiro calcularSubtotal() {
        return itens.stream()
            .map(ItemCarrinho::calcularSubtotal)
            .reduce(
                new Dinheiro(BigDecimal.ZERO, Moeda.BRL),
                (a, b) -> new Dinheiro(a.getValor().add(b.getValor()), a.getMoeda())
            );
    }
}

public class ex06 {
    public static void main(String[] args) {
        System.out.println("=== Exercício 6: Imutabilidade e Objetos de Valor (Carrinho de Compras) ===\n");

        try {
            // Criando produtos
            Produto notebook = new Produto("Notebook", new Dinheiro(new BigDecimal("3500.00"), Moeda.BRL));
            Produto mouse = new Produto("Mouse", new Dinheiro(new BigDecimal("150.00"), Moeda.BRL));
            Produto teclado = new Produto("Teclado Mecânico", new Dinheiro(new BigDecimal("300.00"), Moeda.BRL));

            // Criando carrinho vazio
            Carrinho carrinho = new Carrinho();

            // Adicionando itens
            carrinho = carrinho
                .adicionarItem(new ItemCarrinho(notebook, 1))
                .adicionarItem(new ItemCarrinho(mouse, 2))
                .adicionarItem(new ItemCarrinho(teclado, 1));

            System.out.println("--- Carrinho Inicial ---");
            System.out.println(carrinho);

            // Aplicando cupom de desconto
            carrinho = carrinho.aplicarCupom(new BigDecimal("10.00"));
            System.out.println("--- Após Aplicar Cupom de 10% ---");
            System.out.println(carrinho);

            // Removendo um item
            carrinho = carrinho.removerItem(1); // Remove o mouse
            System.out.println("--- Após Remover o Mouse ---");
            System.out.println(carrinho);

            // Tentando aplicar desconto inválido
            try {
                carrinho.aplicarCupom(new BigDecimal("35.00"));
            } catch (IllegalArgumentException e) {
                System.out.println("Erro ao aplicar desconto: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}