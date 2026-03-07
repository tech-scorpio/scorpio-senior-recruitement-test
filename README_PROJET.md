# Lancer le projet et utiliser l'application

Ce document décrit comment lancer le projet et liste toutes les commandes disponibles, avec un exemple d'export graphique (.dot) et la génération d'une image (SVG) via Graphviz.

---

## 1. Lancer le projet

### Prérequis

- **Java 17** ou plus
- **Maven** (ou wrapper `mvnw` si présent)

### Installation des dépendances et compilation

```bash
cd java-recruitment-test
mvn install
```

### Exécution (mode interactif)

**Avec l'arbre par défaut** (fichier `bacnetPlcTree.json` dans les ressources) :

```bash
mvn exec:java "-Dexec.mainClass=com.scorpio.Plc"
```

**Avec un fichier JSON personnalisé** (chemin en premier argument) :

```bash
mvn exec:java "-Dexec.mainClass=com.scorpio.Plc" "-Dexec.args=../resources/bacnetPlcTree.json"
```

L'application charge l'arbre puis affiche l'invite `> `. Vous pouvez enchaîner les commandes ci-dessous, puis quitter avec `quit`, `exit` ou `q`.

---

## 2. Toutes les commandes possibles

| Commande | Syntaxe | Description |
|----------|---------|-------------|
| **name** | `name <mot>` | Recherche les mesures dont le nom contient &lt;mot&gt; (insensible à la casse). |
| **type** | `type <type>` | Recherche les mesures par type (Float, Boolean, Integer, Double, Long, Short, String). |
| **id** | `id <id>` | Affiche le chemin de la mesure ayant cet id. |
| **add** | `add <path> <nom> <type> [id] [valeur]` | Ajoute une mesure dans la catégorie au chemin donné. Type et valeur sont validés. |
| **addcategory** | `addcategory <path_parent> <nom> [id]` | Ajoute une sous-catégorie sous le chemin parent. |
| **set** | `set id <id> <valeur>` | Définit la valeur d'une mesure (par id). La valeur doit correspondre au dataType. |
| **read** | `read id <id>` | Affiche une mesure et sa valeur (chemin, id, nom, type, valeur). |
| **tree** | `tree` | Affiche l'état actuel de l'arbre (catégories et mesures, format texte indenté). |
| **export** | `export <fichier>` | Exporte l'arbre dans un fichier : `.txt` (texte) ou `.dot` (Graphviz). |
| **help** | `help` | Affiche l'aide des commandes. |
| **quit** | `quit` / `exit` / `q` | Quitte l'application. |

### Exemples rapides

```
> name setpoint
> type Float
> id 6287015995768832
> add root/PAC-1/analogic-values MaMesure Float 22.5
> addcategory root/PAC-1 MaSousCat
> set id 6287015995768832 21.0
> read id 6287015995768832
> tree
> export arbre.txt
> export arbre.dot
> help
> quit
```

---

## 3. Export en .dot et lecture du résultat (Graphviz)

### Exporter l'arbre en fichier .dot

Dans l'application, après avoir chargé l'arbre (et éventuellement ajouté des mesures ou catégories) :

```
> export arbre.dot
```

Le fichier `arbre.dot` est créé dans le répertoire courant (souvent la racine du module `java-recruitment-test`). Il contient une description du graphe au format **DOT** (Graphviz).

### Installer Graphviz

Pour générer une image à partir du fichier `.dot`, installez **Graphviz** :

- **Windows** (winget) :  
  `winget install Graphviz.Graphviz`

- **Windows** (Chocolatey) :  
  `choco install graphviz`

- **macOS** (Homebrew) :  
  `brew install graphviz`

- **Linux** (Debian/Ubuntu) :  
  `sudo apt install graphviz`

Vérifier l'installation : `dot -V`

### Générer une image à partir du .dot

En ligne de commande, dans le répertoire où se trouve `arbre.dot` :

**Générer un SVG (recommandé, vectoriel) :**

```bash
dot -Tsvg arbre.dot -o arbre.svg
```

Ou en redirigeant la sortie :

```bash
dot -Tsvg arbre.dot > arbre.svg
```

**Autres formats possibles :**

```bash
dot -Tpng arbre.dot -o arbre.png
dot -Tpdf arbre.dot -o arbre.pdf
```

Ouvrez ensuite `arbre.svg` (ou `arbre.png`, `arbre.pdf`) dans un navigateur ou un logiciel de visualisation pour voir la représentation graphique de l'arbre (catégories en bleu, mesures en jaune, avec id, type et valeur).

---

## 4. Résumé des étapes pour l’export graphique

1. Lancer l’application : `mvn exec:java "-Dexec.mainClass=com.scorpio.Plc"`
2. Dans l’invite : `export arbre.dot`
3. Installer Graphviz si besoin (voir ci-dessus)
4. Dans un terminal : `dot -Tsvg arbre.dot -o arbre.svg`
5. Ouvrir `arbre.svg` pour voir l’arbre.
