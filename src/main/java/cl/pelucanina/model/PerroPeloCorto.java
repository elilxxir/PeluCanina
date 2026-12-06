package cl.pelucanina.model;

import cl.pelucanina.exception.ValidacionException;

public class PerroPeloCorto extends Perro {

    private int nivelMuda;
    private boolean antipulgas;

    public PerroPeloCorto(String codigoFicha, String nombre, String raza, int edad, double peso,
                          String estado, Duenio duenio, int nivelMuda, boolean antipulgas)
            throws ValidacionException {
        super(codigoFicha, nombre, raza, edad, peso, estado, duenio);
        setNivelMuda(nivelMuda);
        this.antipulgas = antipulgas;
    }

    // Sobrecarga: ficha nueva, siempre parte en "Agendado"
    public PerroPeloCorto(String codigoFicha, String nombre, String raza, int edad, double peso,
                          Duenio duenio, int nivelMuda, boolean antipulgas)
            throws ValidacionException {
        this(codigoFicha, nombre, raza, edad, peso, "Agendado", duenio, nivelMuda, antipulgas);
    }

    public int getNivelMuda() {
        return nivelMuda;
    }

    public void setNivelMuda(int nivelMuda) throws ValidacionException {
        if (nivelMuda < 1 || nivelMuda > 5) {
            throw new ValidacionException("El nivel de muda debe estar entre 1 y 5.");
        }
        this.nivelMuda = nivelMuda;
    }

    public boolean isAntipulgas() {
        return antipulgas;
    }

    public void setAntipulgas(boolean antipulgas) {
        this.antipulgas = antipulgas;
    }

    @Override
    public double calcularCosto() {
        double costo = 12000;
        if (antipulgas) {
            costo += 4000;
        }
        if (nivelMuda > 3) {
            costo += 2000;
        }
        return costo;
    }

    @Override
    public boolean requiereAtencionEspecial() {
        return antipulgas && nivelMuda > 4;
    }

    @Override
    public String getTipo() {
        return "Pelo corto";
    }
}
