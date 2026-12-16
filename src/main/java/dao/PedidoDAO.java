package dao;

import modelo.Cliente;
import modelo.Pedido;
import modelo.PedidoAlimento;
import modelo.PedidoBebida;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public boolean insertar(Pedido pedido) {
        String sql = "INSERT INTO pedido (codigo_pedido, rut_cliente, fecha, tipo_pedido, precio_base, estado, " +
                "tamano, temperatura, calentar, unidades) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pedido.getCodigoPedido());
            stmt.setString(2, pedido.getCliente().getRut());
            stmt.setString(3, pedido.getFechaHora());
            stmt.setString(4, pedido.getTipoPedido());
            stmt.setInt(5, pedido.getPrecioBase());
            stmt.setString(6, pedido.getEstado());

            if (pedido instanceof PedidoBebida) {
                PedidoBebida bebida = (PedidoBebida) pedido;
                stmt.setString(7, bebida.getTamano());
                stmt.setString(8, bebida.getTemperatura());
                stmt.setNull(9, Types.BOOLEAN);
                stmt.setNull(10, Types.INTEGER);
            } else if (pedido instanceof PedidoAlimento) {
                PedidoAlimento alimento = (PedidoAlimento) pedido;
                stmt.setNull(7, Types.VARCHAR);
                stmt.setNull(8, Types.VARCHAR);
                stmt.setBoolean(9, alimento.isCalentar());
                stmt.setInt(10, alimento.getUnidades());
            }

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar pedido en BD: " + e.getMessage());
            return false;
        }
    }

    public List<Pedido> listarTodos() {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nombre, c.telefono, c.puntos " +
                "FROM pedido p INNER JOIN cliente c ON p.rut_cliente = c.rut " +
                "ORDER BY p.codigo_pedido ASC";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut_cliente"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getInt("puntos")
                );

                String codigo = rs.getString("codigo_pedido");
                String fecha = rs.getString("fecha");
                int precioBase = rs.getInt("precio_base");
                String estado = rs.getString("estado");
                String tipo = rs.getString("tipo_pedido");

                if ("BEBIDA".equalsIgnoreCase(tipo)) {
                    lista.add(new PedidoBebida(
                            codigo, cliente, fecha, precioBase, estado,
                            rs.getString("tamano"), rs.getString("temperatura")
                    ));
                } else if ("ALIMENTO".equalsIgnoreCase(tipo)) {
                    lista.add(new PedidoAlimento(
                            codigo, cliente, fecha, precioBase, estado,
                            rs.getBoolean("calentar"), rs.getInt("unidades")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar pedidos desde BD: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizarEstado(String codigoPedido, String nuevoEstado) {
        String sql = "UPDATE pedido SET estado = ? WHERE codigo_pedido = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nuevoEstado);
            stmt.setString(2, codigoPedido);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(String codigoPedido) {
        String sql = "DELETE FROM pedido WHERE codigo_pedido = ?";
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigoPedido);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar pedido: " + e.getMessage());
            return false;
        }
    }
}