package DP;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias sencillas sobre el cálculo y validación del detalle de rol de pagos ({@link EmpleadoXPago}).
 * No requieren conexión a base de datos porque validan reglas puras de la capa de negocio (DP).
 */
class EmpleadoXPagoTest {

    @Test
    @DisplayName("Calcula correctamente el total de ingresos y el neto a depositar (HU-08)")
    void debeCalcularIngresosYNetoADepositarCorrectamente() {
        EmpleadoXPago detalle = new EmpleadoXPago(
                "PAG-001",
                "EMP-111",
                2200.00,
                183.26,
                668.74,
                "PEND"
        );

        assertEquals(2383.26, detalle.getTotalIngresos(), 0.001);
        assertEquals(1714.52, detalle.getEpValorNeto(), 0.001);
        assertFalse(detalle.esDescuentoMayorAIngresos());
    }

    @Test
    @DisplayName("Detecta alerta cuando los descuentos superan el total de ingresos (HU-08)")
    void debeDetectarAlertaCuandoDescuentosSuperanIngresos() {
        EmpleadoXPago detalle = new EmpleadoXPago(
                "PAG-001",
                "EMP-112",
                500.00,
                50.00,
                700.00,
                "PEND"
        );

        assertEquals(550.00, detalle.getTotalIngresos(), 0.001);
        assertEquals(-150.00, detalle.getEpValorNeto(), 0.001);
        assertTrue(detalle.esDescuentoMayorAIngresos());
    }

    @Test
    @DisplayName("Rechaza montos negativos al validar los datos del detalle")
    void debeRechazarValoresNegativosEnValidacion() {
        EmpleadoXPago detalle = new EmpleadoXPago(
                "PAG-001",
                "EMP-113",
                -100.00,
                0.00,
                0.00,
                "PEND"
        );

        assertThrows(IllegalArgumentException.class, detalle::validarDatos);
    }
}
