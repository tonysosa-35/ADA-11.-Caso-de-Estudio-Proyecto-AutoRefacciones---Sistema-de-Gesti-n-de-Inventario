package gui;

import dao.RefaccionDAO;
import modelo.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaSucursal extends JFrame {
    private Sucursal sucursal;
    private RefaccionDAO refaccionDAO;
    private DefaultTableModel modeloTabla;

    private JTextField txtCodigo, txtNombre, txtPrecio, txtExtra;
    private JComboBox<String> cmbTipo;

    public VentanaSucursal(Sucursal sucursal) {
        this.sucursal = sucursal;
        this.refaccionDAO = new RefaccionDAO();

        setTitle("Sucursal: " + sucursal.getNombre());
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(construirTabla(), BorderLayout.CENTER);
        add(construirFormulario(), BorderLayout.SOUTH);
        add(construirPanelAuditoria(), BorderLayout.NORTH);

        cargarRefacciones();
    }

    private JScrollPane construirTabla() {
        modeloTabla = new DefaultTableModel(new String[]{"Código", "Nombre", "Precio", "Tipo"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tabla = new JTable(modeloTabla);
        return new JScrollPane(tabla);
    }

    private JPanel construirPanelAuditoria() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAuditoria = new JButton("Auditoría Técnica (ISO)");
        btnAuditoria.addActionListener(e -> {
            sucursal.realizarAuditoriaTecnica();
            JOptionPane.showMessageDialog(this,
                "Auditoría completada. Revisa la consola para ver el detalle.",
                "Auditoría Técnica", JOptionPane.INFORMATION_MESSAGE);
        });
        panel.add(btnAuditoria);
        return panel;
    }

    private JPanel construirFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Registrar nueva refacción"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCodigo = new JTextField(10);
        txtNombre = new JTextField(14);
        txtPrecio = new JTextField(8);
        cmbTipo = new JComboBox<>(new String[]{"Mecanica", "Electrica"});
        txtExtra = new JTextField(12);

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Código:"), gbc);
        gbc.gridx = 1; panel.add(txtCodigo, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 3; panel.add(txtNombre, gbc);
        gbc.gridx = 4; panel.add(new JLabel("Precio:"), gbc);
        gbc.gridx = 5; panel.add(txtPrecio, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 1; panel.add(cmbTipo, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Aleación/Voltaje:"), gbc);
        gbc.gridx = 3; panel.add(txtExtra, gbc);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardarRefaccion());
        gbc.gridx = 5; panel.add(btnGuardar, gbc);

        return panel;
    }

    private void cargarRefacciones() {
        modeloTabla.setRowCount(0);
        List<Refaccion> lista = refaccionDAO.obtenerPorSucursal(sucursal.getIdSucursal());
        for (Refaccion r : lista) {
            sucursal.agregarRefaccion(r);
            modeloTabla.addRow(new Object[]{r.getCodigo(), r.getNombre(), r.getPrecio(), r.getTipo()});
        }
    }

    private void guardarRefaccion() {
        try {
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            String tipo = (String) cmbTipo.getSelectedItem();
            String extra = txtExtra.getText().trim();

            if (codigo.isEmpty() || nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Código y nombre son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Refaccion nueva;
            if ("Mecanica".equals(tipo)) {
                nueva = new RefaccionMecanica(codigo, nombre, precio, extra);
            } else {
                double voltaje = extra.isEmpty() ? 0 : Double.parseDouble(extra);
                nueva = new RefaccionElectrica(codigo, nombre, precio, voltaje);
            }

            if (refaccionDAO.guardar(nueva, sucursal.getIdSucursal())) {
                sucursal.agregarRefaccion(nueva);
                modeloTabla.addRow(new Object[]{nueva.getCodigo(), nueva.getNombre(), nueva.getPrecio(), nueva.getTipo()});
                txtCodigo.setText(""); txtNombre.setText(""); txtPrecio.setText(""); txtExtra.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Precio o voltaje inválido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de validación", JOptionPane.ERROR_MESSAGE);
        }
    }
}
