package modelo;

public class Cliente {
    private String rut;
    private String nombre;
    private String telefono;
    private int puntosAcumulados;

    public Cliente(String rut,String nombre,String telefono,int puntosAcumulados){
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
        setPuntosAcumulados(puntosAcumulados);
    }

    public Cliente(String rut, String nombre, String telefono) {
    }

    public String getRut()  {
        return rut;
    }
    public String getNombre()   {
        return nombre;
    }
    public String getTelefono() {
        return telefono;
    }

    public int getPuntosAcumulados() {
        return puntosAcumulados;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setPuntosAcumulados(int puntosAcumulados) {
        this.puntosAcumulados = puntosAcumulados;
    }

    @Override
    public String toString() {
        return rut + " - " + nombre;
    }

    public int getPuntos() {
        return puntosAcumulados;
    }
}
