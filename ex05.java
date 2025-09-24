import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

class PagamentoInvalidoException extends Exception {
    public PagamentoInvalidoException(String mensagem) {
        super(mensagem);
    }
}

abstract class FormaPagamento {
    protected String descricao;

    public FormaPagamento(String descricao) {
        this.descricao = descricao;
    }

    public abstract boolean validarPagamento() throws PagamentoInvalidoException;

    public abstract boolean processarPagamento(BigDecimal valor) throws PagamentoInvalidoException;

    public String getDescricao() {
        return descricao;
    }
}

class CartaoCredito extends FormaPagamento {
    private String numeroCartao;
    private String validade;
    private String cvv;
    private String nomeTitular;

    public CartaoCredito(String numeroCartao, String validade, String cvv, String nomeTitular) {
        super("Cartão de Crédito");
        this.numeroCartao = numeroCartao;
        this.validade = validade;
        this.cvv = cvv;
        this.nomeTitular = nomeTitular;
    }

    @Override
    public boolean validarPagamento() throws PagamentoInvalidoException {
        if (numeroCartao == null || !numeroCartao.matches("\\d{16}")) {
            throw new PagamentoInvalidoException("Número do cartão deve ter 16 dígitos");
        }

        if (validade == null || !validade.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new PagamentoInvalidoException("Validade deve estar no formato MM/AA");
        }

        if (cvv == null || !cvv.matches("\\d{3}")) {
            throw new PagamentoInvalidoException("CVV deve ter 3 dígitos");
        }

        if (nomeTitular == null || nomeTitular.trim().isEmpty()) {
            throw new PagamentoInvalidoException("Nome do titular é obrigatório");
        }

        return true;
    }

    @Override
    public boolean processarPagamento(BigDecimal valor) throws PagamentoInvalidoException {
        if (!validarPagamento()) {
            return false;
        }

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PagamentoInvalidoException("Valor deve ser positivo");
        }

        System.out.println("Processando pagamento de R$ " + valor + " com cartão de crédito");
        System.out.println("Titular: " + nomeTitular);
        System.out.println("Número: **** **** **** " + numeroCartao.substring(12));

        return true;
    }
}

class Boleto extends FormaPagamento {
    private String codigoBarras;
    private String dataVencimento;

    public Boleto(String codigoBarras, String dataVencimento) {
        super("Boleto Bancário");
        this.codigoBarras = codigoBarras;
        this.dataVencimento = dataVencimento;
    }

    @Override
    public boolean validarPagamento() throws PagamentoInvalidoException {
        if (codigoBarras == null || !codigoBarras.matches("\\d{44}")) {
            throw new PagamentoInvalidoException("Código de barras deve ter 44 dígitos");
        }

        if (dataVencimento == null || !dataVencimento.matches("\\d{2}/\\d{2}/\\d{4}")) {
            throw new PagamentoInvalidoException("Data de vencimento deve estar no formato DD/MM/AAAA");
        }

        return true;
    }

    @Override
    public boolean processarPagamento(BigDecimal valor) throws PagamentoInvalidoException {
        if (!validarPagamento()) {
            return false;
        }

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PagamentoInvalidoException("Valor deve ser positivo");
        }

        System.out.println("Processando pagamento de R$ " + valor + " via boleto");
        System.out.println("Código de barras: " + codigoBarras);
        System.out.println("Vencimento: " + dataVencimento);

        return true;
    }
}

class Pix extends FormaPagamento {
    private String chavePix;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern CPF_PATTERN = Pattern.compile("\\d{11}");
    private static final Pattern TELEFONE_PATTERN = Pattern.compile("\\d{10,11}");

    public Pix(String chavePix) {
        super("PIX");
        this.chavePix = chavePix;
    }

    @Override
    public boolean validarPagamento() throws PagamentoInvalidoException {
        if (chavePix == null || chavePix.trim().isEmpty()) {
            throw new PagamentoInvalidoException("Chave PIX é obrigatória");
        }

        String chave = chavePix.trim();
        if (!EMAIL_PATTERN.matcher(chave).matches() &&
            !CPF_PATTERN.matcher(chave).matches() &&
            !TELEFONE_PATTERN.matcher(chave).matches()) {
            throw new PagamentoInvalidoException("Chave PIX deve ser um email, CPF ou telefone válido");
        }

        return true;
    }

    @Override
    public boolean processarPagamento(BigDecimal valor) throws PagamentoInvalidoException {
        if (!validarPagamento()) {
            return false;
        }

        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PagamentoInvalidoException("Valor deve ser positivo");
        }

        System.out.println("Processando pagamento de R$ " + valor + " via PIX");
        System.out.println("Chave PIX: " + chavePix);

        return true;
    }
}

public class ex05 {
    public static void main(String[] args) {
        System.out.println("=== Exercício 5: Abstração (Sistema de Pagamentos) ===\n");

        List<FormaPagamento> formasPagamento = new ArrayList<>();
        formasPagamento.add(new CartaoCredito("1234567890123456", "12/25", "123", "João Silva"));
        formasPagamento.add(new Boleto("12345678901234567890123456789012345678901234", "25/12/2024"));
        formasPagamento.add(new Pix("joao.silva@email.com"));

        BigDecimal valor = new BigDecimal("150.00");

        for (FormaPagamento forma : formasPagamento) {
            System.out.println("--- " + forma.getDescricao() + " ---");

            try {
                if (forma.processarPagamento(valor)) {
                    System.out.println("✓ Pagamento processado com sucesso!\n");
                }
            } catch (PagamentoInvalidoException e) {
                System.out.println("✗ Erro no pagamento: " + e.getMessage() + "\n");
            }
        }

        System.out.println("--- Testando validações ---");

        try {
            new CartaoCredito("123", "12/25", "123", "João");
        } catch (Exception e) {
            System.out.println("Cartão inválido: " + e.getMessage());
        }

        try {
            new Boleto("123", "25/12/2024");
        } catch (Exception e) {
            System.out.println("Boleto inválido: " + e.getMessage());
        }

        try {
            new Pix("");
        } catch (Exception e) {
            System.out.println("PIX inválido: " + e.getMessage());
        }

        System.out.println("\n--- Testando valores inválidos ---");

        CartaoCredito cartao = new CartaoCredito("1234567890123456", "12/25", "123", "João Silva");
        try {
            cartao.processarPagamento(BigDecimal.ZERO);
        } catch (PagamentoInvalidoException e) {
            System.out.println("Erro valor zero: " + e.getMessage());
        }
    }
}