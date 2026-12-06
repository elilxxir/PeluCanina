package cl.pelucanina.dao;

import cl.pelucanina.config.ConexionBD;
import cl.pelucanina.exception.PersistenciaException;
import cl.pelucanina.exception.ValidacionException;
import cl.pelucanina.model.Duenio;
import cl.pelucanina.model.Perro;
import cl.pelucanina.model.PerroPeloCorto;
import cl.pelucanina.model.PerroPeloLargo;
import cl.pelucanina.model.PerroPeloRizado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PerroDAOImpl implements PerroDAO {

    private static final String SQL_SELECCION =
            "SELECT p.codigo_ficha, p.nombre, p.raza, p.edad, p.peso, p.estado, "
          + "d.id_duenio, d.nombre_completo, d.telefono, d.comuna, "
          + "c.nivel_muda, c.antipulgas, l.largo_pelo, l.nudos, r.densidad_pelo, r.estilo_corte "
          + "FROM perro p "
          + "JOIN duenio d ON p.id_duenio = d.id_duenio "
          + "LEFT JOIN perro_pelo_corto c ON c.codigo_ficha = p.codigo_ficha "
          + "LEFT JOIN perro_pelo_largo l ON l.codigo_ficha = p.codigo_ficha "
          + "LEFT JOIN perro_pelo_rizado r ON r.codigo_ficha = p.codigo_ficha ";

    private static final String SQL_INSERTAR =
            "INSERT INTO perro (codigo_ficha, nombre, raza, edad, peso, estado, id_duenio) "
          + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE perro SET nombre = ?, raza = ?, edad = ?, peso = ?, estado = ?, id_duenio = ? "
          + "WHERE codigo_ficha = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM perro WHERE codigo_ficha = ?";
    private static final String SQL_CONTAR = "SELECT COUNT(*) FROM perro WHERE id_duenio = ?";

    @Override
    public void insertar(Perro perro) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            try {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
                    ps.setString(1, perro.getCodigoFicha());
                    ps.setString(2, perro.getNombre());
                    ps.setString(3, perro.getRaza());
                    ps.setInt(4, perro.getEdad());
                    ps.setDouble(5, perro.getPeso());
                    ps.setString(6, perro.getEstado());
                    ps.setInt(7, perro.getDuenio().getId());
                    verificarFilas(ps.executeUpdate(), "registrar la ficha " + perro.getCodigoFicha());
                }
                insertarDetalle(con, perro);
                con.commit();
            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar el perro: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Perro perro) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion()) {
            try {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
                    ps.setString(1, perro.getNombre());
                    ps.setString(2, perro.getRaza());
                    ps.setInt(3, perro.getEdad());
                    ps.setDouble(4, perro.getPeso());
                    ps.setString(5, perro.getEstado());
                    ps.setInt(6, perro.getDuenio().getId());
                    ps.setString(7, perro.getCodigoFicha());
                    verificarFilas(ps.executeUpdate(), "actualizar la ficha " + perro.getCodigoFicha());
                }
                actualizarDetalle(con, perro);
                con.commit();
            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el perro: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigoFicha) throws PersistenciaException {
        String[] tablasDetalle = {"perro_pelo_corto", "perro_pelo_largo", "perro_pelo_rizado"};
        try (Connection con = ConexionBD.obtenerConexion()) {
            try {
                con.setAutoCommit(false);
                // Primero se borra el detalle del tipo y después la ficha principal
                for (String tabla : tablasDetalle) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "DELETE FROM " + tabla + " WHERE codigo_ficha = ?")) {
                        ps.setString(1, codigoFicha);
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
                    ps.setString(1, codigoFicha);
                    verificarFilas(ps.executeUpdate(), "eliminar la ficha " + codigoFicha);
                }
                con.commit();
            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el perro: " + e.getMessage(), e);
        }
    }

    @Override
    public Perro buscarPorCodigo(String codigoFicha) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_SELECCION + "WHERE p.codigo_ficha = ?")) {
            ps.setString(1, codigoFicha);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la ficha: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Perro> listar() throws PersistenciaException {
        List<Perro> perros = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_SELECCION + "ORDER BY p.codigo_ficha");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                perros.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los perros: " + e.getMessage(), e);
        }
        return perros;
    }

    @Override
    public int contarPorDuenio(int idDuenio) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR)) {
            ps.setInt(1, idDuenio);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar los perros del dueño: " + e.getMessage(), e);
        }
    }

    // ---------- métodos auxiliares ----------

    private void verificarFilas(int filas, String accion) throws PersistenciaException {
        if (filas == 0) {
            throw new PersistenciaException("No se pudo " + accion + ": no hubo filas afectadas.");
        }
    }

    private void insertarDetalle(Connection con, Perro perro) throws SQLException, PersistenciaException {
        if (perro instanceof PerroPeloCorto) {
            PerroPeloCorto corto = (PerroPeloCorto) perro;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO perro_pelo_corto (codigo_ficha, nivel_muda, antipulgas) VALUES (?, ?, ?)")) {
                ps.setString(1, corto.getCodigoFicha());
                ps.setInt(2, corto.getNivelMuda());
                ps.setBoolean(3, corto.isAntipulgas());
                verificarFilas(ps.executeUpdate(), "registrar el detalle de pelo corto");
            }
        } else if (perro instanceof PerroPeloLargo) {
            PerroPeloLargo largo = (PerroPeloLargo) perro;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO perro_pelo_largo (codigo_ficha, largo_pelo, nudos) VALUES (?, ?, ?)")) {
                ps.setString(1, largo.getCodigoFicha());
                ps.setInt(2, largo.getLargoPelo());
                ps.setBoolean(3, largo.isNudos());
                verificarFilas(ps.executeUpdate(), "registrar el detalle de pelo largo");
            }
        } else if (perro instanceof PerroPeloRizado) {
            PerroPeloRizado rizado = (PerroPeloRizado) perro;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO perro_pelo_rizado (codigo_ficha, densidad_pelo, estilo_corte) VALUES (?, ?, ?)")) {
                ps.setString(1, rizado.getCodigoFicha());
                ps.setInt(2, rizado.getDensidadPelo());
                ps.setString(3, rizado.getEstiloCorte());
                verificarFilas(ps.executeUpdate(), "registrar el detalle de pelo rizado");
            }
        }
    }

    private void actualizarDetalle(Connection con, Perro perro) throws SQLException, PersistenciaException {
        if (perro instanceof PerroPeloCorto) {
            PerroPeloCorto corto = (PerroPeloCorto) perro;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE perro_pelo_corto SET nivel_muda = ?, antipulgas = ? WHERE codigo_ficha = ?")) {
                ps.setInt(1, corto.getNivelMuda());
                ps.setBoolean(2, corto.isAntipulgas());
                ps.setString(3, corto.getCodigoFicha());
                ps.executeUpdate();
            }
        } else if (perro instanceof PerroPeloLargo) {
            PerroPeloLargo largo = (PerroPeloLargo) perro;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE perro_pelo_largo SET largo_pelo = ?, nudos = ? WHERE codigo_ficha = ?")) {
                ps.setInt(1, largo.getLargoPelo());
                ps.setBoolean(2, largo.isNudos());
                ps.setString(3, largo.getCodigoFicha());
                ps.executeUpdate();
            }
        } else if (perro instanceof PerroPeloRizado) {
            PerroPeloRizado rizado = (PerroPeloRizado) perro;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE perro_pelo_rizado SET densidad_pelo = ?, estilo_corte = ? WHERE codigo_ficha = ?")) {
                ps.setInt(1, rizado.getDensidadPelo());
                ps.setString(2, rizado.getEstiloCorte());
                ps.setString(3, rizado.getCodigoFicha());
                ps.executeUpdate();
            }
        }
    }

    // Convierte una fila de la consulta en el objeto del subtipo que corresponde
    private Perro mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            Duenio duenio = new Duenio(rs.getInt("id_duenio"), rs.getString("nombre_completo"),
                    rs.getString("telefono"), rs.getString("comuna"));
            String codigo = rs.getString("codigo_ficha");
            String nombre = rs.getString("nombre");
            String raza = rs.getString("raza");
            int edad = rs.getInt("edad");
            double peso = rs.getDouble("peso");
            String estado = rs.getString("estado");

            int nivelMuda = rs.getInt("nivel_muda");
            if (!rs.wasNull()) {
                return new PerroPeloCorto(codigo, nombre, raza, edad, peso, estado, duenio,
                        nivelMuda, rs.getBoolean("antipulgas"));
            }
            int largoPelo = rs.getInt("largo_pelo");
            if (!rs.wasNull()) {
                return new PerroPeloLargo(codigo, nombre, raza, edad, peso, estado, duenio,
                        largoPelo, rs.getBoolean("nudos"));
            }
            int densidad = rs.getInt("densidad_pelo");
            if (!rs.wasNull()) {
                return new PerroPeloRizado(codigo, nombre, raza, edad, peso, estado, duenio,
                        densidad, rs.getString("estilo_corte"));
            }
            throw new PersistenciaException("La ficha " + codigo + " no tiene un tipo de perro asociado.");
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay una ficha con datos inválidos en la base de datos: "
                    + e.getMessage(), e);
        }
    }
}
