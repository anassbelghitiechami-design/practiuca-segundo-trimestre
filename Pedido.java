import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.Scanner;

/**
 * Gestiona la lógica de un pedido individual.
 * Relaciona al cliente con sus productos, calcula los importes totales
 * y controla el ciclo de vida del pedido (Pendiente o Pagado).
 * * @author Anass
 * @version 1.0
 */
public class Pedido implements Serializable {
    /** Cliente que realiza el pedido */
    private Cliente cliente;
    /** Fecha y hora exacta en la que se finaliza el pago */
    private Date fechaHora;
    /** Listado de productos incluidos en la compra */
    private ArrayList<Producto> productos;
    /** Acumulado económico del pedido */
    private double importeTotal;
    /** Objeto que gestiona la transacción bancaria o en efectivo */
    private PasarelaDePago pago;
    /** Estado actual: PENDIENTE o PAGADO */
    private String estado;

    /**
     * Constructor que inicializa un pedido vacío vinculado a un cliente.
     * @param cliente El cliente titular del pedido.
     */
    public Pedido(Cliente cliente) {
        this.cliente = cliente;
        this.productos = new ArrayList<>();
        this.importeTotal = 0.0;
        this.estado = "PENDIENTE";
    }

    /**
     * Añade un producto a la cesta de la compra.
     * Solo permite añadir elementos si el pedido aún no ha sido abonado.
     * @param p Producto a añadir.
     */
    public void agregarProducto(Producto p) {
        if (estado.equals("PENDIENTE")) {
            productos.add(p);
            this.importeTotal += p.getPrecio();
            this.importeTotal = Math.round(this.importeTotal * 100.0) / 100.0;
        } else {
            System.out.println("Error: No se pueden añadir productos a un pedido ya pagado.");
        }
    }

    /**
     * Inicia el proceso de pago interactivo.
     * Si el pago tiene éxito, actualiza el estado, registra la fecha y
     * añade este pedido al historial del cliente.
     * @param metodo Código del método de pago (1:Efectivo, 2:Cuenta, 3:Tarjeta).
     * @param sc Escáner para la lectura de datos adicionales de pago.
     */
    public void procesarPago(int metodo, Scanner sc) {
        this.pago = new PasarelaDePago(this.importeTotal);
        boolean resultadoOk = pago.pagar(metodo, this.importeTotal);

        if (resultadoOk) {
            this.estado = "PAGADO";
            this.fechaHora = new Date();
            this.cliente.agregarPedido(this);
        } else {
            System.out.println("El pago no se ha podido completar.");
        }
    }

    /**
     * Elimina un producto de la lista según su posición.
     * Recalcula el importe total tras la eliminación.
     * @param posicion Índice del producto en la lista.
     */
    public void eliminarProducto(int posicion) {
        if (estado.equals("PENDIENTE") && posicion >= 0 && posicion < productos.size()) {
            Producto eliminado = productos.remove(posicion);
            this.importeTotal -= eliminado.getPrecio();
            this.importeTotal = Math.round(this.importeTotal * 100.0) / 100.0;
        }
    }

    /**
     * Calcula el sumatorio actual de los precios de los productos.
     * @return double con el total acumulado.
     */
    public double getTotal() {
        double total = 0;
        for (Producto p : productos) {
            total += p.getPrecio();
        }
        return total;
    }

    /**
     * Actualiza el estado del pedido manualmente.
     * @param nuevoEstado Texto con el nuevo estado (ej: PAGADO).
     */
    public void setEstado(String nuevoEstado) {
        this.estado = nuevoEstado;
    }

    /**
     * Genera un ticket de compra detallado y formateado.
     * Agrupa productos idénticos para mostrar cantidades totales, aplica
     * alineación de columnas y añade los datos de pago si el pedido está finalizado.
     * * @return String con la representación visual del pedido.
     */
    @Override
    public String toString() {
        String res = "\nCANT.          PRODUCTO               PRECIO UD.         TOTAL\n";
        res += "=====          =========               =========         =====\n";

        ArrayList<Producto> procesados = new ArrayList<>();

        for (int i = 0; i < productos.size(); i++) {
            Producto pActual = productos.get(i);

            if (!procesados.contains(pActual)) {
                int cantidad = 0;

                for (Producto p : productos) {
                    if (p.getNombre().equals(pActual.getNombre())) {
                        cantidad++;
                    }
                }

                double subtotal = cantidad * pActual.getPrecio();
                subtotal = Math.round(subtotal * 100.0) / 100.0;

                res += String.format("%-15d %-23s %8.2f € %15.2f €\n",
                        cantidad,
                        pActual.getNombre(),
                        pActual.getPrecio(),
                        subtotal);

                procesados.add(pActual);
            }
        }

        res += "--------------------------------------------------------------\n";
        res += "TOTAL --------------------------------------------> " + String.format("%.2f", importeTotal) + " €\n";

        if (estado.equals("PAGADO")) {
            res += "FECHA: " + fechaHora + "\n";
            res += "CÓDIGO PAGO: " + pago.getCodigoPago() + "\n";
        }

        return res;
    }

    /** @return Objeto de la pasarela de pago asociada */
    public PasarelaDePago getPago() { return pago; }

    /** @return Estado actual del pedido */
    public String getEstado() { return estado; }
}