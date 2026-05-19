package modelo;

import java.util.ArrayList;
import java.util.List;

public class Sucursal {
    private String idSucursal;
    private String nombre;
    private String direccion;
    private final ServidorLocal servidor; // Composición: nace y muere con la sucursal
    private List<Refaccion> inventario;
    private List<Vendedor> vendedores;

    public Sucursal(String idSucursal, String nombre, String direccion) {
        this.idSucursal = idSucursal;
        this.nombre = nombre;
        this.direccion = direccion;
        this.servidor = new ServidorLocal("SRV-" + idSucursal);
        this.inventario = new ArrayList<>();
        this.vendedores = new ArrayList<>();
    }

    public void agregarRefaccion(Refaccion r) { inventario.add(r); }
    public void agregarVendedor(Vendedor v) { vendedores.add(v); }

    // Polimorfismo: el sistema sabe qué hacer sin preguntar
    public void realizarAuditoriaTecnica() {
        System.out.println("=== Auditoría Técnica: " + nombre + " ===");
        servidor.generarReporte();
        servidor.calibrar();
        for (Refaccion r : inventario) {
            if (r instanceof IEquipoISO) {
                IEquipoISO equipo = (IEquipoISO) r;
                equipo.generarReporte();
                equipo.calibrar();
            }
        }
    }

    public String getIdSucursal() { return idSucursal; }
    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public List<Refaccion> getInventario() { return inventario; }
    public ServidorLocal getServidor() { return servidor; }

    @Override
    public String toString() { return nombre; }
}
