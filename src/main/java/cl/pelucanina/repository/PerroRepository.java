package cl.pelucanina.repository;

import cl.pelucanina.dao.DuenioDAO;
import cl.pelucanina.dao.PerroDAO;
import cl.pelucanina.exception.PersistenciaException;
import cl.pelucanina.exception.ValidacionException;
import cl.pelucanina.model.Duenio;
import cl.pelucanina.model.Perro;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class PerroRepository {

    public static final int MAX_PERROS_POR_DUENIO = 4; // regla R2

    private final PerroDAO perroDAO;
    private final DuenioDAO duenioDAO;

    // Los DAO llegan por el constructor: el repositorio solo conoce las interfaces
    public PerroRepository(PerroDAO perroDAO, DuenioDAO duenioDAO) {
        this.perroDAO = perroDAO;
        this.duenioDAO = duenioDAO;
    }

    public void registrar(Perro perro) throws ValidacionException, PersistenciaException {
        if (perroDAO.buscarPorCodigo(perro.getCodigoFicha()) != null) {
            throw new ValidacionException("Ya existe una ficha con el código " + perro.getCodigoFicha() + ".");
        }

        Duenio duenio = perro.getDuenio();
        if (duenio.getId() == 0) {
            // Dueño nuevo: si el teléfono ya está registrado se reutiliza ese dueño
            Duenio existente = duenioDAO.buscarPorTelefono(duenio.getTelefono());
            if (existente != null) {
                perro.setDuenio(existente);
                duenio = existente;
            } else {
                duenioDAO.insertar(duenio);
            }
        }

        if (perroDAO.contarPorDuenio(duenio.getId()) >= MAX_PERROS_POR_DUENIO) {
            throw new ValidacionException("El dueño " + duenio.getNombreCompleto()
                    + " ya tiene " + MAX_PERROS_POR_DUENIO + " perros registrados (máximo permitido).");
        }
        perroDAO.insertar(perro);
    }

    public void actualizar(Perro perro) throws PersistenciaException {
        perroDAO.actualizar(perro);
    }

    public void eliminar(String codigoFicha) throws PersistenciaException {
        perroDAO.eliminar(codigoFicha);
    }

    public List<Perro> listar() throws PersistenciaException {
        return perroDAO.listar();
    }

    public List<Duenio> listarDuenios() throws PersistenciaException {
        return duenioDAO.listar();
    }

    // Búsqueda por código de ficha, nombre o teléfono del dueño
    public List<Perro> buscar(String texto) throws PersistenciaException {
        List<Perro> resultado = new ArrayList<>(perroDAO.listar());
        String criterio = (texto == null) ? "" : texto.trim().toLowerCase();
        if (criterio.isEmpty()) {
            return resultado;
        }
        Iterator<Perro> it = resultado.iterator();
        while (it.hasNext()) {
            Perro perro = it.next();
            boolean coincide = perro.getCodigoFicha().toLowerCase().contains(criterio)
                    || perro.getDuenio().getNombreCompleto().toLowerCase().contains(criterio)
                    || perro.getDuenio().getTelefono().contains(criterio);
            if (!coincide) {
                it.remove();
            }
        }
        return resultado;
    }
}
