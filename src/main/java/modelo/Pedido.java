package modelo;

public abstract class Pedido {
    protected String codigoPedido;
    protected Cliente cliente;
    protected String fechaHora;
    protected int precioBase;
    protected String estado;

    public Pedido(String codigoPedido, Cliente cliente, String fechaHora, int precioBase, String estado) {
        setCodigoPedido(codigoPedido);
        setCliente(cliente);
        setFechaHora(fechaHora);
        setPrecioBase(precioBase);
        setEstado(estado);
    }

    public abstract int calcularTotal();
    public abstract String obtenerResumenTicket();
    public abstract String getTipoPedido();

    public String getCodigoPedido(){
        return codigoPedido;
    }
    public Cliente getCliente(){
        return cliente;
    }
    public String getFechaHora(){
        return fechaHora;
    }
    public int getPrecioBase(){
        return precioBase;
    }
    public String getEstado(){
        return estado;
    }

    public void setCodigoPedido(String codigoPedido) {
        this.codigoPedido = codigoPedido;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public void setFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
    }

    public void setPrecioBase(int precioBase) {
        this.precioBase = precioBase;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
