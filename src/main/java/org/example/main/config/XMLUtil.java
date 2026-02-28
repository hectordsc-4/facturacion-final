package org.example.main.config;

import org.example.main.model.Cliente;
import org.example.main.model.Articulo;
import org.example.main.model.Albaran;
import org.example.main.model.Factura;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.*;
import java.io.*;
import java.math.BigDecimal;
import java.util.*;
import org.w3c.dom.*;

/**
 * Clase de utilidades para manejo de XML
 * RA05 - Bases de datos documentales nativas (XML)
 */
public class XMLUtil {

    private static final String XML_DB_PATH = "xml_db";
    private static final String XML_EXPORT_PATH = "xml_export";

    // ========== JAXB (Java Architecture for XML Binding) ==========

    /**
     * Exporta cualquier objeto a XML usando JAXB
     */
    public static void exportarAXML(Object objeto, String nombreArchivo) throws JAXBException, IOException {
        File directorio = new File(XML_EXPORT_PATH);
        if (!directorio.exists()) {
            directorio.mkdirs();
        }

        File archivo = new File(directorio, nombreArchivo.endsWith(".xml") ? nombreArchivo : nombreArchivo + ".xml");

        JAXBContext context = JAXBContext.newInstance(objeto.getClass());
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");

        marshaller.marshal(objeto, archivo);
        System.out.println("✅ XML exportado: " + archivo.getAbsolutePath());
    }

    /**
     * Importa un objeto desde XML usando JAXB
     */
    @SuppressWarnings("unchecked")
    public static <T> T importarDeXML(String nombreArchivo, Class<T> clase) throws JAXBException, IOException {
        File archivo = new File(XML_EXPORT_PATH, nombreArchivo.endsWith(".xml") ? nombreArchivo : nombreArchivo + ".xml");

        if (!archivo.exists()) {
            throw new FileNotFoundException("Archivo no encontrado: " + archivo.getAbsolutePath());
        }

        JAXBContext context = JAXBContext.newInstance(clase);
        Unmarshaller unmarshaller = context.createUnmarshaller();

        return (T) unmarshaller.unmarshal(archivo);
    }

    // ========== BASES DE DATOS DOCUMENTALES (simulación) ==========

    /**
     * Simula una base de datos documental XML guardando colecciones
     */
    public static void guardarColeccion(String nombreColeccion, List<?> objetos) {
        File directorio = new File(XML_DB_PATH, nombreColeccion);
        if (!directorio.exists()) {
            directorio.mkdirs();
        }

        // Vaciar directorio (simular BD limpia)
        for (File f : directorio.listFiles()) {
            f.delete();
        }

        int contador = 0;
        for (Object obj : objetos) {
            try {
                String nombreArchivo = obj.getClass().getSimpleName() + "_" +
                        System.currentTimeMillis() + "_" +
                        (++contador) + ".xml";
                File archivo = new File(directorio, nombreArchivo);

                JAXBContext context = JAXBContext.newInstance(obj.getClass());
                Marshaller marshaller = context.createMarshaller();
                marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
                marshaller.marshal(obj, archivo);

            } catch (Exception e) {
                System.err.println("❌ Error guardando objeto en colección XML: " + e.getMessage());
            }
        }

        System.out.println("✅ Colección '" + nombreColeccion + "' guardada con " + contador + " documentos XML");
    }

    /**
     * Carga una colección completa desde XML
     */
    @SuppressWarnings("unchecked")
    public static <T> List<T> cargarColeccion(String nombreColeccion, Class<T> clase) {
        List<T> resultados = new ArrayList<>();
        File directorio = new File(XML_DB_PATH, nombreColeccion);

        if (!directorio.exists() || !directorio.isDirectory()) {
            System.err.println("❌ Colección no encontrada: " + nombreColeccion);
            return resultados;
        }

        File[] archivos = directorio.listFiles((dir, name) -> name.endsWith(".xml"));
        if (archivos == null) return resultados;

        for (File archivo : archivos) {
            try {
                JAXBContext context = JAXBContext.newInstance(clase);
                Unmarshaller unmarshaller = context.createUnmarshaller();
                T obj = (T) unmarshaller.unmarshal(archivo);
                resultados.add(obj);
            } catch (Exception e) {
                System.err.println("❌ Error cargando " + archivo.getName() + ": " + e.getMessage());
            }
        }

        System.out.println("✅ Cargados " + resultados.size() + " documentos de la colección '" + nombreColeccion + "'");
        return resultados;
    }

    /**
     * Elimina un documento de la colección
     */
    public static boolean eliminarDocumento(String nombreColeccion, String nombreDocumento) {
        File archivo = new File(XML_DB_PATH + "/" + nombreColeccion,
                nombreDocumento.endsWith(".xml") ? nombreDocumento : nombreDocumento + ".xml");

        if (archivo.exists()) {
            boolean eliminado = archivo.delete();
            if (eliminado) {
                System.out.println("✅ Documento eliminado: " + archivo.getName());
            }
            return eliminado;
        }
        return false;
    }

    /**
     * Lista todos los documentos de una colección
     */
    public static List<String> listarDocumentos(String nombreColeccion) {
        List<String> documentos = new ArrayList<>();
        File directorio = new File(XML_DB_PATH, nombreColeccion);

        if (directorio.exists() && directorio.isDirectory()) {
            File[] archivos = directorio.listFiles((dir, name) -> name.endsWith(".xml"));
            if (archivos != null) {
                for (File f : archivos) {
                    documentos.add(f.getName());
                }
            }
        }

        return documentos;
    }

    // ========== CONSULTAS XPATH (búsquedas en XML) ==========

    /**
     * Realiza una consulta XPath sobre un archivo XML
     */
    public static List<String> consultarXPath(File archivoXML, String expresion) {
        List<String> resultados = new ArrayList<>();

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(archivoXML);

            XPathFactory xPathFactory = XPathFactory.newInstance();
            XPath xpath = xPathFactory.newXPath();

            XPathExpression expr = xpath.compile(expresion);
            NodeList nodes = (NodeList) expr.evaluate(document, XPathConstants.NODESET);

            for (int i = 0; i < nodes.getLength(); i++) {
                Node node = nodes.item(i);
                resultados.add(node.getTextContent());
            }

        } catch (Exception e) {
            System.err.println("❌ Error en consulta XPath: " + e.getMessage());
        }

        return resultados;
    }

    /**
     * Busca clientes en colección XML por nombre (ejemplo de consulta)
     */
    public static List<Cliente> buscarClientesPorNombre(String nombre) {
        List<Cliente> clientes = cargarColeccion("clientes", Cliente.class);
        return clientes.stream()
                .filter(c -> c.getNombre().toLowerCase().contains(nombre.toLowerCase()))
                .toList();
    }

    /**
     * Busca facturas por importe mínimo
     */
    public static List<Factura> buscarFacturasPorImporte(BigDecimal importeMinimo) {
        List<Factura> facturas = cargarColeccion("facturas", Factura.class);
        return facturas.stream()
                .filter(f -> f.getTotal().compareTo(importeMinimo) >= 0)
                .toList();
    }

    // ========== MÉTODOS ESPECÍFICOS PARA EL PROYECTO ==========

    /**
     * Exporta una factura específica a XML (para RA05)
     */
    public static void exportarFactura(Factura factura, File archivo) throws Exception {
        if (!archivo.getName().toLowerCase().endsWith(".xml")) {
            archivo = new File(archivo.getAbsolutePath() + ".xml");
        }

        JAXBContext context = JAXBContext.newInstance(Factura.class);
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.marshal(factura, archivo);
    }

    /**
     * Importa una factura desde XML
     */
    public static Factura importarFactura(File archivo) throws Exception {
        JAXBContext context = JAXBContext.newInstance(Factura.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        return (Factura) unmarshaller.unmarshal(archivo);
    }

    /**
     * Exporta todos los clientes a XML (como colección)
     */
    public static void exportarClientes(List<Cliente> clientes) {
        guardarColeccion("clientes", clientes);
    }

    /**
     * Exporta todos los artículos a XML
     */
    public static void exportarArticulos(List<Articulo> articulos) {
        guardarColeccion("articulos", articulos);
    }

    /**
     * Exporta todos los albaranes a XML
     */
    public static void exportarAlbaranes(List<Albaran> albaranes) {
        guardarColeccion("albaranes", albaranes);
    }

    /**
     * Exporta todas las facturas a XML
     */
    public static void exportarFacturas(List<Factura> facturas) {
        guardarColeccion("facturas", facturas);
    }

    // ========== ANÁLISIS Y ESTADÍSTICAS ==========

    /**
     * Muestra información sobre las colecciones XML
     */
    public static void mostrarEstadoColecciones() {
        System.out.println("\n📊 ESTADO DE COLECCIONES XML");
        System.out.println("==============================");

        File dbDir = new File(XML_DB_PATH);
        if (!dbDir.exists()) {
            System.out.println("   No hay colecciones XML creadas");
            return;
        }

        File[] colecciones = dbDir.listFiles(File::isDirectory);
        if (colecciones != null) {
            for (File coleccion : colecciones) {
                File[] docs = coleccion.listFiles((dir, name) -> name.endsWith(".xml"));
                int numDocs = docs != null ? docs.length : 0;
                System.out.println("   📁 " + coleccion.getName() + ": " + numDocs + " documentos");

                if (numDocs > 0 && docs != null) {
                    // Mostrar los primeros 3 documentos como ejemplo
                    for (int i = 0; i < Math.min(3, docs.length); i++) {
                        System.out.println("      📄 " + docs[i].getName());
                    }
                    if (numDocs > 3) {
                        System.out.println("      ... y " + (numDocs - 3) + " más");
                    }
                }
            }
        }
    }

    /**
     * Comparativa entre BD Relacional y XML Documental
     */
    public static void mostrarComparativaXMLvsRelacional() {
        System.out.println("\n📝 ANÁLISIS COMPARATIVO: BD RELACIONAL vs XML DOCUMENTAL");
        System.out.println("=========================================================");

        System.out.println("\n✅ VENTAJAS BD RELACIONAL (MySQL):");
        System.out.println("   - Rendimiento superior en consultas complejas");
        System.out.println("   - Integridad referencial (claves foráneas)");
        System.out.println("   - Transacciones ACID completas");
        System.out.println("   - Estándar SQL ampliamente conocido");
        System.out.println("   - Optimización de consultas mediante índices");

        System.out.println("\n✅ VENTAJAS BD DOCUMENTAL XML:");
        System.out.println("   - Estructura flexible (no requiere esquema fijo)");
        System.out.println("   - Autocontenido (un documento = toda la información)");
        System.out.println("   - Intercambio de datos estándar entre sistemas");
        System.out.println("   - Legible por humanos");
        System.out.println("   - Ideal para documentos jerárquicos (facturas, albaranes)");

        System.out.println("\n📊 CUÁNDO USAR CADA UNA:");
        System.out.println("   - Relacional: Datos transaccionales, relaciones complejas");
        System.out.println("   - XML: Intercambio de datos, documentos, configuraciones");

        System.out.println("\n🔧 EN ESTE PROYECTO:");
        System.out.println("   - MySQL (Hibernate): Persistencia principal (RA03, RA04)");
        System.out.println("   - XML: Exportación/importación y backup (RA05)");
    }
}
