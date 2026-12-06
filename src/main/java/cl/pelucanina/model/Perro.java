package cl.pelucanina.model;

import cl.pelucanina.exception.ValidacionException;

public abstract class Perro implements AtencionEspecial {

    public static final String[] ESTADOS = {"Agendado", "En peluquería", "Listo", "Retirado"};

    private final String codigoFicha; // no se puede modificar una vez registrado
    private String nombre;
    private String raza;
    private int edad;
    private double peso;
    private String estado;
    private Duenio duenio;

    public Perro(String codigoFicha, String nombre, String raza, int edad, double peso,
                 String estado, Duenio duenio) throws ValidacionException {
        if (codigoFicha == null || !codigoFicha.matches("CAN-[0-9]{4}")) {
            throw new ValidacionException("El código de ficha debe tener el formato CAN-0000 (4 dígitos).");
        }
        this.codigoFicha = codigoFicha;
        setNombre(nombre);
        setRaza(raza);
        setEdad(edad);
        setPeso(peso);
        setEstado(estado);
        setDuenio(duenio);
    }

    // Cada tipo de perro calcula su costo con su propia regla
    public abstract double calcularCosto();

    public abstract String getTipo();

    public String getCodigoFicha() {
        return codigoFicha;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre del perro es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) throws ValidacionException {
        if (raza == null || raza.trim().isEmpty()) {
            throw new ValidacionException("La raza es obligatoria.");
        }
        this.raza = raza.trim();
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) throws ValidacionException {
        if (edad < 0 || edad > 25) {
            throw new ValidacionException("La edad debe estar entre 0 y 25 años.");
        }
        this.edad = edad;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) throws ValidacionException {
        if (peso < 0.5 || peso > 90) {
            throw new ValidacionException("El peso debe estar entre 0,5 y 90 kg.");
        }
        this.peso = peso;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) throws ValidacionException {
        for (String valido : ESTADOS) {
            if (valido.equals(estado)) {
                this.estado = estado;
                return;
            }
        }
        throw new ValidacionException("El estado debe ser Agendado, En peluquería, Listo o Retirado.");
    }

    public Duenio getDuenio() {
        return duenio;
    }

    public void setDuenio(Duenio duenio) throws ValidacionException {
        if (duenio == null) {
            throw new ValidacionException("El perro debe estar asociado a un dueño.");
        }
        this.duenio = duenio;
    }
}
