package GUI;

import DP.Cargo;
import DP.Sesion;
import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import util.EstiloFormularioUtil;
import util.FiltroEntradaUtil;
import util.ManejadorErroresSQL;
import util.TextoUtil;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class VentanaCargos extends JPanel {

    private final Sesion sesion;
    private List<Cargo> listaCargos;

    private JTextField txtCodigo;
    private JTextField txtDescripcion;
    private JComboBox<String> cmbEstado;
    private JTextField txtBuscar;

    private JButton btnNuevo;
    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnCerrar;

    private JTable tablaCargos;
    private DefaultTableModel modeloTabla;

    public VentanaCargos(Sesion sesion) {
        this.sesion = sesion;
        this.listaCargos = new ArrayList<>();
        inicializarComponentes();
        aplicarPermisosPorRol();
        cargarCargosDesdeBD();
        precargarSiguienteCodigo();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel norte = new JPanel(new BorderLayout(0, 8));
        norte.add(EstiloFormularioUtil.crearBannerInstruccion(
                "Instrucción: Complete los campos requeridos del formulario de la opción seleccionada. Los campos con * son obligatorios."
        ), BorderLayout.NORTH);
        norte.add(crearPanelSuperior(), BorderLayout.CENTER);

        add(norte, BorderLayout.NORTH);
        add(crearPanelTabla(), BorderLayout.CENTER);
    }

    private JPanel crearPanelSuperior() {
        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Cargo"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        panelFormulario.add(EstiloFormularioUtil.etiquetaObligatoria("Código de Cargo:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtCodigo = new JTextField(15);
        EstiloFormularioUtil.configurarCampoCodigo(txtCodigo);
        panelFormulario.add(txtCodigo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        panelFormulario.add(EstiloFormularioUtil.etiquetaObligatoria("Descripción del Cargo:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtDescripcion = new JTextField(24);
        EstiloFormularioUtil.aplicarTamanoCampo(txtDescripcion, 260);
        FiltroEntradaUtil.aplicarSoloLetras(txtDescripcion, 50);
        panelFormulario.add(txtDescripcion, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        panelFormulario.add(EstiloFormularioUtil.etiquetaObligatoria("Estado:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        cmbEstado = new JComboBox<>(new String[]{"ACT", "INA"});
        EstiloFormularioUtil.aplicarTamanoCampo(cmbEstado, 120);
        panelFormulario.add(cmbEstado, gbc);

        panelSuperior.add(panelFormulario, BorderLayout.CENTER);
        panelSuperior.add(crearPanelBotones(), BorderLayout.SOUTH);

        return panelSuperior;
    }

    private JPanel crearPanelBotones() {
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

        btnNuevo = new JButton("Nuevo / Limpiar");
        btnNuevo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarFormulario();
            }
        });

        btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardarCargo();
            }
        });

        btnActualizar = new JButton("Actualizar");
        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarCargo();
            }
        });

        btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarCargo();
            }
        });

        btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Container parent = getParent();
                if (parent != null) {
                    parent.remove(VentanaCargos.this);
                    parent.revalidate();
                    parent.repaint();
                }
            }
        });

        panelBotones.add(btnNuevo);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnCerrar);

        return panelBotones;
    }

    private JPanel crearPanelTabla() {
        JPanel panelConsulta = new JPanel(new BorderLayout(6, 6));
        panelConsulta.setBorder(BorderFactory.createTitledBorder("Consulta de Cargos"));

        JPanel panelFiltro = new JPanel(new BorderLayout(6, 6));
        panelFiltro.add(new JLabel("Buscar por descripción:"), BorderLayout.WEST);
        txtBuscar = new JTextField();
        EstiloFormularioUtil.aplicarTamanoCampo(txtBuscar, 240);
        FiltroEntradaUtil.aplicarLongitudMaxima(txtBuscar, 50, true);
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filtrarTabla(txtBuscar.getText());
            }
        });
        panelFiltro.add(txtBuscar, BorderLayout.CENTER);
        panelConsulta.add(panelFiltro, BorderLayout.NORTH);

        String[] columnas = {"Código", "Descripción", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaCargos = new JTable(modeloTabla);
        tablaCargos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCargos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cargarFilaSeleccionada();
            }
        });

        panelConsulta.add(new JScrollPane(tablaCargos), BorderLayout.CENTER);
        return panelConsulta;
    }

    private void aplicarPermisosPorRol() {
        if (sesion != null && sesion.esSoloConsulta()) {
            txtCodigo.setEditable(false);
            txtDescripcion.setEditable(false);
            cmbEstado.setEnabled(false);
            btnGuardar.setEnabled(false);
            btnActualizar.setEnabled(false);
            btnEliminar.setEnabled(false);
        }
    }

    private void cargarCargosDesdeBD() {
        if (sesion == null || sesion.getConexionActiva() == null) {
            return;
        }
        try {
            listaCargos = Cargo.consultarTodosDP(sesion.getConexionActiva());
            filtrarTabla(txtBuscar.getText());
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void filtrarTabla(String textoFiltro) {
        modeloTabla.setRowCount(0);
        String filtro = TextoUtil.normalizarTexto(textoFiltro);

        for (int i = 0; i < listaCargos.size(); i++) {
            Cargo cargo = listaCargos.get(i);
            String descripcion = TextoUtil.normalizarTexto(cargo.getRolDescripcion());
            if (filtro.isEmpty() || descripcion.contains(filtro)) {
                Object[] fila = {cargo.getIdRol(), cargo.getRolDescripcion(), cargo.getRolEstado()};
                modeloTabla.addRow(fila);
            }
        }
    }

    private void cargarFilaSeleccionada() {
        int fila = tablaCargos.getSelectedRow();
        if (fila < 0) {
            return;
        }
        String codigo = String.valueOf(modeloTabla.getValueAt(fila, 0));
        String descripcion = String.valueOf(modeloTabla.getValueAt(fila, 1));
        String estado = String.valueOf(modeloTabla.getValueAt(fila, 2));

        txtCodigo.setText(codigo);
        txtDescripcion.setText(descripcion);
        cmbEstado.setSelectedItem(estado);
        txtCodigo.setEditable(false);
    }

    private void limpiarFormulario() {
        txtCodigo.setText("");
        txtDescripcion.setText("");
        cmbEstado.setSelectedItem("ACT");
        tablaCargos.clearSelection();
        precargarSiguienteCodigo();
        txtDescripcion.requestFocus();
    }

    private void precargarSiguienteCodigo() {
        if (sesion == null || sesion.getConexionActiva() == null || sesion.esSoloConsulta()) {
            return;
        }
        try {
            txtCodigo.setText(Cargo.generarSiguienteCodigoDP(sesion.getConexionActiva()));
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private Cargo construirCargoDesdeFormulario() {
        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcion.getText();
        String estado = (String) cmbEstado.getSelectedItem();
        return new Cargo(codigo, descripcion, estado);
    }

    private void guardarCargo() {
        try {
            Cargo cargo = construirCargoDesdeFormulario();
            if (cargo.registrarDP(sesion.getConexionActiva())) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cargo registrado correctamente.",
                        "Registro Exitoso",
                        JOptionPane.INFORMATION_MESSAGE
                );
                cargarCargosDesdeBD();
                limpiarFormulario();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void actualizarCargo() {
        try {
            Cargo cargo = construirCargoDesdeFormulario();
            if (cargo.actualizarDP(sesion.getConexionActiva())) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cargo actualizado correctamente.",
                        "Actualización Exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );
                cargarCargosDesdeBD();
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "No se encontró el cargo especificado para actualizar.",
                        "Aviso",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }

    private void eliminarCargo() {
        String codigo = txtCodigo.getText() != null ? txtCodigo.getText().trim() : "";
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione un cargo de la tabla o ingrese el código para eliminar.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar el cargo " + codigo + "?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Cargo cargo = new Cargo();
            cargo.setIdRol(codigo);
            if (cargo.eliminarDP(sesion.getConexionActiva())) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cargo eliminado correctamente.",
                        "Eliminación Exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );
                cargarCargosDesdeBD();
                limpiarFormulario();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "No se encontró el cargo especificado para eliminar.",
                        "Aviso",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            ManejadorErroresSQL.mostrarError(this, ex);
        }
    }
}
