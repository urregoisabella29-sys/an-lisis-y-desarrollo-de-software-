package co.fixelevator.model;

import java.util.ArrayList;
import java.util.List;

public class Cliente extends Usuario {
    private String direccionFacturacion;
    private String telefono;
    private String nitCedula;
    private List<Ascensor> listaEquipos = new ArrayList<>();

    public Cliente() {
        setRol(Rol.CLIENTE);
    }

    public Cliente(
            Usuario usuario,
            String direccionFacturacion,
            String telefono,
            String nitCedula) {
        super(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), Rol.CLIENTE);
        setClave(usuario.getClave());
        this.direccionFacturacion = direccionFacturacion;
        this.telefono = telefono;
        this.nitCedula = nitCedula;
    }

    public String getDireccionFacturacion() {
        return direccionFacturacion;
    }

    public void setDireccionFacturacion(String direccionFacturacion) {
        this.direccionFacturacion = direccionFacturacion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getNitCedula() {
        return nitCedula;
    }

    public void setNitCedula(String nitCedula) {
        this.nitCedula = nitCedula;
    }

    public List<Ascensor> getListaEquipos() {
        return listaEquipos;
    }

    public void setListaEquipos(List<Ascensor> listaEquipos) {
        this.listaEquipos = listaEquipos == null
                ? new ArrayList<>()
                : new ArrayList<>(listaEquipos);
    }
}
