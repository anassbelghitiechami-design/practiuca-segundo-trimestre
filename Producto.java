import java.io.Serializable;

/**
 * Clase que representa un Producto dentro del sistema.
 * Contiene información sobre el nombre y el precio, aplicando reglas de
 * validación y formato automático.
 * * @author Anass
 * @version 1.0
 */
public class Producto implements Serializable {

    /** Nombre identificativo del producto */
    private String nombre;

    /** Precio unitario del producto */
    private double precio;

    /**
     * Constructor para crear un objeto Producto.
     * Se aplica formato automático (mayúsculas) y redondeo de seguridad.
     * * @param nombre El nombre que se le asignará al producto.
     * @param precio El precio inicial del producto.
     */
    public Producto(String nombre, double precio) {

        this.nombre = nombre.toUpperCase();

        this.precio = Math.round(precio * 100.0) / 100.0;
    }

    /**
     * Devuelve el nombre del producto.
     * @return El nombre en mayúsculas.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve el precio del producto.
     * @return El precio con máximo dos decimales.
     */
    public double getPrecio() {
        return precio;
    }

    /**
     * Permite modificar el nombre del producto.
     * Validación de datos mediante condicionales.
     * * @param nombre Nuevo nombre para el producto. No debe ser nulo ni vacío.
     */
    public void setNombre(String nombre) {
        if (nombre == null || nombre.equals("")) {
            System.out.println("Error: el nombre no puede estar vacío.");
            return;
        }
        this.nombre = nombre;
    }

    /**
     * Permite modificar el precio del producto.
     *  Encapsulamiento de datos (impide precios incoherentes).
     * * @param precio Nuevo precio para el producto. Debe ser un valor positivo.
     */
    public void setPrecio(double precio) {
        if (precio < 0) {
            System.out.println("Error: el precio no puede ser negativo.");
            return;
        }
        this.precio = precio;
    }
}