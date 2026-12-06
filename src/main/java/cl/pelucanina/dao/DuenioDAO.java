package cl.pelucanina.dao;

import cl.pelucanina.exception.PersistenciaException;
import cl.pelucanina.model.Duenio;

import java.util.List;

public interface DuenioDAO {

    void insertar(Duenio duenio) throws PersistenciaException;

    Duenio buscarPorTelefono(String telefono) throws PersistenciaException;

    List<Duenio> listar() throws PersistenciaException;
}
