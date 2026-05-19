import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;

/**
 * Representa a un usuario del sistema de gestión.
 * Almacena datos personales, realiza validaciones de contacto y mantiene
 * un registro histórico de los pedidos finalizados.
 * * @author Anass
 * @version 1.0
 */
public class Cliente implements Serializable {
    /** Nombre de pila del cliente */
    private String nombre;
    /** Apellidos del cliente */
    private String apellidos;
    /** Número de teléfono de contacto (identificador único) */
    private String telefono;
    /** Dirección física para entregas */
    private String direccion;
    /** Fecha en la que el cliente fue registrado en el sistema */
    private Date fechaAlta;
    /** Lista de pedidos que han sido pagados y cerrados */
    private ArrayList<Pedido> historial;

    /**
     * Constructor para dar de alta un nuevo cliente.
     * Realiza un pre-procesamiento de los datos para asegurar uniformidad en la base de datos.
     * * @param nombre El nombre (se almacenará en minúsculas).
     * @param apellidos Los apellidos (se almacenarán en mayúsculas).
     * @param telefono El número de teléfono (se eliminan espacios en blanco).
     * @param direccion La dirección de contacto.
     */
    public Cliente(String nombre, String apellidos, String telefono, String direccion) {
        this.nombre = nombre.toLowerCase();
        this.apellidos = apellidos.toUpperCase();
        this.telefono = telefono.trim().replace(" ", "");
        this.direccion = direccion;
        this.fechaAlta = new Date();
        this.historial = new ArrayList<>();
    }

    /**
     * Valida si el número de teléfono cumple con el formato estándar español.
     * Comprueba que tenga 9 dígitos y que comience por un rango válido (6, 7, 8 o 9).
     * * @return true si el teléfono es válido, false en caso contrario.
     */
    public boolean telefonoValido() {
        if (telefono.length() != 9) return false;
        char primero = telefono.charAt(0);
        return primero == '6' || primero == '7' || primero == '8' || primero == '9';
    }

    /**
     * Incorpora un pedido al registro histórico del cliente.
     * Solo se añaden aquellos pedidos que han completado el proceso de pago.
     * * @param p El objeto Pedido a registrar.
     */
    public void agregarPedido(Pedido p) {
        if (p != null && p.getPago() != null && p.getPago().estaPagado()) {
            historial.add(p);
            System.out.println("Pedido añadido al historial de " + nombre);
        }
    }

    /**
     * Inicia el proceso de compra creando una nueva instancia de Pedido vinculada a este cliente.
     * * @return Un nuevo objeto Pedido asociado al cliente actual.
     */
    public Pedido realizarPedido() {
        return new Pedido(this);
    }

    /** @return El nombre y apellidos combinados con su formato correspondiente. */
    public String getNombreCompleto() { return nombre + " " + apellidos; }

    /** @return El número de teléfono procesado. */
    public String getTelefono() { return telefono; }
}