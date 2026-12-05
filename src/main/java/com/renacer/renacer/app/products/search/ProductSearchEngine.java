package com.renacer.renacer.app.products.search;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Búsqueda tolerante para un catálogo chico (se evalúa en memoria):
 * <ul>
 * <li>ignora mayúsculas, tildes y signos ("Lavánda" = "lavanda"),</li>
 * <li>reconoce singular/plural ("velas" = "vela"),</li>
 * <li>expande sinónimos ("cirio" encuentra "vela", "perfume" encuentra "aroma"),</li>
 * <li>tolera errores de tipeo con distancia de edición ("bela", "lavnada"),</li>
 * <li>acepta prefijos mientras se escribe ("lav" encuentra "lavanda").</li>
 * </ul>
 * Cada término de la búsqueda tiene que coincidir con algún campo del producto.
 * Si ningún producto cumple todos los términos, se devuelven los que cumplen
 * alguno, ordenados por relevancia.
 */
public final class ProductSearchEngine {

    /** Un campo de texto del producto y cuánto pesa en la relevancia. */
    public record Field(String text, double weight) {
    }

    private record Token(String original, String stem) {
    }

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]+");

    private static final Set<String> STOPWORDS = Set.of(
            "de", "del", "la", "las", "el", "los", "un", "una", "unos", "unas", "y", "o", "con", "para", "por",
            "en", "a", "al", "que", "mi", "mis", "tu", "tus", "su", "sus", "sin", "se");

    /**
     * Grupos de sinónimos (ya normalizados y en singular). Buscar cualquier
     * palabra de un grupo equivale a buscar cualquiera de las otras.
     */
    private static final List<Set<String>> SYNONYM_GROUPS = List.of(
            Set.of("vela", "velon", "cirio", "candela", "candle"),
            Set.of("aroma", "fragancia", "perfume", "olor", "esencia", "aromatica", "aromatizada", "perfumada"),
            Set.of("envase", "frasco", "vaso", "pote", "contenedor", "recipiente", "lata", "cuenco", "taza"),
            Set.of("molde", "moldeada", "figura", "escultura", "decorativa", "pilar"),
            Set.of("regalo", "obsequio", "presente", "detalle", "box", "kit", "caja"),
            Set.of("relajacion", "relax", "relajante", "calma", "tranquilidad", "paz", "serenidad", "descanso"),
            Set.of("amor", "romance", "romantica", "pareja", "valentin"),
            Set.of("energia", "vitalidad", "activar", "motivacion"),
            Set.of("limpieza", "purificacion", "limpiar", "purificar", "proteccion"),
            Set.of("abundancia", "prosperidad", "dinero", "suerte", "exito"),
            Set.of("soja", "soya"),
            Set.of("citrico", "citrus", "limon", "naranja", "mandarina", "pomelo", "bergamota"),
            Set.of("vainilla", "vanilla", "dulce"),
            Set.of("coco", "coconut"),
            Set.of("rosa", "floral", "flor"),
            Set.of("madera", "amaderado", "sandalo", "cedro"),
            Set.of("chica", "pequena", "mini", "chiquita"),
            Set.of("grande", "gigante", "xl"));

    private static final Map<String, Set<String>> SYNONYMS = buildSynonymIndex();

    private static final double MIN_SCORE_EXACT = 1.0;
    private static final double SCORE_PREFIX = 0.85;
    private static final double SCORE_SYNONYM = 0.8;
    private static final double SCORE_FUZZY_1 = 0.7;
    private static final double SCORE_FUZZY_2 = 0.5;

    private ProductSearchEngine() {
    }

    /** Devuelve los ítems que coinciden, del más relevante al menos relevante. */
    public static <T> List<T> search(String query, Collection<T> items, Function<T, List<Field>> fieldsOf) {
        List<Token> queryTokens = tokenize(query).stream().map(t -> new Token(t, stem(t))).toList();
        if (queryTokens.isEmpty()) {
            return List.of();
        }

        record Scored<T>(T item, double score, int matchedTokens, int order) {
        }

        List<Scored<T>> scored = new ArrayList<>();
        int order = 0;
        for (T item : items) {
            List<IndexedField> fields = fieldsOf.apply(item).stream()
                    .filter(f -> f.text() != null && !f.text().isBlank())
                    .map(IndexedField::of)
                    .toList();

            double total = 0;
            int matched = 0;
            for (Token token : queryTokens) {
                double best = 0;
                for (IndexedField field : fields) {
                    best = Math.max(best, field.match(token) * field.weight);
                }
                if (best > 0) {
                    matched++;
                    total += best;
                }
            }
            if (matched > 0) {
                scored.add(new Scored<>(item, total, matched, order));
            }
            order++;
        }

        int required = queryTokens.size();
        boolean anyFullMatch = scored.stream().anyMatch(s -> s.matchedTokens() == required);

        return scored.stream()
                .filter(s -> !anyFullMatch || s.matchedTokens() == required)
                .sorted(Comparator.<Scored<T>>comparingInt(s -> -s.matchedTokens())
                        .thenComparing(Comparator.<Scored<T>>comparingDouble(Scored::score).reversed())
                        .thenComparingInt(Scored::order))
                .map(Scored::item)
                .toList();
    }

    // ---------------------------------------------------------------------
    // Normalización

    static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(text.toLowerCase(), Normalizer.Form.NFD);
        String plain = DIACRITICS.matcher(decomposed).replaceAll("");
        return NON_ALNUM.matcher(plain).replaceAll(" ").trim();
    }

    static List<String> tokenize(String text) {
        String normalized = normalize(text);
        if (normalized.isEmpty()) {
            return List.of();
        }
        List<String> tokens = Arrays.stream(normalized.split(" "))
                .filter(t -> !t.isEmpty() && !STOPWORDS.contains(t))
                .toList();
        // Si la búsqueda era solo stopwords ("de"), no la descartamos entera.
        return tokens.isEmpty() ? Arrays.asList(normalized.split(" ")) : tokens;
    }

    /** Singular aproximado para español: "velas"→"vela", "flores"→"flor", "luces"→"luz". */
    static String stem(String word) {
        if (word.length() > 4 && word.endsWith("ces")) {
            return word.substring(0, word.length() - 3) + "z";
        }
        if (word.length() > 4 && word.endsWith("es") && !isVowel(word.charAt(word.length() - 3))) {
            return word.substring(0, word.length() - 2);
        }
        if (word.length() > 3 && word.endsWith("s")) {
            return word.substring(0, word.length() - 1);
        }
        return word;
    }

    private static boolean isVowel(char c) {
        return "aeiou".indexOf(c) >= 0;
    }

    private static Map<String, Set<String>> buildSynonymIndex() {
        Map<String, Set<String>> index = new HashMap<>();
        for (Set<String> group : SYNONYM_GROUPS) {
            Set<String> stems = new HashSet<>();
            for (String word : group) {
                for (String part : normalize(word).split(" ")) {
                    stems.add(stem(part));
                }
            }
            for (String word : stems) {
                index.computeIfAbsent(word, k -> new HashSet<>()).addAll(stems);
            }
        }
        index.values().forEach(set -> set.removeIf(String::isEmpty));
        return index;
    }

    /** Errores de tipeo permitidos según el largo de la palabra. */
    static int allowedTypos(int length) {
        if (length <= 3) {
            return 0;
        }
        if (length <= 6) {
            return 1;
        }
        return 2;
    }

    /** Distancia de Damerau-Levenshtein (con transposiciones), cortando si supera {@code max}. */
    static int editDistance(String a, String b, int max) {
        if (Math.abs(a.length() - b.length()) > max) {
            return max + 1;
        }
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) {
            d[i][0] = i;
        }
        for (int j = 0; j <= b.length(); j++) {
            d[0][j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            int rowMin = Integer.MAX_VALUE;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                d[i][j] = Math.min(Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1), d[i - 1][j - 1] + cost);
                if (i > 1 && j > 1 && a.charAt(i - 1) == b.charAt(j - 2) && a.charAt(i - 2) == b.charAt(j - 1)) {
                    d[i][j] = Math.min(d[i][j], d[i - 2][j - 2] + 1);
                }
                rowMin = Math.min(rowMin, d[i][j]);
            }
            if (rowMin > max) {
                return max + 1;
            }
        }
        return d[a.length()][b.length()];
    }

    // ---------------------------------------------------------------------
    // Campos indexados

    private static final class IndexedField {
        final double weight;
        final Set<String> stems;

        private IndexedField(double weight, Set<String> stems) {
            this.weight = weight;
            this.stems = stems;
        }

        static IndexedField of(Field field) {
            Set<String> stems = new LinkedHashSet<>();
            for (String word : normalize(field.text()).split(" ")) {
                if (!word.isEmpty()) {
                    stems.add(stem(word));
                }
            }
            return new IndexedField(field.weight(), stems);
        }

        /** Qué tan bien coincide el término con este campo (0 = no coincide). */
        double match(Token token) {
            String q = token.stem();
            if (stems.contains(q)) {
                return MIN_SCORE_EXACT;
            }

            double best = 0;
            Set<String> synonyms = SYNONYMS.getOrDefault(q, Set.of());
            int maxTypos = allowedTypos(q.length());

            for (String word : stems) {
                if (synonyms.contains(word)) {
                    best = Math.max(best, SCORE_SYNONYM);
                }
                if (q.length() >= 3 && word.length() > q.length() && word.startsWith(q)) {
                    best = Math.max(best, SCORE_PREFIX);
                }
                if (maxTypos > 0) {
                    int distance = editDistance(q, word, maxTypos);
                    if (distance <= maxTypos) {
                        best = Math.max(best, distance == 1 ? SCORE_FUZZY_1 : SCORE_FUZZY_2);
                    }
                }
            }

            // Sinónimo con error de tipeo ("ciro" → "cirio" → "vela"): se corrige el
            // término contra el diccionario de sinónimos y se vuelve a probar.
            if (best == 0 && maxTypos > 0) {
                for (Map.Entry<String, Set<String>> entry : SYNONYMS.entrySet()) {
                    if (editDistance(q, entry.getKey(), maxTypos) <= maxTypos) {
                        for (String word : stems) {
                            if (entry.getValue().contains(word)) {
                                best = Math.max(best, SCORE_FUZZY_2);
                            }
                        }
                    }
                }
            }
            return best;
        }
    }
}
