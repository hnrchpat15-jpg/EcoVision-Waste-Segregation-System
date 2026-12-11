# EcoVision — Installation Guide and User Guide

**Application:** EcoVision: A Waste Segregation Learning System for Students  
**Course:** CIT10333P — Data Structures and Algorithms  
**Proponents:** Pateño, Heinrich Owen V. & Pahilanag, Sophie Elisha J.

---

## Part 1: Installation & Setup Guide

### 1. System Prerequisites
- Desktop or laptop computer running Windows 10/11, macOS, or Linux.
- **Java Development Kit (JDK) 17 or higher** (verified on OpenJDK 25.0.2).
- Verify your installation in a terminal:
  ```powershell
  java -version
  javac -version
  ```

### 2. Clean-Copy Setup (No Personal Paths or External Libraries)
1. Extract or copy the `EcoVision_Submission` folder anywhere on the target computer.
2. Open a terminal inside `EcoVision_Submission/src`.
3. Compile with UTF-8 encoding (preserves arrows and bullet symbols in UI labels):
   ```powershell
   javac -encoding UTF-8 EcoVision.java
   ```
4. Launch the application:
   ```powershell
   java EcoVision
   ```

---

## Part 2: Step-by-Step User Guide

1. **Welcome Screen:** Click **Launch EcoVision →** to open the Learning Hub, or **Exit Application** to close safely after confirmation.
2. **Learning Hub (Main Menu):** Click any of the 8 color-coded cards to open a module.
3. **Learning Modules:** Read the four hierarchical waste lessons (*Biodegradable*, *Non-Biodegradable: Recyclable*, *Non-Biodegradable: Residual*, *Hazardous*). Use **← Previous Lesson** and **Next Lesson →** to move safely within bounds, or **Main Menu** to return.
4. **Multiple-Choice Quiz:** Select one waste classification card per question and click **Submit Answer ✓**. Submitting without a selection displays a reminder without advancing the queue. After completing all items, choose **Yes** to **Try Again** or **No** to return to the Learning Hub.
5. **Waste-Sorting Activity:** Read the displayed item and click one of the four color-coded bin buttons. Immediate feedback confirms correctness and explains the proper category.
6. **Category Tree Browser:** Click the top filter pills (`All Categories (37)`, `Biodegradable`, `Non-Biodegradable`, `Recyclable`, `Residual`, `Hazardous`) to view the recursive taxonomy tree.
7. **Related-Concept Explorer:** Choose a starting concept from the dropdown and click **Run BFS** or **Run DFS** to view direct neighbors and the full reachable concept path.
8. **Waste Glossary:**
   - Type into **Search / Prefix** to see live **Prefix Tree (Trie)** suggestion chips and filtered rows.
   - Click a suggestion chip to autofill the search field.
   - Click **Binary Search** or **Hash Lookup** for exact-match lookup dialogs.
   - Change the **Sort** dropdown (`Name (A-Z)`, `Name (Z-A)`, `Hierarchy Path (A-Z)`) to reorder the table via stable **Merge Sort**.
9. **User Guide & Safe Exit:** Open **User Guide** anytime for quick instructions, or click **Exit Application** (or the window close button) and confirm **Yes** to exit cleanly.
