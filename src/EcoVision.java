import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Comparator;

public class EcoVision extends JFrame {

    // Modern Eco Palette
    private static final Color BG_CANVAS = new Color(238, 247, 241);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color FOREST_DARK = new Color(27, 94, 32);
    private static final Color PRIMARY_GREEN = new Color(46, 125, 50);
    private static final Color PRIMARY_HOVER = new Color(56, 142, 60);
    private static final Color SOFT_MINT = new Color(220, 242, 226);
    private static final Color BORDER_SUBTLE = new Color(205, 224, 211);
    private static final Color TEXT_DARK = new Color(33, 43, 36);
    private static final Color TEXT_MUTED = new Color(92, 110, 98);
    private static final Color ACCENT_GOLD = new Color(245, 158, 11);

    // Category Badge Colors
    private static final Color BIO_BG = new Color(220, 245, 226);
    private static final Color BIO_FG = new Color(27, 94, 32);
    private static final Color REC_BG = new Color(224, 242, 254);
    private static final Color REC_FG = new Color(3, 105, 161);
    private static final Color RES_BG = new Color(254, 243, 199);
    private static final Color RES_FG = new Color(180, 83, 9);
    private static final Color HAZ_BG = new Color(254, 226, 226);
    private static final Color HAZ_FG = new Color(185, 28, 28);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    // Core data collections & custom DSAs
    private final Lesson[] lessons = new Lesson[4];
    private int lessonIndex = 0;

    private final CustomDynamicArray<Question> masterQuestions = new CustomDynamicArray<>();
    private CustomQueue<Question> quizQueue = new CustomQueue<>();
    private int quizCorrect = 0;
    private int quizIncorrect = 0;

    private final CustomDynamicArray<WasteItem> masterItems = new CustomDynamicArray<>();
    private CustomQueue<WasteItem> sortingQueue = new CustomQueue<>();
    private int sortingScore = 0;
    private int sortingTotal = 0;

    private final CustomHashTable<String, WasteItem> itemHashTable = new CustomHashTable<>();
    private final WastePrefixTrie prefixTrie = new WastePrefixTrie();
    private final CategoryTree categoryTree = new CategoryTree();
    private final ConceptGraph conceptGraph = new ConceptGraph();

    // Lesson UI
    private final JLabel lessonTitle = new JLabel("", SwingConstants.LEFT);
    private final JLabel lessonBadgeLabel = new JLabel("", SwingConstants.CENTER);
    private final JTextArea lessonText = new JTextArea();
    private final JLabel lessonCount = new JLabel("", SwingConstants.CENTER);
    private final JProgressBar lessonProgressBar = new JProgressBar(1, 4);

    // Quiz UI
    private final JLabel quizHeaderLabel = new JLabel("", SwingConstants.LEFT);
    private final JLabel quizScorePill = new JLabel("", SwingConstants.CENTER);
    private final JProgressBar quizProgressBar = new JProgressBar(0, 30);
    private final JLabel quizQuestionLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel quizChoicesPanel = new JPanel();
    private final ButtonGroup quizButtonGroup = new ButtonGroup();
    private Question currentQuizQuestion;

    // Sorting UI
    private final JLabel sortingHeaderLabel = new JLabel("", SwingConstants.LEFT);
    private final JLabel sortingScorePill = new JLabel("", SwingConstants.CENTER);
    private final JProgressBar sortingProgressBar = new JProgressBar(0, 31);
    private final JLabel sortingItemLabel = new JLabel("", SwingConstants.CENTER);
    private WasteItem currentSortingItem;

    // Tree UI
    private final JTextArea treeOutputArea = new JTextArea();
    private final JLabel treeStatsLabel = new JLabel("", SwingConstants.LEFT);

    // Graph UI
    private final JComboBox<String> graphConceptCombo = new JComboBox<>();
    private final JTextArea graphOutputArea = new JTextArea();

    // Glossary UI
    private final JTextField glossarySearchField = new JTextField(18);
    private final JComboBox<String> glossarySortCombo = new JComboBox<>(new String[]{
            "Name (A-Z)",
            "Name (Z-A)",
            "Hierarchy Path (A-Z)"
    });
    private final JLabel glossaryStatusLabel = new JLabel("", SwingConstants.LEFT);
    private final JPanel suggestionChipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
    private final DefaultTableModel glossaryTableModel = new DefaultTableModel(
            new Object[]{"Waste Item", "Hierarchy Path", "Explanation"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public EcoVision() {
        setTitle("EcoVision — Waste Segregation Learning System");
        setSize(980, 660);
        setMinimumSize(new Dimension(880, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });

        loadCuratedData();

        cards.add(createWelcomePanel(), "WELCOME");
        cards.add(createMenuPanel(), "MENU");
        cards.add(createLessonPanel(), "LESSONS");
        cards.add(createQuizPanel(), "QUIZ");
        cards.add(createSortingPanel(), "SORTING");
        cards.add(createTreePanel(), "TREE");
        cards.add(createGraphPanel(), "GRAPH");
        cards.add(createGlossaryPanel(), "GLOSSARY");
        cards.add(createGuidePanel(), "GUIDE");

        add(cards);
        cardLayout.show(cards, "WELCOME");
    }

    private void loadCuratedData() {
        lessons[0] = new Lesson(
                "Biodegradable Waste",
                "Primary Classification: Biodegradable",
                "Biodegradable waste consists of organic materials that naturally decompose through microorganisms.\n\n" +
                        "Hierarchy Position:\n" +
                        "• Primary Classification: Biodegradable Waste\n\n" +
                        "Why It Matters:\n" +
                        "• Diverts organic waste from overcrowded landfills\n" +
                        "• Produces nutrient-rich compost for gardens and farms\n" +
                        "• Prevents methane buildup when composted properly\n\n" +
                        "Common Examples:\n" +
                        "• Banana peel, dry leaves, eggshells, fruit peels, vegetable scraps, coffee grounds, wilted flowers, food scraps\n\n" +
                        "SDG 12 Target 12.5: Separating organic waste reduces landfill volume and supports composting."
        );

        lessons[1] = new Lesson(
                "Non-Biodegradable: Recyclable Waste",
                "Primary: Non-Biodegradable > Recyclable",
                "Recyclable waste includes clean, uncontaminated materials that can be collected, processed, and remanufactured into new products.\n\n" +
                        "Hierarchy Position:\n" +
                        "• Primary: Non-Biodegradable  →  Subcategory: Recyclable\n\n" +
                        "Why It Matters:\n" +
                        "• Conserves virgin raw materials and energy\n" +
                        "• Keeps reusable plastics, metals, paper, and glass in circulation\n\n" +
                        "Common Examples:\n" +
                        "• Plastic bottle, newspaper, cardboard box, clean glass jar, aluminum can, paper bag, empty cereal box\n\n" +
                        "Golden Rule: Keep recyclables clean, empty, and dry so they do not contaminate recycling batches."
        );

        lessons[2] = new Lesson(
                "Non-Biodegradable: Residual Waste",
                "Primary: Non-Biodegradable > Residual",
                "Residual waste refers to non-biodegradable materials that do not easily decompose and cannot be accepted in standard recycling.\n\n" +
                        "Hierarchy Position:\n" +
                        "• Primary: Non-Biodegradable  →  Subcategory: Residual\n\n" +
                        "Why It Matters:\n" +
                        "• Prevents soiled or multi-layer packaging from ruining clean recyclables\n" +
                        "• Ensures safe containment of non-recoverable items\n\n" +
                        "Common Examples:\n" +
                        "• Used tissue paper, sachet, candy wrapper, used face mask, dirty plastic packaging, styrofoam, plastic straw, bubble wrap, used disposable diaper, chewing gum"
        );

        lessons[3] = new Lesson(
                "Hazardous Waste",
                "Primary Classification: Hazardous",
                "Hazardous waste consists of materials that pose toxicity, chemical, fire, or environmental contamination risks.\n\n" +
                        "Hierarchy Position:\n" +
                        "• Primary Classification: Hazardous Waste\n\n" +
                        "Why It Matters:\n" +
                        "• Prevents heavy metals and toxic chemicals from leaching into soil and groundwater\n" +
                        "• Protects waste collectors and students from chemical or mercury exposure\n\n" +
                        "Common Examples:\n" +
                        "• Used battery, expired medicine, fluorescent lamp, aerosol can, chemical container, mercury thermometer"
        );

        String[][] itemsData = {
                {"Banana peel", "Biodegradable", "Biodegradable", "Organic fruit peel that decomposes naturally into compost."},
                {"Dry leaves", "Biodegradable", "Biodegradable", "Plant matter suitable for composting and soil enrichment."},
                {"Eggshells", "Biodegradable", "Biodegradable", "Natural organic shells that break down in compost."},
                {"Fruit peels", "Biodegradable", "Biodegradable", "Organic peels that decompose via microorganisms."},
                {"Vegetable scraps", "Biodegradable", "Biodegradable", "Kitchen plant trimmings suitable for biodegradable bins."},
                {"Coffee grounds", "Biodegradable", "Biodegradable", "Organic grounds that enrich compost piles."},
                {"Wilted flowers", "Biodegradable", "Biodegradable", "Natural plant waste that decomposes organically."},
                {"Food scraps", "Biodegradable", "Biodegradable", "Leftover organic food waste belonging in biodegradable bins."},

                {"Plastic bottle", "Non-Biodegradable", "Non-Biodegradable > Recyclable", "Clean PET bottles can be processed into new plastic products."},
                {"Newspaper", "Non-Biodegradable", "Non-Biodegradable > Recyclable", "Clean dry paper fibers can be pulped and recycled."},
                {"Cardboard box", "Non-Biodegradable", "Non-Biodegradable > Recyclable", "Flattened clean cardboard is widely recyclable."},
                {"Clean glass jar", "Non-Biodegradable", "Non-Biodegradable > Recyclable", "Intact rinsed glass jars can be safely recovered for recycling."},
                {"Aluminum can", "Non-Biodegradable", "Non-Biodegradable > Recyclable", "Aluminum cans are highly recyclable and save manufacturing energy."},
                {"Paper bag", "Non-Biodegradable", "Non-Biodegradable > Recyclable", "Clean paper bags can be recycled with paper waste."},
                {"Empty cereal box", "Non-Biodegradable", "Non-Biodegradable > Recyclable", "Clean paperboard boxes can be recycled once flattened."},

                {"Used tissue paper", "Non-Biodegradable", "Non-Biodegradable > Residual", "Soiled tissues are not recyclable and belong in residual waste."},
                {"Sachet", "Non-Biodegradable", "Non-Biodegradable > Residual", "Multi-layer sachets are difficult to recycle and go to residual."},
                {"Candy wrapper", "Non-Biodegradable", "Non-Biodegradable > Residual", "Multi-layer foil-plastic wrappers cannot be easily recycled."},
                {"Used face mask", "Non-Biodegradable", "Non-Biodegradable > Residual", "Used disposable masks belong in residual waste."},
                {"Dirty plastic packaging", "Non-Biodegradable", "Non-Biodegradable > Residual", "Food-contaminated plastics spoil recycling batches and belong in residual."},
                {"Styrofoam", "Non-Biodegradable", "Non-Biodegradable > Residual", "Expanded polystyrene is placed in residual waste."},
                {"Plastic straw", "Non-Biodegradable", "Non-Biodegradable > Residual", "Small lightweight plastics are routed to residual waste."},
                {"Bubble wrap", "Non-Biodegradable", "Non-Biodegradable > Residual", "Thin film plastics usually belong in residual bins unless collected separately."},
                {"Used disposable diaper", "Non-Biodegradable", "Non-Biodegradable > Residual", "Sanitary items such as used diapers go to residual waste."},
                {"Chewing gum", "Non-Biodegradable", "Non-Biodegradable > Residual", "Synthetic gum base does not biodegrade and belongs in residual."},

                {"Used battery", "Hazardous", "Hazardous", "Batteries contain heavy metals and toxic chemicals requiring special handling."},
                {"Expired medicine", "Hazardous", "Hazardous", "Expired pharmaceuticals should not be mixed with ordinary trash."},
                {"Fluorescent lamp", "Hazardous", "Hazardous", "Fluorescent tubes contain mercury vapor and require safe hazardous disposal."},
                {"Aerosol can", "Hazardous", "Hazardous", "Pressurized chemical canisters pose explosion and toxicity hazards."},
                {"Chemical container", "Hazardous", "Hazardous", "Residual toxic chemicals require special hazardous collection."},
                {"Mercury thermometer", "Hazardous", "Hazardous", "Contains toxic mercury and must be handled as hazardous waste."}
        };

        String[] choices = {"Biodegradable", "Recyclable", "Residual", "Hazardous"};

        for (String[] row : itemsData) {
            String name = row[0];
            String primary = row[1];
            String path = row[2];
            String explanation = row[3];

            WasteItem item = new WasteItem(name, primary, path, explanation);
            masterItems.add(item);
            itemHashTable.put(normalizeKey(name), item);
            prefixTrie.insert(name);

            String expectedQuizAnswer;
            if ("Biodegradable".equals(primary)) {
                expectedQuizAnswer = "Biodegradable";
            } else if ("Hazardous".equals(primary)) {
                expectedQuizAnswer = "Hazardous";
            } else if (path.endsWith("Recyclable")) {
                expectedQuizAnswer = "Recyclable";
            } else {
                expectedQuizAnswer = "Residual";
            }

            masterQuestions.add(new Question(
                    "Where should " + formatQuestionArticle(name) + " be placed?",
                    choices,
                    expectedQuizAnswer,
                    explanation
            ));
        }

        categoryTree.buildDefault37NodeTree(masterItems);
        conceptGraph.buildDefaultGraph();

        graphConceptCombo.removeAllItems();
        CustomDynamicArray<String> vertices = conceptGraph.getVertices();
        for (int i = 0; i < vertices.size(); i++) {
            graphConceptCombo.addItem(vertices.get(i));
        }

        resetQuizSession();
        resetSortingSession();
        refreshGlossaryTable();
    }

    private String formatQuestionArticle(String name) {
        String lower = name.toLowerCase();
        if (lower.startsWith("used ") || lower.startsWith("dirty ") || lower.endsWith("s")) {
            return lower;
        }
        char first = lower.charAt(0);
        if (first == 'a' || first == 'e' || first == 'i' || first == 'o' || first == 'u') {
            return "an " + lower;
        }
        return "a " + lower;
    }

    private String normalizeKey(String raw) {
        if (raw == null) return "";
        return raw.trim().toLowerCase().replaceAll("\\s+", " ");
    }

    // ==================== 1. WELCOME SCREEN ====================

    private JPanel createWelcomePanel() {
        GradientPanel panel = new GradientPanel(new Color(224, 245, 231), new Color(243, 250, 246));
        panel.setLayout(new GridBagLayout());

        RoundedCard box = new RoundedCard(24, CARD_WHITE, BORDER_SUBTLE);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(BorderFactory.createEmptyBorder(38, 56, 38, 56));

        JLabel iconLabel = new JLabel(new EcoIcon(EcoIcon.Type.LEAF, 54, PRIMARY_GREEN));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel badge = createPillLabel("UN SDG 12 & SDG 4 EDUCATIONAL SYSTEM", SOFT_MINT, FOREST_DARK);
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("ECOVISION", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 46));
        title.setForeground(FOREST_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("A Waste Segregation Learning System for Students", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        subtitle.setForeground(TEXT_DARK);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
                "<html><center>" +
                        "Master proper waste classification through structured modules,<br>" +
                        "interactive quizzes, live sorting drills, taxonomy trees, and a smart glossary." +
                        "</center></html>",
                SwingConstants.CENTER
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        description.setForeground(TEXT_MUTED);
        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton start = createStyledButton("Launch EcoVision  →", PRIMARY_GREEN, PRIMARY_HOVER, Color.WHITE, 300, 48);
        JButton exit = createOutlineButton("Exit Application", 300, 44);

        start.addActionListener(e -> cardLayout.show(cards, "MENU"));
        exit.addActionListener(e -> confirmExit());

        box.add(iconLabel);
        box.add(Box.createVerticalStrut(10));
        box.add(badge);
        box.add(Box.createVerticalStrut(10));
        box.add(title);
        box.add(Box.createVerticalStrut(4));
        box.add(subtitle);
        box.add(Box.createVerticalStrut(12));
        box.add(description);
        box.add(Box.createVerticalStrut(28));
        box.add(start);
        box.add(Box.createVerticalStrut(10));
        box.add(exit);

        panel.add(box);
        return panel;
    }

    // ==================== 2. MAIN MENU (8 INTERACTIVE FEATURE CARDS) ====================

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 42, 24, 42));

        // Top Banner
        RoundedCard headerBanner = new RoundedCard(18, FOREST_DARK, FOREST_DARK);
        headerBanner.setLayout(new BorderLayout(14, 4));
        headerBanner.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("ECOVISION — LEARNING HUB");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Choose a learning module, interactive assessment, or DSA explorer below:");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(205, 238, 214));

        titleStack.add(title);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(subtitle);

        JLabel headerIcon = new JLabel(new EcoIcon(EcoIcon.Type.RECYCLE, 42, new Color(165, 235, 182)));
        headerBanner.add(titleStack, BorderLayout.CENTER);
        headerBanner.add(headerIcon, BorderLayout.EAST);

        // 4x2 Feature Card Grid
        JPanel grid = new JPanel(new GridLayout(4, 2, 16, 14));
        grid.setOpaque(false);

        grid.add(createMenuCard(
                "Learning Modules",
                "4 hierarchical lessons on Biodegradable, Recyclable, Residual & Hazardous waste",
                EcoIcon.Type.LEAF,
                PRIMARY_GREEN,
                () -> {
                    lessonIndex = 0;
                    updateLesson();
                    cardLayout.show(cards, "LESSONS");
                }
        ));

        grid.add(createMenuCard(
                "Multiple-Choice Quiz (30 Items)",
                "FIFO queue-driven classification test with instant corrective explanations",
                EcoIcon.Type.QUIZ,
                new Color(3, 105, 161),
                () -> {
                    resetQuizSession();
                    renderCurrentQuizQuestion();
                    cardLayout.show(cards, "QUIZ");
                }
        ));

        grid.add(createMenuCard(
                "Waste-Sorting Activity (31 Items)",
                "Hands-on bin sorting drill across the adviser-approved hierarchy",
                EcoIcon.Type.RECYCLE,
                new Color(21, 128, 61),
                () -> {
                    resetSortingSession();
                    renderCurrentSortingItem();
                    cardLayout.show(cards, "SORTING");
                }
        ));

        grid.add(createMenuCard(
                "Category Tree Browser",
                "Explore all 37 taxonomy nodes via bounded pre-order recursion",
                EcoIcon.Type.TREE,
                new Color(124, 58, 237),
                () -> {
                    renderTreeFilter("ALL");
                    cardLayout.show(cards, "TREE");
                }
        ));

        grid.add(createMenuCard(
                "Related-Concept Explorer",
                "Traverse connected waste-management concepts using BFS & DFS graphs",
                EcoIcon.Type.GRAPH,
                new Color(180, 83, 9),
                () -> {
                    runGraphTraversal("BFS");
                    cardLayout.show(cards, "GRAPH");
                }
        ));

        grid.add(createMenuCard(
                "Waste Glossary (Search & Sort)",
                "Merge Sort, Binary Search, Hash Table lookup & live Prefix Trie autocomplete",
                EcoIcon.Type.SEARCH,
                new Color(15, 118, 110),
                () -> {
                    refreshGlossaryTable();
                    cardLayout.show(cards, "GLOSSARY");
                }
        ));

        grid.add(createMenuCard(
                "User Guide",
                "Step-by-step instructions and tips for using EcoVision effectively",
                EcoIcon.Type.GUIDE,
                new Color(71, 85, 105),
                () -> cardLayout.show(cards, "GUIDE")
        ));

        grid.add(createMenuCard(
                "Exit Application",
                "Safely close the EcoVision desktop learning environment",
                EcoIcon.Type.EXIT,
                new Color(185, 28, 28),
                this::confirmExit
        ));

        panel.add(headerBanner, BorderLayout.NORTH);
        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMenuCard(String title, String desc, EcoIcon.Type iconType, Color accent, Runnable onClick) {
        RoundedCard card = new RoundedCard(16, CARD_WHITE, BORDER_SUBTLE);
        card.setLayout(new BorderLayout(14, 4));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setPreferredSize(new Dimension(48, 48));
        iconWrap.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 26));
        iconWrap.add(new JLabel(new EcoIcon(iconType, 26, accent)));

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLbl.setForeground(TEXT_DARK);

        JLabel descLbl = new JLabel("<html>" + desc + "</html>");
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLbl.setForeground(TEXT_MUTED);

        textCol.add(titleLbl);
        textCol.add(Box.createVerticalStrut(3));
        textCol.add(descLbl);

        JLabel arrow = new JLabel("›");
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 24));
        arrow.setForeground(accent);

        card.add(iconWrap, BorderLayout.WEST);
        card.add(textCol, BorderLayout.CENTER);
        card.add(arrow, BorderLayout.EAST);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setCardColors(new Color(247, 253, 249), accent);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setCardColors(CARD_WHITE, BORDER_SUBTLE);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }
        });

        return card;
    }

    // ==================== 3. LEARNING MODULES ====================

    private JPanel createLessonPanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(22, 42, 22, 42));
        panel.setBackground(BG_CANVAS);

        JPanel topBar = new JPanel(new BorderLayout(10, 6));
        topBar.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout(12, 4));
        titleRow.setOpaque(false);

        lessonTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lessonTitle.setForeground(FOREST_DARK);

        lessonBadgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lessonBadgeLabel.setOpaque(true);
        lessonBadgeLabel.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));

        titleRow.add(lessonTitle, BorderLayout.WEST);
        titleRow.add(lessonBadgeLabel, BorderLayout.EAST);

        lessonProgressBar.setPreferredSize(new Dimension(200, 8));
        lessonProgressBar.setForeground(PRIMARY_GREEN);
        lessonProgressBar.setBackground(new Color(210, 232, 217));
        lessonProgressBar.setBorderPainted(false);

        topBar.add(titleRow, BorderLayout.NORTH);
        topBar.add(lessonProgressBar, BorderLayout.SOUTH);

        RoundedCard contentCard = new RoundedCard(18, CARD_WHITE, BORDER_SUBTLE);
        contentCard.setLayout(new BorderLayout());
        contentCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        lessonText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lessonText.setBackground(CARD_WHITE);
        lessonText.setForeground(TEXT_DARK);
        lessonText.setEditable(false);
        lessonText.setLineWrap(true);
        lessonText.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(lessonText);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        contentCard.add(scroll, BorderLayout.CENTER);

        lessonCount.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lessonCount.setForeground(TEXT_MUTED);

        JButton previous = createOutlineButton("← Previous Lesson", 170, 40);
        JButton next = createStyledButton("Next Lesson →", PRIMARY_GREEN, PRIMARY_HOVER, Color.WHITE, 170, 40);
        JButton menu = createOutlineButton("Main Menu", 140, 40);

        previous.addActionListener(e -> {
            if (lessonIndex > 0) lessonIndex--;
            updateLesson();
        });
        next.addActionListener(e -> {
            if (lessonIndex < lessons.length - 1) lessonIndex++;
            updateLesson();
        });
        menu.addActionListener(e -> cardLayout.show(cards, "MENU"));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        buttons.add(previous);
        buttons.add(next);
        buttons.add(menu);

        JPanel south = new JPanel(new BorderLayout(4, 8));
        south.setOpaque(false);
        south.add(lessonCount, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.SOUTH);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(contentCard, BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);

        updateLesson();
        return panel;
    }

    private void updateLesson() {
        Lesson current = lessons[lessonIndex];
        lessonTitle.setText(current.title);
        lessonBadgeLabel.setText(current.hierarchy);
        applyCategoryBadgeColors(lessonBadgeLabel, current.hierarchy);

        lessonText.setText(current.content);
        lessonText.setCaretPosition(0);
        lessonCount.setText("Module " + (lessonIndex + 1) + " of " + lessons.length);
        lessonProgressBar.setValue(lessonIndex + 1);
    }

    // ==================== 4. MULTIPLE-CHOICE QUIZ ====================

    private JPanel createQuizPanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 52, 22, 52));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        quizHeaderLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        quizHeaderLabel.setForeground(FOREST_DARK);

        quizScorePill.setFont(new Font("Segoe UI", Font.BOLD, 13));
        quizScorePill.setOpaque(true);
        quizScorePill.setBackground(SOFT_MINT);
        quizScorePill.setForeground(FOREST_DARK);
        quizScorePill.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));

        topRow.add(quizHeaderLabel, BorderLayout.WEST);
        topRow.add(quizScorePill, BorderLayout.EAST);

        quizProgressBar.setPreferredSize(new Dimension(200, 8));
        quizProgressBar.setForeground(PRIMARY_GREEN);
        quizProgressBar.setBackground(new Color(210, 232, 217));
        quizProgressBar.setBorderPainted(false);

        top.add(topRow, BorderLayout.NORTH);
        top.add(quizProgressBar, BorderLayout.SOUTH);

        RoundedCard card = new RoundedCard(20, CARD_WHITE, BORDER_SUBTLE);
        card.setLayout(new BorderLayout(16, 16));
        card.setBorder(BorderFactory.createEmptyBorder(28, 34, 28, 34));

        quizQuestionLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        quizQuestionLabel.setForeground(TEXT_DARK);

        quizChoicesPanel.setOpaque(false);
        quizChoicesPanel.setLayout(new GridLayout(2, 2, 14, 14));

        card.add(quizQuestionLabel, BorderLayout.NORTH);
        card.add(quizChoicesPanel, BorderLayout.CENTER);

        JButton submitButton = createStyledButton("Submit Answer  ✓", PRIMARY_GREEN, PRIMARY_HOVER, Color.WHITE, 220, 44);
        JButton menuButton = createOutlineButton("Main Menu", 140, 44);

        submitButton.addActionListener(e -> handleQuizSubmit());
        menuButton.addActionListener(e -> cardLayout.show(cards, "MENU"));

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        bottomBar.setOpaque(false);
        bottomBar.add(submitButton);
        bottomBar.add(menuButton);

        panel.add(top, BorderLayout.NORTH);
        panel.add(card, BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);

        return panel;
    }

    private void resetQuizSession() {
        quizQueue = new CustomQueue<>();
        for (int i = 0; i < masterQuestions.size(); i++) {
            quizQueue.offer(masterQuestions.get(i));
        }
        quizCorrect = 0;
        quizIncorrect = 0;
    }

    private void renderCurrentQuizQuestion() {
        int total = masterQuestions.size();
        if (quizQueue.isEmpty()) {
            quizProgressBar.setValue(total);
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Quiz Complete!\n\n" +
                            "Final Score: " + quizCorrect + " / " + total + "\n" +
                            "Correct: " + quizCorrect + "   |   Incorrect: " + quizIncorrect + "\n\n" +
                            "Would you like to Try Again?",
                    "Quiz Results",
                    JOptionPane.YES_NO_OPTION
            );
            if (choice == JOptionPane.YES_OPTION) {
                resetQuizSession();
                renderCurrentQuizQuestion();
            } else {
                cardLayout.show(cards, "MENU");
            }
            return;
        }

        currentQuizQuestion = quizQueue.peek();
        int answered = quizCorrect + quizIncorrect;
        int qNum = answered + 1;

        quizProgressBar.setValue(answered);
        quizHeaderLabel.setText("Question " + qNum + " of " + total);
        quizScorePill.setText("Correct: " + quizCorrect + "   |   Incorrect: " + quizIncorrect);
        quizQuestionLabel.setText("<html><center>" + currentQuizQuestion.text + "</center></html>");

        quizChoicesPanel.removeAll();
        quizButtonGroup.clearSelection();

        for (String choiceText : currentQuizQuestion.choices) {
            RoundedCard choiceCard = new RoundedCard(14, new Color(248, 252, 249), BORDER_SUBTLE);
            choiceCard.setLayout(new BorderLayout());
            choiceCard.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
            choiceCard.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JRadioButton rb = new JRadioButton(choiceText);
            rb.setFont(new Font("Segoe UI", Font.BOLD, 17));
            rb.setForeground(TEXT_DARK);
            rb.setOpaque(false);
            rb.setCursor(new Cursor(Cursor.HAND_CURSOR));

            choiceCard.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    rb.setSelected(true);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    choiceCard.setCardColors(SOFT_MINT, PRIMARY_GREEN);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    choiceCard.setCardColors(new Color(248, 252, 249), BORDER_SUBTLE);
                }
            });

            quizButtonGroup.add(rb);
            choiceCard.add(rb, BorderLayout.CENTER);
            quizChoicesPanel.add(choiceCard);
        }

        quizChoicesPanel.revalidate();
        quizChoicesPanel.repaint();
    }

    private void handleQuizSubmit() {
        if (currentQuizQuestion == null) return;

        String selected = null;
        for (AbstractButton btn : java.util.Collections.list(quizButtonGroup.getElements())) {
            if (btn.isSelected()) {
                selected = btn.getText();
                break;
            }
        }

        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select one waste classification before submitting.");
            return;
        }

        quizQueue.poll();
        if (selected.equals(currentQuizQuestion.correctAnswer)) {
            quizCorrect++;
            JOptionPane.showMessageDialog(
                    this,
                    "Correct!\n\n" + currentQuizQuestion.explanation,
                    "Feedback",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            quizIncorrect++;
            JOptionPane.showMessageDialog(
                    this,
                    "Incorrect.\nExpected Bin: " + currentQuizQuestion.correctAnswer +
                            "\n\nExplanation: " + currentQuizQuestion.explanation,
                    "Feedback",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        renderCurrentQuizQuestion();
    }

    // ==================== 5. WASTE-SORTING ACTIVITY ====================

    private JPanel createSortingPanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 52, 22, 52));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        sortingHeaderLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sortingHeaderLabel.setForeground(FOREST_DARK);

        sortingScorePill.setFont(new Font("Segoe UI", Font.BOLD, 13));
        sortingScorePill.setOpaque(true);
        sortingScorePill.setBackground(SOFT_MINT);
        sortingScorePill.setForeground(FOREST_DARK);
        sortingScorePill.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));

        topRow.add(sortingHeaderLabel, BorderLayout.WEST);
        topRow.add(sortingScorePill, BorderLayout.EAST);

        sortingProgressBar.setPreferredSize(new Dimension(200, 8));
        sortingProgressBar.setForeground(PRIMARY_GREEN);
        sortingProgressBar.setBackground(new Color(210, 232, 217));
        sortingProgressBar.setBorderPainted(false);

        top.add(topRow, BorderLayout.NORTH);
        top.add(sortingProgressBar, BorderLayout.SOUTH);

        RoundedCard centerCard = new RoundedCard(20, CARD_WHITE, BORDER_SUBTLE);
        centerCard.setLayout(new GridBagLayout());
        centerCard.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel itemBox = new JPanel();
        itemBox.setOpaque(false);
        itemBox.setLayout(new BoxLayout(itemBox, BoxLayout.Y_AXIS));

        JLabel tag = createPillLabel("ITEM TO SEGREGATE", new Color(241, 245, 249), TEXT_MUTED);
        tag.setAlignmentX(Component.CENTER_ALIGNMENT);

        sortingItemLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        sortingItemLabel.setForeground(TEXT_DARK);
        sortingItemLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel prompt = new JLabel("Select the proper waste bin below:", SwingConstants.CENTER);
        prompt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        prompt.setForeground(TEXT_MUTED);
        prompt.setAlignmentX(Component.CENTER_ALIGNMENT);

        itemBox.add(tag);
        itemBox.add(Box.createVerticalStrut(12));
        itemBox.add(sortingItemLabel);
        itemBox.add(Box.createVerticalStrut(10));
        itemBox.add(prompt);
        centerCard.add(itemBox);

        JPanel southWrapper = new JPanel();
        southWrapper.setOpaque(false);
        southWrapper.setLayout(new BoxLayout(southWrapper, BoxLayout.Y_AXIS));

        JPanel binGrid = new JPanel(new GridLayout(2, 2, 14, 12));
        binGrid.setOpaque(false);

        JButton binBio = createBinButton("Biodegradable (Primary)", BIO_FG, new Color(21, 128, 61));
        JButton binRec = createBinButton("Non-Biodegradable: Recyclable", REC_FG, new Color(2, 132, 199));
        JButton binRes = createBinButton("Non-Biodegradable: Residual", RES_FG, new Color(217, 119, 6));
        JButton binHaz = createBinButton("Hazardous (Primary)", HAZ_FG, new Color(220, 38, 38));

        binBio.addActionListener(e -> handleSortingChoice("Biodegradable", "Biodegradable (Primary)"));
        binRec.addActionListener(e -> handleSortingChoice("Non-Biodegradable > Recyclable", "Non-Biodegradable: Recyclable"));
        binRes.addActionListener(e -> handleSortingChoice("Non-Biodegradable > Residual", "Non-Biodegradable: Residual"));
        binHaz.addActionListener(e -> handleSortingChoice("Hazardous", "Hazardous (Primary)"));

        binGrid.add(binBio);
        binGrid.add(binRec);
        binGrid.add(binRes);
        binGrid.add(binHaz);

        JButton backToMenu = createOutlineButton("Back to Main Menu", 180, 40);
        backToMenu.setAlignmentX(Component.CENTER_ALIGNMENT);
        backToMenu.addActionListener(e -> cardLayout.show(cards, "MENU"));

        southWrapper.add(binGrid);
        southWrapper.add(Box.createVerticalStrut(12));
        southWrapper.add(backToMenu);

        panel.add(top, BorderLayout.NORTH);
        panel.add(centerCard, BorderLayout.CENTER);
        panel.add(southWrapper, BorderLayout.SOUTH);

        return panel;
    }

    private void resetSortingSession() {
        sortingQueue = new CustomQueue<>();
        for (int i = 0; i < masterItems.size(); i++) {
            sortingQueue.offer(masterItems.get(i));
        }
        sortingScore = 0;
        sortingTotal = 0;
    }

    private void renderCurrentSortingItem() {
        int totalItems = masterItems.size();
        if (sortingQueue.isEmpty()) {
            sortingProgressBar.setValue(totalItems);
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Waste-Sorting Activity Complete!\n\n" +
                            "Score: " + sortingScore + " / " + totalItems + "\n\n" +
                            "Would you like to Try Again?",
                    "Sorting Results",
                    JOptionPane.YES_NO_OPTION
            );
            if (choice == JOptionPane.YES_OPTION) {
                resetSortingSession();
                renderCurrentSortingItem();
            } else {
                cardLayout.show(cards, "MENU");
            }
            return;
        }

        currentSortingItem = sortingQueue.peek();
        sortingProgressBar.setValue(sortingTotal);
        sortingHeaderLabel.setText("Waste-Sorting Activity — Item " + (sortingTotal + 1) + " of " + totalItems);
        sortingScorePill.setText("Score: " + sortingScore + " / " + totalItems);
        sortingItemLabel.setText(currentSortingItem.name);
    }

    private void handleSortingChoice(String chosenPath, String chosenLabel) {
        if (currentSortingItem == null) return;
        sortingQueue.poll();
        sortingTotal++;

        if (chosenPath.equals(currentSortingItem.hierarchyPath)) {
            sortingScore++;
            JOptionPane.showMessageDialog(
                    this,
                    "Correct! " + currentSortingItem.name + " belongs in " + chosenLabel + ".\n\n" +
                            currentSortingItem.explanation,
                    "Sorting Feedback",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Not quite.\nExpected Category: " + currentSortingItem.hierarchyPath +
                            "\n\nExplanation: " + currentSortingItem.explanation,
                    "Sorting Feedback",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        renderCurrentSortingItem();
    }

    // ==================== 6. CATEGORY TREE BROWSER ====================

    private JPanel createTreePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 38, 20, 38));

        JPanel topPanel = new JPanel(new BorderLayout(8, 10));
        topPanel.setOpaque(false);

        JLabel title = new JLabel("Hierarchical Category Tree Browser (Bounded Recursion)", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setForeground(FOREST_DARK);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        filterBar.setOpaque(false);

        String[][] filters = {
                {"All Categories (37)", "ALL"},
                {"Biodegradable", "Biodegradable"},
                {"Non-Biodegradable", "Non-Biodegradable"},
                {"Recyclable", "Recyclable"},
                {"Residual", "Residual"},
                {"Hazardous", "Hazardous"}
        };

        for (String[] f : filters) {
            JButton btn = createPillButton(f[0]);
            btn.addActionListener(e -> renderTreeFilter(f[1]));
            filterBar.add(btn);
        }

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(filterBar, BorderLayout.SOUTH);

        RoundedCard treeCard = new RoundedCard(18, CARD_WHITE, BORDER_SUBTLE);
        treeCard.setLayout(new BorderLayout());
        treeCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        treeOutputArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        treeOutputArea.setEditable(false);
        treeOutputArea.setBackground(CARD_WHITE);
        treeOutputArea.setForeground(TEXT_DARK);

        JScrollPane scroll = new JScrollPane(treeOutputArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        treeCard.add(scroll, BorderLayout.CENTER);

        treeStatsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        treeStatsLabel.setForeground(TEXT_MUTED);

        JButton backBtn = createStyledButton("Back to Main Menu", PRIMARY_GREEN, PRIMARY_HOVER, Color.WHITE, 220, 42);
        backBtn.addActionListener(e -> cardLayout.show(cards, "MENU"));

        JPanel bottom = new JPanel(new BorderLayout(8, 6));
        bottom.setOpaque(false);
        bottom.add(treeStatsLabel, BorderLayout.WEST);
        bottom.add(backBtn, BorderLayout.EAST);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(treeCard, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        renderTreeFilter("ALL");
        return panel;
    }

    private void renderTreeFilter(String filterKey) {
        CustomDynamicArray<String> lines = new CustomDynamicArray<>();
        categoryTree.collectPreOrder(categoryTree.root, 0, filterKey, lines);

        StringBuilder sb = new StringBuilder();
        sb.append("Total Tree Nodes: ").append(categoryTree.countTotalNodes(categoryTree.root))
                .append("  |  Displayed Entries: ").append(lines.size()).append("\n");
        sb.append("──────────────────────────────────────────────────────────────────────────\n");
        for (int i = 0; i < lines.size(); i++) {
            sb.append(lines.get(i)).append("\n");
        }

        treeOutputArea.setText(sb.toString());
        treeOutputArea.setCaretPosition(0);
        treeStatsLabel.setText("Active Branch Filter: " + filterKey + " (" + lines.size() + " nodes)");
    }

    // ==================== 7. RELATED-CONCEPT EXPLORER ====================

    private JPanel createGraphPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 38, 20, 38));

        JPanel top = new JPanel(new BorderLayout(8, 10));
        top.setOpaque(false);

        JLabel title = new JLabel("Related-Concept Explorer (Adjacency-List Graph)", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setForeground(FOREST_DARK);

        RoundedCard controlBar = new RoundedCard(14, CARD_WHITE, BORDER_SUBTLE);
        controlBar.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 8));

        JLabel lbl = new JLabel("Starting Concept:");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_DARK);

        graphConceptCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton bfsBtn = createStyledButton("Run BFS", PRIMARY_GREEN, PRIMARY_HOVER, Color.WHITE, 120, 34);
        JButton dfsBtn = createOutlineButton("Run DFS", 120, 34);

        bfsBtn.addActionListener(e -> runGraphTraversal("BFS"));
        dfsBtn.addActionListener(e -> runGraphTraversal("DFS"));

        controlBar.add(lbl);
        controlBar.add(graphConceptCombo);
        controlBar.add(bfsBtn);
        controlBar.add(dfsBtn);

        top.add(title, BorderLayout.NORTH);
        top.add(controlBar, BorderLayout.SOUTH);

        RoundedCard outputCard = new RoundedCard(18, CARD_WHITE, BORDER_SUBTLE);
        outputCard.setLayout(new BorderLayout());
        outputCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        graphOutputArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        graphOutputArea.setEditable(false);
        graphOutputArea.setLineWrap(true);
        graphOutputArea.setWrapStyleWord(true);
        graphOutputArea.setBackground(CARD_WHITE);
        graphOutputArea.setForeground(TEXT_DARK);

        JScrollPane scroll = new JScrollPane(graphOutputArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        outputCard.add(scroll, BorderLayout.CENTER);

        JButton backBtn = createStyledButton("Back to Main Menu", PRIMARY_GREEN, PRIMARY_HOVER, Color.WHITE, 220, 42);
        backBtn.addActionListener(e -> cardLayout.show(cards, "MENU"));

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.add(backBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(outputCard, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void runGraphTraversal(String mode) {
        Object selectedObj = graphConceptCombo.getSelectedItem();
        if (selectedObj == null) return;
        String start = selectedObj.toString();

        CustomDynamicArray<String> neighbors = conceptGraph.getNeighbors(start);
        CustomDynamicArray<String> order = "DFS".equals(mode)
                ? conceptGraph.dfs(start)
                : conceptGraph.bfs(start);

        StringBuilder sb = new StringBuilder();
        sb.append("STARTING CONCEPT:  ").append(start).append("\n");
        sb.append("TRAVERSAL MODE:    ").append("DFS".equals(mode) ? "Depth-First Search (DFS)" : "Breadth-First Search (BFS)").append("\n");
        sb.append("──────────────────────────────────────────────────────────────────\n\n");
        sb.append("Direct Connected Neighbors (").append(neighbors.size()).append("):\n");
        for (int i = 0; i < neighbors.size(); i++) {
            sb.append("   • ").append(neighbors.get(i)).append("\n");
        }
        sb.append("\nFull Reachable Concept Path (").append(order.size()).append(" nodes):\n   ");
        for (int i = 0; i < order.size(); i++) {
            if (i > 0) sb.append("  →  ");
            sb.append(order.get(i));
        }

        graphOutputArea.setText(sb.toString());
        graphOutputArea.setCaretPosition(0);
    }

    // ==================== 8. WASTE GLOSSARY ====================

    private JPanel createGlossaryPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 38, 20, 38));

        JPanel top = new JPanel(new BorderLayout(8, 10));
        top.setOpaque(false);

        JLabel title = new JLabel("Waste Glossary — Merge Sort, Binary Search, Hash Lookup & Prefix Trie", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setForeground(FOREST_DARK);

        RoundedCard toolbarCard = new RoundedCard(14, CARD_WHITE, BORDER_SUBTLE);
        toolbarCard.setLayout(new BorderLayout(6, 4));
        toolbarCard.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        JPanel controlsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        controlsRow.setOpaque(false);

        JLabel searchLbl = new JLabel("Search / Prefix:");
        searchLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));

        glossarySearchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        glossarySearchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        JButton binSearchBtn = createStyledButton("Binary Search", PRIMARY_GREEN, PRIMARY_HOVER, Color.WHITE, 130, 32);
        JButton hashLookupBtn = createOutlineButton("Hash Lookup", 125, 32);
        JLabel sortLbl = new JLabel("Sort:");
        sortLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        glossarySortCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        binSearchBtn.addActionListener(e -> runGlossaryBinarySearch());
        hashLookupBtn.addActionListener(e -> runGlossaryHashLookup());
        glossarySortCombo.addActionListener(e -> refreshGlossaryTable());

        glossarySearchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshGlossaryTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshGlossaryTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshGlossaryTable();
            }
        });

        controlsRow.add(searchLbl);
        controlsRow.add(glossarySearchField);
        controlsRow.add(binSearchBtn);
        controlsRow.add(hashLookupBtn);
        controlsRow.add(sortLbl);
        controlsRow.add(glossarySortCombo);

        suggestionChipPanel.setOpaque(false);
        toolbarCard.add(controlsRow, BorderLayout.NORTH);
        toolbarCard.add(suggestionChipPanel, BorderLayout.SOUTH);

        top.add(title, BorderLayout.NORTH);
        top.add(toolbarCard, BorderLayout.SOUTH);

        RoundedCard tableCard = new RoundedCard(16, CARD_WHITE, BORDER_SUBTLE);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JTable table = new JTable(glossaryTableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(235, 243, 238));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(SOFT_MINT);
        table.getTableHeader().setForeground(FOREST_DARK);
        table.getColumnModel().getColumn(0).setPreferredWidth(160);
        table.getColumnModel().getColumn(1).setPreferredWidth(210);
        table.getColumnModel().getColumn(2).setPreferredWidth(430);

        // Color-coded Category Renderer
        table.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean focus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                String text = val == null ? "" : val.toString();
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                if (!sel) {
                    if (text.contains("Biodegradable") && !text.contains("Non-")) {
                        lbl.setForeground(BIO_FG);
                    } else if (text.contains("Recyclable")) {
                        lbl.setForeground(REC_FG);
                    } else if (text.contains("Residual")) {
                        lbl.setForeground(RES_FG);
                    } else {
                        lbl.setForeground(HAZ_FG);
                    }
                }
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(scroll, BorderLayout.CENTER);

        glossaryStatusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        glossaryStatusLabel.setForeground(TEXT_MUTED);

        JButton backBtn = createStyledButton("Back to Main Menu", PRIMARY_GREEN, PRIMARY_HOVER, Color.WHITE, 220, 42);
        backBtn.addActionListener(e -> cardLayout.show(cards, "MENU"));

        JPanel south = new JPanel(new BorderLayout(8, 6));
        south.setOpaque(false);
        south.add(glossaryStatusLabel, BorderLayout.WEST);
        south.add(backBtn, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);
        panel.add(tableCard, BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);

        refreshGlossaryTable();
        return panel;
    }

    private void refreshGlossaryTable() {
        WasteItem[] sortedCopy = new WasteItem[masterItems.size()];
        for (int i = 0; i < masterItems.size(); i++) {
            sortedCopy[i] = masterItems.get(i);
        }

        String sortMode = String.valueOf(glossarySortCombo.getSelectedItem());
        Comparator<WasteItem> cmp;
        if ("Name (Z-A)".equals(sortMode)) {
            cmp = (a, b) -> b.name.compareToIgnoreCase(a.name);
        } else if ("Hierarchy Path (A-Z)".equals(sortMode)) {
            cmp = (a, b) -> {
                int c = a.hierarchyPath.compareToIgnoreCase(b.hierarchyPath);
                return c != 0 ? c : a.name.compareToIgnoreCase(b.name);
            };
        } else {
            cmp = (a, b) -> a.name.compareToIgnoreCase(b.name);
        }

        SortSearchUtils.mergeSort(sortedCopy, cmp);

        String rawQuery = glossarySearchField.getText();
        String trimmed = rawQuery == null ? "" : rawQuery.trim();
        String norm = normalizeKey(trimmed);

        glossaryTableModel.setRowCount(0);
        suggestionChipPanel.removeAll();
        int shown = 0;

        if (trimmed.isEmpty()) {
            for (WasteItem item : sortedCopy) {
                glossaryTableModel.addRow(new Object[]{item.name, item.hierarchyPath, item.explanation});
                shown++;
            }
            JLabel hint = new JLabel("Trie Autocomplete: Start typing an item name above to see instant prefix suggestions.");
            hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            hint.setForeground(TEXT_MUTED);
            suggestionChipPanel.add(hint);
            suggestionChipPanel.revalidate();
            suggestionChipPanel.repaint();

            glossaryStatusLabel.setText(
                    "Merge Sort applied (" + sortMode + ") — Showing all " + shown + " curated waste items."
            );
            return;
        }

        CustomDynamicArray<String> trieMatches = prefixTrie.autocomplete(trimmed, 6);
        if (trieMatches.size() > 0) {
            JLabel chipPrefix = new JLabel("Trie Suggestions:");
            chipPrefix.setFont(new Font("Segoe UI", Font.BOLD, 12));
            chipPrefix.setForeground(FOREST_DARK);
            suggestionChipPanel.add(chipPrefix);

            for (int i = 0; i < trieMatches.size(); i++) {
                String matchName = trieMatches.get(i);
                JButton chip = createPillButton(matchName);
                chip.addActionListener(e -> glossarySearchField.setText(matchName));
                suggestionChipPanel.add(chip);
            }
        }
        suggestionChipPanel.revalidate();
        suggestionChipPanel.repaint();

        CustomDynamicArray<String> allTrie = prefixTrie.autocomplete(trimmed, 31);
        for (WasteItem item : sortedCopy) {
            boolean prefixHit = matchesPrefixList(allTrie, item.name);
            boolean substringHit = item.name.toLowerCase().contains(norm)
                    || item.hierarchyPath.toLowerCase().contains(norm);
            if (prefixHit || substringHit) {
                glossaryTableModel.addRow(new Object[]{item.name, item.hierarchyPath, item.explanation});
                shown++;
            }
        }

        glossaryStatusLabel.setText(
                "Prefix Trie & Filter ('" + trimmed + "') with Merge Sort (" + sortMode + ") — " + shown + " match(es)."
        );
    }

    private boolean matchesPrefixList(CustomDynamicArray<String> list, String itemName) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equalsIgnoreCase(itemName)) {
                return true;
            }
        }
        return false;
    }

    private void runGlossaryBinarySearch() {
        String query = glossarySearchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter an exact waste item name to run Binary Search.");
            return;
        }

        WasteItem[] asc = new WasteItem[masterItems.size()];
        for (int i = 0; i < masterItems.size(); i++) {
            asc[i] = masterItems.get(i);
        }
        SortSearchUtils.mergeSort(asc, (a, b) -> a.name.compareToIgnoreCase(b.name));

        int idx = SortSearchUtils.binarySearchByName(asc, query);
        if (idx >= 0) {
            WasteItem found = asc[idx];
            glossaryStatusLabel.setText("Binary Search O(log n) hit: '" + found.name + "' at sorted index " + idx + ".");
            JOptionPane.showMessageDialog(
                    this,
                    "Binary Search Match (Sorted Index " + idx + "):\n\n" +
                            "Item: " + found.name + "\n" +
                            "Hierarchy: " + found.hierarchyPath + "\n" +
                            "Explanation: " + found.explanation,
                    "Binary Search Result",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            glossaryStatusLabel.setText("Binary Search: '" + query + "' not found.");
            JOptionPane.showMessageDialog(this, "No exact item found for '" + query + "'.");
        }
    }

    private void runGlossaryHashLookup() {
        String query = glossarySearchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter an exact waste item name for Hash Lookup.");
            return;
        }

        WasteItem found = itemHashTable.get(normalizeKey(query));
        if (found != null) {
            glossaryStatusLabel.setText("CustomHashTable O(1) hit: '" + found.name + "' (" + found.hierarchyPath + ").");
            JOptionPane.showMessageDialog(
                    this,
                    "CustomHashTable Lookup Match:\n\n" +
                            "Item: " + found.name + "\n" +
                            "Hierarchy: " + found.hierarchyPath + "\n" +
                            "Explanation: " + found.explanation,
                    "Hash Lookup Result",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            glossaryStatusLabel.setText("CustomHashTable lookup miss for '" + query + "'.");
            JOptionPane.showMessageDialog(this, "Hash table returned null for '" + query + "'.");
        }
    }

    // ==================== 9. USER GUIDE & EXIT ====================

    private JPanel createGuidePanel() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 44, 24, 44));

        JLabel title = new JLabel("USER GUIDE & SYSTEM OVERVIEW", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(FOREST_DARK);

        RoundedCard guideCard = new RoundedCard(18, CARD_WHITE, BORDER_SUBTLE);
        guideCard.setLayout(new BorderLayout());
        guideCard.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));

        JTextArea guideText = new JTextArea();
        guideText.setEditable(false);
        guideText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        guideText.setBackground(CARD_WHITE);
        guideText.setForeground(TEXT_DARK);
        guideText.setLineWrap(true);
        guideText.setWrapStyleWord(true);
        guideText.setText(
                "HOW TO USE ECOVISION:\n\n" +
                        "1. Learning Modules: Review the four structured lessons covering Biodegradable, Non-Biodegradable (Recyclable & Residual), and Hazardous waste.\n\n" +
                        "2. Multiple-Choice Quiz (30 Items): Answer sequential FIFO questions with instant corrective explanations and Try Again support.\n\n" +
                        "3. Waste-Sorting Activity (31 Items): Practice placing everyday items into their exact waste bins.\n\n" +
                        "4. Category Tree Browser: Inspect the 37-node recursive taxonomy hierarchy or filter by category branch.\n\n" +
                        "5. Related-Concept Explorer: Trace connected waste-segregation concepts using Breadth-First Search (BFS) or Depth-First Search (DFS).\n\n" +
                        "6. Waste Glossary: Sort items using Merge Sort, search exact keys via Binary Search or CustomHashTable, or type a prefix for live Trie suggestions."
        );

        JScrollPane scroll = new JScrollPane(guideText);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        guideCard.add(scroll, BorderLayout.CENTER);

        JButton menuButton = createStyledButton("Back to Main Menu", PRIMARY_GREEN, PRIMARY_HOVER, Color.WHITE, 220, 42);
        menuButton.addActionListener(e -> cardLayout.show(cards, "MENU"));

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.add(menuButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(guideCard, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void confirmExit() {
        int res = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit EcoVision?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION
        );
        if (res == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    // ==================== VISUAL UI HELPERS ====================

    private void applyCategoryBadgeColors(JLabel badge, String text) {
        if (text.contains("Biodegradable") && !text.contains("Non-")) {
            badge.setBackground(BIO_BG);
            badge.setForeground(BIO_FG);
        } else if (text.contains("Recyclable")) {
            badge.setBackground(REC_BG);
            badge.setForeground(REC_FG);
        } else if (text.contains("Residual")) {
            badge.setBackground(RES_BG);
            badge.setForeground(RES_FG);
        } else {
            badge.setBackground(HAZ_BG);
            badge.setForeground(HAZ_FG);
        }
    }

    private JLabel createPillLabel(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setForeground(fg);
        lbl.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
        return lbl;
    }

    private JButton createPillButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(SOFT_MINT);
        btn.setForeground(FOREST_DARK);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(175, 215, 187), 1),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        return btn;
    }

    private JButton createStyledButton(String text, Color bg, Color hoverBg, Color fg, int width, int height) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(width, height));
        button.setMaximumSize(new Dimension(width + 40, height + 4));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverBg);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });
        return button;
    }

    private JButton createOutlineButton(String text, int width, int height) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(width, height));
        button.setMaximumSize(new Dimension(width + 40, height + 4));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(CARD_WHITE);
        button.setForeground(FOREST_DARK);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createLineBorder(PRIMARY_GREEN, 1));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(SOFT_MINT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(CARD_WHITE);
            }
        });
        return button;
    }

    private JButton createBinButton(String text, Color baseColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setBackground(baseColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(240, 50));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });
        return button;
    }

    // ==================== CUSTOM GRAPHICS COMPONENTS ====================

    private static class GradientPanel extends JPanel {
        private final Color topColor;
        private final Color bottomColor;

        GradientPanel(Color topColor, Color bottomColor) {
            this.topColor = topColor;
            this.bottomColor = bottomColor;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint gp = new GradientPaint(0, 0, topColor, 0, getHeight(), bottomColor);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    private static class RoundedCard extends JPanel {
        private final int radius;
        private Color fillColor;
        private Color borderColor;

        RoundedCard(int radius, Color fillColor, Color borderColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        void setCardColors(Color fill, Color border) {
            this.fillColor = fill;
            this.borderColor = border;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Soft drop shadow
            g2.setColor(new Color(20, 50, 30, 18));
            g2.fill(new RoundRectangle2D.Double(2, 4, getWidth() - 4, getHeight() - 4, radius, radius));

            // Card fill
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 2, getHeight() - 3, radius, radius));

            // Border
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 3, getHeight() - 4, radius, radius));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class EcoIcon implements Icon {
        enum Type {LEAF, RECYCLE, QUIZ, TREE, GRAPH, SEARCH, GUIDE, EXIT}

        private final Type type;
        private final int size;
        private final Color color;

        EcoIcon(Type type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(Math.max(2f, size / 12f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int pad = size / 6;
            int w = size - pad * 2;
            int h = size - pad * 2;

            switch (type) {
                case LEAF:
                    g2.fillOval(x + pad, y + pad, w, h);
                    g2.setColor(Color.WHITE);
                    g2.drawLine(x + pad + 3, y + size - pad - 3, x + size - pad - 3, y + pad + 3);
                    break;
                case RECYCLE:
                    g2.drawArc(x + pad, y + pad, w, h, 30, 290);
                    g2.fillOval(x + size / 2 - 3, y + size / 2 - 3, 6, 6);
                    break;
                case QUIZ:
                    g2.drawRoundRect(x + pad, y + pad, w, h, 6, 6);
                    g2.drawLine(x + pad + 4, y + size / 2, x + size / 2 - 1, y + size - pad - 4);
                    g2.drawLine(x + size / 2 - 1, y + size - pad - 4, x + size - pad - 4, y + pad + 4);
                    break;
                case TREE:
                    g2.fillOval(x + size / 2 - 4, y + pad, 8, 8);
                    g2.fillOval(x + pad, y + size - pad - 8, 8, 8);
                    g2.fillOval(x + size - pad - 8, y + size - pad - 8, 8, 8);
                    g2.drawLine(x + size / 2, y + pad + 6, x + pad + 4, y + size - pad - 6);
                    g2.drawLine(x + size / 2, y + pad + 6, x + size - pad - 4, y + size - pad - 6);
                    break;
                case GRAPH:
                    g2.drawOval(x + pad, y + pad, 8, 8);
                    g2.drawOval(x + size - pad - 8, y + pad, 8, 8);
                    g2.drawOval(x + size / 2 - 4, y + size - pad - 8, 8, 8);
                    g2.drawLine(x + pad + 7, y + pad + 4, x + size - pad - 7, y + pad + 4);
                    g2.drawLine(x + pad + 4, y + pad + 7, x + size / 2, y + size - pad - 7);
                    break;
                case SEARCH:
                    g2.drawOval(x + pad, y + pad, w - 5, h - 5);
                    g2.drawLine(x + size - pad - 6, y + size - pad - 6, x + size - pad, y + size - pad);
                    break;
                case GUIDE:
                    g2.drawRoundRect(x + pad + 2, y + pad, w - 4, h, 4, 4);
                    g2.drawLine(x + pad + 6, y + pad + 6, x + size - pad - 6, y + pad + 6);
                    g2.drawLine(x + pad + 6, y + pad + 11, x + size - pad - 6, y + pad + 11);
                    break;
                case EXIT:
                    g2.drawLine(x + pad + 2, y + pad + 2, x + size - pad - 2, y + size - pad - 2);
                    g2.drawLine(x + size - pad - 2, y + pad + 2, x + pad + 2, y + size - pad - 2);
                    break;
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EcoVision().setVisible(true));
    }

    // ==================== MODELS ====================

    private static class Lesson {
        final String title;
        final String hierarchy;
        final String content;

        Lesson(String title, String hierarchy, String content) {
            this.title = title;
            this.hierarchy = hierarchy;
            this.content = content;
        }
    }

    private static class Question {
        final String text;
        final String[] choices;
        final String correctAnswer;
        final String explanation;

        Question(String text, String[] choices, String correctAnswer, String explanation) {
            this.text = text;
            this.choices = choices.clone();
            this.correctAnswer = correctAnswer;
            this.explanation = explanation;
        }
    }

    private static class WasteItem {
        final String name;
        final String primaryCategory;
        final String hierarchyPath;
        final String explanation;

        WasteItem(String name, String primaryCategory, String hierarchyPath, String explanation) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Waste item name cannot be blank.");
            }
            this.name = name.trim();
            this.primaryCategory = primaryCategory;
            this.hierarchyPath = hierarchyPath;
            this.explanation = explanation;
        }
    }

    // ==================== CUSTOM DATA STRUCTURES ====================

    private static class CustomDynamicArray<T> {
        private Object[] data = new Object[8];
        private int size = 0;

        void add(T item) {
            if (size == data.length) {
                Object[] next = new Object[data.length * 2];
                System.arraycopy(data, 0, next, 0, size);
                data = next;
            }
            data[size++] = item;
        }

        @SuppressWarnings("unchecked")
        T get(int index) {
            if (index < 0 || index >= size) {
                throw new IndexOutOfBoundsException("Index: " + index);
            }
            return (T) data[index];
        }

        int size() {
            return size;
        }
    }

    private static class CustomQueue<T> {
        private Object[] data = new Object[16];
        private int head = 0;
        private int tail = 0;
        private int size = 0;

        void offer(T item) {
            if (size == data.length) {
                Object[] next = new Object[data.length * 2];
                for (int i = 0; i < size; i++) {
                    next[i] = data[(head + i) % data.length];
                }
                data = next;
                head = 0;
                tail = size;
            }
            data[tail] = item;
            tail = (tail + 1) % data.length;
            size++;
        }

        @SuppressWarnings("unchecked")
        T peek() {
            if (size == 0) return null;
            return (T) data[head];
        }

        @SuppressWarnings("unchecked")
        T poll() {
            if (size == 0) return null;
            T val = (T) data[head];
            data[head] = null;
            head = (head + 1) % data.length;
            size--;
            return val;
        }

        boolean isEmpty() {
            return size == 0;
        }
    }

    private static class CustomHashTable<K, V> {
        private static class Entry<K, V> {
            final K key;
            V value;
            Entry<K, V> next;

            Entry(K key, V value, Entry<K, V> next) {
                this.key = key;
                this.value = value;
                this.next = next;
            }
        }

        @SuppressWarnings("unchecked")
        private Entry<K, V>[] buckets = new Entry[16];
        private int size = 0;

        private int indexFor(Object key, int len) {
            int h = key == null ? 0 : key.hashCode();
            h ^= (h >>> 16);
            return (h & 0x7fffffff) % len;
        }

        void put(K key, V value) {
            if ((double) (size + 1) / buckets.length > 0.75) {
                rehash(buckets.length * 2);
            }
            int idx = indexFor(key, buckets.length);
            Entry<K, V> curr = buckets[idx];
            while (curr != null) {
                if ((curr.key == null && key == null) || (curr.key != null && curr.key.equals(key))) {
                    curr.value = value;
                    return;
                }
                curr = curr.next;
            }
            buckets[idx] = new Entry<>(key, value, buckets[idx]);
            size++;
        }

        V get(K key) {
            int idx = indexFor(key, buckets.length);
            Entry<K, V> curr = buckets[idx];
            while (curr != null) {
                if ((curr.key == null && key == null) || (curr.key != null && curr.key.equals(key))) {
                    return curr.value;
                }
                curr = curr.next;
            }
            return null;
        }

        boolean containsKey(K key) {
            return get(key) != null;
        }

        @SuppressWarnings("unchecked")
        private void rehash(int newCap) {
            Entry<K, V>[] oldBuckets = buckets;
            buckets = new Entry[newCap];
            size = 0;
            for (Entry<K, V> head : oldBuckets) {
                while (head != null) {
                    put(head.key, head.value);
                    head = head.next;
                }
            }
        }
    }

    private static class CategoryNode {
        final String name;
        final String detail;
        final CustomDynamicArray<CategoryNode> children = new CustomDynamicArray<>();

        CategoryNode(String name, String detail) {
            this.name = name;
            this.detail = detail;
        }

        void addChild(CategoryNode child) {
            for (int i = 0; i < children.size(); i++) {
                if (children.get(i).name.equalsIgnoreCase(child.name)) {
                    return;
                }
            }
            children.add(child);
        }
    }

    private static class CategoryTree {
        CategoryNode root;

        void buildDefault37NodeTree(CustomDynamicArray<WasteItem> items) {
            root = new CategoryNode("[ROOT] Waste Classifications", "Adviser-approved EcoVision hierarchy");
            CategoryNode bio = new CategoryNode("Biodegradable", "Primary: Organic materials that naturally decompose");
            CategoryNode nonBio = new CategoryNode("Non-Biodegradable", "Primary: Materials that do not readily decompose");
            CategoryNode rec = new CategoryNode("Recyclable", "Subcategory of Non-Biodegradable: Clean recoverable materials");
            CategoryNode res = new CategoryNode("Residual", "Subcategory of Non-Biodegradable: Non-recyclable residual waste");
            CategoryNode haz = new CategoryNode("Hazardous", "Primary: Potentially harmful or toxic materials");

            nonBio.addChild(rec);
            nonBio.addChild(res);

            root.addChild(bio);
            root.addChild(nonBio);
            root.addChild(haz);

            for (int i = 0; i < items.size(); i++) {
                WasteItem item = items.get(i);
                CategoryNode leaf = new CategoryNode(item.name, item.explanation);
                if ("Biodegradable".equals(item.primaryCategory)) {
                    bio.addChild(leaf);
                } else if ("Hazardous".equals(item.primaryCategory)) {
                    haz.addChild(leaf);
                } else if (item.hierarchyPath.endsWith("Recyclable")) {
                    rec.addChild(leaf);
                } else {
                    res.addChild(leaf);
                }
            }
        }

        int countTotalNodes(CategoryNode node) {
            if (node == null) return 0;
            int total = 1;
            for (int i = 0; i < node.children.size(); i++) {
                total += countTotalNodes(node.children.get(i));
            }
            return total;
        }

        void collectPreOrder(CategoryNode node, int depth, String filter, CustomDynamicArray<String> out) {
            if (node == null) return;
            boolean matchesFilter = "ALL".equalsIgnoreCase(filter)
                    || node.name.equalsIgnoreCase(filter)
                    || node.detail.toLowerCase().contains(filter.toLowerCase())
                    || depth == 0;

            if (matchesFilter) {
                String indent = "  ".repeat(depth);
                String prefix = node.children.size() > 0 ? "▸ " : "• ";
                out.add(indent + prefix + node.name + " — " + node.detail);
            }

            for (int i = 0; i < node.children.size(); i++) {
                collectPreOrder(node.children.get(i), depth + 1, filter, out);
            }
        }
    }

    private static class ConceptGraph {
        private final CustomDynamicArray<String> vertices = new CustomDynamicArray<>();
        private final CustomHashTable<String, CustomDynamicArray<String>> adj = new CustomHashTable<>();

        void addVertex(String v) {
            if (!adj.containsKey(v)) {
                vertices.add(v);
                adj.put(v, new CustomDynamicArray<>());
            }
        }

        void addEdge(String a, String b) {
            addVertex(a);
            addVertex(b);
            adj.get(a).add(b);
            adj.get(b).add(a);
        }

        void buildDefaultGraph() {
            addEdge("Plastic Bottle", "Clean & Dry Rule");
            addEdge("Plastic Bottle", "Dirty Plastic Packaging");
            addEdge("Clean & Dry Rule", "Recyclable Waste");
            addEdge("Dirty Plastic Packaging", "Recyclable Waste");
            addEdge("Recyclable Waste", "Food Contamination");
            addEdge("Food Contamination", "Non-Biodegradable > Residual");
            addEdge("Banana Peel", "Biodegradable Waste");
            addEdge("Biodegradable Waste", "Composting");
            addEdge("Used Battery", "Hazardous Waste");
            addEdge("Hazardous Waste", "Special Collection");
            addEdge("SDG 12 Target 12.5", "Composting");
            addEdge("SDG 12 Target 12.5", "Recyclable Waste");
        }

        CustomDynamicArray<String> getVertices() {
            return vertices;
        }

        CustomDynamicArray<String> getNeighbors(String v) {
            CustomDynamicArray<String> list = adj.get(v);
            return list != null ? list : new CustomDynamicArray<>();
        }

        CustomDynamicArray<String> bfs(String start) {
            CustomDynamicArray<String> result = new CustomDynamicArray<>();
            if (!adj.containsKey(start)) return result;

            CustomHashTable<String, Boolean> visited = new CustomHashTable<>();
            CustomQueue<String> q = new CustomQueue<>();
            visited.put(start, Boolean.TRUE);
            q.offer(start);

            while (!q.isEmpty()) {
                String curr = q.poll();
                result.add(curr);
                CustomDynamicArray<String> nb = adj.get(curr);
                for (int i = 0; i < nb.size(); i++) {
                    String next = nb.get(i);
                    if (!visited.containsKey(next)) {
                        visited.put(next, Boolean.TRUE);
                        q.offer(next);
                    }
                }
            }
            return result;
        }

        CustomDynamicArray<String> dfs(String start) {
            CustomDynamicArray<String> result = new CustomDynamicArray<>();
            if (!adj.containsKey(start)) return result;
            CustomHashTable<String, Boolean> visited = new CustomHashTable<>();
            dfsHelper(start, visited, result);
            return result;
        }

        private void dfsHelper(String curr, CustomHashTable<String, Boolean> visited, CustomDynamicArray<String> out) {
            visited.put(curr, Boolean.TRUE);
            out.add(curr);
            CustomDynamicArray<String> nb = adj.get(curr);
            for (int i = 0; i < nb.size(); i++) {
                String next = nb.get(i);
                if (!visited.containsKey(next)) {
                    dfsHelper(next, visited, out);
                }
            }
        }
    }

    private static class WastePrefixTrie {
        private static class TrieNode {
            final TrieNode[] children = new TrieNode[27];
            boolean isEnd;
            String originalWord;
        }

        private final TrieNode root = new TrieNode();

        private int charIndex(char c) {
            if (c >= 'a' && c <= 'z') return c - 'a';
            if (c == ' ') return 26;
            return -1;
        }

        void insert(String word) {
            String key = word.toLowerCase().trim().replaceAll("\\s+", " ");
            TrieNode curr = root;
            for (int i = 0; i < key.length(); i++) {
                int idx = charIndex(key.charAt(i));
                if (idx >= 0) {
                    if (curr.children[idx] == null) {
                        curr.children[idx] = new TrieNode();
                    }
                    curr = curr.children[idx];
                }
            }
            curr.isEnd = true;
            curr.originalWord = word;
        }

        CustomDynamicArray<String> autocomplete(String rawPrefix, int maxResults) {
            CustomDynamicArray<String> results = new CustomDynamicArray<>();
            if (rawPrefix == null) return results;
            String trimmed = rawPrefix.trim();
            if (trimmed.isEmpty()) return results;

            StringBuilder normBuilder = new StringBuilder();
            String lower = trimmed.toLowerCase();
            for (int i = 0; i < lower.length(); i++) {
                char c = lower.charAt(i);
                if (charIndex(c) >= 0) {
                    normBuilder.append(c);
                }
            }

            String key = normBuilder.toString();
            if (key.isEmpty()) {
                return results;
            }

            TrieNode curr = root;
            for (int i = 0; i < key.length(); i++) {
                int idx = charIndex(key.charAt(i));
                if (idx < 0 || curr.children[idx] == null) {
                    return results;
                }
                curr = curr.children[idx];
            }

            collectWords(curr, results, maxResults);
            return results;
        }

        private void collectWords(TrieNode node, CustomDynamicArray<String> out, int max) {
            if (node == null || out.size() >= max) return;
            if (node.isEnd && node.originalWord != null) {
                out.add(node.originalWord);
            }
            for (int i = 0; i < node.children.length && out.size() < max; i++) {
                if (node.children[i] != null) {
                    collectWords(node.children[i], out, max);
                }
            }
        }
    }

    private static class SortSearchUtils {
        static <T> void mergeSort(T[] arr, Comparator<T> cmp) {
            if (arr == null || arr.length <= 1) return;
            @SuppressWarnings("unchecked")
            T[] aux = (T[]) new Object[arr.length];
            mergeSortRec(arr, aux, 0, arr.length - 1, cmp);
        }

        private static <T> void mergeSortRec(T[] arr, T[] aux, int left, int right, Comparator<T> cmp) {
            if (left >= right) return;
            int mid = left + ((right - left) >>> 1);
            mergeSortRec(arr, aux, left, mid, cmp);
            mergeSortRec(arr, aux, mid + 1, right, cmp);
            merge(arr, aux, left, mid, right, cmp);
        }

        private static <T> void merge(T[] arr, T[] aux, int left, int mid, int right, Comparator<T> cmp) {
            System.arraycopy(arr, left, aux, left, right - left + 1);
            int i = left;
            int j = mid + 1;
            for (int k = left; k <= right; k++) {
                if (i > mid) {
                    arr[k] = aux[j++];
                } else if (j > right) {
                    arr[k] = aux[i++];
                } else if (cmp.compare(aux[i], aux[j]) <= 0) {
                    arr[k] = aux[i++];
                } else {
                    arr[k] = aux[j++];
                }
            }
        }

        static int binarySearchByName(WasteItem[] sortedAsc, String targetName) {
            int low = 0;
            int high = sortedAsc.length - 1;
            while (low <= high) {
                int mid = low + ((high - low) >>> 1);
                int cmp = sortedAsc[mid].name.compareToIgnoreCase(targetName);
                if (cmp == 0) return mid;
                if (cmp < 0) low = mid + 1;
                else high = mid - 1;
            }
            return -1;
        }
    }
}
