package controlador;

import dao.ClienteDAO;
import dao.PedidoDAO;
import javafx.scene.layout.HBox;
import modelo.*;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.net.URL; import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class PedidoController implements Initializable {
    public Button btnGuardarCliente;
    private ClienteDAO clienteDAO;
    private PedidoDAO pedidoDAO;
    private List<Cliente> clientes;
    private List<Pedido> pedidos;

    public PedidoController() {
        this.clienteDAO = new ClienteDAO();
        this.pedidoDAO = new PedidoDAO();
        this.clientes = clienteDAO.listarTodos();
        this.pedidos = pedidoDAO.listarTodos();
    }

    public List<Cliente> getClientes() { return clientes; }
    public List<Pedido> getPedidos() { return pedidos; }

    //Componentes FXML de Cliente
    @FXML
    private TextField txtRutCliente;
    @FXML
    private TextField txtNombreCliente;
    @FXML
    private TextField txtTelefonoCliente;

    //Componentes FXML de Pedido
    @FXML
    private ComboBox<Cliente> cmbClientes;
    @FXML
    private TextField txtPrecioBase;
    @FXML
    private ComboBox<String> cmbTipoPedido;

    //Opciones para bebida
    @FXML
    private ComboBox<String> cmbTamano;
    @FXML
    private ComboBox<String> cmbTemperatura;

    //Opciones para Alimento
    @FXML
    private CheckBox chkCalentar;
    @FXML
    private TextField txtUnidades;

    //Tabla y Columnas JavaFX
    @FXML
    private TableView<Pedido> tablaPedidos;
    @FXML
    private TableColumn<Pedido, String> colCodigo;
    @FXML
    private TableColumn<Pedido, String> colCliente;
    @FXML
    private TableColumn<Pedido, String> colFecha;
    @FXML
    private TableColumn<Pedido, String> colTipo;
    @FXML
    private TableColumn<Pedido, String> colEstado;
    @FXML
    private TableColumn<Pedido, String> colTotal;
    @FXML
    private TableColumn<Pedido, String> colDetalle;

    private ObservableList<Cliente> clientesObservable;
    private ObservableList<Pedido> pedidosObservable;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.clienteDAO = new ClienteDAO();
        this.pedidoDAO = new PedidoDAO();
        // 1. Cargar datos iniciales desde la base de datos
        clientesObservable = FXCollections.observableArrayList(clienteDAO.listarTodos());
        pedidosObservable = FXCollections.observableArrayList(pedidoDAO.listarTodos());

        // 2. Configurar ComboBoxes
        cmbClientes.setItems(clientesObservable);
        cmbTipoPedido.setItems(FXCollections.observableArrayList("BEBIDA", "ALIMENTO"));

        // 3. Configurar binding de columnas de la TableView
        if (colCodigo != null) colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigoPedido"));
        if (colCliente != null) colCliente.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCliente() != null ? cell.getValue().getCliente().getNombre() : "N/A"));
        if (colFecha != null) colFecha.setCellValueFactory(new PropertyValueFactory<> ("fechaHora"));
        if (colTipo != null) colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoPedido()));
        if (colEstado != null) colEstado.setCellValueFactory(new PropertyValueFactory<> ("estado"));
        if (colTotal != null) colTotal.setCellValueFactory(cell -> new SimpleStringProperty("$" + cell.getValue().calcularTotal()));
        if (colDetalle != null) colDetalle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().obtenerResumenTicket()));

        if (colDetalle != null) {
            colDetalle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().obtenerResumenTicket()));
        }

        // 4. Asignar lista observable a la tabla
        tablaPedidos.setItems(pedidosObservable);
        actualizarTabla();
        refrescarDatos();

        // VINCULAR EL LISTVIEW DEL CARRITO CON SU LISTA OBSERVABLE
        if (lvCarrito != null) {
            lvCarrito.setItems(carritoOrden);
        }

        // CONFIGURAR EL SPINNER DE CANTIDAD DE ALIMENTOS
        if (spUnidades != null) {
            // Asigna rango: mínimo 1, máximo 10, valor inicial 1, incremento de 1
            spUnidades.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));
            // Permite digitar el número directamente con el teclado
            spUnidades.setEditable(true); }

        if (cmbTamano != null) {
            cmbTamano.setItems(FXCollections.observableArrayList("Pequeño", "Mediano", "Grande"));
            cmbTamano.setValue("Mediano"); // Evita que getValue() devuelva null
        }

        if (cmbTemperatura != null) {
            cmbTemperatura.setItems(FXCollections.observableArrayList("Caliente", "Frío"));
            cmbTemperatura.setValue("Caliente"); // Evita que getValue() devuelva null
        }
    }
    //Registrar nuevo cliente
    @FXML
    private void onRegistrarCliente(ActionEvent event) {
        try {
            String rut = txtRutCliente.getText();
            String nombre = txtNombreCliente.getText();
            String telefono = txtTelefonoCliente.getText();

            registrarCliente(rut, nombre, telefono);

            // Limpiar campos
            txtRutCliente.clear();
            txtNombreCliente.clear();
            txtTelefonoCliente.clear();

            // Actualizar clientes
            cmbClientes.setItems(FXCollections.observableArrayList(clienteDAO.listarTodos()));
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al registrar cliente", e.getMessage());
        }
    }

    //Registrar pedido
    @FXML
    private void onRegistrarPedido(ActionEvent event) {
        try {
            Cliente clienteSeleccionado = cmbClientes.getValue();
            String tipo = cmbTipoPedido.getValue();

            if (tipo == null) {
                throw new Exception("Debes seleccionar el tipo de pedido (BEBIDA o ALIMENTO).");
            }

            int precioBase;
            try {
                precioBase = Integer.parseInt(txtPrecioBase.getText().trim());
            } catch (NumberFormatException e) {
                throw new Exception("El precio base debe ser un número entero válido.");
            }

            Pedido nuevoPedido = null;

            if ("BEBIDA".equalsIgnoreCase(tipo)) {
                String tamano = cmbTamano != null ? cmbTamano.getValue() : "Normal";
                String temp = cmbTemperatura != null ? cmbTemperatura.getValue() : "Caliente";

                if(tamano == null || temp == null) {
                    throw new Exception("Debes seleccionar el tamaño y la temperatura para la bebida.");
                }
                nuevoPedido = crearPedidoBebida(clienteSeleccionado, precioBase, tamano, temp);
            } else if ("ALIMENTO".equalsIgnoreCase(tipo)) {
                boolean calentar = chkCalentar.isSelected() && chkCalentar != null;
                int unidades = 1;

                if (txtUnidades != null && txtUnidades.getText().isBlank()) {
                    try {
                        unidades = Integer.parseInt(txtUnidades.getText().trim());
                    } catch (NumberFormatException e) {
                        throw new Exception("Las unidades deben ser un número entero válido.");
                    }
                }
                nuevoPedido = crearPedidoAlimento(clienteSeleccionado, precioBase, calentar, unidades);
            }

            //Actualizar interfaz
            pedidosObservable.add(nuevoPedido);
            tablaPedidos.refresh();
            limpiarFormularioPedido();
            refrescarDatos();
            actualizarTabla();

            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Pedido creado con código: " + nuevoPedido.getCodigoPedido());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al crear pedido", e.getMessage());
        }
    }

    //Avanzar estado
    @FXML
    private void onAvanzarEstado(ActionEvent event) {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Debes seleccionar un pedido de la tabla.");
            return;
        }

        try {
            avanzarEstado(seleccionado.getCodigoPedido());
            refrescarDatos();
            tablaPedidos.refresh();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Actualizado", "El pedido " + seleccionado.getCodigoPedido() + " ahora está en estado: " + seleccionado.getEstado());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al avanzar estado", e.getMessage());
        }

    }

    //Eliminar pedido
    @FXML
    private void onEliminarPedido(ActionEvent event) {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion requerida", "Debes seleccionar un pedido para eliminar.");
            return;
        }

        if (pedidoDAO.eliminar(seleccionado.getCodigoPedido())) {
            pedidosObservable.remove(seleccionado);
            tablaPedidos.refresh();
            refrescarDatos();
            actualizarTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Pedido Eliminado", "El pedido fue eliminado correctamente");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo eliminar el pedido de la base de datos");
        }
    }

    public void registrarCliente(String rut, String nombre, String telefono) throws Exception {
        if (rut == null || rut.isBlank() || nombre == null || nombre.isBlank()) {
            throw new  Exception("RUT y Nombre son obligatorios.");
        }
        for (Cliente c : clientesObservable) {
            if (c.getRut().equalsIgnoreCase(rut.trim())) {
                throw new  Exception("Ya existe un cliente con ese RUT.");
            }
        }
        Cliente nuevo = new Cliente(rut.trim(), nombre.trim(), telefono.trim(), 0);
        if (!clienteDAO.insertar(nuevo)) {
            throw new Exception("No se pudo guardar el cliente en la base de datos.");
        }
        clientesObservable.add(nuevo);
    }

    private String generarCodigoUnico() {
        int max = 0;
        for (Pedido p : pedidosObservable) {
            String[] partes = p.getCodigoPedido().split("_");
            if(partes.length == 3) {
                try {
                    int num = Integer.parseInt(partes[2]);
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("PED-2026-%03d", max + 1);
    }

    private void validarReglasNegocio(Cliente cliente, String tipoPedido, int precioBase) throws Exception {
        if (cliente == null) throw new Exception("Debes seleccionar un cliente.");

        if (precioBase < 1500 || precioBase > 15000) {
            throw new Exception("El precio base debe estar entre $1.500 y $15.000.");
        }

        int activosCliente = 0;
        int activosTipo = 0;

        for (Pedido p : pedidosObservable) {
            boolean estaActivo = p.getEstado().equals("RECIBIDO") || p.getEstado().equals("PREPARANDO");
            if (estaActivo) {
                if (p.getCliente().getRut().equals(cliente.getRut())) {
                    activosCliente++;
                }
                if (p.getTipoPedido().equals(tipoPedido)) {
                    activosTipo++;
                }
            }
        }

        if (activosCliente >= 4) {
            throw new Exception("El cliente ya tiene 4 pedidos activos (Máximo permitido).");
        }

        if ("BEBIDA".equals(tipoPedido) && activosTipo >= 15) {
            throw new Exception("Máquinas de café llenas: máximo 15 bebidas activas.");
        }
        if ("ALIMENTO".equals(tipoPedido) && activosTipo >= 10) {
            throw new Exception("Hornos llenos: máximo 10 alimentos activos.");
        }
    }

    public Pedido crearPedidoBebida(Cliente cliente, int precioBase, String tamano, String temperatura) throws Exception {
        validarReglasNegocio(cliente, "BEBIDA", precioBase);
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        PedidoBebida nuevo = new PedidoBebida(generarCodigoUnico(), cliente, fecha, precioBase, "RECIBIDO", tamano, temperatura);
        if (!pedidoDAO.insertar(nuevo)) {
            throw new Exception("No se pudo guardar el pedido en la base de datos.");
        }
        return nuevo;
    }

    public Pedido crearPedidoAlimento(Cliente cliente, int precioBase, boolean calentar, int unidades) throws Exception {
        if (unidades < 1 || unidades > 10) {
            throw new Exception("La cantidad de unidades debe ser entre 1 y 10.");
        }
        validarReglasNegocio(cliente, "ALIMENTO", precioBase);
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        PedidoAlimento nuevo = new PedidoAlimento(generarCodigoUnico(), cliente, fecha, precioBase, "RECIBIDO", calentar, unidades);
        if (!pedidoDAO.insertar(nuevo)) {
            throw new Exception("No se pudo guardar el pedido en la base de datos.");
        }
        return nuevo;
    }

    public void avanzarEstado(String codigoPedido) throws Exception {
        refrescarPedidos();

        String codigoBuscado = codigoPedido.trim();

        for (Pedido p : pedidosObservable) {
            if (p.getCodigoPedido() != null && p.getCodigoPedido().trim().equals(codigoBuscado)) {
                String nuevoEstado = switch (p.getEstado()) {
                    case "RECIBIDO" -> "PREPARANDO";
                    case "PREPARANDO" -> "LISTO";
                    case "LISTO" -> "ENTREGADO";
                    case "ENTREGADO" -> throw new Exception("El pedido ya fue ENTREGADO al cliente.");
                    default -> p.getEstado();
                };
                if (!pedidoDAO.actualizarEstado(codigoPedido, nuevoEstado)) {
                    throw new Exception("No se pudo actualizar el estado en la base de datos.");
                }
                p.setEstado(nuevoEstado);
                refrescarDatos();
                actualizarTabla();
                return;

            }


        }
        throw new Exception("Pedido no encontrado. " + codigoPedido);
    }

    public void refrescarPedidos() {
        this.pedidos = pedidoDAO.listarTodos();
    }

    private void refrescarDatos() {
        refrescarPedidos();
        clientesObservable.setAll(getClientes());
        pedidosObservable.setAll(getPedidos());

        if (tablaPedidos != null) {
            tablaPedidos.refresh(); }

        int totalVentas = 0;
        int activos = 0;
        for (Pedido p : getPedidos()) {
            totalVentas += p.calcularTotal();
            if (p.getEstado().equals("RECIBIDO") || p.getEstado().equals("PREPARANDO") || p.getEstado().equals("LISTO")) {
                activos++;
            }
        }
        lblResumenTurno.setText("En cocina: " + activos + "  |  Caja turno: $" + totalVentas);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void limpiarFormularioPedido() {
        txtPrecioBase.clear();
        cmbTipoPedido.setValue(null);
        if (cmbTipoPedido != null) cmbTamano.setValue(null);
        if (cmbTemperatura != null) cmbTemperatura.setValue(null);
        if (chkCalentar != null) chkCalentar.setSelected(false);
        if (txtUnidades != null) txtUnidades.clear();
        refrescarDatos();
    }



    //Clase auxiliar interna para manejar el carrito temporal de caja
    public static class ItemOrden {
        public final String tipo;
        public final int precioBase;
        public final String tamano;
        public final String temperatura;
        public final boolean calentar;
        public final int unidades;
        public final String descripcion;
        public ItemOrden(String tipo, int precioBase, String tamano, String temperatura, boolean calentar, int unidades) {
            this.tipo = tipo;
            this.precioBase = precioBase;
            this.tamano = tamano;
            this.temperatura = temperatura;
            this.calentar = calentar;
            this.unidades = unidades;

            if ("BEBIDA".equals(tipo)) {
                this.descripcion = "Bebida [" + tamano + " - " + temperatura + "] ($" + precioBase + ")";
            } else {
                this.descripcion = "Alimento (x" + unidades + (calentar ? " - Caliente" : "") + ") ($" + precioBase + ")";
            }
        }
        @Override
        public String toString() { return descripcion; }
    }


    // Inyecciones FXML adicionales
    @FXML
    private Label lblResumenTurno;
    @FXML
    private HBox boxBebida;
    @FXML
    private HBox boxAlimento;
    @FXML
    private Spinner<Integer> spUnidades;
    @FXML
    private ListView<ItemOrden> lvCarrito;

    private ObservableList<ItemOrden> carritoOrden = FXCollections.observableArrayList();

    @FXML
    private void onTipoPedidoChange(ActionEvent event) {
        boolean esBebida = "BEBIDA".equals(cmbTipoPedido.getValue());
        boxBebida.setVisible(esBebida);
        boxBebida.setManaged(esBebida);
        boxAlimento.setVisible(!esBebida);
        boxAlimento.setManaged(!esBebida);
    }

    @FXML
    private void onAgregarItemCarrito(ActionEvent event) {
        if (cmbClientes.getValue() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Primero selecciona un cliente.");
            return;
        }
        if (carritoOrden.size() > 4) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Máximo 4 productos por orden.");
            return;
        }
        try {
            int precio = Integer.parseInt(txtPrecioBase.getText().trim());
            carritoOrden.add(new ItemOrden(cmbTipoPedido.getValue(),
                    precio,
                    cmbTamano.getValue(),
                    cmbTemperatura.getValue(),
                    chkCalentar.isSelected(),
                    spUnidades.getValueFactory() != null ? spUnidades.getValue() : 1));
            txtPrecioBase.clear();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Ingresa un precio base numérico válido.");
        }

    }

    @FXML
    private void onQuitarItemCarrito(ActionEvent event) {
        ItemOrden seleccionado = lvCarrito.getSelectionModel().getSelectedItem();
        if (seleccionado != null) carritoOrden.remove(seleccionado);
    }

    @FXML
    private void onEnviarOrdenCocina(ActionEvent event) {
        Cliente seleccionado = cmbClientes.getValue();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione un cliente.");
            return;
        }
        if (carritoOrden.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Agregue al menos un producto al carrito.");
            return;
        }

        try {
            for (ItemOrden item : carritoOrden) {
                if ("BEBIDA".equals(item.tipo)) {
                    crearPedidoBebida(seleccionado, item.precioBase, item.tamano, item.temperatura);
                } else {
                    crearPedidoAlimento(seleccionado, item.precioBase, item.calentar, item.unidades);
                }
            }
            carritoOrden.clear();
            refrescarDatos();
            actualizarTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Orden enviada a la cocina.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }

    }

    private void actualizarTabla() {
        if (pedidoDAO != null && tablaPedidos != null) {
            // Volver a consultar la BD y refrescar la ObservableList
            pedidosObservable.setAll(pedidoDAO.listarTodos());
            tablaPedidos.refresh(); }
    }



}

