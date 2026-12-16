package co.fixelevator.model;

import java.util.ArrayList;
import java.util.List;

public class Tecnico extends Usuario {
    private String especialidad;
    private boolean disponibilidad;
    private List<Ascensor> ascensores = new ArrayList<>();
    private List<Mantenimiento> mantenimientos = new ArrayList<>();

    public Tecnico() {
        setRol(Rol.TECNICO);
    }

    public Tecnico(Usuario usuario, String especialidad, boolean disponibilidad) {
        super(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), Rol.TECNICO);
        setClave(usuario.getClave());
        this.especialidad = especialidad;
        this.disponibilidad = disponibilidad;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public boolean isDisponibilidad() {
        return disponibilidad;
    }

    public void setDisponibilidad(boolean disponibilidad) {
        this.disponibilidad = disponibilidad;
    }

    public List<Ascensor> getAscensores() {
        return ascensores;
    }

    public void setAscensores(List<Ascensor> ascensores) {
        this.ascensores = ascensores == null ? new ArrayList<>() : new ArrayList<>(ascensores);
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
