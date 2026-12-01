package ui;

import algo.ParcelSorter;
import ds.ActionStack;
import ds.DeliveryGraph;
import ds.MinHeapPriorityQueue;
import model.DispatchAction;
import model.Parcel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SmartDeliveryUI extends JFrame {
    private final MinHeapPriorityQueue dispatchQueue = new MinHeapPriorityQueue();
    private final DeliveryGraph deliveryGraph = new DeliveryGraph();
    private final ActionStack actionStack = new ActionStack();
    private final List<Parcel> allParcels = new ArrayList<>();

    private JTextField txtParcelId, txtRecipient, txtFee;
    private JComboBox<String> cmbPriority, cmbDestination, cmbSortBy, cmbSortAlgo;
    private JComboBox<String> cmbRouteStart, cmbRouteEnd, cmbNewFrom, cmbNewTo;
    private JTextField txtNewLocation, txtNewDistance;

    private DefaultTableModel parcelTableModel;
    private JTextArea txtRouteOutput, txtStatusLog;

    public SmartDeliveryUI() {
        setTitle("Smart Delivery & Parcel Dispatch System - Kandy");
        setSize(1020, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        seedKandySampleData();
        initUI();
        refreshParcelTable(getActiveParcels());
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
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel header = new JLabel("Smart Delivery & Parcel Dispatch System (Kandy Operations)", SwingConstants.LEFT);
        header.setFont(new Font("SansSerif", Font.BOLD, 18));
        root.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Parcel Dispatch & Sorting", createDispatchTab());
        tabs.addTab("Kandy Route Finder (Dijkstra)", createRouteTab());
        root.add(tabs, BorderLayout.CENTER);

        txtStatusLog = new JTextArea(4, 60);
        txtStatusLog.setEditable(false);
        txtStatusLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtStatusLog.setText("System initialized with Kandy delivery network and sample parcels.\n");
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder("Activity & Algorithm Log"));
        logPanel.add(new JScrollPane(txtStatusLog), BorderLayout.CENTER);
        root.add(logPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel createDispatchTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Add Parcel Form
        JPanel formPanel = new JPanel(new GridLayout(2, 6, 8, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Register New Parcel"));

        txtParcelId = new JTextField("KD-105");
        txtRecipient = new JTextField("Kasun Rajapaksha");
        cmbPriority = new JComboBox<>(new String[]{"1 - High", "2 - Medium", "3 - Low"});
        cmbDestination = new JComboBox<>(deliveryGraph.getLocations().toArray(new String[0]));
        txtFee = new JTextField("500.0");
        JButton btnAdd = new JButton("Add Parcel");

        formPanel.add(new JLabel("Parcel ID:"));
        formPanel.add(new JLabel("Recipient:"));
        formPanel.add(new JLabel("Priority:"));
        formPanel.add(new JLabel("Destination:"));
        formPanel.add(new JLabel("Fee (LKR):"));
        formPanel.add(new JLabel("Action:"));

        formPanel.add(txtParcelId);
        formPanel.add(txtRecipient);
        formPanel.add(cmbPriority);
        formPanel.add(cmbDestination);
        formPanel.add(txtFee);
        formPanel.add(btnAdd);

        btnAdd.addActionListener(e -> handleAddParcel());

        // Table
        String[] cols = {"Parcel ID", "Recipient", "Priority", "Destination", "Shortest Km", "Fee (LKR)", "Status"};
        parcelTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(parcelTableModel);

        // Controls (Dispatch Next, Undo, Sort)
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton btnDispatchNext = new JButton("Dispatch Next Urgent (Min-Heap)");
        JButton btnUndo = new JButton("Undo Last Action (Stack Pop)");

        cmbSortBy = new JComboBox<>(new String[]{"Priority", "Shortest Km", "Fee (LKR)"});
        cmbSortAlgo = new JComboBox<>(new String[]{"Merge Sort", "Insertion Sort"});
        JButton btnSort = new JButton("Sort Queue");
        JButton btnShowHeapOrder = new JButton("Show Active Queue");

        controlPanel.add(btnDispatchNext);
        controlPanel.add(btnUndo);
        controlPanel.add(new JSeparator(SwingConstants.VERTICAL));
        controlPanel.add(new JLabel("Sort by:"));
        controlPanel.add(cmbSortBy);
        controlPanel.add(cmbSortAlgo);
        controlPanel.add(btnSort);
        controlPanel.add(btnShowHeapOrder);

        btnDispatchNext.addActionListener(e -> handleDispatchNext());
        btnUndo.addActionListener(e -> handleUndo());
        btnSort.addActionListener(e -> handleSort());
        btnShowHeapOrder.addActionListener(e -> refreshParcelTable(getActiveParcels()));

        JPanel centerContainer = new JPanel(new BorderLayout(6, 6));
        centerContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        centerContainer.add(controlPanel, BorderLayout.SOUTH);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(centerContainer, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRouteTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Dijkstra Route Finder Panel
        JPanel routeTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        routeTop.setBorder(BorderFactory.createTitledBorder("Shortest Route Finder (Dijkstra's Algorithm)"));

        cmbRouteStart = new JComboBox<>(deliveryGraph.getLocations().toArray(new String[0]));
        cmbRouteStart.setSelectedItem("Kandy City Hub");
        cmbRouteEnd = new JComboBox<>(deliveryGraph.getLocations().toArray(new String[0]));
        cmbRouteEnd.setSelectedItem("Digana");
        JButton btnFindRoute = new JButton("Find Shortest Path");

        routeTop.add(new JLabel("From:"));
        routeTop.add(cmbRouteStart);
        routeTop.add(new JLabel("To:"));
        routeTop.add(cmbRouteEnd);
        routeTop.add(btnFindRoute);

        btnFindRoute.addActionListener(e -> handleFindRoute());

        txtRouteOutput = new JTextArea(10, 60);
        txtRouteOutput.setEditable(false);
        txtRouteOutput.setFont(new Font("Monospaced", Font.PLAIN, 13));

        // Add Location / Route Panel
        JPanel addNetworkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        addNetworkPanel.setBorder(BorderFactory.createTitledBorder("Add Kandy Location or Route"));

        txtNewLocation = new JTextField(10);
        JButton btnAddLoc = new JButton("Add Location");

        cmbNewFrom = new JComboBox<>(deliveryGraph.getLocations().toArray(new String[0]));
        cmbNewTo = new JComboBox<>(deliveryGraph.getLocations().toArray(new String[0]));
        txtNewDistance = new JTextField(5);
        JButton btnAddRoute = new JButton("Add Road (km)");

        addNetworkPanel.add(new JLabel("New Stop:"));
        addNetworkPanel.add(txtNewLocation);
        addNetworkPanel.add(btnAddLoc);
        addNetworkPanel.add(new JSeparator(SwingConstants.VERTICAL));
        addNetworkPanel.add(cmbNewFrom);
        addNetworkPanel.add(new JLabel("->"));
        addNetworkPanel.add(cmbNewTo);
        addNetworkPanel.add(new JLabel("Km:"));
        addNetworkPanel.add(txtNewDistance);
        addNetworkPanel.add(btnAddRoute);

        btnAddLoc.addActionListener(e -> handleAddLocation());
        btnAddRoute.addActionListener(e -> handleAddRoute());

        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.add(routeTop, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(txtRouteOutput), BorderLayout.CENTER);
        centerPanel.add(addNetworkPanel, BorderLayout.SOUTH);

        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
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
        DefaultComboBoxModel<String> m1 = new DefaultComboBoxModel<>(locs);
        DefaultComboBoxModel<String> m2 = new DefaultComboBoxModel<>(locs);
        DefaultComboBoxModel<String> m3 = new DefaultComboBoxModel<>(locs);
        DefaultComboBoxModel<String> m4 = new DefaultComboBoxModel<>(locs);
        DefaultComboBoxModel<String> m5 = new DefaultComboBoxModel<>(locs);

        cmbDestination.setModel(m1);
        cmbRouteStart.setModel(m2);
        cmbRouteEnd.setModel(m3);
        cmbNewFrom.setModel(m4);
        cmbNewTo.setModel(m5);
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
}