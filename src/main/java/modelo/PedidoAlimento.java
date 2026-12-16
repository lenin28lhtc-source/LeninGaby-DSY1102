package modelo;

public class PedidoAlimento extends Pedido {
    private boolean calentar;
    private int cantidadUnidades;

    public PedidoAlimento(String codigoPedido, Cliente cliente, String fechaHora, int precioBase, String estado,
                          boolean calentar, int cantidadUnidades) {
        super(codigoPedido, cliente, fechaHora, precioBase, estado);
        setCalentar(calentar);
        setCantidadUnidades(cantidadUnidades);
    }

    @Override
    public int calcularTotal() {
        return precioBase * cantidadUnidades;
    }

    @Override
    public String obtenerResumenTicket() {
        String temp = calentar ? "Caliente" : "Normal";
        return "Alimento (x" + cantidadUnidades + " - " + temp + ") | Total: $" + calcularTotal();
    }

    @Override
    public String getTipoPedido() {
        return "ALIMENTO";
    }

    public boolean isCalentar() {
        return calentar;
    }

    public int getCantidadUnidades() {
        return cantidadUnidades;
    }

    public void setCalentar(boolean calentar) {
        this.calentar = calentar;
    }

    public void setCantidadUnidades(int cantidadUnidades) {
        this.cantidadUnidades = cantidadUnidades;
    }

    public int getUnidades() {
        return cantidadUnidades;
    }
}