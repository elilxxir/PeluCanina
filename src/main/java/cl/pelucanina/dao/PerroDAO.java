package cl.pelucanina.dao;

import cl.pelucanina.exception.PersistenciaException;
import cl.pelucanina.model.Perro;

import java.util.List;

public interface PerroDAO {

    void insertar(Perro perro) throws PersistenciaException;

    void actualizar(Perro perro) throws PersistenciaException;

    void eliminar(String codigoFicha) throws PersistenciaException;

    Perro buscarPorCodigo(String codigoFicha) throws PersistenciaException;

    List<Perro> listar() throws PersistenciaException;

    int contarPorDuenio(int idDuenio) throws PersistenciaException;
}
