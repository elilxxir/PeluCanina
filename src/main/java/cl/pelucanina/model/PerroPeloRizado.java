package cl.pelucanina.model;

import cl.pelucanina.exception.ValidacionException;

public class PerroPeloRizado extends Perro {

    public static final String[] ESTILOS = {"Cachorro", "Escuela", "Moderno"};

    private int densidadPelo;
    private String estiloCorte;

    public PerroPeloRizado(String codigoFicha, String nombre, String raza, int edad, double peso,
                           String estado, Duenio duenio, int densidadPelo, String estiloCorte)
            throws ValidacionException {
        super(codigoFicha, nombre, raza, edad, peso, estado, duenio);
        setDensidadPelo(densidadPelo);
        setEstiloCorte(estiloCorte);
    }

    // Sobrecarga: ficha nueva, siempre parte en "Agendado"
    public PerroPeloRizado(String codigoFicha, String nombre, String raza, int edad, double peso,
                           Duenio duenio, int densidadPelo, String estiloCorte)
            throws ValidacionException {
        this(codigoFicha, nombre, raza, edad, peso, "Agendado", duenio, densidadPelo, estiloCorte);
    }

    public int getDensidadPelo() {
        return densidadPelo;
    }

    public void setDensidadPelo(int densidadPelo) throws ValidacionException {
        if (densidadPelo < 1 || densidadPelo > 10) {
            throw new ValidacionException("La densidad del pelo debe estar entre 1 y 10.");
        }
        this.densidadPelo = densidadPelo;
    }

    public String getEstiloCorte() {
        return estiloCorte;
    }

    public void setEstiloCorte(String estiloCorte) throws ValidacionException {
        for (String valido : ESTILOS) {
            if (valido.equals(estiloCorte)) {
                this.estiloCorte = estiloCorte;
                return;
            }
        }
        throw new ValidacionException("El estilo de corte debe ser Cachorro, Escuela o Moderno.");
    }

    @Override
    public double calcularCosto() {
        double costo = 22000;
        if (densidadPelo > 7) {
            costo += 5000;
        }
        if (estiloCorte.equals("Moderno")) {
            costo += 4000;
        }
        return costo;
    }

    @Override
    public boolean requiereAtencionEspecial() {
        return densidadPelo > 8 && estiloCorte.equals("Moderno");
    }

    @Override
    public String getTipo() {
        return "Pelo rizado";
    }
}
