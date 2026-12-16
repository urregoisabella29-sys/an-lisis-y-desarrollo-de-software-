package co.fixelevator.model;

import java.util.ArrayList;
import java.util.List;

public class Repuesto {
    private String codigo;
    private int cantidadStock;
    private List<Mantenimiento> mantenimientos = new ArrayList<>();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public int getCantidadStock() {
        return cantidadStock;
    }

    public void setCantidadStock(int cantidadStock) {
        this.cantidadStock = cantidadStock;
    }

    public List<Mantenimiento> getMantenimientos() {
        return mantenimientos;
    }

    public void setMantenimientos(List<Mantenimiento> mantenimientos) {
        this.mantenimientos = mantenimientos == null
                ? new ArrayList<>()
                : new ArrayList<>(mantenimientos);
    }
}
