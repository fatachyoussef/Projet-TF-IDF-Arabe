# Projet : Calcul TF-IDF pour un Corpus Arabe
# Projet : Calcul TF-IDF pour un Corpus Arabe

Ce projet est une implémentation en Java du calcul de la pondération **TF-IDF (Term Frequency-Inverse Document Frequency)** sur un ensemble de documents en langue arabe.

L'objectif est d'extraire les mots-clés les plus pertinents de chaque document en évaluant l'importance d'un mot par rapport à ce document et à l'ensemble du corpus (tous les documents).

---

## 📁 Fichiers du Projet

* `Main.java`: Le code source principal contenant toute la logique du pipeline.
* `text1.txt`, `text2.txt`, `text3.txt`: Le corpus de 3 documents en arabe utilisé pour l'analyse.
* `stop_words_arabic.txt`: Liste des mots vides (stop words) en arabe qui sont exclus de l'analyse (ex: "من", "في", "على").
* `lib/` (dossier) : Contient les bibliothèques Java (`.jar`) nécessaires à l'exécution.
* `.gitignore`: Fichier de configuration pour ignorer les fichiers inutiles (comme les fichiers de compilation `out/` ou les fichiers de configuration de l'IDE `.idea/`).

---

## 🚀 Pipeline de Traitement : Explication des Étapes

Le code suit un pipeline précis en 6 étapes pour lire, nettoyer et analyser le texte afin de calculer les scores.

### Étape 1 : Chargement des Données
* Le programme lit les 3 fichiers texte (`text1.txt`, `text2.txt`, `text3.txt`) ainsi que le fichier `stop_words_arabic.txt`.
* L'encodage **`StandardCharsets.UTF_8`** est spécifié à la lecture de chaque fichier. C'est une étape **obligatoire** pour garantir que les caractères arabes sont lus correctement sans corruption.

### Étape 2 : Initialisation du Tokenizer
* Le programme initialise le `SAFARTokenizer` (de la bibliothèque SAFAR).
* La **Tokenisation** est le processus qui consiste à segmenter une phrase (une longue chaîne de caractères) en une liste de mots individuels (les "tokens").
* Un bloc `try-catch` est utilisé : si la bibliothèque SAFAR ne se charge pas, le programme utilise un *tokenizer* de secours (basé sur `split()`) pour ne pas planter.

### Étape 3 : Prétraitement (Normalisation et Racinisation Légère)
C'est l'étape la plus cruciale pour l'arabe. Elle est gérée par la fonction `normalizeArabic` qui est appliquée à **chaque mot** (y compris les *stop words*) pour les standardiser.

1.  **Nettoyage** :
    * Suppression des diacritiques (Tashkeel : َ ِ ُ ً ٍ ٌ ْ ...).
    * Suppression de toute ponctuation (arabe `؟ ، ؛` et latine `! , ?`).
    * Suppression des chiffres.

2.  **Normalisation des Caractères** :
    * Toutes les variations de l'Alef (`أ`, `إ`, `آ`) sont remplacées par un Alef simple (`ا`).
    * La Taa Marbuta (`ة`) est remplacée par une Haa (`ه`).
    * L'Alef Maqsura (`ى`) est remplacée par une Yaa (`ي`).

3.  **Racinisation Légère (Light Stemming)** :
    * Pour regrouper les mots d'une même famille, les préfixes et suffixes les plus courants sont supprimés.
    * **Préfixes supprimés** : `وال`, `فال`, `بال`, `كال`, `ال`, `و`, `ف`, `ب`, `ل`.
    * **Suffixes supprimés** : `ون`, `ين`, `ات`, `ان` (pluriels) et `هم`, `ها`, `كم`, `ه`, `ي` (pronoms).

*Grâce à cette étape, des mots comme "والليبراليون" et "ليبرالي" seront tous deux réduits à une forme similaire (ex: "ليبرالي"), leur permettant d'être comptés ensemble.*

### Étape 4 : Calcul de la Fréquence des Termes (Map d'Occurrence)
Pour chaque document (`d1`, `d2`, `d3`) :
1.  Le texte est "tokenisé" (segmenté en mots) par `tokenizeText`.
2.  Chaque mot passe par la fonction de `normalizeArabic` (Étape 3).
3.  Les *stop words* (qui ont aussi été normalisés) sont filtrés et supprimés.
4.  Le programme compte la fréquence de chaque mot nettoyé restant.
5.  Le résultat est stocké dans une `Map<String, Map<String, Long>>` (la "Map d'Occurrence").

*Exemple de sortie : `d1 -> {ليبرالي: 5, فكر: 3, اقتصاد: 2}`*

### Étape 5 : Calcul du TF (Term Frequency)
* La fonction `computeTF` calcule la fréquence relative de chaque mot *par rapport à son propre document*. Un mot qui apparaît 10 fois dans un document de 100 mots (TF=0.1) est plus important pour *ce* document qu'un mot qui apparaît 10 fois dans un document de 1000 mots (TF=0.01).
* **Formule :** `TF = (Nombre d'apparitions du mot) / (Nombre total de mots dans le document)`

### Étape 6 : Calcul du IDF et TF-IDF
1.  **IDF (Inverse Document Frequency)** :
    * La fonction `computeIDF` calcule la rareté ou l'importance d'un mot *à travers l'ensemble du corpus*. Les mots qui apparaissent dans *tous* les documents (mots courants) reçoivent un score IDF bas, tandis que les mots rares (apparaissant dans un seul document) reçoivent un score IDF élevé.
    * **Formule :** `IDF = log( (Nombre total de documents) / (1 + Nombre de documents contenant le mot) )`

2.  **TF-IDF (Score Final)** :
    * La fonction `computeTfIdf` multiplie les deux scores pour obtenir le poids final de chaque mot pour chaque document.
    * **Formule :** `TF-IDF = TF * IDF`

*Ce score final identifie les mots qui sont à la fois **fréquents dans un document** (TF élevé) et **rares dans les autres documents** (IDF élevé), ce qui en fait d'excellents mots-clés.*

---

## 💻 Dépendances et Exécution

### Dépendances
Ce projet nécessite des bibliothèques Java (`.jar`) qui se trouvent dans le dossier `lib/`.

* **SAFAR_v2.jar** (Bibliothèque principale pour la tokenisation)
* **jdom2-2.0.6.1.jar** (Requis par SAFAR)
* **commons-digester-2.1.jar** (Requis par SAFAR)
* **commons-logging-1.2.jar** (Requis par Digester)

### Exécution
1.  Clonez ce dépôt.
2.  Ouvrez le projet dans un IDE (comme IntelliJ IDEA ou Eclipse).
3.  Assurez-vous que les `.jar` du dossier `lib/` sont ajoutés au Classpath (Build Path) de votre projet.
4.  Exécutez la classe `Main`.

### Résultat
Le programme affiche deux résultats dans la console :
1.  **MAP D'OCCURRENCE** : Le comptage brut de chaque mot (après nettoyage) par document.
2.  **MAP TF-IDF** : Les scores TF-IDF finaux pour chaque mot par document, identifiant les termes les plus pertinents.