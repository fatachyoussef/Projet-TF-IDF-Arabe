import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

// =================================================================
// =================================================================
import safar.util.normalization.impl.SAFARNormalizer;
import safar.util.tokenization.impl.SAFARTokenizer;
import safar.util.remover.Remover;
// =================================================================


public class ArabicWordCounter {

    public static void main(String[] args) {
        // Chemin vers votre fichier texte (j'ai corrigé le nom)
        String filePath = "Arabic_text.txt";

        Map<String, Integer> wordFrequencies = new HashMap<>();

        try {
            // 1. Lire le fichier texte en UTF-8
            String text = Files.readString(Paths.get(filePath), StandardCharsets.UTF_8);

            // 2. Initialiser le normaliseur
            SAFARNormalizer normalizer = new SAFARNormalizer();

            // 3. Normaliser le texte
            String normalizedText = normalizer.normalize(text);

            // 4. SUPPRIMER LES STOP WORDS (Nouvel ordre)
            // On appelle la méthode 'static' DIRECTEMENT sur la classe 'Remover'
            // Pas besoin de "new Remover()"
            String textWithoutStopWords = Remover.removeStopWords(normalizedText);

            // 5. Tokeniser le texte (MAINTENANT qu'il est propre)
            // On donne le texte SANS stop words au tokenizer
            SAFARTokenizer tokenizer = new SAFARTokenizer();
            String[] tokens = tokenizer.tokenize(textWithoutStopWords);

            // 6. Compter les fréquences
            for (String token : tokens) {
                // Petite vérification pour ignorer les espaces vides
                if (token != null && !token.trim().isEmpty()) {
                    wordFrequencies.put(token, wordFrequencies.getOrDefault(token, 0) + 1);
                }
            }

            // 7. Afficher les résultats
            System.out.println("Fréquence des mots (Stop words supprimés) :");
            wordFrequencies.forEach((word, count) -> {
                System.out.println(word + " : " + count);
            });

        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture du fichier : " + e.getMessage());
            e.printStackTrace();
        }
    }
}