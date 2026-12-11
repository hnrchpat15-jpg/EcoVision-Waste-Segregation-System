# EcoVision: A Waste Segregation Learning System for Students

![Java](https://img.shields.io/badge/Java-17%2B%20%2F%20OpenJDK%2025-15803D)
![GUI](https://img.shields.io/badge/GUI-Java%20Swing%20(Offline)-0F766E)
![Dependencies](https://img.shields.io/badge/External%20Dependencies-None-16A34A)
![SDG](https://img.shields.io/badge/UN%20SDG-12%20%26%204-B45309)

**Course:** CIT10333P — Data Structures and Algorithms  
**Institution:** University of Negros Occidental – Recoletos, Inc. (College of Information Technology)  
**Instructor:** Mr. Maxil S. Urocay, MSCS candidate  
**Group Members:** Pateño, Heinrich Owen V. & Pahilanag, Sophie Elisha J.  
**Degree Program:** Bachelor of Science in Entertainment and Multimedia Computing (BS EMC)  
**SDG Alignment:** UN SDG 12 (Targets 12.5, 12.8, and introductory 12.4) & UN SDG 4 (Target 4.7)

---

## 1. Project Description

**EcoVision** is an offline, self-contained Java Swing desktop educational application designed to help secondary and college students master waste segregation under the adviser-approved taxonomy:

- **Biodegradable Waste** *(Primary Classification)*
- **Non-Biodegradable Waste** *(Primary Classification)*
  - **Recyclable Waste** *(Subcategory)*
  - **Residual Waste** *(Subcategory)*
- **Hazardous Waste** *(Primary Classification)*

The application features a modern green-themed Swing interface (`GradientPanel`, `RoundedCard`, custom vector `EcoIcon` components, progress bars, category-colored badges, and live clickable Trie suggestion chips) backed by **10 custom Prelim, Midterm, and Final Term Data Structures and Algorithms** built from scratch with zero external dependencies.

![System Architecture](assets/fig1_system_architecture.png)

---

## 2. Implemented Data Structures & Algorithms

| Data Structure / Algorithm | Category | Complexity | Role in EcoVision (`src/EcoVision.java`) |
| :--- | :--- | :---: | :--- |
| **Fixed Array (`Lesson[4]`)** | Linear (Prelim) | `O(1)` access | Stores 4 hierarchical lessons with clamped `[0..3]` navigation |
| **`CustomDynamicArray<T>`** | Linear (Prelim) | `O(1)` amortized | Immutable master banks with `2×` capacity doubling (`4 → 8 → 16 → 32`) |
| **`CustomQueue<T>`** | Linear (Prelim) | `O(1)` enq/deq | Circular FIFO queue powering Quiz & Waste-Sorting sessions |
| **Validation & `String.equals()`** | Control / String | `O(m)` | Null-selection guard, exact answer verification & corrective feedback |
| **`CustomHashTable<K, V>`** | Hashing (Midterm) | `O(1)` avg | Separate chaining with `0.75` rehashing for instant Waste Glossary lookup |
| **`CategoryTree` (`CategoryNode`)** | Tree (Midterm) | `O(N)` time, `O(h)` stack | 37-node n-ary taxonomy tree with bounded pre-order recursion & filters |
| **`ConceptGraph` (BFS & DFS)** | Graph (Midterm) | `O(V + E)` | Adjacency-list concept graph supporting BFS (shortest hops) & DFS |
| **Linear & Binary Search** | Searching (Final) | `O(n)` vs. `O(log n)` | Exact Waste Glossary search & empirical scaling comparison |
| **Stable Merge Sort** | Sorting (Final) | `O(n log n)` | Glossary sorting by `Name (A-Z)`, `Name (Z-A)`, and `Hierarchy Path` |
| **`WastePrefixTrie`** | Trie (Final) | `O(k + m)` | 26-branch prefix tree powering live autocomplete chips (with empty-key guard) |

---

## 3. Repository Structure

```text
EcoVision/
├── .gitignore                        # Excludes compiled .class files and IDE metadata
├── README.md                         # Project description, DSA summary, build & run guide
├── INSTALL_AND_USER_GUIDE.md         # Clean-copy installation & module-by-module user guide
├── REQUIREMENTS_TRACEABILITY.md      # Objectives -> Requirements -> DSAs -> Test evidence
├── CORRECTION_LOG.md                 # Proposal, Prelim, Midterm & Final revision history
├── src/
│   └── EcoVision.java                # Complete finalized Java Swing + custom DSA source code
├── docs/
│   ├── test_results.csv              # Automated verification results (25/25 PASS)
│   └── benchmark_results.csv         # OpenJDK 25.0.2 JVM benchmark timings (n = 100..50,000)
└── assets/                           # Architecture, UML, GUI renders & empirical benchmark charts
```

---

## 4. Required Dependencies & Configuration

- **Java Development Kit (JDK):** Java 17 or newer *(compiled and verified on OpenJDK 25.0.2, 64-Bit Server VM)*
- **External Libraries / Dependencies:** **None** — uses only standard Java SE packages (`javax.swing.*`, `java.awt.*`)
- **Internet / Database / Credentials:** **None** — runs 100% offline with zero external APIs, passwords, or environment secrets
- **Supported Platforms:** Windows 10/11, macOS, or Linux with a desktop GUI environment

---

## 5. How to Build and Run

### Option A: Command Line (Windows PowerShell / CMD)
```powershell
git clone https://github.com/hnrchpat15-jpg/EcoVision-Waste-Segregation-System.git
cd EcoVision-Waste-Segregation-System\src
javac -encoding UTF-8 EcoVision.java
java EcoVision
```

### Option B: Command Line (macOS / Linux)
```bash
git clone https://github.com/hnrchpat15-jpg/EcoVision-Waste-Segregation-System.git
cd EcoVision-Waste-Segregation-System/src
javac -encoding UTF-8 EcoVision.java
java EcoVision
```

### Option C: IntelliJ IDEA / Eclipse / VS Code
1. Clone or open the repository folder in your Java IDE.
2. Mark `src/` as the **Sources Root** and select **JDK 17+**.
3. Open `src/EcoVision.java` and run `public static void main(String[] args)`.

---

## 6. Verification & Empirical Performance Summary

- **Automated Verification:** **25 / 25** unit, functional, boundary, integration, and regression tests passed (`docs/test_results.csv`), including regression verification (`IR-07`) confirming symbol-only queries (`"!!!"`) safely return `0` matches.
- **Empirical JVM Benchmarks (`OpenJDK 25.0.2`, `n = 100` to `50,000`, `docs/benchmark_results.csv`):**
  - At `n = 50,000`, **Binary Search** (`0.417 µs`) ran **~5,724× faster** and **`CustomHashTable`** (`0.038 µs`) ran **~63,270× faster** than **Linear Search** (`2,385.3 µs`).
  - **`WastePrefixTrie`** maintained `0.602 µs` prefix lookup independent of catalog size, and **Merge Sort** scaled predictably in `O(n log n)` (`161.289 ms`).

![Lookup Benchmark Chart](assets/fig10_lookup_benchmark_chart.png)

---

## 7. Quick Feature Walkthrough for Evaluation

1. **Learning Modules (4):** Click `Next Lesson →` and `← Previous Lesson` to verify clamped index bounds.
2. **Multiple-Choice Quiz & Waste-Sorting Activity:** Submit with no selection to verify the blank-input guard; answer correctly and incorrectly to see immediate corrective explanations, score tracking, and `Try Again` queue restoration.
3. **Category Tree Browser:** Filter all 37 nodes across `All Categories`, `Biodegradable`, `Non-Biodegradable`, `Recyclable`, `Residual`, and `Hazardous`.
4. **Related-Concept Explorer:** Select `"Plastic Bottle"` and compare **Run BFS** vs. **Run DFS**.
5. **Waste Glossary:** Type `"pl"` for live Trie suggestion chips, `"!!!"` for safe zero-match handling, `"Fluorescent lamp"` for **Binary Search** vs. **Hash Lookup**, and switch the **Sort** dropdown for stable **Merge Sort**.
