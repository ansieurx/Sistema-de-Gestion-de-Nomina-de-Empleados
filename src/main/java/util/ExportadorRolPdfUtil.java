package util;

import DP.BonificacionXEmpleado;
import DP.DescuentoXEmpleado;
import DP.EmpleadoXPago;
import DP.Pago;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/** Utilidad para exportar el rol de pagos detallado de un colaborador a PDF (HU-13). */
public final class ExportadorRolPdfUtil {

    private static final Color COLOR_PRIMARIO = new Color(30, 95, 175);
    private static final Color COLOR_FONDO_CABECERA = new Color(238, 244, 250);
    private static final Color COLOR_INGRESO = new Color(0, 110, 55);
    private static final Color COLOR_DESCUENTO = new Color(175, 40, 30);

    private ExportadorRolPdfUtil() {
    }

    public static void exportarRolDetallado(
            Path destino,
            Pago pago,
            EmpleadoXPago detalle,
            List<BonificacionXEmpleado> bonificaciones,
            List<DescuentoXEmpleado> descuentos
    ) throws IOException, DocumentException {
        if (destino == null || pago == null || detalle == null) {
            throw new IllegalArgumentException("Los datos del rol y la ruta de destino son obligatorios.");
        }

        Document documento = new Document(PageSize.A4, 36, 36, 40, 40);
        try (FileOutputStream salida = new FileOutputStream(destino.toFile())) {
            PdfWriter.getInstance(documento, salida);
            documento.open();

            Font fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, COLOR_PRIMARIO);
            Font fuenteSubtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.DARK_GRAY);
            Font fuenteNormal = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, Color.BLACK);
            Font fuenteNegrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.BLACK);

            Paragraph titulo = new Paragraph("COMPROBANTE DETALLADO DE ROL DE PAGOS", fuenteTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(4);
            documento.add(titulo);

            Paragraph subtitulo = new Paragraph(
                    pago.getPaDescripcion() + "  (" + pago.getIdPago() + ")",
                    fuenteSubtitulo
            );
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            subtitulo.setSpacingAfter(14);
            documento.add(subtitulo);

            documento.add(crearTablaDatosGenerales(pago, detalle, fuenteNegrita, fuenteNormal));

            Paragraph espacio = new Paragraph(" ");
            espacio.setSpacingAfter(6);
            documento.add(espacio);

            documento.add(crearTablaConceptos(detalle, bonificaciones, descuentos, fuenteNegrita, fuenteNormal));

            Paragraph espacioTotales = new Paragraph(" ");
            espacioTotales.setSpacingAfter(6);
            documento.add(espacioTotales);

            documento.add(crearTablaTotales(detalle, fuenteNegrita, fuenteNormal));
            documento.close();
        }
    }

    private static PdfPTable crearTablaDatosGenerales(
            Pago pago, EmpleadoXPago detalle, Font fuenteNegrita, Font fuenteNormal
    ) {
        PdfPTable tabla = new PdfPTable(new float[]{1.4f, 2.2f, 1.4f, 2.2f});
        tabla.setWidthPercentage(100);

        agregarParInfo(tabla, "Colaborador:", detalle.getNombreCompletoEmpleado(), fuenteNegrita, fuenteNormal);
        agregarParInfo(tabla, "Cód. / Cédula:", detalle.getIdEmpleado() + " / " + detalle.getCedulaEmpleado(), fuenteNegrita, fuenteNormal);
        agregarParInfo(tabla, "Cargo:", textoODefault(detalle.getCargoEmpleado(), "-"), fuenteNegrita, fuenteNormal);
        agregarParInfo(tabla, "Departamento:", textoODefault(detalle.getDepartamentoEmpleado(), "-"), fuenteNegrita, fuenteNormal);
        agregarParInfo(tabla, "Periodo:", pago.getPaMes() + " " + pago.getPaAnio(), fuenteNegrita, fuenteNormal);
        agregarParInfo(tabla, "Estado Rol:", pago.getPaEstado(), fuenteNegrita, fuenteNormal);
        agregarParInfo(tabla, "Banco:", textoODefault(detalle.getBancoEmpleado(), "-"), fuenteNegrita, fuenteNormal);
        agregarParInfo(tabla, "Cuenta:", textoODefault(detalle.getCuentaEmpleado(), "-"), fuenteNegrita, fuenteNormal);

        if (!pago.getPaUsuarioAprobacion().isEmpty()) {
            agregarParInfo(tabla, "Aprobado por:", pago.getPaUsuarioAprobacion(), fuenteNegrita, fuenteNormal);
            agregarParInfo(tabla, "Fecha aprob.:",
                    pago.getPaFechaAprobacion() != null ? pago.getPaFechaAprobacion().toString() : "-",
                    fuenteNegrita, fuenteNormal);
        }
        if (pago.getPaFechaPago() != null) {
            agregarParInfo(tabla, "Fecha pago:", pago.getPaFechaPago().toString(), fuenteNegrita, fuenteNormal);
            agregarParInfo(tabla, "Cuenta pago:", textoODefault(pago.getPaCuentaDestino(), "-"), fuenteNegrita, fuenteNormal);
        }
        return tabla;
    }

    private static PdfPTable crearTablaConceptos(
            EmpleadoXPago detalle,
            List<BonificacionXEmpleado> bonificaciones,
            List<DescuentoXEmpleado> descuentos,
            Font fuenteNegrita,
            Font fuenteNormal
    ) {
        PdfPTable tabla = new PdfPTable(new float[]{1.2f, 1.1f, 3.0f, 0.9f, 1.3f, 1.3f});
        tabla.setWidthPercentage(100);

        String[] encabezados = {"Tipo", "Código", "Concepto", "Cant.", "Ingreso (+)", "Descuento (-)"};
        for (String h : encabezados) {
            PdfPCell celda = new PdfPCell(new Phrase(h, fuenteNegrita));
            celda.setBackgroundColor(COLOR_FONDO_CABECERA);
            celda.setPadding(6);
            celda.setHorizontalAlignment(Element.ALIGN_CENTER);
            tabla.addCell(celda);
        }

        Font fuenteIngreso = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, COLOR_INGRESO);
        Font fuenteDescuento = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, COLOR_DESCUENTO);

        agregarFilaConcepto(tabla, "INGRESO (+)", "SUELDO", "Sueldo Base Mensual",
                "1", formatearMoneda(detalle.getEpSueldo()), "", fuenteIngreso, fuenteNormal);

        if (bonificaciones != null) {
            for (BonificacionXEmpleado b : bonificaciones) {
                java.math.BigDecimal cant = b.getBeCantidad() != null ? b.getBeCantidad() : java.math.BigDecimal.ONE;
                java.math.BigDecimal val = b.getBeValor() != null ? b.getBeValor() : java.math.BigDecimal.ZERO;
                agregarFilaConcepto(tabla, "INGRESO (+)", b.getIdBonificacion(), b.getBonDescripcion(),
                        cant.toPlainString(),
                        formatearMoneda(val.doubleValue()), "",
                        fuenteIngreso, fuenteNormal);
            }
        }
        if (descuentos != null) {
            for (DescuentoXEmpleado d : descuentos) {
                java.math.BigDecimal cant = d.getDeCantidad() != null ? d.getDeCantidad() : java.math.BigDecimal.ONE;
                java.math.BigDecimal val = d.getDeValor() != null ? d.getDeValor() : java.math.BigDecimal.ZERO;
                agregarFilaConcepto(tabla, "DESCUENTO (-)", d.getIdDescuento(), d.getDesDescripcion(),
                        cant.toPlainString(),
                        "", formatearMoneda(val.doubleValue()),
                        fuenteDescuento, fuenteNormal);
            }
        }
        return tabla;
    }

    private static PdfPTable crearTablaTotales(
            EmpleadoXPago detalle, Font fuenteNegrita, Font fuenteNormal
    ) {
        PdfPTable tabla = new PdfPTable(new float[]{3.0f, 1.5f});
        tabla.setWidthPercentage(55);
        tabla.setHorizontalAlignment(Element.ALIGN_RIGHT);

        agregarFilaTotal(tabla, "Sueldo Base:", formatearMoneda(detalle.getEpSueldo()), fuenteNormal, fuenteNormal);
        agregarFilaTotal(tabla, "Total Bonificaciones:", formatearMoneda(detalle.getEpBonificaciones()), fuenteNormal, fuenteNormal);
        agregarFilaTotal(tabla, "Total Ingresos (+):", formatearMoneda(detalle.getTotalIngresos()), fuenteNegrita, fuenteNegrita);
        agregarFilaTotal(tabla, "Total Descuentos (-):", formatearMoneda(detalle.getEpDescuentos()), fuenteNegrita, fuenteNegrita);

        PdfPCell lblNeto = new PdfPCell(new Phrase("NETO A DEPOSITAR:", fuenteNegrita));
        lblNeto.setBackgroundColor(COLOR_FONDO_CABECERA);
        lblNeto.setPadding(6);
        PdfPCell valNeto = new PdfPCell(new Phrase(formatearMoneda(detalle.getEpValorNeto()), fuenteNegrita));
        valNeto.setBackgroundColor(COLOR_FONDO_CABECERA);
        valNeto.setHorizontalAlignment(Element.ALIGN_RIGHT);
        valNeto.setPadding(6);
        tabla.addCell(lblNeto);
        tabla.addCell(valNeto);
        return tabla;
    }

    private static void agregarParInfo(PdfPTable tabla, String etiqueta, String valor,
                                       Font fuenteNegrita, Font fuenteNormal) {
        PdfPCell c1 = new PdfPCell(new Phrase(etiqueta, fuenteNegrita));
        c1.setBackgroundColor(COLOR_FONDO_CABECERA);
        c1.setPadding(5);
        PdfPCell c2 = new PdfPCell(new Phrase(valor != null ? valor : "", fuenteNormal));
        c2.setPadding(5);
        tabla.addCell(c1);
        tabla.addCell(c2);
    }

    private static void agregarFilaConcepto(
            PdfPTable tabla, String tipo, String codigo, String concepto,
            String cantidad, String ingreso, String descuento,
            Font fuenteTipo, Font fuenteNormal
    ) {
        PdfPCell cTipo = new PdfPCell(new Phrase(tipo, fuenteTipo));
        cTipo.setPadding(5);
        tabla.addCell(cTipo);

        PdfPCell cCod = new PdfPCell(new Phrase(codigo, fuenteNormal));
        cCod.setPadding(5);
        tabla.addCell(cCod);

        PdfPCell cDesc = new PdfPCell(new Phrase(concepto, fuenteNormal));
        cDesc.setPadding(5);
        tabla.addCell(cDesc);

        PdfPCell cCant = new PdfPCell(new Phrase(cantidad, fuenteNormal));
        cCant.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cCant.setPadding(5);
        tabla.addCell(cCant);

        PdfPCell cIng = new PdfPCell(new Phrase(ingreso, fuenteTipo));
        cIng.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cIng.setPadding(5);
        tabla.addCell(cIng);

        PdfPCell cDes = new PdfPCell(new Phrase(descuento, fuenteTipo));
        cDes.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cDes.setPadding(5);
        tabla.addCell(cDes);
    }

    private static void agregarFilaTotal(PdfPTable tabla, String etiqueta, String valor,
                                         Font fEtiqueta, Font fValor) {
        PdfPCell c1 = new PdfPCell(new Phrase(etiqueta, fEtiqueta));
        c1.setPadding(5);
        PdfPCell c2 = new PdfPCell(new Phrase(valor, fValor));
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c2.setPadding(5);
        tabla.addCell(c1);
        tabla.addCell(c2);
    }

    private static String formatearMoneda(double valor) {
        return String.format(Locale.US, "$ %.2f", valor);
    }

    private static String textoODefault(String valor, String porDefecto) {
        return (valor == null || valor.trim().isEmpty()) ? porDefecto : valor.trim();
    }
}
