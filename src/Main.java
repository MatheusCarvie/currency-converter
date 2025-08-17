import java.util.Scanner;
import java.util.logging.Logger;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private static final Logger logger = Logger.getLogger(Main.class.getName());
    public static void main(String[] args) {
        try {
            CurrencyConverter converter = new CurrencyConverter();

            // Criar requisição base em USD
            var request = converter.buildRequest("USD");
            var response = converter.sendRequest(request);
            var data = converter.parseResponse(response);

            // Mostrar moedas filtradas
            converter.printFilteredRates(data);

            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.println("\n=== Conversor de Moedas ===");
                System.out.println("1) Converter moeda");
                System.out.println("0) Sair");
                System.out.print("Escolha: ");
                int option = sc.nextInt();

                if (option == 0) break;

                if (option == 1) {
                    System.out.print("Digite a moeda de origem (ex: USD): ");
                    String from = sc.next().toUpperCase();

                    System.out.print("Digite a moeda de destino (ex: BRL): ");
                    String to = sc.next().toUpperCase();

                    System.out.print("Digite o valor: ");
                    double amount = sc.nextDouble();

                    double resultAmount = converter.convertCurrency(data, from, to, amount);
                    System.out.printf("%.2f %s = %.2f %s\n", amount, from, resultAmount, to);
                }
            }

            sc.close();
            System.out.println("Programa encerrado!");
        } catch (Exception e) {
            logger.severe("Erro durante execução: " + e.getMessage());
        }
    }
}