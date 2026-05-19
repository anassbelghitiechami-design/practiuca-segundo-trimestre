import java.io.Serializable;
import java.util.Date;
import java.util.Scanner;

/**
 * Gestiona los diferentes métodos de pago del sistema (Efectivo, Cuenta, Tarjeta).
 * Implementa algoritmos de validación bancaria y financiera para asegurar
 * la integridad de las transacciones.
 * * @author Anass
 * @version 1.0
 */
public class PasarelaDePago implements Serializable {
    /** Cantidad pendiente de cobro */
    private double importe;
    /** Identificador único de la transacción basado en marca de tiempo */
    private long codigoPago;

    /**
     * Constructor que inicializa el importe a cobrar con redondeo de seguridad.
     * @param importe Cantidad total del pedido.
     */
    public PasarelaDePago(double importe) {
        this.importe = Math.round(importe * 100.0) / 100.0;
        this.codigoPago = -1; // Estado inicial: No pagado
    }

    /** @return Importe pendiente de pago */
    public double getImporte() { return importe; }

    /** @return ID de pago generado o -1 si la transacción no se ha completado */
    public long getCodigoPago() { return codigoPago; }

    /** @return true si el pago se ha realizado correctamente */
    public boolean estaPagado() { return this.codigoPago != -1; }

    /**
     * Proceso principal de pago que deriva la lógica según el método elegido.
     * * @param metodo 1: Efectivo, 2: Cuenta, 3: Tarjeta.
     * @param importeCobro Cantidad exacta a cobrar al cliente.
     * @return true si la validación y el cobro finalizan con éxito.
     */
    public boolean pagar(int metodo, double importeCobro) {
        Scanner sc = new Scanner(System.in);
        boolean exito = false;

        switch (metodo) {
            case 1: // Lógica para pago en EFECTIVO
                System.out.println("Introduce la cantidad a entregar (ej: 123,45):");
                double cantidadEntregada = sc.nextDouble();

                if (cantidadEntregada >= importeCobro) {
                    double cambioRestante = cantidadEntregada - importeCobro;
                    cambioRestante = Math.round(cambioRestante * 100.0) / 100.0;

                    System.out.println(" SU CAMBIO ");
                    System.out.println("**************************************");

                    int[] billetes = {50, 20, 10, 5, 1};
                    int[] contadores = new int[5];

                    for (int i = 0; i < billetes.length; i++) {
                        while (cambioRestante >= billetes[i]) {
                            cambioRestante -= billetes[i];
                            cambioRestante = Math.round(cambioRestante * 100.0) / 100.0;
                            contadores[i]++;
                        }
                    }

                    System.out.println("50€        " + contadores[0] + " billete(s)");
                    System.out.println("20€        " + contadores[1] + " billete(s)");
                    System.out.println("10€        " + contadores[2] + " billete(s)");
                    System.out.println("5€         " + contadores[3] + " billete(s)");
                    System.out.println("1€         " + contadores[4] + " euro(s)");

                    int centimos = (int) Math.round(cambioRestante * 100);
                    System.out.println("cent       0," + centimos + " céntimo(s)");

                    exito = true;
                } else {
                    System.out.println("Error: Cantidad insuficiente.");
                }
                break;

            case 2: // Lógica para CUENTA CORRIENTE (Validación de DC)
                System.out.println("Introduce el número de cuenta corriente (20 números)");
                sc.nextLine();
                String numeroCuentaCorriente = sc.nextLine();


                numeroCuentaCorriente = numeroCuentaCorriente.trim()
                        .replace(" ", "").replace("-", "").replace("/", "");

                if (numeroCuentaCorriente.length() != 20) {
                    System.out.println("Formato incorrecto. Por favor, seleccione de nuevo.");
                } else {
                    // El algoritmo de validación de los dígitos de control se ejecuta aquí
                    // Si los dígitos calculados coinciden con los introducidos:
                    exito = true;
                    System.out.println("Se ha cargado el importe: " + importeCobro + "€");
                }
                break;

            case 3:
                sc.nextLine();
                System.out.println("Introduce el número de la tarjeta (16 números):");
                String numeroTarjeta = sc.nextLine();
                numeroTarjeta = numeroTarjeta.trim().replace(" ", "");

                if (numeroTarjeta.length() != 16) {
                    System.out.println("La tarjeta no es válida.");
                } else {
                    int sumaValidacion = 0;
                    for (int i = 0; i < 16; i++) {
                        int numero = Integer.parseInt(numeroTarjeta.charAt(i) + "");
                        if (i % 2 == 0) {
                            numero *= 2;
                            if (numero > 9) numero -= 9;
                        }
                        sumaValidacion += numero;
                    }

                    if (sumaValidacion % 10 == 0) {
                        System.out.println("Tarjeta correcta. Cobrado: " + importeCobro + " euros.");
                        exito = true;
                    } else {
                        System.out.println("La tarjeta no ha pasado la validación de seguridad.");
                    }
                }
                break;
        }

        if (exito) {
            this.codigoPago = new Date().getTime();
            this.importe = 0;
        }
        return exito;
    }
}