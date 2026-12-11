package GUI;

import DP.Sesion;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MenuPrincipal extends JFrame {

    private final Sesion sesion;

    public MenuPrincipal(Sesion sesion) {
        this.sesion = sesion;
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("Menú Principal - Talento Humano y Nómina");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(480, 380);
        setResizable(false);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarSesion();
            }
        });
    }

    private void inicializarComponentes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(12, 12));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        String rolTexto = formatearRol(sesion.getRolActivo());
        JLabel lblEncabezado = new JLabel(
                "Usuario: " + sesion.getUsuario() + "  |  Rol: " + rolTexto,
                SwingConstants.CENTER
        );
        lblEncabezado.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblEncabezado.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        panelPrincipal.add(lblEncabezado, BorderLayout.NORTH);

        JPanel panelBotones = new JPanel(new GridLayout(5, 1, 10, 10));

        JButton btnCargos = new JButton("Gestión de Cargos");
        btnCargos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                VentanaCargos ventanaCargos = new VentanaCargos(sesion);
                ventanaCargos.setVisible(true);
            }
        });

        JButton btnDepartamentos = new JButton("Gestión de Departamentos");
        btnDepartamentos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new VentanaDepartamentos(sesion).setVisible(true);
            }
        });

        JButton btnColaboradores = new JButton("Gestión de Colaboradores");
        btnColaboradores.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new VentanaEmpleados(sesion).setVisible(true);
            }
        });

        JButton btnNomina = new JButton("Módulo de Nómina y Pagos");
        btnNomina.setEnabled(sesion != null && sesion.getRolActivo() != null);
        btnNomina.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirOpcionesNomina();
            }
        });

        JButton btnCerrarSesion = new JButton("Cerrar Sesión");
        btnCerrarSesion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cerrarSesion();
            }
        });

        panelBotones.add(btnCargos);
        panelBotones.add(btnDepartamentos);
        panelBotones.add(btnColaboradores);
        panelBotones.add(btnNomina);
        panelBotones.add(btnCerrarSesion);

        panelPrincipal.add(panelBotones, BorderLayout.CENTER);
        setContentPane(panelPrincipal);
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

    private void abrirOpcionesNomina() {
        Object[] opciones = {
            "Catálogo de Conceptos de Nómina",
            "Generación y Gestión de Rol de Pagos"
        };
        int seleccion = JOptionPane.showOptionDialog(
                this,
                "Seleccione una opción del Módulo de Nómina:",
                "Módulo de Nómina y Pagos",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );
        if (seleccion == 0) {
            new VentanaConceptos(sesion).setVisible(true);
        } else if (seleccion == 1) {
            abrirModuloRolPagos();
        }
    }

    private void abrirModuloRolPagos() {
        if ("rol_jefe".equalsIgnoreCase(sesion.getRolActivo())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Acceso restringido: solo el Auxiliar de TTHH puede generar el rol de pagos mensual.",
                    "Acceso Restringido",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        new VentanaRolPagos(sesion).setVisible(true);
    }

    private void cerrarSesion() {
        if (sesion != null) {
            sesion.cerrarSesionDP();
        }
        VentanaLogin login = new VentanaLogin();
        login.setVisible(true);
        for (java.awt.Window ventana : java.awt.Window.getWindows()) {
            if (ventana != login) {
                ventana.dispose();
            }
        }
    }
}
