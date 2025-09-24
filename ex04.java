import java.util.ArrayList;
import java.util.List;

class VelocidadeInvalidaException extends Exception {
    public VelocidadeInvalidaException(String mensagem) {
        super(mensagem);
    }
}

interface IMeioTransporte {
    void acelerar() throws VelocidadeInvalidaException;
    void frear() throws VelocidadeInvalidaException;
    int getVelocidadeAtual();
    String getTipo();
}

class Carro implements IMeioTransporte {
    private int velocidadeAtual;
    private static final int VELOCIDADE_MAXIMA = 200;

    @Override
    public void acelerar() throws VelocidadeInvalidaException {
        if (velocidadeAtual >= VELOCIDADE_MAXIMA) {
            throw new VelocidadeInvalidaException("Carro já está na velocidade máxima: " + VELOCIDADE_MAXIMA + " km/h");
        }
        velocidadeAtual += 20;
        if (velocidadeAtual > VELOCIDADE_MAXIMA) {
            velocidadeAtual = VELOCIDADE_MAXIMA;
        }
    }

    @Override
    public void frear() throws VelocidadeInvalidaException {
        if (velocidadeAtual <= 0) {
            throw new VelocidadeInvalidaException("Carro já está parado");
        }
        velocidadeAtual -= 15;
        if (velocidadeAtual < 0) {
            velocidadeAtual = 0;
        }
    }

    @Override
    public int getVelocidadeAtual() {
        return velocidadeAtual;
    }

    @Override
    public String getTipo() {
        return "Carro";
    }

    @Override
    public String toString() {
        return String.format("Carro{velocidade=%d km/h}", velocidadeAtual);
    }
}

class Bicicleta implements IMeioTransporte {
    private int velocidadeAtual;
    private static final int VELOCIDADE_MAXIMA = 30;

    @Override
    public void acelerar() throws VelocidadeInvalidaException {
        if (velocidadeAtual >= VELOCIDADE_MAXIMA) {
            throw new VelocidadeInvalidaException("Bicicleta já está na velocidade máxima: " + VELOCIDADE_MAXIMA + " km/h");
        }
        velocidadeAtual += 5;
        if (velocidadeAtual > VELOCIDADE_MAXIMA) {
            velocidadeAtual = VELOCIDADE_MAXIMA;
        }
    }

    @Override
    public void frear() throws VelocidadeInvalidaException {
        if (velocidadeAtual <= 0) {
            throw new VelocidadeInvalidaException("Bicicleta já está parada");
        }
        velocidadeAtual -= 3;
        if (velocidadeAtual < 0) {
            velocidadeAtual = 0;
        }
    }

    @Override
    public int getVelocidadeAtual() {
        return velocidadeAtual;
    }

    @Override
    public String getTipo() {
        return "Bicicleta";
    }

    @Override
    public String toString() {
        return String.format("Bicicleta{velocidade=%d km/h}", velocidadeAtual);
    }
}

class Trem implements IMeioTransporte {
    private int velocidadeAtual;
    private static final int VELOCIDADE_MAXIMA = 300;

    @Override
    public void acelerar() throws VelocidadeInvalidaException {
        if (velocidadeAtual >= VELOCIDADE_MAXIMA) {
            throw new VelocidadeInvalidaException("Trem já está na velocidade máxima: " + VELOCIDADE_MAXIMA + " km/h");
        }
        velocidadeAtual += 10;
        if (velocidadeAtual > VELOCIDADE_MAXIMA) {
            velocidadeAtual = VELOCIDADE_MAXIMA;
        }
    }

    @Override
    public void frear() throws VelocidadeInvalidaException {
        if (velocidadeAtual <= 0) {
            throw new VelocidadeInvalidaException("Trem já está parado");
        }
        velocidadeAtual -= 25;
        if (velocidadeAtual < 0) {
            velocidadeAtual = 0;
        }
    }

    @Override
    public int getVelocidadeAtual() {
        return velocidadeAtual;
    }

    @Override
    public String getTipo() {
        return "Trem";
    }

    @Override
    public String toString() {
        return String.format("Trem{velocidade=%d km/h}", velocidadeAtual);
    }
}

public class ex04 {
    public static void main(String[] args) {
        System.out.println("=== Exercício 4: Polimorfismo com Interface (IMeioTransporte) ===\n");

        List<IMeioTransporte> transportes = new ArrayList<>();
        transportes.add(new Carro());
        transportes.add(new Bicicleta());
        transportes.add(new Trem());

        System.out.println("Demonstrando polimorfismo:\n");

        for (IMeioTransporte transporte : transportes) {
            System.out.println("--- " + transporte.getTipo() + " ---");
            System.out.println("Velocidade inicial: " + transporte.getVelocidadeAtual() + " km/h");

            try {
                transporte.acelerar();
                System.out.println("Após acelerar: " + transporte.getVelocidadeAtual() + " km/h");

                transporte.acelerar();
                System.out.println("Após acelerar novamente: " + transporte.getVelocidadeAtual() + " km/h");

            } catch (VelocidadeInvalidaException e) {
                System.out.println("Erro ao acelerar: " + e.getMessage());
            }
        }

        System.out.println("\n--- Freando todos os transportes ---");

        for (IMeioTransporte transporte : transportes) {
            System.out.println("\n" + transporte.getTipo() + " - Velocidade: " + transporte.getVelocidadeAtual() + " km/h");

            try {
                while (transporte.getVelocidadeAtual() > 0) {
                    transporte.frear();
                    System.out.println("Após frear: " + transporte.getVelocidadeAtual() + " km/h");
                }
            } catch (VelocidadeInvalidaException e) {
                System.out.println("Erro ao frear: " + e.getMessage());
            }
        }

        System.out.println("\n--- Testando tentativas de acelerar além do limite ---");

        Carro carro = new Carro();
        while (carro.getVelocidadeAtual() < 200) {
            try {
                carro.acelerar();
            } catch (VelocidadeInvalidaException e) {
                System.out.println("Carro: " + e.getMessage());
                break;
            }
        }
    }
}