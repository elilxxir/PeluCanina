package cl.pelucanina.model;

import cl.pelucanina.exception.ValidacionException;

public class Duenio {

    private int id;
    private String nombreCompleto;
    private String telefono;
    private String comuna;

    // Constructor para dueños nuevos (el id lo genera la base de datos)
    public Duenio(String nombreCompleto, String telefono, String comuna) throws ValidacionException {
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setComuna(comuna);
    }

    // Sobrecarga: constructor para dueños leídos desde la base de datos
    public Duenio(int id, String nombreCompleto, String telefono, String comuna) throws ValidacionException {
        this(nombreCompleto, telefono, comuna);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        if (nombreCompleto == null  nombreCompleto.trim().isEmpty()) {
            throw new ValidacionException("El nombre completo del dueño es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null  !telefono.matches("[0-9]{9}")) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono;
    }

    public String getComuna() {
        return comuna;
    }

    public void setComuna(String comuna) throws ValidacionException {
        if (comuna == null || comuna.trim().isEmpty()) {
            throw new ValidacionException("La comuna es obligatoria.");
        }
        this.comuna = comuna.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto;
    }
}