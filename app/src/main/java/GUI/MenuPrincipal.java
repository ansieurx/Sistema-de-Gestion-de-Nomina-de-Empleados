package GUI;

import DP.Sesion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.MenuSelectionManager;

/** Ventana principal de vista única intercambiable del Sistema de Talento Humano y Nómina. */
public class MenuPrincipal extends JFrame {

    private final Sesion sesion;
    private JPanel panelContenido;
    private JMenu menuCargos;
    private JMenu menuDepartamentos;
    private JMenu menuColaboradores;
    private JMenu menuNomina;
    private JMenu menuActivoActual;

    public MenuPrincipal(Sesion sesion) {
        this.sesion = sesion;
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        String usuario = sesion != null ? sesion.getUsuario() : "";
        String rol = sesion != null ? formatearRol(sesion.getRolActivo()) : "Sin rol";
        setTitle("Menú Principal - Talento Humano y Nómina  |  Usuario: " + usuario + " (" + rol + ")");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        int ancho = pantalla.width < 1200 ? (int) (pantalla.width * 0.9) : 1200;
        int alto = pantalla.height < 750 ? (int) (pantalla.height * 0.9) : 750;
        setSize(ancho, alto);
        setMinimumSize(new Dimension(1024, 650));
        setResizable(true);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarSesionYSalir();
            }
        });
    }

    private void inicializarComponentes() {
        setJMenuBar(crearBarraMenu());

        panelContenido = new JPanel(new BorderLayout());
        panelContenido.setBackground(new Color(230, 235, 239));
        panelContenido.setOpaque(true);

        JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        panelEstado.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(205, 212, 220)));
        String usuario = sesion != null ? sesion.getUsuario() : "";
        String rolActivo = sesion != null ? sesion.getRolActivo() : "";
        panelEstado.add(new JLabel("Sesión activa: " + usuario + "  |  Rol: " + rolActivo));

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(panelContenido, BorderLayout.CENTER);
        contenedor.add(panelEstado, BorderLayout.SOUTH);
        setContentPane(contenedor);
    }

    private JMenuBar crearBarraMenu() {
        JMenuBar barra = new JMenuBar();
        barra.setBackground(Color.WHITE);
        barra.setOpaque(true);
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(255, 165, 0)));

        Font fuenteMenu = new Font("SansSerif", Font.PLAIN, 13);

        JMenu menuArchivo = crearMenu("Archivo", fuenteMenu);
        JMenuItem itemSalir = crearItem("Salir", fuenteMenu);
        itemSalir.setIcon(crearIconoSalir());
        itemSalir.addActionListener(e -> confirmarCerrarSesion());
        menuArchivo.add(itemSalir);

        menuCargos = crearMenuDirecto("Cargos", fuenteMenu, () -> new VentanaCargos(sesion));
        menuDepartamentos = crearMenuDirecto("Departamentos", fuenteMenu, () -> new VentanaDepartamentos(sesion));
        menuColaboradores = crearMenuDirecto("Colaboradores", fuenteMenu, () -> new VentanaEmpleados(sesion));

        menuNomina = crearMenu("Nómina y Pagos", fuenteMenu);
        JMenuItem itemConceptos = crearItem("Catálogo de Conceptos de Nómina", fuenteMenu);
        itemConceptos.addActionListener(e -> {
            marcarMenuActivo(menuNomina);
            mostrarModulo(new VentanaConceptos(sesion));
        });
        JMenuItem itemRolPagos = crearItem("Generación y Gestión de Rol de Pagos", fuenteMenu);
        itemRolPagos.addActionListener(e -> abrirModuloRolPagos());
        menuNomina.add(itemConceptos);
        menuNomina.add(itemRolPagos);

        JMenu menuAyuda = crearMenu("Ayuda", fuenteMenu);
        JMenuItem itemManual = crearItem("Manual de uso", fuenteMenu);
        itemManual.addActionListener(e -> mostrarManualDeUso());
        JMenuItem itemAcerca = crearItem("Acerca de", fuenteMenu);
        itemAcerca.addActionListener(e -> new AcercaDe(this).setVisible(true));
        menuAyuda.add(itemManual);
        menuAyuda.add(itemAcerca);

        barra.add(menuArchivo);
        barra.add(menuCargos);
        barra.add(menuDepartamentos);
        barra.add(menuColaboradores);
        barra.add(menuNomina);
        barra.add(menuAyuda);
        return barra;
    }

    private JMenu crearMenu(String texto, Font fuente) {
        JMenu menu = new JMenu(texto);
        menu.setFont(fuente);
        menu.setOpaque(true);
        menu.setForeground(Color.BLACK);
        menu.setBackground(Color.WHITE);
        menu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        menu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (menu != menuActivoActual) {
                    menu.setOpaque(true);
                    menu.setBackground(new Color(240, 244, 248));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (menu != menuActivoActual) {
                    menu.setOpaque(true);
                    menu.setBackground(Color.WHITE);
                }
            }
        });
        return menu;
    }

    private JMenu crearMenuDirecto(String texto, Font fuente, Supplier<JPanel> proveedorModulo) {
        JMenu menu = crearMenu(texto, fuente);
        menu.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                MenuSelectionManager.defaultManager().clearSelectedPath();
                marcarMenuActivo(menu);
                mostrarModulo(proveedorModulo.get());
            }
        });
        return menu;
    }

    private void marcarMenuActivo(JMenu menuActivo) {
        this.menuActivoActual = menuActivo;
        Font fuenteNormal = new Font("SansSerif", Font.PLAIN, 13);
        Font fuenteActiva = new Font("SansSerif", Font.BOLD, 13);
        Color fondoActivo = new Color(227, 242, 253);
        Color textoActivo = new Color(13, 71, 161);

        for (JMenu menu : new JMenu[]{menuCargos, menuDepartamentos, menuColaboradores, menuNomina}) {
            if (menu == null) {
                continue;
            }
            menu.setOpaque(true);
            if (menu == menuActivo) {
                menu.setBackground(fondoActivo);
                menu.setForeground(textoActivo);
                menu.setFont(fuenteActiva);
            } else {
                menu.setBackground(Color.WHITE);
                menu.setForeground(Color.BLACK);
                menu.setFont(fuenteNormal);
            }
        }
    }

    private JMenuItem crearItem(String texto, Font fuente) {
        JMenuItem item = new JMenuItem(texto);
        item.setFont(fuente);
        item.setForeground(Color.BLACK);
        item.setBackground(Color.WHITE);
        return item;
    }

    private Icon crearIconoSalir() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(220, 120, 20));
                int[] px = {x + 8, x + 15, x + 1};
                int[] py = {y + 1, y + 14, y + 14};
                g2.fillPolygon(px, py, 3);
                g2.setColor(Color.WHITE);
                g2.fillRect(x + 7, y + 5, 2, 5);
                g2.fillRect(x + 7, y + 11, 2, 2);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }

    private void mostrarModulo(JPanel nuevoModulo) {
        if (nuevoModulo == null) {
            return;
        }
        if (panelContenido.getComponentCount() > 0
                && nuevoModulo.getClass().isInstance(panelContenido.getComponent(0))) {
            return;
        }
        panelContenido.removeAll();
        panelContenido.add(nuevoModulo, BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    private void abrirModuloRolPagos() {
        if (sesion == null || !sesion.puedeConsultarRolPagos()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No tiene permisos para esta operación",
                    "Acceso Restringido",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        marcarMenuActivo(menuNomina);
        mostrarModulo(new VentanaRolPagos(sesion));
    }

    private void mostrarManualDeUso() {
        JDialog dialogo = new JDialog(this, "Manual de uso", true);
        dialogo.setSize(560, 340);
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);

        String contenido = """
                GUÍA RÁPIDA DEL SISTEMA DE TALENTO HUMANO Y NÓMINA

                1. Archivo -> Salir: cierra la sesión actual de forma segura y regresa al inicio de sesión.
                2. Cargos: abre directamente la gestión del catálogo de cargos ocupacionales.
                3. Departamentos: abre directamente la gestión de áreas y su colaborador responsable.
                4. Colaboradores: registra empleados, actualiza sueldos, inactiva/reintegra personal y gestiona cargas familiares.
                5. Nómina y Pagos -> Catálogo de Conceptos: consulta o administra bonificaciones y descuentos.
                6. Nómina y Pagos -> Rol de Pagos: genera roles ABI, ajusta conceptos, aprueba/revierte/anula, registra pagos, cierra periodos y exporta PDF.
                7. Área central: al elegir otra opción, la vista anterior se reemplaza automáticamente.
                8. Permisos: las acciones de edición se habilitan según su rol de base de datos.
                """;

        JTextArea area = new JTextArea(contenido);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dialogo.dispose());
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelSur.add(btnCerrar);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        panel.add(panelSur, BorderLayout.SOUTH);

        dialogo.setContentPane(panel);
        dialogo.setVisible(true);
    }

    private void confirmarCerrarSesion() {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Desea cerrar sesión?",
                "Confirmar Cierre de Sesión",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (respuesta == JOptionPane.YES_OPTION) {
            cerrarSesionYSalir();
        }
    }

    private void cerrarSesionYSalir() {
        if (panelContenido != null) {
            panelContenido.removeAll();
        }
        if (sesion != null) {
            sesion.cerrarSesionDP();
        }
        VentanaLogin login = new VentanaLogin();
        login.setVisible(true);
        dispose();
    }

    private String formatearRol(String rol) {
        if ("rol_gerente".equals(rol)) {
            return "Gerente";
        }
        if ("rol_jefe".equals(rol)) {
            return "Jefe";
        }
        if ("rol_auxiliar".equals(rol)) {
            return "Auxiliar";
        }
        return "Sin rol";
    }
}
