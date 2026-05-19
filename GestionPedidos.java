import java.io.*;
import java.util.Date;
import java.util.Scanner;


/**
 * Clase principal que gestiona el sistema de pedidos de la aplicación.
 * Coordina la búsqueda de clientes, la selección de productos y el proceso de pago.
 * * @author Anass
 * @version 1.0
 */
public class GestionPedidos  implements Serializable {

    /** * Uso de HashMap: Se elige para indexar clientes por su teléfono.
     * Garantiza que no existan teléfonos duplicados y permite una búsqueda
     * directa (O(1)) sin tener que recorrer toda la lista, optimizando el rendimiento.
     */
    private java.util.HashMap<String, Cliente> listaClientes = new java.util.HashMap<>();

    /** * Uso de TreeMap: Se utiliza para el catálogo de productos.
     * Mantiene los elementos ordenados alfabéticamente por su nombre de forma automática
     * y prohíbe nombres de productos repetidos.
     */
    private java.util.TreeMap<String, Producto> catalogoProductos = new java.util.TreeMap<>();

    /**
     * Constructor que inicializa el sistema con datos de prueba.
     * Carga un cliente predeterminado y el catálogo de productos inicial.
     */
    public GestionPedidos() {
        Cliente c = new Cliente("Anass", "Belghiti", "722809520", "Calle Mayor 1");
        listaClientes.put(c.getTelefono(), c);

        catalogoProductos.put("AGUA", new Producto("AGUA", 0.35));
        catalogoProductos.put("BOCADILLO", new Producto("BOCADILLO", 3.55));
        catalogoProductos.put("CERVEZA", new Producto("CERVEZA", 0.75));
        catalogoProductos.put("COCACOLA", new Producto("COCACOLA", 0.59));
        catalogoProductos.put("HAMBURGUESA", new Producto("HAMBURGUESA", 3.75));
        catalogoProductos.put("PIZZA", new Producto("PIZZA", 4.50));
    }

    public void guardarDatos(String nombreFichero) {
        FileOutputStream fos = null;
        ObjectOutputStream oos = null;

        try {
            // Abrimos los flujos
            fos = new FileOutputStream(nombreFichero);
            oos = new ObjectOutputStream(fos);

            // Escribimos las colecciones en el fichero
            oos.writeObject(listaClientes);
            oos.writeObject(catalogoProductos);

            System.out.println("-> DATOS GUARDADOS CORRECTAMENTE EN: " + nombreFichero);

        } catch (FileNotFoundException e) {
            System.out.println("ERROR : No se encontró o no se pudo crear el fichero.");
        } catch (IOException e) {
            System.out.println("ERROR DE ESTRUCTURA: Fallo al escribir los datos. " + e.getMessage());
        } finally {
            // Bloque finally obligatorio del libro para cerrar los flujos a mano
            try {
                if (oos != null) {
                    oos.close();
                }
                if (fos != null) {
                    fos.close();
                }
            } catch (IOException e) {
                System.out.println("Error al cerrar los flujos.");
            }
        }
    }

    /**
     * Recupera los datos desde un fichero.
     */

    public void recuperarDatos(String nombreFichero) {
        File f = new File(nombreFichero);


        if (!f.exists()) {
            System.out.println("AVISO: El fichero '" + nombreFichero + "' no existe. Iniciando con datos de prueba...");
            return;
        }

        FileInputStream fis = null;
        ObjectInputStream ois = null;

        try {
            fis = new FileInputStream(nombreFichero);
            ois = new ObjectInputStream(fis);

            // Leemos y restauramos el estado de las colecciones
            listaClientes = (java.util.HashMap<String, Cliente>) ois.readObject();
            catalogoProductos = (java.util.TreeMap<String, Producto>) ois.readObject();

            System.out.println("-> DATOS RECUPERADOS EXITOSAMENTE DESDE: " + nombreFichero);

        } catch (FileNotFoundException e) {
            System.out.println("ERROR: El fichero desapareció durante la lectura.");
        } catch (ClassNotFoundException e) {
            System.out.println("ERROR DE CLASE: Los objetos del fichero no son compatibles.");
        } catch (IOException e) {
            System.out.println("ERROR : Fallo de lectura o fichero dañado.");
        } finally {
            // Cierre manual obligatorio
            try {
                if (ois != null) {
                    ois.close();
                }
                if (fis != null) {
                    fis.close();
                }
            } catch (IOException e) {
                System.out.println("Error  al cerrar los flujos de lectura.");
            }
        }
    }
}



    /**
     * Punto de entrada de la aplicación.
     * Controla el bucle principal de la interfaz de consola, la validación
     * de acceso del cliente y la lógica de la pasarela de pago.
     * * @param args Argumentos de línea de comandos.
     */
    public static void main(String[] args) {
        GestionPedidos gestion = new GestionPedidos();
        Scanner sc = new Scanner(System.in);

        do {
            System.out.println("\n--- GESTIÓN DE PEDIDOS ---");
            System.out.print("INTRODUZCA TELÉFONO (0 SALIR): ");

            // Salida controlada del sistema
            if (sc.hasNext("0")) {
                System.out.println("GRACIAS POR USAR NUESTRO SOFTWARE!. ");
                System.exit(0);
            }

            String leido = sc.nextLine().trim();

            /*
             * BÚSQUEDA DEL CLIENTE
             * Se verifica si el teléfono introducido existe como llave en el HashMap.
             */
            if (gestion.listaClientes.containsKey(leido)) {
                Cliente clienteActual = gestion.listaClientes.get(leido);
                Pedido miPedido = clienteActual.realizarPedido();

                /*
                 * CONVERSIÓN DE COLECCIÓN
                 * Pasamos los valores del TreeMap a un ArrayList para permitir al usuario
                 * seleccionar productos mediante un índice numérico (1, 2, 3...).
                 */
                java.util.ArrayList<Producto> listaMenu = new java.util.ArrayList<>(gestion.catalogoProductos.values());

                int seleccion = -1;
                while (seleccion != 0) {
                    System.out.println("\n--- ELIJA PRODUCTOS (0 para finalizar) ---");

                    for (int i = 0; i < listaMenu.size(); i++) {
                        Producto p = listaMenu.get(i);
                        System.out.println((i + 1) + ".- " + p.getNombre() + " (" + p.getPrecio() + "€)");
                    }

                    System.out.print("Selección: ");
                    seleccion = sc.nextInt();
                    sc.nextLine(); // Limpieza de buffer

                    if (seleccion > 0 && seleccion <= listaMenu.size()) {
                        miPedido.agregarProducto(listaMenu.get(seleccion - 1));
                    }
                }

                // Resumen del pedido mediante el método toString optimizado de Pedido
                System.out.println("\nResumen de su pedido:");
                System.out.println(miPedido.toString());

                System.out.print("¿Continuar? (S/N): ");
                if (sc.nextLine().trim().equalsIgnoreCase("S")) {
                    System.out.println("\n--- PASARELA DE PAGO ---");
                    System.out.println("1. Efectivo | 2. Cuenta | 3. Tarjeta");
                    int metodo = sc.nextInt();
                    sc.nextLine();

                    if (metodo == 1) {
                        double total = miPedido.getTotal();
                        System.out.println("Importe a pagar: " + total + " €");
                        System.out.print("Introduzca importe entregado: ");
                        double entregado = sc.nextDouble();
                        sc.nextLine();

                        if (entregado >= total) {
                            double cambio = entregado - total;
                            // Redondeo a dos decimales para evitar errores de precisión en tipos double
                            cambio = Math.round(cambio * 100.0) / 100.0;

                            /*
                             * ALGORITMO DE DESGLOSE DE CAMBIO POR RESTAS SUCESIVAS
                             * Se utiliza una variable auxiliar para ir restando el valor de los
                             * billetes/monedas sin perder el dato del cambio original.
                             */
                            System.out.println("\n SU CAMBIO");
                            System.out.println("******************");
                            int[] v = {50, 20, 10, 5, 1};

                            /*
                             * Se utiliza una variable nueva para realizar el desglose de billetes
                             * sin modificar el valor original del cambio
                             */
                            double auxCambio = cambio;

                            for (int b : v) {
                                int contadorBilletes = 0;

                                /**
                                 * Mientras sea mayor al billete actual, restamos
                                 * el valor y aumentamos el contador .
                                 */
                                while (auxCambio >= b) {
                                    auxCambio = auxCambio - b;
                                    contadorBilletes++;
                                    /**Redondeo necesario tras cada operación aritmética
                                     */
                                    auxCambio = Math.round(auxCambio * 100.0) / 100.0;
                                }

                                /**
                                 * Creamos una variable para guardar la palabra "billete" o "euro".
                                 */
                                String etiqueta; /** Declaramos la variable vacía
                                 */

                                if (b >= 5) {
                                    // Si el valor es 5, 10, 20 o 50, es un billete
                                    etiqueta = " billete(s)";
                                } else {
                                    // Si no (es decir, si es 1), es un euro
                                    etiqueta = " euro(s)";
                                }

                                // Al final pegamos el número de billetes con su etiqueta correspondiente
                                System.out.println(b + "€      " + contadorBilletes + etiqueta);
                            }

                            System.out.println("cent      " + auxCambio + " centimo(s)");
                            System.out.println("Total devolución: " + cambio + " €");

                            miPedido.setEstado("PAGADO");
                        }
                    } else {
                        miPedido.procesarPago(metodo, sc);
                    }
                    Date fechaActual = new Date();

                    if (miPedido.getEstado().equals("PAGADO")) {
                        System.out.println("OPERACIÓN REALIZADA CON ÉXITO.");
                        System.out.println("PEDIDO: " + System.currentTimeMillis() +"      FECHA: " + fechaActual + "  ESTADO: PAGADO");
                    }
                }
            } else {
                System.out.println("ERROR: Teléfono incorrecto.");
            }
        } while (true);
    }
}