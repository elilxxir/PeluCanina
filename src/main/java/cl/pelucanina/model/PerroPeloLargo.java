package cl.pelucanina.model;

import cl.pelucanina.exception.ValidacionException;

public class PerroPeloLargo extends Perro {

    private int largoPelo; // en cm
    private boolean nudos;

    public PerroPeloLargo(String codigoFicha, String nombre, String raza, int edad, double peso,
                          String estado, Duenio duenio, int largoPelo, boolean nudos)
            throws ValidacionException {
        super(codigoFicha, nombre, raza, edad, peso, estado, duenio);
        setLargoPelo(largoPelo);
        this.nudos = nudos;
    }

    // Sobrecarga: ficha nueva, siempre parte en "Agendado"
    public PerroPeloLargo(String codigoFicha, String nombre, String raza, int edad, double peso,
                          Duenio duenio, int largoPelo, boolean nudos)
            throws ValidacionException {
        this(codigoFicha, nombre, raza, edad, peso, "Agendado", duenio, largoPelo, nudos);
    }

    public int getLargoPelo() {
        return largoPelo;
    }

    public void setLargoPelo(int largoPelo) throws ValidacionException {
        if (largoPelo < 1 || largoPelo > 40) {
            throw new ValidacionException("El largo del pelo debe estar entre 1 y 40 cm.");
        }
        this.largoPelo = largoPelo;
    }

    public boolean isNudos() {
        return nudos;
    }

    public void setNudos(boolean nudos) {
        this.nudos = nudos;
    }

    @Override
    public double calcularCosto() {
        double costo = 18000;
        if (nudos) {
            costo += 5000;
        }
        if (largoPelo > 20) {
            costo += 3000;
        }
        return costo;
    }

    @Override
    public boolean requiereAtencionEspecial() {
        return nudos && largoPelo > 20;
    }

    @Override
    public String getTipo() {
        return "Pelo largo";
    }
}
