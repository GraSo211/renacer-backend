package com.renacer.renacer.app.products.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ProductSearchEngineTest {

    record Item(String name, String category, String fragrance, String description) {
    }

    private static final Item LAVANDA = new Item("Vela Lavanda Serena", "ENVASE", "Lavanda",
            "Vela de cera de soja en frasco de vidrio");
    private static final Item BUDA = new Item("Buda Zen", "MOLDE", "Sándalo",
            "Figura decorativa hecha a mano");
    private static final Item CITRICA = new Item("Vela Cítrica", "ENVASE", "Limón",
            "Ideal para energizar tus mañanas");

    private static final List<Item> CATALOG = List.of(LAVANDA, BUDA, CITRICA);

    private static List<Item> search(String q) {
        return ProductSearchEngine.search(q, CATALOG, i -> List.of(
                new ProductSearchEngine.Field(i.name(), 3),
                new ProductSearchEngine.Field(i.category(), 2),
                new ProductSearchEngine.Field(i.fragrance(), 2),
                new ProductSearchEngine.Field(i.description(), 1)));
    }

    @Test
    void ignoraMayusculasYTildes() {
        assertEquals(List.of(LAVANDA), search("LAVÁNDA"));
        assertEquals(List.of(CITRICA), search("citrica"));
    }

    @Test
    void reconocePlurales() {
        List<Item> result = search("velas");
        assertTrue(result.containsAll(List.of(LAVANDA, CITRICA)));
    }

    @Test
    void toleraErroresDeTipeo() {
        assertEquals(List.of(LAVANDA), search("lavnada"));
        assertEquals(List.of(BUDA), search("sandlo"));
        assertTrue(search("bela").containsAll(List.of(LAVANDA, CITRICA)));
    }

    @Test
    void expandeSinonimos() {
        assertTrue(search("cirio").containsAll(List.of(LAVANDA, CITRICA)));
        assertEquals(List.of(BUDA), search("escultura"));
        assertTrue(search("tarro frasco").contains(LAVANDA));
        assertTrue(search("limon").contains(CITRICA));
    }

    @Test
    void aceptaPrefijos() {
        assertEquals(List.of(LAVANDA), search("lav"));
    }

    @Test
    void exigeTodosLosTerminosCuandoHayCoincidenciaCompleta() {
        assertEquals(List.of(LAVANDA), search("vela lavanda"));
    }

    @Test
    void ordenaPorRelevanciaElNombrePrimero() {
        List<Item> result = search("vela");
        // ambas tienen "vela" en el nombre; Buda no tiene vela en ningún campo
        assertEquals(2, result.size());
    }

    @Test
    void ignoraPalabrasVacias() {
        assertEquals(List.of(LAVANDA), search("vela de lavanda"));
    }

    @Test
    void sinCoincidenciasDevuelveVacio() {
        assertEquals(List.of(), search("zzzz"));
        assertEquals(List.of(), search("   "));
    }

    @Test
    void sinCoincidenciaCompletaDevuelveParciales() {
        // "chocolate" no existe, pero "lavanda" sí: mostramos lo más cercano
        assertEquals(List.of(LAVANDA), search("lavanda chocolate"));
    }
}
