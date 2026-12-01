package com.dompetdeadline.view;

import com.dompetdeadline.model.*;
import com.dompetdeadline.repository.*;
import com.dompetdeadline.util.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TransactionsPanel extends JPanel {

    private final TransactionRepository repo;
    private final CategoryRepository cats;
    private final TaskRepository tasks;
    private final Runnable onRefresh;

    private final JTable table = new JTable();
    private List<Transaction> data = new ArrayList<>();

    private JTextField searchField;
    private JComboBox<String> typeFilter;
    private JComboBox<String> categoryFilter;

    private TableRowSorter<DefaultTableModel> sorter;

    public TransactionsPanel(
        TransactionRepository repo,
        CategoryRepository cats,
        TaskRepository tasks,
        Runnable onRefresh
    ) {
        this.repo = repo;
        this.cats = cats;
        this.tasks = tasks;
        this.onRefresh = onRefresh;

        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));
        setLayout(new BorderLayout(0, 16));

        add(header(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);

        styleTable();
    }

    private JPanel header() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);

        JPanel x = new JPanel();
        x.setOpaque(false);
        x.setLayout(new BoxLayout(x, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Keuangan");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(AppTheme.textColor());

        JLabel subtitle = new JLabel(
            "Kelola pemasukan dan pengeluaranmu."
        );
        subtitle.setForeground(AppTheme.mutedColor());

        x.add(title);
        x.add(subtitle);

        p.add(x, BorderLayout.WEST);

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        buttons.setOpaque(false);

        JButton export = AppUtils.button(
            "Export CSV",
            AppTheme.BLUE
        );

        export.addActionListener(e -> exportCsv());

        JButton add = AppUtils.button(
            "+ Tambah Transaksi",
            AppTheme.YELLOW
        );

        add.addActionListener(e -> openDialog(null));

        buttons.add(export);
        buttons.add(add);

        p.add(buttons, BorderLayout.EAST);

        return p;
    }

    private JPanel buildTableArea() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);

        JPanel filterPanel = buildFilterPanel();

        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        actions.setOpaque(false);

        JButton edit = AppUtils.button(
            "Edit",
            AppTheme.BLUE
        );

        JButton del = AppUtils.button(
            "Hapus",
            AppTheme.PEACH
        );

        edit.addActionListener(e -> editSelected());
        del.addActionListener(e -> deleteSelected());

        actions.add(edit);
        actions.add(del);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        top.add(filterPanel, BorderLayout.CENTER);
        top.add(actions, BorderLayout.EAST);

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        return p;
    }

    private JPanel buildFilterPanel() {
        JPanel p = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );
        p.setOpaque(false);

        JLabel searchLabel = new JLabel("Cari:");
        searchLabel.setForeground(AppTheme.textColor());

        searchField = new JTextField(18);

        JLabel typeLabel = new JLabel("Jenis:");
        typeLabel.setForeground(AppTheme.textColor());

        typeFilter = new JComboBox<>(
            new String[]{
                "Semua",
                "PEMASUKAN",
                "PENGELUARAN"
            }
        );

        JLabel categoryLabel = new JLabel("Kategori:");
        categoryLabel.setForeground(AppTheme.textColor());

        categoryFilter = new JComboBox<>();
        categoryFilter.addItem("Semua");

        JButton reset = AppUtils.button(
            "Reset Filter",
            AppTheme.BLUE
        );

        p.add(searchLabel);
        p.add(searchField);
        p.add(typeLabel);
        p.add(typeFilter);
        p.add(categoryLabel);
        p.add(categoryFilter);
        p.add(reset);

        searchField.getDocument().addDocumentListener(
            new DocumentListener() {

                @Override
                public void insertUpdate(DocumentEvent e) {
                    applyFilter();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    applyFilter();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    applyFilter();
                }
            }
        );

        typeFilter.addActionListener(e -> applyFilter());
        categoryFilter.addActionListener(e -> applyFilter());

        reset.addActionListener(e -> resetFilter());

        return p;
    }

    private void resetFilter() {
        searchField.setText("");
        typeFilter.setSelectedIndex(0);
        categoryFilter.setSelectedIndex(0);

        applyFilter();
    }

    private void applyFilter() {
        if (sorter == null) {
            return;
        }

        final String search =
            searchField == null
                ? ""
                : searchField.getText().trim().toLowerCase();

        final String selectedType =
            typeFilter == null
                ? "Semua"
                : String.valueOf(typeFilter.getSelectedItem());

        final String selectedCategory =
            categoryFilter == null
                ? "Semua"
                : String.valueOf(categoryFilter.getSelectedItem());

        sorter.setRowFilter(
            new RowFilter<DefaultTableModel, Integer>() {

                @Override
                public boolean include(
                    Entry<? extends DefaultTableModel, ? extends Integer> entry
                ) {
                    DefaultTableModel model = entry.getModel();

                    String tanggal =
                        String.valueOf(
                            model.getValueAt(entry.getIdentifier(), 0)
                        );

                    String jenis =
                        String.valueOf(
                            model.getValueAt(entry.getIdentifier(), 1)
                        );

                    String kategori =
                        String.valueOf(
                            model.getValueAt(entry.getIdentifier(), 2)
                        );

                    String jumlah =
                        String.valueOf(
                            model.getValueAt(entry.getIdentifier(), 3)
                        );

                    String tugas =
                        String.valueOf(
                            model.getValueAt(entry.getIdentifier(), 4)
                        );

                    String catatan =
                        String.valueOf(
                            model.getValueAt(entry.getIdentifier(), 5)
                        );

                    boolean matchesSearch =
                        search.isEmpty()
                        || tanggal.toLowerCase().contains(search)
                        || jenis.toLowerCase().contains(search)
                        || kategori.toLowerCase().contains(search)
                        || jumlah.toLowerCase().contains(search)
                        || tugas.toLowerCase().contains(search)
                        || catatan.toLowerCase().contains(search);

                    boolean matchesType =
                        "Semua".equals(selectedType)
                        || jenis.equalsIgnoreCase(selectedType);

                    boolean matchesCategory =
                        "Semua".equals(selectedCategory)
                        || kategori.equalsIgnoreCase(selectedCategory);

                    return matchesSearch
                        && matchesType
                        && matchesCategory;
                }
            }
        );
    }

    private void editSelected() {
        int row = table.getSelectedRow();

        if (row < 0) {
            AppUtils.info(
                this,
                "Pilih transaksi yang ingin diedit."
            );
            return;
        }

        int idx = table.convertRowIndexToModel(row);
        open(data.get(idx));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();

        if (row < 0) {
            AppUtils.info(
                this,
                "Pilih transaksi yang ingin dihapus."
            );
            return;
        }

        int idx = table.convertRowIndexToModel(row);
        Transaction t = data.get(idx);

        if (
            AppUtils.confirm(
                this,
                "Hapus transaksi "
                + AppUtils.money(t.getAmount())
                + "?"
            )
        ) {
            try {
                repo.delete(t.getId());

                AppUtils.info(
                    this,
                    "Transaksi dihapus."
                );

                onRefresh.run();

            } catch (Exception e) {
                AppUtils.error(
                    TransactionsPanel.this,
                    "Gagal menghapus transaksi.\n"
                    + e.getMessage()
                );
            }
        }
    }

    private void open(Transaction t) {
        new TransactionDialog(
            (Frame) SwingUtilities.getWindowAncestor(this),
            t,
            cats,
            tasks,
            ok -> {
                try {
                    if (t == null) {
                        repo.insert(ok);
                    } else {
                        repo.update(ok);
                    }

                    AppUtils.info(
                        this,
                        "Transaksi berhasil disimpan."
                    );

                    onRefresh.run();

                } catch (Exception ex) {
                    AppUtils.error(
                        TransactionsPanel.this,
                        "Tidak dapat menyimpan transaksi.\n"
                        + ex.getMessage()
                    );
                }
            }
        ).setVisible(true);
    }

    private void styleTable() {
        table.setRowHeight(36);
        table.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        table.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        table.setFillsViewportHeight(true);

        table.setBackground(AppTheme.cardColor());
        table.setForeground(AppTheme.textColor());
        table.setGridColor(
            AppTheme.isDarkMode()
                ? Color.decode("#444444")
                : new Color(235, 226, 205)
        );

        table.setSelectionBackground(AppTheme.YELLOW);
        table.setSelectionForeground(
            AppTheme.isDarkMode()
                ? Color.BLACK
                : AppTheme.TEXT
        );

        table.getTableHeader().setBackground(
            AppTheme.cardColor()
        );
        table.getTableHeader().setForeground(
            AppTheme.textColor()
        );

        table.getTableHeader().setOpaque(true);
    }

    public void refresh() {
        new SwingWorker<List<Transaction>, Void>() {

            @Override
            protected List<Transaction> doInBackground()
                throws Exception {

                return repo.findAll();
            }

            @Override
            protected void done() {
                try {
                    data = get();

                    String[] cols = {
                        "Tanggal",
                        "Jenis",
                        "Kategori",
                        "Jumlah",
                        "Tugas",
                        "Catatan"
                    };

                    Object[][] rows =
                        new Object[data.size()][cols.length];

                    for (int i = 0; i < data.size(); i++) {
                        Transaction t = data.get(i);

                        rows[i] = new Object[]{
                            t.getDate(),
                            t.getType(),
                            t.getCategoryName(),
                            AppUtils.money(t.getAmount()),
                            t.getTaskTitle() == null
                                ? "-"
                                : t.getTaskTitle(),
                            t.getNote() == null
                                ? ""
                                : t.getNote()
                        };
                    }

                    DefaultTableModel model =
                        new DefaultTableModel(rows, cols) {

                            @Override
                            public boolean isCellEditable(
                                int r,
                                int c
                            ) {
                                return false;
                            }
                        };

                    table.setModel(model);

                    sorter =
                        new TableRowSorter<>(model);

                    table.setRowSorter(sorter);

                    updateCategoryFilter();

                    applyFilter();

                    styleTable();

                } catch (Exception e) {
                    AppUtils.error(
                        TransactionsPanel.this,
                        "Gagal memuat transaksi: "
                        + e.getMessage()
                    );
                }
            }
        }.execute();
    }

    private void updateCategoryFilter() {
        String previous =
            categoryFilter == null
                ? "Semua"
                : String.valueOf(
                    categoryFilter.getSelectedItem()
                );

        categoryFilter.removeAllItems();
        categoryFilter.addItem("Semua");

        try {
            for (Category c : cats.findAll()) {
                String name = c.getName();

                boolean exists = false;

                for (
                    int i = 0;
                    i < categoryFilter.getItemCount();
                    i++
                ) {
                    if (
                        categoryFilter
                            .getItemAt(i)
                            .equals(name)
                    ) {
                        exists = true;
                        break;
                    }
                }

                if (!exists) {
                    categoryFilter.addItem(name);
                }
            }

        } catch (Exception e) {
            // Jika kategori gagal dimuat,
            // filter tetap menyediakan pilihan "Semua".
        }

        categoryFilter.setSelectedItem(previous);

        if (
            categoryFilter.getSelectedItem() == null
        ) {
            categoryFilter.setSelectedIndex(0);
        }
    }

    private void openDialog(Transaction t) {
        new TransactionDialog(
            (Frame) SwingUtilities.getWindowAncestor(this),
            t,
            cats,
            tasks,
            ok -> {
                try {
                    if (t == null) {
                        repo.insert(ok);
                    } else {
                        repo.update(ok);
                    }

                    AppUtils.info(
                        this,
                        "Transaksi berhasil disimpan."
                    );

                    onRefresh.run();

                } catch (Exception ex) {
                    AppUtils.error(
                        TransactionsPanel.this,
                        "Tidak dapat menyimpan transaksi.\n"
                        + ex.getMessage()
                    );
                }
            }
        ).setVisible(true);
    }

    private void exportCsv() {
        if (data.isEmpty()) {
            AppUtils.info(
                this,
                "Belum ada transaksi untuk diekspor."
            );
            return;
        }

        JFileChooser c = new JFileChooser();

        c.setSelectedFile(
            new File("transaksi-dompet-deadline.csv")
        );

        if (
            c.showSaveDialog(this)
            == JFileChooser.APPROVE_OPTION
        ) {
            try {
                AppUtils.exportCsv(
                    c.getSelectedFile(),
                    data
                );

                AppUtils.info(
                    this,
                    "CSV berhasil diekspor."
                );

            } catch (Exception e) {
                AppUtils.error(
                    TransactionsPanel.this,
                    "Gagal mengekspor CSV: "
                    + e.getMessage()
                );
            }
        }
    }
}