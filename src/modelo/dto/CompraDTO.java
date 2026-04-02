package modelo.dto;

/**
 * CompraDTO — transporta datos de una compra entre capas.
 * Los campos de entrada los llena la Vista.
 * Los campos de resultado (totalBruto, descuento, totalFinal) los llena Procesos.
 */
public class CompraDTO {

    private int    id;
    private int    clienteId;
    private String producto;
    private double valorUnitario;
    private int    cantidad;
    private double totalBruto;
    private double descuento;
    private double totalFinal;
    private String fecha;

    // ── GETTERS Y SETTERS ──────────────────────────────────────────────────────

    public int getId()                           { return id; }
    public void setId(int id)                    { this.id = id; }

    public int getClienteId()                    { return clienteId; }
    public void setClienteId(int clienteId)      { this.clienteId = clienteId; }

    public String getProducto()                  { return producto; }
    public void setProducto(String producto)     { this.producto = producto; }

    public double getValorUnitario()             { return valorUnitario; }
    public void setValorUnitario(double v)       { this.valorUnitario = v; }

    public int getCantidad()                     { return cantidad; }
    public void setCantidad(int cantidad)        { this.cantidad = cantidad; }

    public double getTotalBruto()                { return totalBruto; }
    public void setTotalBruto(double totalBruto) { this.totalBruto = totalBruto; }

    public double getDescuento()                 { return descuento; }
    public void setDescuento(double descuento)   { this.descuento = descuento; }

    public double getTotalFinal()                { return totalFinal; }
    public void setTotalFinal(double totalFinal) { this.totalFinal = totalFinal; }

    public String getFecha()                     { return fecha; }
    public void setFecha(String fecha)           { this.fecha = fecha; }
}
