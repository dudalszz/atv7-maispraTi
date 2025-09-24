import java.math.BigDecimal;
import java.util.function.Function;

class CepInvalidoException extends RuntimeException {
    public CepInvalidoException(String mensagem) {
        super(mensagem);
    }
}

class Pedido {
    private final String cep;
    private final BigDecimal valor;
    private CalculadoraFrete estrategiaFrete;

    public Pedido(String cep, BigDecimal valor, CalculadoraFrete estrategiaFrete) {
        if (!validarCep(cep)) {
            throw new CepInvalidoException("CEP inválido: " + cep);
        }
        this.cep = cep;
        this.valor = Objects.requireNonNull(valor, "Valor não pode ser nulo");
        this.estrategiaFrete = Objects.requireNonNull(estrategiaFrete, "Estratégia de frete não pode ser nula");
    }

    public void setEstrategiaFrete(CalculadoraFrete estrategiaFrete) {
        this.estrategiaFrete = Objects.requireNonNull(estrategiaFrete, "Estratégia de frete não pode ser nula");
    }

    public BigDecimal calcularFrete() {
        return estrategiaFrete.calcular(this);
    }

    public String getCep() {
        return cep;
    }

    public BigDecimal getValor() {
        return valor;
    }

    private boolean validarCep(String cep) {
        return cep != null && cep.matches("\\d{8}");
    }
}

interface CalculadoraFrete {
    BigDecimal calcular(Pedido pedido);
}

class Sedex implements CalculadoraFrete {
    @Override
    public BigDecimal calcular(Pedido pedido) {
        // Simulação de cálculo baseado em faixas de CEP e valor do pedido
        if (pedido.getCep().startsWith("01")) {
            return new BigDecimal("25.00");
        } else if (pedido.getCep().startsWith("02")) {
            return new BigDecimal("30.00");
        }
        return new BigDecimal("35.00");
    }
}

class Pac implements CalculadoraFrete {
    @Override
    public BigDecimal calcular(Pedido pedido) {
        // Simulação de cálculo mais barato, porém mais lento
        if (pedido.getCep().startsWith("01")) {
            return new BigDecimal("15.00");
        } else if (pedido.getCep().startsWith("02")) {
            return new BigDecimal("20.00");
        }
        return new BigDecimal("25.00");
    }
}

class RetiradaNaLoja implements CalculadoraFrete {
    @Override
    public BigDecimal calcular(Pedido pedido) {
        return BigDecimal.ZERO; // Frete grátis para retirada na loja
    }
}

public class ex08 {
    public static void main(String[] args) {
        System.out.println("=== Exercício 8: Padrão Strategy (Cálculo de Frete com Lambdas) ===\n");

        try {
            // Criando estratégias de frete
            CalculadoraFrete sedex = new Sedex();
            CalculadoraFrete pac = new Pac();
            CalculadoraFrete retirada = new RetiradaNaLoja();

            // Estratégia promocional via lambda: frete grátis para pedidos acima de R$ 300,00
            CalculadoraFrete fretePromocional = pedido -> {
                if (pedido.getValor().compareTo(new BigDecimal("300.00")) > 0) {
                    return BigDecimal.ZERO;
                }
                return new Sedex().calcular(pedido);
            };

            // Criando pedidos
            Pedido pedido1 = new Pedido("01001000", new BigDecimal("150.00"), sedex);
            Pedido pedido2 = new Pedido("02002000", new BigDecimal("500.00"), pac);
            Pedido pedido3 = new Pedido("03003000", new BigDecimal("200.00"), retirada);
            Pedido pedido4 = new Pedido("04004000", new BigDecimal("350.00"), fretePromocional);

            System.out.println("--- Cálculo de Fretes ---");
            System.out.println("Pedido 1 (SEDEX): R$ " + pedido1.calcularFrete());
            System.out.println("Pedido 2 (PAC): R$ " + pedido2.calcularFrete());
            System.out.println("Pedido 3 (Retirada): R$ " + pedido3.calcularFrete());
            System.out.println("Pedido 4 (Promocional): R$ " + pedido4.calcularFrete());

            // Trocando a estratégia em tempo de execução
            System.out.println("\n--- Trocando estratégia em tempo de execução ---");
            System.out.println("Pedido 1 (antes): R$ " + pedido1.calcularFrete());
            pedido1.setEstrategiaFrete(pac);
            System.out.println("Pedido 1 (depois): R$ " + pedido1.calcularFrete());

            // Testando CEP inválido
            try {
                new Pedido("123", new BigDecimal("100.00"), sedex);
            } catch (CepInvalidoException e) {
                System.out.println("\nErro ao criar pedido: " + e.getMessage());
            }

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}