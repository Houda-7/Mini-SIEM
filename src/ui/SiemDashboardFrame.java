package ui;

import engine.DetectionEngine;
import model.Alert;
import model.LogEvent;
import model.Severity;
import parser.LogParser;
import storage.AlertStorage;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.util.List;

public class SiemDashboardFrame extends JFrame {

    private String currentLogPath = "data/sample.log";
    private final String alertOutputPath = "data/alerts.log";

    private final JLabel statusLabel;
    private final JLabel summaryLabel;
    private final DefaultTableModel alertsTableModel;
    private final JTextArea eventsArea;

    private List<Alert> lastAlerts = List.of();

    public SiemDashboardFrame() {
        setTitle("Mini-SIEM — Supervision & Detection d'Anomalies");
        setSize(920, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JLabel titleLabel = new JLabel("Mini-SIEM Dashboard");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        statusLabel = new JLabel("Fichier actif : " + currentLogPath);
        summaryLabel = new JLabel("Total alertes : 0 (HIGH: 0, MEDIUM: 0)");
        summaryLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.add(statusLabel, BorderLayout.WEST);
        infoPanel.add(summaryLabel, BorderLayout.EAST);

        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(infoPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Gravite", "Regle", "Adresse IP", "Details"};
        alertsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable alertsTable = new JTable(alertsTableModel);
        alertsTable.setRowHeight(24);
        JScrollPane alertsScroll = new JScrollPane(alertsTable);
        alertsScroll.setBorder(BorderFactory.createTitledBorder("Alertes detectees"));

        eventsArea = new JTextArea(7, 40);
        eventsArea.setEditable(false);
        eventsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane eventsScroll = new JScrollPane(eventsArea);
        eventsScroll.setBorder(BorderFactory.createTitledBorder("Evenements charges"));

        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        centerPanel.add(alertsScroll, BorderLayout.CENTER);
        centerPanel.add(eventsScroll, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton chooseFileButton = new JButton("Choisir un fichier .log");
        JButton analyzeButton = new JButton("Analyser les logs");
        JButton exportButton = new JButton("Exporter alerts.log");

        chooseFileButton.addActionListener(e -> chooseLogFile());
        analyzeButton.addActionListener(e -> runAnalysis());
        exportButton.addActionListener(e -> exportAlerts());

        bottomPanel.add(chooseFileButton);
        bottomPanel.add(analyzeButton);
        bottomPanel.add(exportButton);
        add(bottomPanel, BorderLayout.SOUTH);

        runAnalysis();
    }

    private void chooseLogFile() {
        JFileChooser chooser = new JFileChooser("data");
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selected = chooser.getSelectedFile();
            currentLogPath = selected.getPath();
            statusLabel.setText("Fichier actif : " + currentLogPath);
            runAnalysis();
        }
    }

    private void runAnalysis() {
        LogParser parser = new LogParser();
        List<LogEvent> events = parser.parseFile(currentLogPath);

        DetectionEngine engine = new DetectionEngine();
        lastAlerts = engine.analyze(events);

        eventsArea.setText("");
        for (LogEvent event : events) {
            eventsArea.append(event + "\n");
        }

        alertsTableModel.setRowCount(0);
        int highCount = 0;
        int mediumCount = 0;

        for (Alert alert : lastAlerts) {
            if (alert.getSeverity() == Severity.HIGH) {
                highCount++;
            } else if (alert.getSeverity() == Severity.MEDIUM) {
                mediumCount++;
            }
            alertsTableModel.addRow(new Object[]{
                    alert.getSeverity(),
                    alert.getRuleName(),
                    alert.getIp(),
                    alert.getMessage()
            });
        }

        summaryLabel.setText("Total alertes : " + lastAlerts.size()
                + " (HIGH: " + highCount + ", MEDIUM: " + mediumCount + ")");
    }

    private void exportAlerts() {
        AlertStorage storage = new AlertStorage();
        storage.saveAlerts(alertOutputPath, lastAlerts);
        statusLabel.setText("Rapport sauvegarde dans " + alertOutputPath);
    }
}