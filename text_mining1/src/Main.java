import safar.util.tokenization.impl.SAFARTokenizer;
import safar.util.tokenization.interfaces.ITokenizer;

import java.io.IOException;
import java.nio.charset.StandardCharsets; // 🔺 IMPORT À AJOUTER
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class Main {

    public static void main(String[] args) throws IOException {

        // === 1. Charger les stop words arabes (avec encodage UTF-8) ===
        // Remplacez par le nom de votre fichier de stop words
        String stopWordsFile = "stop_words_arabic.txt";

        Set<String> stopWords = Files.lines(Paths.get(stopWordsFile), StandardCharsets.UTF_8)
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .map(Main::normalizeArabic) // Normaliser les stop words
                .collect(Collectors.toSet());

        // === 2. Définir les documents (en lisant les fichiers .txt) ===
        // Remplacez par les noms de vos fichiers
        String doc1Path = "text1.txt";
        String doc2Path = "text2.txt";
        String doc3Path = "text3.txt";

        Map<String, String> documents = Map.of(
                "d1", Files.readString(Paths.get(doc1Path), StandardCharsets.UTF_8),
                "d2", Files.readString(Paths.get(doc2Path), StandardCharsets.UTF_8),
                "d3", Files.readString(Paths.get(doc3Path), StandardCharsets.UTF_8)
        );

        // === 3. Initialiser le tokenizer SAFAR (inchangé) ===
        ITokenizer safarTokenizer = null;
        try {
            safarTokenizer = new SAFARTokenizer(); // instanciation directe
            System.out.println("SAFARTokenizer initialisé avec succès !");
        } catch (Throwable t) {
            System.out.println("Impossible d'initialiser SAFARTokenizer, utilisation du tokenizer simple.");
            safarTokenizer = null;
        }

        // === 4. Créer la map d'occurrence (adaptée pour l'arabe) ===
        Map<String, Map<String, Long>> occurrenceMap = new LinkedHashMap<>();

        for (Map.Entry<String, String> entry : documents.entrySet()) {
            String docName = entry.getKey();
            String text = entry.getValue();

            List<String> tokens = tokenizeText(text, safarTokenizer);

            Map<String, Long> freqMap = tokens.stream()
                    // Appliquer la normalisation arabe
                    .map(Main::normalizeArabic)
                    .filter(t -> !t.isBlank())
                    .filter(t -> !stopWords.contains(t))
                    .collect(Collectors.groupingBy(t -> t, Collectors.counting()));

            occurrenceMap.put(docName, freqMap);
        }

        // === 5. Afficher la MAP D’OCCURRENCE (inchangé) ===
        System.out.println("\n===== MAP D'OCCURRENCE =====");
        occurrenceMap.forEach((doc, map) -> System.out.println(doc + " -> " + map));

        // === 6. Calculer et afficher la MAP TF-IDF (inchangé) ===
        Map<String, Map<String, Double>> tfIdfMap = computeTfIdf(occurrenceMap);

        System.out.println("\n===== MAP TF-IDF =====");
        tfIdfMap.forEach((doc, map) -> System.out.println(doc + " -> " + map));
    }

    // ======================================================
    // 🔹 NOUVELLE FONCTION : Normalisation de texte arabe
    // ======================================================
    private static String normalizeArabic(String text) {
        if (text == null) return "";
        String newText = text;

        // 1. Supprimer les diacritiques (Tashkeel)
        newText = newText.replaceAll("[\u064B-\u065F\u0610-\u061A\u0670]", "");

        // 2. Supprimer la ponctuation (arabe et latine)
        newText = newText.replaceAll("[.,;!?؟،؛()\"«»\\[\\]{}]", "");

        // 3. Normaliser Alef (أ, إ, آ -> ا)
        newText = newText.replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا');

        // 4. Normaliser Taa Marbuta (ة -> ه)
        newText = newText.replace('ة', 'ه');

        // 5. Normaliser Yaa (ى -> ي)
        newText = newText.replace('ى', 'ي');

        // 6. Supprimer les chiffres (optionnel, mais souvent utile)
        newText = newText.replaceAll("[0-9]", "");

        if (newText.startsWith("وال")) newText = newText.substring(3);
        else if (newText.startsWith("فال")) newText = newText.substring(3);
        else if (newText.startsWith("بال")) newText = newText.substring(3);
        else if (newText.startsWith("كال")) newText = newText.substring(3);

        // Préfixe "ال"
        if (newText.startsWith("ال")) newText = newText.substring(2);

        // Préfixes d'une lettre
        if (newText.startsWith("و")) newText = newText.substring(1);
        else if (newText.startsWith("ف")) newText = newText.substring(1);
        else if (newText.startsWith("ب")) newText = newText.substring(1);
        else if (newText.startsWith("ل")) newText = newText.substring(1);

        // Suffixes (pluriels, etc.)
        // On vérifie la taille pour ne pas détruire les racines de 3 lettres
        if (newText.length() > 4) {
            if (newText.endsWith("ون")) newText = newText.substring(0, newText.length() - 2);
            else if (newText.endsWith("ين")) newText = newText.substring(0, newText.length() - 2);
            else if (newText.endsWith("ات")) newText = newText.substring(0, newText.length() - 2);
            else if (newText.endsWith("ان")) newText = newText.substring(0, newText.length() - 2);
        }

        // Suffixes (pronoms et 'ه' de Taa Marbuta)
        if (newText.length() > 4) {
            if (newText.endsWith("هم")) newText = newText.substring(0, newText.length() - 2);
            else if (newText.endsWith("ها")) newText = newText.substring(0, newText.length() - 2);
            else if (newText.endsWith("كم")) newText = newText.substring(0, newText.length() - 2);
            else if (newText.endsWith("ه")) newText = newText.substring(0, newText.length() - 1);
            else if (newText.endsWith("ي")) newText = newText.substring(0, newText.length() - 1);
        }

        return newText.trim();
    }


    // ======================================================
    // 🔹 Fonction pour tokeniser le texte (inchangée)
    // ======================================================
    private static List<String> tokenizeText(String text, ITokenizer safarTokenizer) {
        if (text == null || text.isBlank()) return Collections.emptyList();

        try {
            if (safarTokenizer != null) {
                String[] arr = safarTokenizer.tokenize(text);
                if (arr != null && arr.length > 0) {
                    return Arrays.asList(arr);
                }
            }
        } catch (Throwable ignored) {
            // SAFAR a échoué, on passe au simple tokenizer
        }

        // fallback → tokenizer simple (le toLowerCase() ici n'a pas d'effet sur l'arabe)
        return Arrays.asList(text.toLowerCase().split("[\\s,.;:!?()\"«»\\[\\]{}]+"));
    }

    // ======================================================
    // 🔹 Fonction TF (inchangée)
    // ======================================================
    public static Map<String, Double> computeTF(Map<String, Long> freqMap) {
        double totalTerms = freqMap.values().stream().mapToLong(Long::longValue).sum();
        Map<String, Double> tfMap = new LinkedHashMap<>();
        if (totalTerms == 0) return tfMap;

        for (Map.Entry<String, Long> entry : freqMap.entrySet()) {
            tfMap.put(entry.getKey(), entry.getValue() / totalTerms);
        }
        return tfMap;
    }

    // ======================================================
    // 🔹 Fonction IDF (inchangée)
    // ======================================================
    public static Map<String, Double> computeIDF(Map<String, Map<String, Long>> allDocs) {
        Map<String, Double> idfMap = new LinkedHashMap<>();
        int totalDocs = allDocs.size();

        Set<String> allTerms = allDocs.values().stream()
                .flatMap(m -> m.keySet().stream())
                .collect(Collectors.toSet());

        for (String term : allTerms) {
            long docsWithTerm = allDocs.values().stream()
                    .filter(m -> m.containsKey(term))
                    .count();
            double idf = Math.log((double) totalDocs / (1 + docsWithTerm)); // +1 pour éviter la division par 0
            idfMap.put(term, idf);
        }

        return idfMap;
    }

    // ======================================================
    // 🔹 Fonction TF-IDF (inchangée)
    // ======================================================
    public static Map<String, Map<String, Double>> computeTfIdf(Map<String, Map<String, Long>> occurrenceMap) {
        Map<String, Double> idfMap = computeIDF(occurrenceMap);
        Map<String, Map<String, Double>> tfIdfMap = new LinkedHashMap<>();

        for (Map.Entry<String, Map<String, Long>> entry : occurrenceMap.entrySet()) {
            String docName = entry.getKey();
            Map<String, Double> tfMap = computeTF(entry.getValue());
            Map<String, Double> tfidf = new LinkedHashMap<>();

            for (String term : tfMap.keySet()) {
                double tfidfValue = tfMap.get(term) * idfMap.getOrDefault(term, 0.0);
                tfidf.put(term, tfidfValue);
            }

            tfIdfMap.put(docName, tfidf);
        }

        return tfIdfMap;
    }
}