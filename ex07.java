import java.math.BigDecimal;
import java.util.*;

interface Identificavel {
    String getId();
}

class EntidadeNaoEncontradaException extends Exception {
    public EntidadeNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}

interface IRepository<T extends Identificavel> {
    void salvar(T entidade);
    Optional<T> buscarPorId(String id);
    List<T> listarTodos();
    void remover(String id) throws EntidadeNaoEncontradaException;
}

class InMemoryRepository<T extends Identificavel> implements IRepository<T> {
    private final Map<String, T> entidades = new HashMap<>();

    @Override
    public void salvar(T entidade) {
        if (entidade == null) {
            throw new IllegalArgumentException("Entidade não pode ser nula");
        }
        entidades.put(entidade.getId(), entidade);
    }

    @Override
    public Optional<T> buscarPorId(String id) {
        return Optional.ofNullable(entidades.get(id));
    }

    @Override
    public List<T> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(entidades.values()));
    }

    @Override
    public void remover(String id) throws EntidadeNaoEncontradaException {
        if (!entidades.containsKey(id)) {
            throw new EntidadeNaoEncontradaException("Entidade com ID " + id + " não encontrada");
        }
        entidades.remove(id);
    }

    public int contar() {
        return entidades.size();
    }
}

class Produto implements Identificavel {
    private final String id;
    private final String nome;
    private final BigDecimal preco;
    private final int quantidadeEmEstoque;

    public Produto(String id, String nome, BigDecimal preco, int quantidadeEmEstoque) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID não pode ser nulo ou vazio");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser nulo ou vazio");
        }
        if (preco == null || preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Preço não pode ser negativo");
        }
        if (quantidadeEmEstoque < 0) {
            throw new IllegalArgumentException("Quantidade em estoque não pode ser negativa");
        }

        this.id = id.trim();
        this.nome = nome.trim();
        this.preco = preco;
        this.quantidadeEmEstoque = quantidadeEmEstoque;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public int getQuantidadeEmEstoque() {
        return quantidadeEmEstoque;
    }

    @Override
    public String toString() {
        return String.format("Produto{id='%s', nome='%s', preco=%s, estoque=%d}",
                id, nome, preco, quantidadeEmEstoque);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Produto produto = (Produto) obj;
        return id.equals(produto.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

class Funcionario implements Identificavel {
    private final String id;
    private final String nome;
    private final BigDecimal salario;
    private final String cargo;

    public Funcionario(String id, String nome, BigDecimal salario, String cargo) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID não pode ser nulo ou vazio");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser nulo ou vazio");
        }
        if (salario == null || salario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Salário deve ser positivo");
        }
        if (cargo == null || cargo.trim().isEmpty()) {
            throw new IllegalArgumentException("Cargo não pode ser nulo ou vazio");
        }

        this.id = id.trim();
        this.nome = nome.trim();
        this.salario = salario;
        this.cargo = cargo.trim();
    }

    @Override
    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public String getCargo() {
        return cargo;
    }

    @Override
    public String toString() {
        return String.format("Funcionario{id='%s', nome='%s', salario=%s, cargo='%s'}",
                id, nome, salario, cargo);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Funcionario funcionario = (Funcionario) obj;
        return id.equals(funcionario.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

public class ex07 {
    public static void main(String[] args) {
        System.out.println("=== Exercício 7: Generics (Repositório Genérico) ===\n");

        IRepository<Produto> repositorioProdutos = new InMemoryRepository<>();
        IRepository<Funcionario> repositorioFuncionarios = new InMemoryRepository<>();

        Produto notebook = new Produto("P001", "Notebook Dell", new BigDecimal("2500.00"), 10);
        Produto mouse = new Produto("P002", "Mouse Logitech", new BigDecimal("50.00"), 50);
        Produto teclado = new Produto("P003", "Teclado Mecânico", new BigDecimal("120.00"), 25);

        repositorioProdutos.salvar(notebook);
        repositorioProdutos.salvar(mouse);
        repositorioProdutos.salvar(teclado);

        System.out.println("Produtos salvos: " + ((InMemoryRepository<Produto>) repositorioProdutos).contar());

        Optional<Produto> produtoEncontrado = repositorioProdutos.buscarPorId("P001");
        produtoEncontrado.ifPresent(produto -> System.out.println("Produto encontrado: " + produto));

        System.out.println("\nLista de todos os produtos:");
        for (Produto produto : repositorioProdutos.listarTodos()) {
            System.out.println("- " + produto);
        }

        Funcionario gerente = new Funcionario("F001", "Ana Silva", new BigDecimal("8000.00"), "Gerente");
        Funcionario desenvolvedor = new Funcionario("F002", "Carlos Santos", new BigDecimal("5000.00"), "Desenvolvedor");

        repositorioFuncionarios.salvar(gerente);
        repositorioFuncionarios.salvar(desenvolvedor);

        System.out.println("\nFuncionários salvos: " + ((InMemoryRepository<Funcionario>) repositorioFuncionarios).contar());

        System.out.println("\nLista de todos os funcionários:");
        for (Funcionario funcionario : repositorioFuncionarios.listarTodos()) {
            System.out.println("- " + funcionario);
        }

        try {
            repositorioProdutos.remover("P002");
            System.out.println("\nProduto P002 removido com sucesso");
            System.out.println("Produtos restantes: " + ((InMemoryRepository<Produto>) repositorioProdutos).contar());
        } catch (EntidadeNaoEncontradaException e) {
            System.out.println("Erro ao remover: " + e.getMessage());
        }

        try {
            repositorioProdutos.remover("P999");
        } catch (EntidadeNaoEncontradaException e) {
            System.out.println("\nErro esperado ao remover produto inexistente: " + e.getMessage());
        }

        System.out.println("\n--- Testando validações ---");

        try {
            repositorioProdutos.salvar(null);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao salvar entidade nula: " + e.getMessage());
        }

        try {
            new Produto("", "Produto Inválido", new BigDecimal("100.00"), 1);
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao criar produto com ID vazio: " + e.getMessage());
        }

        try {
            new Funcionario("F003", "", BigDecimal.ZERO, "Cargo");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao criar funcionário com nome vazio: " + e.getMessage());
        }

        List<Produto> produtos = repositorioProdutos.listarTodos();
        try {
            produtos.clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("\nConfirmação: listarTodos retorna lista imutável - " + e.getMessage());
        }
    }
}
