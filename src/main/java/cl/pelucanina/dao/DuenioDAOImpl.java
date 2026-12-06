package cl.pelucanina.dao;

import cl.pelucanina.config.ConexionBD;
import cl.pelucanina.exception.PersistenciaException;
import cl.pelucanina.exception.ValidacionException;
import cl.pelucanina.model.Duenio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DuenioDAOImpl implements DuenioDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO duenio (nombre_completo, telefono, comuna) VALUES (?, ?, ?)";
    private static final String SQL_POR_TELEFONO =
            "SELECT id_duenio, nombre_completo, telefono, comuna FROM duenio WHERE telefono = ?";
    private static final String SQL_LISTAR =
            "SELECT id_duenio, nombre_completo, telefono, comuna FROM duenio ORDER BY nombre_completo";

    @Override
    public void insertar(Duenio duenio) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, duenio.getNombreCompleto());
            ps.setString(2, duenio.getTelefono());
            ps.setString(3, duenio.getComuna());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar al dueño.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    duenio.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar al dueño: " + e.getMessage(), e);
        }
    }

    @Override
    public Duenio buscarPorTelefono(String telefono) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_POR_TELEFONO)) {
            ps.setString(1, telefono);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar al dueño: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Duenio> listar() throws PersistenciaException {
        List<Duenio> duenios = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                duenios.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los dueños: " + e.getMessage(), e);
        }
        return duenios;
    }

    private Duenio mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            return new Duenio(rs.getInt("id_duenio"), rs.getString("nombre_completo"),
                    rs.getString("telefono"), rs.getString("comuna"));
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay un dueño con datos inválidos en la base de datos: "
                    + e.getMessage(), e);
        }
    }
}
