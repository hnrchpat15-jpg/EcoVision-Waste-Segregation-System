# EcoVision — Requirements Traceability Matrix (RTM)

| Obj. | Req. ID | Requirement Description | GUI Component (`EcoVision.java`) | Data Structure / Algorithm | Verification Test ID | Status |
| :---: | :---: | :--- | :--- | :--- | :--- | :---: |
| 1, 4 | RQ-01 | Display 4 hierarchical waste lessons with approved taxonomy & SDG 12 notes | `createLessonPanel()` / `updateLesson()` | `Lesson[4]` array + bounded index | TC-03, TC-04 | PASS |
| 2, 3 | RQ-02 | Navigate all 8 features cleanly and confirm before exit | `createWelcomePanel()`, `createMenuPanel()`, `confirmExit()` | `CardLayout` & event listeners | TC-01, TC-02 | PASS |
| 4 | RQ-03 | Store master collections of quiz questions & waste items | `loadCuratedData()` | `CustomDynamicArray<T>` (2× resize) | TC-05, TC-10 | PASS |
| 4 | RQ-04 | Present quiz questions & waste-sorting items in strict FIFO order | `createQuizPanel()`, `createSortingPanel()` | `CustomQueue<T>` (circular array) | TC-05, TC-09, TC-11 | PASS |
| 6 | RQ-05 | Prevent blank submission and deliver immediate corrective feedback | `handleQuizSubmit()`, `handleSortingChoice()` | Null-selection guard + `String.equals()` | TC-06, TC-07 | PASS |
| 7 | RQ-06 | Compute live/final scores and restore activities via Try Again | `resetQuizSession()`, `resetSortingSession()` | `O(1)` score counters + queue reload | TC-07, TC-08 | PASS |
| 5 | RQ-07 | Perform `O(1)` average keyed lookup of waste items | `runGlossaryHashLookup()` | `CustomHashTable<String, WasteItem>` (rehash > 0.75) | TC-12, TC-13 | PASS |
| 5 | RQ-08 | Browse 37-node hierarchical taxonomy with branch filters | `createTreePanel()`, `renderTreeFilter()` | `CategoryTree` (bounded pre-order recursion) | TC-14, IR-02 | PASS |
| 5 | RQ-09 | Traverse related waste-management concepts | `createGraphPanel()`, `runGraphTraversal()` | `ConceptGraph` (adjacency list + BFS/DFS) | TC-15 | PASS |
| 5, 8 | RQ-10 | Sort glossary stably and run `O(log n)` exact search | `refreshGlossaryTable()`, `runGlossaryBinarySearch()` | `SortSearchUtils.mergeSort` & `binarySearchByName` | TC-16, TC-17, IR-03 | PASS |
| 5, 8 | RQ-11 | Provide live autocomplete chips and guard symbol-only queries | `createGlossaryPanel()`, `suggestionChipPanel` | `WastePrefixTrie.autocomplete()` | TC-18, IR-04, IR-07 | PASS |
| 8–10 | RQ-12 | Verify empirical asymptotic scaling & SDG 12 alignment | `docs/benchmark_results.csv` & Paper Ch. 5–6 | OpenJDK 25.0.2 `System.nanoTime()` harness | Tables 7–8 | PASS |
