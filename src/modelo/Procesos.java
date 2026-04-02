package modelo;

import modelo.dto.ClienteDTO;
import modelo.dto.CompraDTO;

/**
 * Procesos — logica de negocio pura del sistema DON APARATO.
 *
 * REGLA DE ORO: esta clase NO importa javax.swing.* ni java.awt.*
 * El modelo no sabe que existe una pantalla. Solo calcula.
 *
 * Reglas de descuento:
 *   Tipo A → 40% de descuento sobre el total bruto
 *   Tipo B → 20% de descuento
 *   Tipo C → 10% de descuento
 *   Sin tipo / null → sin descuento
 */
public class Procesos {

    /**
     * Calcula el total bruto, el descuento y el total final de una compra.
     * Recibe el CompraDTO con producto/valor/cantidad ya cargados por la Vista,
     * y el ClienteDTO de sesion para conocer el tipo de afiliacion.
     * Escribe los resultados directamente en el CompraDTO.
     *
     * @param compra  DTO de la compra (entrada + salida)
     * @param cliente DTO del cliente activo en sesion
     */
    public void calcularCompra(CompraDTO compra, ClienteDTO cliente) {

        // 1. Total bruto = valor unitario × cantidad
        double totalBruto = compra.getValorUnitario() * compra.getCantidad();
        compra.setTotalBruto(totalBruto);

        // 2. Determinar porcentaje segun tipo de cliente
        double porcentaje = 0.0;
        String tipo = (cliente.getTipo() != null) ? cliente.getTipo().toUpperCase() : "";

        switch (tipo) {
            case "A": porcentaje = 0.40; break;
            case "B": porcentaje = 0.20; break;
            case "C": porcentaje = 0.10; break;
            default:  porcentaje = 0.00; break; // sin tipo = sin descuento
        }

        // 3. Calcular y guardar resultados
        double descuento  = totalBruto * porcentaje;
        double totalFinal = totalBruto - descuento;

        compra.setDescuento  (descuento);
        compra.setTotalFinal (totalFinal);
    }
}
