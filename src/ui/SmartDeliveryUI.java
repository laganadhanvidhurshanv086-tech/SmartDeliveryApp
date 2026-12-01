package ui;

import algo.ParcelSorter;
import ds.ActionStack;
import ds.DeliveryGraph;
import ds.MinHeapPriorityQueue;
import model.DispatchAction;
import model.Parcel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SmartDeliveryUI extends JFrame {
    private static final String VALID_USERNAME = "vidhu";
    private static final String VALID_PASSWORD = "dispatch123";

    private static final Color BG_DARK = new Color(15, 23, 42);
    private static final Color CARD_BG = new Color(30, 41, 59, 155);
    private static final Color PANEL_INNER = new Color(15, 23, 42, 145);
    private static final Color SOLID_PANEL_BG = new Color(15, 23, 42);
    private static final Color SOLID_CARD_BG = new Color(30, 41, 59);
    private static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    private static final Color TEXT_MUTED = new Color(148, 163, 184);
    private static final Color ACCENT_BLUE = new Color(56, 189, 248);
    private static final Color ACCENT_EMERALD = new Color(16, 185, 129);
    private static final Color ACCENT_AMBER = new Color(245, 158, 11);
    private static final Color ACCENT_RED = new Color(248, 113, 113);
    private static final Color BORDER_SUBTLE = new Color(71, 85, 105);

    private static final String CARD_DISPATCH = "DISPATCH";
    private static final String CARD_ROUTE = "ROUTE";
    private static final String CARD_COMPLEXITY = "COMPLEXITY";

    private final MinHeapPriorityQueue dispatchQueue = new MinHeapPriorityQueue();
    private final DeliveryGraph deliveryGraph = new DeliveryGraph();
    private final ActionStack actionStack = new ActionStack();
    private final List<Parcel> allParcels = new ArrayList<>();
    private final List<Parcel> dispatchedHistory = new ArrayList<>();

    private String loggedInUser;
    private JLabel lblSubtitle;

    private CardLayout slideLayout;
    private JPanel slideContainer;
    private JButton navDispatch, navRoute, navComplexity;

    private JTextField txtParcelId, txtRecipient, txtFee, txtSearchParcel;
    private JComboBox<String> cmbPriority, cmbDestination, cmbSortBy, cmbSortAlgo;
    private JComboBox<String> cmbRouteStart, cmbRouteEnd, cmbNewFrom, cmbNewTo;
    private JTextField txtNewLocation, txtNewDistance;

    private DefaultTableModel parcelTableModel;
    private JTextArea txtRouteOutput, txtStatusLog, txtComplexityInfo;

    public SmartDeliveryUI() {
        this(VALID_USERNAME);
    }

    public SmartDeliveryUI(String loggedInUser) {
        this.loggedInUser = (loggedInUser == null || loggedInUser.isBlank()) ? "operator" : loggedInUser.trim();

        setTitle("Kandy Smart Parcel Dispatch — PDSA-I Suite (" + this.loggedInUser + ")");
        setSize(1240, 820);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setIconImage(createAppIconImage());

        applyGlobalTheme();
        seedKandySampleData();
        initUI();
        refreshParcelTable(getActiveParcels());
        switchSlide(CARD_DISPATCH, navDispatch);
    }

    public static String showLoginAndGetUser(Frame owner) {
        final String[] authenticatedUser = {null};

        JDialog dialog = new JDialog(owner, "Kandy Dispatch • Operator Sign In", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(owner);
        dialog.setResizable(false);
        dialog.setIconImage(createAppIconImage());

        JPanel bgPanel = new JPanel(new BorderLayout(14, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(10, 15, 30),
                        getWidth(), getHeight(), new Color(23, 37, 84)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        bgPanel.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel topHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        topHeader.setOpaque(false);
        topHeader.add(new LogoBadge(48));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);
        JLabel lblTitle = new JLabel("Kandy Dispatch Hub");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 19));
        lblTitle.setForeground(TEXT_PRIMARY);

        JLabel lblCaption = new JLabel("Authorized Operator Authentication");
        lblCaption.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCaption.setForeground(ACCENT_BLUE);

        titleStack.add(lblTitle);
        titleStack.add(lblCaption);
        topHeader.add(titleStack);

        JPanel formBox = new JPanel(new GridLayout(4, 1, 6, 4));
        formBox.setOpaque(false);

        JLabel lblUser = new JLabel("USERNAME");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblUser.setForeground(TEXT_MUTED);

        JTextField txtUser = new JTextField();
        txtUser.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtUser.setBackground(SOLID_PANEL_BG);
        txtUser.setForeground(TEXT_PRIMARY);
        txtUser.setCaretColor(ACCENT_BLUE);
        txtUser.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(7, 10, 7, 10)
        ));

        JLabel lblPass = new JLabel("PASSWORD");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblPass.setForeground(TEXT_MUTED);

        JPasswordField txtPass = new JPasswordField();
        txtPass.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtPass.setBackground(SOLID_PANEL_BG);
        txtPass.setForeground(TEXT_PRIMARY);
        txtPass.setCaretColor(ACCENT_BLUE);
        txtPass.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(7, 10, 7, 10)
        ));

        formBox.add(lblUser);
        formBox.add(txtUser);
        formBox.add(lblPass);
        formBox.add(txtPass);

        JPanel footerBox = new JPanel(new BorderLayout(8, 8));
        footerBox.setOpaque(false);

        JLabel lblError = new JLabel(" ");
        lblError.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblError.setForeground(ACCENT_RED);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);

        JButton btnExit = new JButton("Exit");
        btnExit.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnExit.setBackground(new Color(51, 65, 85));
        btnExit.setForeground(TEXT_PRIMARY);
        btnExit.setFocusPainted(false);
        btnExit.setBorder(new EmptyBorder(8, 16, 8, 16));
        btnExit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton btnLogin = new JButton("Sign In");
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnLogin.setBackground(ACCENT_EMERALD);
        btnLogin.setForeground(Color.BLACK);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(new EmptyBorder(8, 20, 8, 20));
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Runnable attemptLogin = () -> {
            String enteredUser = txtUser.getText().trim();
            String enteredPass = new String(txtPass.getPassword());

            if (enteredUser.isEmpty() || enteredPass.isEmpty()) {
                lblError.setText("Enter both username and password.");
                return;
            }

            if (VALID_USERNAME.equals(enteredUser) && VALID_PASSWORD.equals(enteredPass)) {
                authenticatedUser[0] = enteredUser;
                dialog.dispose();
            } else {
                lblError.setText("Invalid username or password.");
                txtPass.setText("");
                txtPass.requestFocusInWindow();
            }
        };

        btnLogin.addActionListener(e -> attemptLogin.run());
        txtUser.addActionListener(e -> attemptLogin.run());
        txtPass.addActionListener(e -> attemptLogin.run());
        btnExit.addActionListener(e -> {
            authenticatedUser[0] = null;
            dialog.dispose();
        });

        btnRow.add(btnExit);
        btnRow.add(btnLogin);

        footerBox.add(lblError, BorderLayout.NORTH);
        footerBox.add(btnRow, BorderLayout.SOUTH);

        bgPanel.add(topHeader, BorderLayout.NORTH);
        bgPanel.add(formBox, BorderLayout.CENTER);
        bgPanel.add(footerBox, BorderLayout.SOUTH);

        dialog.setContentPane(bgPanel);
        dialog.getRootPane().setDefaultButton(btnLogin);
        dialog.setVisible(true);

        return authenticatedUser[0];
    }

    private void applyGlobalTheme() {
        UIManager.put("Label.foreground", TEXT_PRIMARY);
    }

    private void updateOperatorHeader() {
        setTitle("Kandy Smart Parcel Dispatch — PDSA-I Suite (" + loggedInUser + ")");
        if (lblSubtitle != null) {
            lblSubtitle.setText("Kandy Hub • Min-Heap • Dijkstra • Undo Stack • Merge & Insertion Sort • User: " + loggedInUser);
        }
    }

    private void seedKandySampleData() {
        deliveryGraph.addLocation("Kandy City Hub");
        deliveryGraph.addLocation("Peradeniya");
        deliveryGraph.addLocation("Katugastota");
        deliveryGraph.addLocation("Ampitiya");
        deliveryGraph.addLocation("Mahiyangana Rd");
        deliveryGraph.addLocation("Digana");

        deliveryGraph.addRoute("Kandy City Hub", "Peradeniya", 6.5);
        deliveryGraph.addRoute("Kandy City Hub", "Katugastota", 5.8);
        deliveryGraph.addRoute("Kandy City Hub", "Ampitiya", 4.2);
        deliveryGraph.addRoute("Kandy City Hub", "Mahiyangana Rd", 5.0);
        deliveryGraph.addRoute("Peradeniya", "Katugastota", 9.0);
        deliveryGraph.addRoute("Mahiyangana Rd", "Digana", 13.5);
        deliveryGraph.addRoute("Ampitiya", "Digana", 16.0);

        registerParcelInternal(new Parcel("KD-101", "Nimal Perera", 1, "Peradeniya", 6.5, 450.0, "PENDING"), false);
        registerParcelInternal(new Parcel("KD-102", "Ayesha Fernando", 3, "Digana", 18.5, 850.0, "PENDING"), false);
        registerParcelInternal(new Parcel("KD-103", "Tharindu Silva", 1, "Katugastota", 5.8, 400.0, "PENDING"), false);
        registerParcelInternal(new Parcel("KD-104", "Kavindi Jayasinghe", 2, "Ampitiya", 4.2, 350.0, "PENDING"), false);
    }

    private void initUI() {
        PremiumBackgroundPanel root = new PremiumBackgroundPanel("assets/bg.png");
        root.setLayout(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel headerCard = createGlassCard(new BorderLayout(10, 6));
        headerCard.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);
        brandBox.add(new LogoBadge(42));

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        JLabel title = new JLabel("Smart Delivery & Parcel Dispatch System");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(TEXT_PRIMARY);

        lblSubtitle = new JLabel("Kandy Hub • Min-Heap • Dijkstra • Undo Stack • Merge & Insertion Sort • User: " + loggedInUser);
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSubtitle.setForeground(ACCENT_BLUE);

        titles.add(title);
        titles.add(lblSubtitle);
        brandBox.add(titles);

        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        navBar.setOpaque(false);

        navDispatch = createNavButton("1. Dispatch");
        navRoute = createNavButton("2. Kandy Route");
        navComplexity = createNavButton("3. Complexity");
        JButton btnExport = createAccentButton("Export Report", ACCENT_EMERALD, Color.BLACK);
        JButton btnLock = createAccentButton("Lock / Login", ACCENT_AMBER, Color.BLACK);

        navDispatch.addActionListener(e -> switchSlide(CARD_DISPATCH, navDispatch));
        navRoute.addActionListener(e -> switchSlide(CARD_ROUTE, navRoute));
        navComplexity.addActionListener(e -> switchSlide(CARD_COMPLEXITY, navComplexity));
        btnExport.addActionListener(e -> handleExportReport());
        btnLock.addActionListener(e -> {
            setVisible(false);
            String newUser = showLoginAndGetUser(this);
            if (newUser != null) {
                loggedInUser = newUser;
                updateOperatorHeader();
                setVisible(true);
                log("Signed in as operator: " + loggedInUser);
            } else {
                dispose();
                System.exit(0);
            }
        });

        navBar.add(navDispatch);
        navBar.add(navRoute);
        navBar.add(navComplexity);
        navBar.add(btnExport);
        navBar.add(btnLock);

        headerCard.add(brandBox, BorderLayout.WEST);
        headerCard.add(navBar, BorderLayout.EAST);
        root.add(headerCard, BorderLayout.NORTH);

        slideLayout = new CardLayout();
        slideContainer = new JPanel(slideLayout);
        slideContainer.setOpaque(false);
        slideContainer.add(createDispatchSlide(), CARD_DISPATCH);
        slideContainer.add(createRouteSlide(), CARD_ROUTE);
        slideContainer.add(createComplexitySlide(), CARD_COMPLEXITY);
        root.add(slideContainer, BorderLayout.CENTER);

        txtStatusLog = new JTextArea(4, 60);
        txtStatusLog.setEditable(false);
        txtStatusLog.setOpaque(true);
        txtStatusLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtStatusLog.setBackground(SOLID_PANEL_BG);
        txtStatusLog.setForeground(ACCENT_EMERALD);
        txtStatusLog.setText("• Logged in as [" + loggedInUser + "]. Kandy network & sample parcels loaded.\n");

        JPanel logCard = new JPanel(new BorderLayout());
        logCard.setOpaque(true);
        logCard.setBackground(SOLID_CARD_BG);
        logCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));

        JLabel logTitle = new JLabel("Activity & Algorithm Log");
        logTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        logTitle.setForeground(TEXT_MUTED);
        logTitle.setBorder(new EmptyBorder(0, 0, 4, 0));

        JScrollPane logScroll = new JScrollPane(txtStatusLog);
        logScroll.getViewport().setBackground(SOLID_PANEL_BG);
        logScroll.setBorder(new LineBorder(BORDER_SUBTLE, 1, true));
        logCard.add(logTitle, BorderLayout.NORTH);
        logCard.add(logScroll, BorderLayout.CENTER);
        root.add(logCard, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void switchSlide(String cardName, JButton activeBtn) {
        slideLayout.show(slideContainer, cardName);
        JButton[] allNavs = {navDispatch, navRoute, navComplexity};
        for (JButton b : allNavs) {
            if (b == activeBtn) {
                b.setBackground(ACCENT_BLUE);
                b.setForeground(Color.BLACK);
            } else {
                b.setBackground(new Color(51, 65, 85));
                b.setForeground(TEXT_PRIMARY);
            }
        }
        log("Switched to screen: " + cardName);
    }

    private JPanel createDispatchSlide() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(6, 2, 2, 2));

        JPanel formCard = createGlassCard(new GridLayout(2, 6, 10, 6));
        formCard.setBorder(new EmptyBorder(12, 14, 12, 14));

        txtParcelId = createStyledField("KD-105");
        txtRecipient = createStyledField("Kasun Rajapaksha");
        cmbPriority = createStyledCombo(new String[]{"1 - High", "2 - Medium", "3 - Low"});
        cmbDestination = createStyledCombo(deliveryGraph.getLocations().toArray(new String[0]));
        txtFee = createStyledField("500.0");
        JButton btnAdd = createAccentButton("Add Parcel", ACCENT_EMERALD, Color.BLACK);

        formCard.add(createFormLabel("Parcel ID"));
        formCard.add(createFormLabel("Recipient"));
        formCard.add(createFormLabel("Priority"));
        formCard.add(createFormLabel("Destination"));
        formCard.add(createFormLabel("Fee (LKR)"));
        formCard.add(createFormLabel("Action"));

        formCard.add(txtParcelId);
        formCard.add(txtRecipient);
        formCard.add(cmbPriority);
        formCard.add(cmbDestination);
        formCard.add(txtFee);
        formCard.add(btnAdd);

        btnAdd.addActionListener(e -> handleAddParcel());

        JPanel searchBar = createGlassCard(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchBar.setBorder(new EmptyBorder(4, 10, 4, 10));
        txtSearchParcel = createStyledField("");
        txtSearchParcel.setColumns(22);
        JButton btnSearch = createAccentButton("Search", ACCENT_BLUE, Color.BLACK);
        JButton btnResetSearch = createSecondaryButton("Clear Filter");

        searchBar.add(createFormLabel("Search (ID / Recipient / Destination / Status):"));
        searchBar.add(txtSearchParcel);
        searchBar.add(btnSearch);
        searchBar.add(btnResetSearch);

        btnSearch.addActionListener(e -> handleSearchParcel());
        txtSearchParcel.addActionListener(e -> handleSearchParcel());
        btnResetSearch.addActionListener(e -> {
            txtSearchParcel.setText("");
            refreshParcelTable(getActiveParcels());
            log("Search filter cleared; showing active PENDING parcels.");
        });

        String[] cols = {"Parcel ID", "Recipient", "Priority", "Destination", "Shortest Km", "Fee (LKR)", "Status"};
        parcelTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(parcelTableModel);
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setBackground(PANEL_INNER);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(51, 65, 85));
        table.setSelectionBackground(new Color(14, 165, 233, 150));
        table.setSelectionForeground(Color.WHITE);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? new Color(15, 23, 42, 155) : new Color(30, 41, 59, 155));
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(51, 65, 85));
        header.setForeground(ACCENT_BLUE);
        header.setFont(new Font("SansSerif", Font.BOLD, 13));

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setOpaque(false);
        tableScroll.getViewport().setOpaque(false);
        tableScroll.setBorder(new LineBorder(BORDER_SUBTLE, 1, true));

        JPanel tableSection = new JPanel(new BorderLayout(6, 6));
        tableSection.setOpaque(false);
        tableSection.add(searchBar, BorderLayout.NORTH);
        tableSection.add(tableScroll, BorderLayout.CENTER);

        JPanel controlCard = createGlassCard(new GridLayout(2, 1, 6, 6));
        controlCard.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        topRow.setOpaque(false);

        JButton btnDispatchNext = createAccentButton("Dispatch Next Urgent (Min-Heap)", ACCENT_BLUE, Color.BLACK);
        JButton btnUndo = createAccentButton("Undo Last Action (Stack Pop)", ACCENT_AMBER, Color.BLACK);
        JButton btnShowHeapOrder = createSecondaryButton("Active Queue");
        JButton btnDispatchedHistory = createSecondaryButton("Dispatched History");

        topRow.add(btnDispatchNext);
        topRow.add(btnUndo);
        topRow.add(btnShowHeapOrder);
        topRow.add(btnDispatchedHistory);

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        bottomRow.setOpaque(false);

        cmbSortBy = createStyledCombo(new String[]{"Priority", "Shortest Km", "Fee (LKR)"});
        cmbSortAlgo = createStyledCombo(new String[]{"Merge Sort", "Insertion Sort"});
        JButton btnSort = createSecondaryButton("Sort Queue");
        JButton btnBenchmark = createAccentButton("Compare Sort Speed", ACCENT_EMERALD, Color.BLACK);

        bottomRow.add(createFormLabel("Sort by:"));
        bottomRow.add(cmbSortBy);
        bottomRow.add(cmbSortAlgo);
        bottomRow.add(btnSort);
        bottomRow.add(btnBenchmark);

        controlCard.add(topRow);
        controlCard.add(bottomRow);

        btnDispatchNext.addActionListener(e -> handleDispatchNext());
        btnUndo.addActionListener(e -> handleUndo());
        btnSort.addActionListener(e -> handleSort());
        btnBenchmark.addActionListener(e -> handleSortBenchmark());
        btnShowHeapOrder.addActionListener(e -> refreshParcelTable(getActiveParcels()));
        btnDispatchedHistory.addActionListener(e -> {
            refreshParcelTable(dispatchedHistory);
            log("Viewing Dispatched History (" + dispatchedHistory.size() + " parcel(s)).");
        });

        JPanel centerContainer = new JPanel(new BorderLayout(8, 8));
        centerContainer.setOpaque(false);
        centerContainer.add(tableSection, BorderLayout.CENTER);
        centerContainer.add(controlCard, BorderLayout.SOUTH);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(centerContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRouteSlide() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(6, 2, 2, 2));

        JPanel routeTop = createGlassCard(new FlowLayout(FlowLayout.LEFT, 12, 10));
        routeTop.setBorder(new EmptyBorder(8, 12, 8, 12));

        cmbRouteStart = createStyledCombo(deliveryGraph.getLocations().toArray(new String[0]));
        cmbRouteStart.setSelectedItem("Kandy City Hub");
        cmbRouteEnd = createStyledCombo(deliveryGraph.getLocations().toArray(new String[0]));
        cmbRouteEnd.setSelectedItem("Digana");
        JButton btnFindRoute = createAccentButton("Find Shortest Path", ACCENT_BLUE, Color.BLACK);
        JButton btnGraphSummary = createSecondaryButton("Show Network Summary");

        routeTop.add(createFormLabel("From:"));
        routeTop.add(cmbRouteStart);
        routeTop.add(createFormLabel("To:"));
        routeTop.add(cmbRouteEnd);
        routeTop.add(btnFindRoute);
        routeTop.add(btnGraphSummary);

        btnFindRoute.addActionListener(e -> handleFindRoute());
        btnGraphSummary.addActionListener(e -> handleShowGraphSummary());

        txtRouteOutput = new JTextArea(10, 60);
        txtRouteOutput.setEditable(false);
        txtRouteOutput.setOpaque(true);
        txtRouteOutput.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtRouteOutput.setBackground(SOLID_PANEL_BG);
        txtRouteOutput.setForeground(TEXT_PRIMARY);
        txtRouteOutput.setBorder(new EmptyBorder(14, 16, 14, 16));

        JScrollPane routeScroll = new JScrollPane(txtRouteOutput);
        routeScroll.getViewport().setBackground(SOLID_PANEL_BG);
        routeScroll.setBorder(new LineBorder(BORDER_SUBTLE, 1, true));

        JPanel addNetworkPanel = createGlassCard(new FlowLayout(FlowLayout.LEFT, 8, 8));
        addNetworkPanel.setBorder(new EmptyBorder(8, 12, 8, 12));

        txtNewLocation = createStyledField("");
        txtNewLocation.setColumns(10);
        JButton btnAddLoc = createSecondaryButton("Add Location");

        cmbNewFrom = createStyledCombo(deliveryGraph.getLocations().toArray(new String[0]));
        cmbNewTo = createStyledCombo(deliveryGraph.getLocations().toArray(new String[0]));
        txtNewDistance = createStyledField("");
        txtNewDistance.setColumns(5);
        JButton btnAddRoute = createAccentButton("Add Road (km)", ACCENT_EMERALD, Color.BLACK);

        addNetworkPanel.add(createFormLabel("New Stop:"));
        addNetworkPanel.add(txtNewLocation);
        addNetworkPanel.add(btnAddLoc);
        addNetworkPanel.add(cmbNewFrom);
        addNetworkPanel.add(createFormLabel("->"));
        addNetworkPanel.add(cmbNewTo);
        addNetworkPanel.add(createFormLabel("Km:"));
        addNetworkPanel.add(txtNewDistance);
        addNetworkPanel.add(btnAddRoute);

        btnAddLoc.addActionListener(e -> handleAddLocation());
        btnAddRoute.addActionListener(e -> handleAddRoute());

        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setOpaque(false);
        centerPanel.add(routeTop, BorderLayout.NORTH);
        centerPanel.add(routeScroll, BorderLayout.CENTER);
        centerPanel.add(addNetworkPanel, BorderLayout.SOUTH);

        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createComplexitySlide() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(6, 2, 2, 2));

        JPanel card = createGlassCard(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 10, 10, 10));

        txtComplexityInfo = new JTextArea();
        txtComplexityInfo.setEditable(false);
        txtComplexityInfo.setOpaque(true);
        txtComplexityInfo.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtComplexityInfo.setBackground(SOLID_PANEL_BG);
        txtComplexityInfo.setForeground(TEXT_PRIMARY);
        txtComplexityInfo.setBorder(new EmptyBorder(14, 16, 14, 16));
        txtComplexityInfo.setText(
                "DATA STRUCTURES & ALGORITHMS — TIME & SPACE COMPLEXITY\n" +
                "==========================================================\n\n" +
                "1. Min-Heap Priority Queue (MinHeapPriorityQueue.java)\n" +
                "   - Insert / Extract-Min : O(log n) time\n" +
                "   - Peek               : O(1) time\n" +
                "   - Space              : O(n)\n" +
                "   - Role               : Dispatches highest-urgency (lowest priority number) parcel first.\n\n" +
                "2. Action Stack (ActionStack.java)\n" +
                "   - Push / Pop / Peek  : O(1) time\n" +
                "   - Space              : O(n)\n" +
                "   - Role               : LIFO undo history for Add and Dispatch actions.\n\n" +
                "3. Weighted Graph & Dijkstra's Algorithm (DeliveryGraph.java)\n" +
                "   - Shortest Path      : O((V + E) log V) time with priority queue\n" +
                "   - Space              : O(V + E)\n" +
                "   - Role               : Finds minimum-distance Kandy delivery routes.\n\n" +
                "4. Merge Sort (ParcelSorter.java)\n" +
                "   - Best / Avg / Worst : O(n log n) time | Space: O(n)\n" +
                "   - Role               : Reliable divide-and-conquer sorting by priority, km, or fee.\n\n" +
                "5. Insertion Sort (ParcelSorter.java)\n" +
                "   - Best Case          : O(n) time (nearly sorted)\n" +
                "   - Avg / Worst Case   : O(n^2) time | Space: O(1) auxiliary\n" +
                "   - Role               : In-place comparison sort for small or nearly ordered lists.\n"
        );

        JScrollPane scroll = new JScrollPane(txtComplexityInfo);
        scroll.getViewport().setBackground(SOLID_PANEL_BG);
        scroll.setBorder(new LineBorder(BORDER_SUBTLE, 1, true));
        card.add(scroll, BorderLayout.CENTER);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createGlassCard(LayoutManager layout) {
        JPanel p = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(BORDER_SUBTLE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        return p;
    }

    private JLabel createFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    private JTextField createStyledField(String defaultText) {
        JTextField tf = new JTextField(defaultText);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setBackground(SOLID_PANEL_BG);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT_BLUE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return tf;
    }

    private JComboBox<String> createStyledCombo(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setBackground(new Color(51, 65, 85));
        combo.setForeground(TEXT_PRIMARY);
        return combo;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setBackground(new Color(51, 65, 85));
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createAccentButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(7, 11, 7, 11));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(new Color(51, 65, 85));
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void handleSearchParcel() {
        String query = txtSearchParcel.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            refreshParcelTable(getActiveParcels());
            log("Showing all active PENDING parcels.");
            return;
        }

        List<Parcel> matches = new ArrayList<>();
        for (Parcel p : allParcels) {
            if (p.getParcelId().toLowerCase().contains(query)
                    || p.getRecipientName().toLowerCase().contains(query)
                    || p.getDestination().toLowerCase().contains(query)
                    || p.getStatus().toLowerCase().contains(query)) {
                matches.add(p);
            }
        }
        refreshParcelTable(matches);
        log("Search [" + query + "] -> found " + matches.size() + " parcel(s).");
    }

    private void handleAddParcel() {
        String id = txtParcelId.getText().trim();
        String recipient = txtRecipient.getText().trim();
        String dest = (String) cmbDestination.getSelectedItem();
        int priority = cmbPriority.getSelectedIndex() + 1;

        if (id.isEmpty() || recipient.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Parcel ID and Recipient Name.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double fee;
        try {
            fee = Double.parseDouble(txtFee.getText().trim());
            if (fee < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive Delivery Fee.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        DeliveryGraph.ShortestPathResult shortest = deliveryGraph.findShortestPath("Kandy City Hub", dest);
        double distance = shortest.reachable ? shortest.totalDistance : 10.0;

        Parcel parcel = new Parcel(id, recipient, priority, dest, distance, fee, "PENDING");
        registerParcelInternal(parcel, true);
        refreshParcelTable(getActiveParcels());
        log("Added parcel " + id + " to " + dest + " (Priority " + priority + ", Shortest " + distance + " km).");
    }

    private void registerParcelInternal(Parcel parcel, boolean pushToStack) {
        allParcels.add(parcel);
        dispatchQueue.insert(parcel);
        if (pushToStack) {
            actionStack.push(new DispatchAction("ADD", parcel));
        }
    }

    private void handleDispatchNext() {
        Parcel next = dispatchQueue.extractMin();
        if (next == null) {
            JOptionPane.showMessageDialog(this, "No pending parcels in the Min-Heap queue.", "Queue Empty", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        actionStack.push(new DispatchAction("DISPATCH", next));
        next.setStatus("DISPATCHED");
        dispatchedHistory.add(next);
        refreshParcelTable(getActiveParcels());
        log("DISPATCHED highest-priority parcel: " + next.getParcelId() + " -> " + next.getDestination());
    }

    private void handleUndo() {
        DispatchAction lastAction = actionStack.pop();
        if (lastAction == null) {
            JOptionPane.showMessageDialog(this, "Undo stack is empty.", "Nothing to Undo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Parcel snap = lastAction.getParcelSnapshot();
        if ("DISPATCH".equals(lastAction.getActionType())) {
            dispatchedHistory.removeIf(p -> p.getParcelId().equals(snap.getParcelId()));
            for (Parcel p : allParcels) {
                if (p.getParcelId().equals(snap.getParcelId())) {
                    p.setStatus("PENDING");
                    dispatchQueue.insert(p);
                    break;
                }
            }
            refreshParcelTable(getActiveParcels());
            log("UNDO DISPATCH (Stack Pop): Restored parcel " + snap.getParcelId() + " back to PENDING queue.");
        } else if ("ADD".equals(lastAction.getActionType())) {
            dispatchQueue.removeById(snap.getParcelId());
            allParcels.removeIf(p -> p.getParcelId().equals(snap.getParcelId()));
            refreshParcelTable(getActiveParcels());
            log("UNDO ADD (Stack Pop): Removed parcel " + snap.getParcelId() + ".");
        }
    }

    private void handleSort() {
        List<Parcel> active = getActiveParcels();
        String sortBy = (String) cmbSortBy.getSelectedItem();
        String algo = (String) cmbSortAlgo.getSelectedItem();

        Comparator<Parcel> comp;
        if ("Shortest Km".equals(sortBy)) {
            comp = Comparator.comparingDouble(Parcel::getDistanceKm);
        } else if ("Fee (LKR)".equals(sortBy)) {
            comp = Comparator.comparingDouble(Parcel::getDeliveryFee);
        } else {
            comp = Comparator.comparingInt(Parcel::getPriority).thenComparingDouble(Parcel::getDistanceKm);
        }

        List<Parcel> sorted = "Insertion Sort".equals(algo)
                ? ParcelSorter.insertionSort(active, comp)
                : ParcelSorter.mergeSort(active, comp);

        refreshParcelTable(sorted);
        log("Sorted " + active.size() + " active parcels by [" + sortBy + "] using [" + algo + "].");
    }

    private void handleSortBenchmark() {
        List<Parcel> active = getActiveParcels();
        if (active.isEmpty()) {
            log("Benchmark skipped: No active PENDING parcels to sort.");
            return;
        }

        String sortBy = (String) cmbSortBy.getSelectedItem();
        Comparator<Parcel> comp;
        if ("Shortest Km".equals(sortBy)) {
            comp = Comparator.comparingDouble(Parcel::getDistanceKm);
        } else if ("Fee (LKR)".equals(sortBy)) {
            comp = Comparator.comparingDouble(Parcel::getDeliveryFee);
        } else {
            comp = Comparator.comparingInt(Parcel::getPriority).thenComparingDouble(Parcel::getDistanceKm);
        }

        long t1Start = System.nanoTime();
        ParcelSorter.mergeSort(active, comp);
        long mergeNs = System.nanoTime() - t1Start;

        long t2Start = System.nanoTime();
        ParcelSorter.insertionSort(active, comp);
        long insertNs = System.nanoTime() - t2Start;

        log(String.format(
                "BENCHMARK [%s, n=%d] -> Merge Sort: %.3f ms (%d ns) | Insertion Sort: %.3f ms (%d ns)",
                sortBy, active.size(), mergeNs / 1_000_000.0, mergeNs, insertNs / 1_000_000.0, insertNs
        ));
    }

    private void handleFindRoute() {
        String start = (String) cmbRouteStart.getSelectedItem();
        String end = (String) cmbRouteEnd.getSelectedItem();
        DeliveryGraph.ShortestPathResult res = deliveryGraph.findShortestPath(start, end);

        if (!res.reachable) {
            txtRouteOutput.setText("No route found between " + start + " and " + end + ".\n");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Source: ").append(start).append("\n");
        sb.append("Destination: ").append(end).append("\n");
        sb.append("Shortest Path: ").append(String.join(" -> ", res.path)).append("\n");
        sb.append("Minimum Distance: ").append(String.format("%.2f km", res.totalDistance)).append("\n");
        txtRouteOutput.setText(sb.toString());
        log("Dijkstra shortest path (" + start + " -> " + end + "): " + String.join(" -> ", res.path) + " (" + res.totalDistance + " km)");
    }

    private void handleShowGraphSummary() {
        List<String> locs = new ArrayList<>(deliveryGraph.getLocations());
        StringBuilder sb = new StringBuilder();
        sb.append("KANDY DELIVERY GRAPH NETWORK SUMMARY\n");
        sb.append("====================================\n");
        sb.append("Total Nodes (Locations): ").append(locs.size()).append("\n\n");

        int totalDirectedEdges = 0;
        for (String from : locs) {
            sb.append("[").append(from).append("]\n");
            List<String> neighbors = new ArrayList<>();
            for (String to : locs) {
                if (from.equals(to)) continue;
                DeliveryGraph.ShortestPathResult directCheck = deliveryGraph.findShortestPath(from, to);
                if (directCheck.reachable && directCheck.path.size() == 2) {
                    neighbors.add(to + " (" + String.format("%.1f km", directCheck.totalDistance) + ")");
                    totalDirectedEdges++;
                }
            }
            if (neighbors.isEmpty()) {
                sb.append("   -> No direct outgoing road registered yet\n");
            } else {
                sb.append("   -> ").append(String.join(", ", neighbors)).append("\n");
            }
        }
        sb.append("\nTotal Direct Road Links: ").append(totalDirectedEdges).append("\n");
        txtRouteOutput.setText(sb.toString());
        log("Displayed Kandy Graph Summary (" + locs.size() + " locations, " + totalDirectedEdges + " direct links).");
    }

    private void handleExportReport() {
        File outFile = new File("dispatch_report.txt");
        try (PrintWriter pw = new PrintWriter(new FileWriter(outFile))) {
            pw.println("KANDY SMART DELIVERY & PARCEL DISPATCH REPORT");
            pw.println("=============================================");
            pw.println("Operator: " + loggedInUser);
            pw.println("Total Registered Parcels: " + allParcels.size());
            pw.println("Dispatched Parcels: " + dispatchedHistory.size());
            pw.println();
            pw.println("--- ALL PARCELS ---");
            for (Parcel p : allParcels) {
                pw.printf("%s | %s | %s | %s | %.1f km | %.2f LKR | %s%n",
                        p.getParcelId(), p.getRecipientName(), p.getPriorityLabel(),
                        p.getDestination(), p.getDistanceKm(), p.getDeliveryFee(), p.getStatus());
            }
            pw.println();
            pw.println("--- ACTIVITY & ALGORITHM LOG ---");
            pw.println(txtStatusLog.getText());
            log("Exported report to " + outFile.getAbsolutePath());
            JOptionPane.showMessageDialog(this, "Report saved to:\n" + outFile.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            log("Failed to export report: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Could not save report file.", "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddLocation() {
        String loc = txtNewLocation.getText().trim();
        if (loc.isEmpty()) return;
        deliveryGraph.addLocation(loc);
        refreshLocationDropdowns();
        txtNewLocation.setText("");
        log("Added Kandy location: " + loc);
    }

    private void handleAddRoute() {
        String from = (String) cmbNewFrom.getSelectedItem();
        String to = (String) cmbNewTo.getSelectedItem();
        if (from == null || to == null || from.equals(to)) {
            JOptionPane.showMessageDialog(this, "Choose two different locations.", "Route Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double km;
        try {
            km = Double.parseDouble(txtNewDistance.getText().trim());
            if (km <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid distance in km.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        deliveryGraph.addRoute(from, to, km);
        log("Added route: " + from + " <-> " + to + " (" + km + " km)");
    }

    private void refreshLocationDropdowns() {
        String[] locs = deliveryGraph.getLocations().toArray(new String[0]);
        cmbDestination.setModel(new DefaultComboBoxModel<>(locs));
        cmbRouteStart.setModel(new DefaultComboBoxModel<>(locs));
        cmbRouteEnd.setModel(new DefaultComboBoxModel<>(locs));
        cmbNewFrom.setModel(new DefaultComboBoxModel<>(locs));
        cmbNewTo.setModel(new DefaultComboBoxModel<>(locs));
    }

    private List<Parcel> getActiveParcels() {
        List<Parcel> active = new ArrayList<>();
        for (Parcel p : allParcels) {
            if ("PENDING".equals(p.getStatus())) {
                active.add(p);
            }
        }
        return active;
    }

    private void refreshParcelTable(List<Parcel> list) {
        parcelTableModel.setRowCount(0);
        for (Parcel p : list) {
            parcelTableModel.addRow(new Object[]{
                    p.getParcelId(),
                    p.getRecipientName(),
                    p.getPriorityLabel(),
                    p.getDestination(),
                    String.format("%.1f", p.getDistanceKm()),
                    String.format("%.2f", p.getDeliveryFee()),
                    p.getStatus()
            });
        }
    }

    private void log(String msg) {
        txtStatusLog.append("• " + msg + "\n");
    }

    private static BufferedImage createAppIconImage() {
        int s = 64;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setPaint(new GradientPaint(0, 0, new Color(14, 165, 233), s, s, new Color(16, 185, 129)));
        g2.fillRoundRect(4, 4, s - 8, s - 8, 18, 18);

        g2.setColor(new Color(15, 23, 42));
        g2.fillRoundRect(8, 8, s - 16, s - 16, 14, 14);

        g2.setColor(ACCENT_BLUE);
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(18, 44, 32, 22);
        g2.drawLine(32, 22, 46, 38);

        g2.setColor(ACCENT_EMERALD);
        g2.fillOval(13, 39, 10, 10);
        g2.setColor(ACCENT_AMBER);
        g2.fillOval(27, 17, 10, 10);
        g2.setColor(ACCENT_BLUE);
        g2.fillOval(41, 33, 10, 10);

        g2.dispose();
        return img;
    }

    private static class LogoBadge extends JPanel {
        private final int size;

        public LogoBadge(int size) {
            this.size = size;
            setPreferredSize(new Dimension(size, size));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(createAppIconImage(), 0, 0, size, size, this);
        }
    }

    private static class PremiumBackgroundPanel extends JPanel {
        private final Image bgImage;

        public PremiumBackgroundPanel(String imagePath) {
            Image loaded = null;
            String[] candidates = {imagePath, "src/" + imagePath, "../" + imagePath};
            for (String path : candidates) {
                File f = new File(path);
                if (f.exists() && f.isFile()) {
                    loaded = new ImageIcon(f.getAbsolutePath()).getImage();
                    break;
                }
            }
            if (loaded == null) {
                URL res = PremiumBackgroundPanel.class.getResource("/" + imagePath);
                if (res != null) {
                    loaded = new ImageIcon(res).getImage();
                }
            }
            this.bgImage = loaded;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (bgImage != null && bgImage.getWidth(this) > 0) {
                g2.drawImage(bgImage, 0, 0, w, h, this);
                g2.setColor(new Color(10, 15, 30, 80));
                g2.fillRect(0, 0, w, h);
            } else {
                GradientPaint gp = new GradientPaint(0, 0, new Color(11, 19, 43), w, h, new Color(28, 37, 65));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                g2.setColor(new Color(56, 189, 248, 22));
                for (int x = 0; x < w; x += 48) {
                    g2.drawLine(x, 0, x, h);
                }
                for (int y = 0; y < h; y += 48) {
                    g2.drawLine(0, y, w, y);
                }
            }
            g2.dispose();
        }
    }
}