
import Controlador.Almacen;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.UUID;


public class InventarioTest {

    private Almacen.Inventario inv;

    @Before
    public void setup() {
        inv = new Almacen.Inventario();
    }

    @Test
    public void testAgregarYSumarCaseInsensitive() {
        String nombre = "prod-" + UUID.randomUUID().toString().substring(0, 8);
        Almacen.Producto p1 = inv.agregarStock(nombre, 8);
        assertEquals(nombre, p1.getNombre());
        assertEquals(8, p1.getStock());

        // Agregar con distinto case debe sumar (case-insensitive)
        Almacen.Producto p2 = inv.agregarStock(nombre.toUpperCase(), 5);
        assertEquals(13, p2.getStock());
    }

    @Test
    public void testRestarInsuficienteYNoNegativo() {
        String nombre = "item-" + UUID.randomUUID().toString().substring(0, 8);
        inv.agregarStock(nombre, 2);

        // Vender más de lo disponible devuelve false
        boolean ok = inv.restarStock(nombre, 5);
        assertFalse(ok);

        // Stock no se vuelve negativo
        Almacen.Producto p = inv.listar().stream().filter(x -> x.getNombre().equals(nombre)).findFirst().orElse(null);
        assertNotNull(p);
        assertTrue(p.getStock() >= 0);
    }

    @Test
    public void testValidacionesGenerales() {
        // Nombre vacío al agregar
        assertThrows(IllegalArgumentException.class, () -> inv.agregarStock("", 2));
        // Cantidad negativa al agregar
        assertThrows(IllegalArgumentException.class, () -> inv.agregarStock("algo", -1));
        // Cantidad negativa al restar
        assertThrows(IllegalArgumentException.class, () -> inv.restarStock("algo", -5));
        // Eliminar con nombre vacío (si el método existe)
        assertThrows(IllegalArgumentException.class, () -> inv.eliminarProducto(""));
    }
}
