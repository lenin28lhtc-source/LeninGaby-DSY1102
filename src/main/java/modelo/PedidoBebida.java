package modelo;

public class PedidoBebida extends Pedido {
    private String tamano;
    private String temperatura;


    public PedidoBebida(String codigoPedido, Cliente cliente, String fechaHora, int precioBase, String estado,
                        String tamano, String temperatura) {
        super(codigoPedido, cliente, fechaHora, precioBase, estado);
        setTamano(tamano);
        setTemperatura(temperatura);
    }


    @Override
    public int calcularTotal() {
        int recargo = 0;
        if ("Mediano".equalsIgnoreCase(tamano)) recargo = 500;
        else if ("Grande".equalsIgnoreCase(tamano)) recargo = 1000;
        return precioBase + recargo;
    }


    @Override
    public String obtenerResumenTicket() {
        return "Bebida [" + tamano + " - " + temperatura + "] | Total: $" + calcularTotal();
    }

    @Override
    public String getTipoPedido() { return "BEBIDA"; }
    public String getTamano() { return tamano; }
    public String getTemperatura() { return temperatura; }

    public void setTamano(String tamano) { this.tamano = tamano; }
    public void setTemperatura(String temperatura) { this.temperatura = temperatura; }
}