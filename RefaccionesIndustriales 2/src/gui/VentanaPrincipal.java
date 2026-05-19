package gui;

import dao.SucursalDAO;
import modelo.Sucursal;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class VentanaPrincipal extends JFrame {
    private SucursalDAO sucursalDAO;
    private DefaultListModel<Sucursal> modeloLista;

    public VentanaPrincipal() {
        sucursalDAO = new SucursalDAO();

        setTitle("Sistema de Refacciones Industriales");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        modeloLista = new DefaultListModel<>();
        JList<Sucursal> listaSucursales = new JList<>(modeloLista);
        listaSucursales.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(listaSucursales), BorderLayout.CENTER);

        JButton btnAbrir = new JButton("Abrir Sucursal");
        btnAbrir.addActionListener(e -> {
            Sucursal seleccionada = listaSucursales.getSelectedValue();
            if (seleccionada != null) {
                new VentanaSucursal(seleccionada).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona una sucursal primero.");
            }
        });

        JPanel panelSur = new JPanel();
        panelSur.add(btnAbrir);
        add(panelSur, BorderLayout.SOUTH);
        add(new JLabel("  Sucursales registradas:", SwingConstants.LEFT), BorderLayout.NORTH);

        cargarSucursales();
    }

    private void cargarSucursales() {
        List<Sucursal> lista = sucursalDAO.obtenerTodas();
        for (Sucursal s : lista) {
            modeloLista.addElement(s);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
