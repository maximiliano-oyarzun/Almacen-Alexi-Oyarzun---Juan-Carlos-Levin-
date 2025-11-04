package Controlador;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
 filepath: c:\Users\GAMER\Desktop\Programacion\Almacen.java

 Todo el programa (Producto, Inventario, consola y GUI) está contenido en este archivo.
*/
public class Almacen {

	// -------------------------
	// Modelo: Producto
	// -------------------------
	public static class Producto {
		private final String nombre;
		private int stock;

		public Producto(String nombre, int stock) {
			if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("El nombre no puede estar vacío");
			if (stock < 0) throw new IllegalArgumentException("Stock inicial no puede ser negativo");
			this.nombre = nombre.trim();
			this.stock = stock;
		}

		public String getNombre() {
			return nombre;
		}

		public synchronized int getStock() {
			return stock;
		}

		public synchronized void aumentarStock(int cantidad) {
			if (cantidad <= 0) throw new IllegalArgumentException("Cantidad debe ser positiva");
			this.stock += cantidad;
		}

		public synchronized boolean disminuirStock(int cantidad) {
			if (cantidad <= 0) throw new IllegalArgumentException("Cantidad debe ser positiva");
			if (cantidad > stock) return false;
			this.stock -= cantidad;
			return true;
		}

		@Override
		public String toString() {
			return String.format("%s — %d unidades", nombre, stock);
		}
	}

	// -------------------------
	// Gestión: Inventario
	// -------------------------
	public static class Inventario {
		private final List<Producto> productos = new ArrayList<>();

		// agrega o crea (case-insensitive)
		public synchronized Producto agregarStock(String nombre, int cantidad) {
			if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("Nombre vacío");
			if (cantidad <= 0) throw new IllegalArgumentException("Cantidad debe ser positiva");
			String key = nombre.trim().toLowerCase();
			for (Producto p : productos) {
				if (p.getNombre().toLowerCase().equals(key)) {
					p.aumentarStock(cantidad);
					return p;
				}
			}
			Producto nuevo = new Producto(nombre.trim(), cantidad);
			productos.add(nuevo);
			return nuevo;
		}

		// resta stock (vender)
		public synchronized boolean restarStock(String nombre, int cantidad) {
			if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("Nombre vacío");
			if (cantidad <= 0) throw new IllegalArgumentException("Cantidad debe ser positiva");
			String key = nombre.trim().toLowerCase();
			for (Producto p : productos) {
				if (p.getNombre().toLowerCase().equals(key)) {
					return p.disminuirStock(cantidad);
				}
			}
			return false;
		}

		public synchronized List<Producto> listar() {
			return new ArrayList<>(productos);
		}

		public synchronized List<Producto> criticos() {
			List<Producto> res = new ArrayList<>();
			for (Producto p : productos) {
				if (p.getStock() <= 5) res.add(p);
			}
			return res;
		}

		public synchronized void guardarEnArchivo(String ruta) throws IOException {
			try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))) {
				for (Producto p : productos) {
					bw.write(p.getNombre() + "," + p.getStock());
					bw.newLine();
				}
			}
		}

		public synchronized int totalProductos() {
			return productos.size();
		}

		public synchronized int totalUnidades() {
			int total = 0;
			for (Producto p : productos) total += p.getStock();
			return total;
		}

		// Nuevo: eliminar producto por nombre (case-insensitive). Devuelve true si se eliminó.
		public synchronized boolean eliminarProducto(String nombre) {
			if (nombre == null || nombre.trim().isEmpty()) throw new IllegalArgumentException("Nombre vacío");
			String key = nombre.trim().toLowerCase();
			for (int i = 0; i < productos.size(); i++) {
				if (productos.get(i).getNombre().toLowerCase().equals(key)) {
					productos.remove(i);
					return true;
				}
			}
			return false;
		}
	}

	// -------------------------
	// Interfaz de consola
	// -------------------------
	public static class MainConsole {
		private static final String ANSI_RESET = "\u001B[0m";
		private static final String ANSI_GREEN = "\u001B[32m";
		private static final String ANSI_CYAN = "\u001B[36m";
		private static final String ANSI_RED = "\u001B[31m";
		private final Inventario inventario;

		public MainConsole(Inventario inv) {
			this.inventario = inv;
		}

		public void run() {
			Scanner sc = new Scanner(System.in);
			while (true) {
				System.out.println(ANSI_CYAN + "\n--- Menú Almacén ---" + ANSI_RESET);
				System.out.println("1) Registrar/Agregar stock");
				System.out.println("2) Registrar venta (vender)");
				System.out.println("3) Mostrar inventario");
				System.out.println("4) Mostrar stock crítico (<=5)");
				System.out.println("5) Guardar a archivo");
				System.out.println("6) Estadísticas rápidas");
				System.out.println("7) Eliminar producto mal registrado");
				System.out.println("0) Salir");
				System.out.print("Opción: ");
				String opt = sc.nextLine().trim();
				try {
					if (opt.equals("1")) {
						System.out.print("Nombre del producto: ");
						String nombre = sc.nextLine();
						System.out.print("Cantidad a agregar: ");
						int c = Integer.parseInt(sc.nextLine().trim());
						Producto p = inventario.agregarStock(nombre, c);
						System.out.println(ANSI_GREEN + "Producto agregado/actualizado ✅: " + p + ANSI_RESET);
					} else if (opt.equals("2")) {
						System.out.print("Nombre del producto: ");
						String nombre = sc.nextLine();
						System.out.print("Cantidad a vender: ");
						int c = Integer.parseInt(sc.nextLine().trim());
						boolean ok = inventario.restarStock(nombre, c);
						if (ok) System.out.println(ANSI_GREEN + "Venta registrada ✅" + ANSI_RESET);
						else System.out.println(ANSI_RED + "No se pudo realizar la venta (producto no existe o stock insuficiente)" + ANSI_RESET);
					} else if (opt.equals("3")) {
						List<Producto> lista = inventario.listar();
						System.out.println(ANSI_CYAN + "--- Inventario ---" + ANSI_RESET);
						if (lista.isEmpty()) System.out.println("(vacío)");
						for (Producto p : lista) System.out.println("• " + p + (p.getStock() <= 5 ? "  ⚠️" : ""));
					} else if (opt.equals("4")) {
						List<Producto> crit = inventario.criticos();
						System.out.println(ANSI_CYAN + "--- Stock crítico (<=5) ---" + ANSI_RESET);
						if (crit.isEmpty()) System.out.println("¡Todo bien! ✅");
						for (Producto p : crit) System.out.println("• " + p);
					} else if (opt.equals("5")) {
						System.out.print("Ruta archivo (ejemplo: inventario.txt): ");
						String ruta = sc.nextLine().trim();
						inventario.guardarEnArchivo(ruta);
						System.out.println(ANSI_GREEN + "Guardado correctamente en " + ruta + " ✅" + ANSI_RESET);
					} else if (opt.equals("6")) {
						System.out.println(ANSI_CYAN + "--- Estadísticas ---" + ANSI_RESET);
						System.out.println("Productos distintos: " + inventario.totalProductos());
						System.out.println("Unidades totales: " + inventario.totalUnidades());
						System.out.println("En crítico: " + inventario.criticos().size());
					} else if (opt.equals("7")) {
						System.out.print("Nombre del producto a eliminar: ");
						String nombre = sc.nextLine();
						System.out.print("Confirma eliminación? (s/N): ");
						String conf = sc.nextLine().trim().toLowerCase();
						if (!conf.equals("s") && !conf.equals("si")) {
							System.out.println(ANSI_RED + "Eliminación cancelada" + ANSI_RESET);
						} else {
							boolean removed = inventario.eliminarProducto(nombre);
							if (removed) System.out.println(ANSI_GREEN + "Producto eliminado ✅" + ANSI_RESET);
							else System.out.println(ANSI_RED + "Producto no encontrado" + ANSI_RESET);
						}
					} else if (opt.equals("0")) {
						System.out.println("Saliendo... adiós 👋");
						break;
					} else {
						System.out.println(ANSI_RED + "Opción no válida" + ANSI_RESET);
					}
				} catch (NumberFormatException nfe) {
					System.out.println(ANSI_RED + "Número inválido" + ANSI_RESET);
				} catch (Exception e) {
					System.out.println(ANSI_RED + "Error: " + e.getMessage() + ANSI_RESET);
				}
			}
		}
	}

	// -------------------------
	// GUI: InventarioFrame
	// -------------------------
	public static class InventarioFrame extends JFrame {
		private final Inventario inventario;
		private final DefaultListModel<String> listModel = new DefaultListModel<>();
		private final JList<String> jList = new JList<>(listModel);

		public InventarioFrame(Inventario inv) {
			super("Inventario - Ventana");
			this.inventario = inv;
			setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			setSize(480, 380);
			setLocationRelativeTo(null);
			initUI();
			refreshList();
			// cuando se cierra la ventana, solo la ventana se cierra (no termina la app si consola está activa)
			addWindowListener(new WindowAdapter() {
				@Override
				public void windowClosing(WindowEvent e) {
					// nada extra
				}
			});
		}

		private void initUI() {
			JPanel p = new JPanel(new BorderLayout(8, 8));
			jList.setFont(new Font("Monospaced", Font.PLAIN, 12));
			p.add(new JScrollPane(jList), BorderLayout.CENTER);

			JPanel botones = new JPanel();

			JButton btnAgregar = new JButton("Agregar");
			JButton btnVender = new JButton("Vender");
			JButton btnGuardar = new JButton("Guardar");
			JButton btnStats = new JButton("Estadísticas");
			JButton btnEliminar = new JButton("Eliminar"); // nuevo botón

			btnAgregar.addActionListener(e -> {
				String nombre = JOptionPane.showInputDialog(this, "Nombre del producto:");
				if (nombre == null) return;
				String sCant = JOptionPane.showInputDialog(this, "Cantidad a agregar:");
				if (sCant == null) return;
				try {
					int c = Integer.parseInt(sCant.trim());
					Producto pAdded = inventario.agregarStock(nombre, c);
					JOptionPane.showMessageDialog(this, "Producto agregado ✅\n" + pAdded);
					refreshList();
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
				}
			});

			btnVender.addActionListener(e -> {
				String nombre = JOptionPane.showInputDialog(this, "Nombre del producto:");
				if (nombre == null) return;
				String sCant = JOptionPane.showInputDialog(this, "Cantidad a vender:");
				if (sCant == null) return;
				try {
					int c = Integer.parseInt(sCant.trim());
					boolean ok = inventario.restarStock(nombre, c);
					if (ok) JOptionPane.showMessageDialog(this, "Venta registrada ✅");
					else JOptionPane.showMessageDialog(this, "No se pudo vender (no existe o stock insuficiente)", "Aviso", JOptionPane.WARNING_MESSAGE);
					refreshList();
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
				}
			});

			btnGuardar.addActionListener(e -> {
				String ruta = JOptionPane.showInputDialog(this, "Ruta archivo para guardar:", "inventario.txt");
				if (ruta == null) return;
				try {
					inventario.guardarEnArchivo(ruta);
					JOptionPane.showMessageDialog(this, "Guardado en " + ruta + " ✅");
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this, "Error guardando: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
				}
			});

			btnStats.addActionListener(e -> {
				String stats = String.format("Productos distintos: %d%nUnidades totales: %d%nEn crítico: %d",
						inventario.totalProductos(), inventario.totalUnidades(), inventario.criticos().size());
				JOptionPane.showMessageDialog(this, stats, "Estadísticas", JOptionPane.INFORMATION_MESSAGE);
			});

			btnEliminar.addActionListener(e -> {
				String nombre = JOptionPane.showInputDialog(this, "Nombre del producto a eliminar:");
				if (nombre == null) return;
				int resp = JOptionPane.showConfirmDialog(this,
						"¿Eliminar el producto \"" + nombre + "\"? Esta acción no se puede deshacer.",
						"Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
				if (resp != JOptionPane.YES_OPTION) return;
				try {
					boolean removed = inventario.eliminarProducto(nombre);
					if (removed) JOptionPane.showMessageDialog(this, "Producto eliminado ✅");
					else JOptionPane.showMessageDialog(this, "Producto no encontrado", "Aviso", JOptionPane.WARNING_MESSAGE);
					refreshList();
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
				}
			});

			botones.add(btnAgregar);
			botones.add(btnVender);
			botones.add(btnEliminar); // agregado al panel
			botones.add(btnStats);
			botones.add(btnGuardar);

			p.add(botones, BorderLayout.SOUTH);
			setContentPane(p);
		}

		private void refreshList() {
			SwingUtilities.invokeLater(() -> {
				listModel.clear();
				List<Producto> lista = inventario.listar();
				if (lista.isEmpty()) listModel.addElement("agrega un producto");
				for (Producto p : lista) {
					String label = String.format("%-25s %4d", p.getNombre(), p.getStock());
					if (p.getStock() <= 5) label += "  ⚠️ advertencia";
					listModel.addElement(label);
				}
			});
		}
	}

	// -------------------------
	// Punto de entrada
	// -------------------------
	public static void main(String[] args) {
		Inventario inventario = new Inventario();
		Scanner sc = new Scanner(System.in);
		System.out.println("\u001B[34m== Almacén Inteligente ==\u001B[0m");
		System.out.println("1) Consola  2) GUI  3) Ambas  (presiona 1,2 o 3 y Enter)");
		String opt = sc.nextLine().trim();
		if (opt.equals("2")) {
			// Solo GUI
			SwingUtilities.invokeLater(() -> new InventarioFrame(inventario).setVisible(true));
		} else if (opt.equals("1")) {
			// Solo consola
			new MainConsole(inventario).run();
		} else {
			// Ambas: lanzar GUI y consola en paralelo
			SwingUtilities.invokeLater(() -> new InventarioFrame(inventario).setVisible(true));
			new MainConsole(inventario).run();
		}
		sc.close();
	}
}
