package com.dompetdeadline.view;

import com.dompetdeadline.model.*;
import com.dompetdeadline.repository.TaskRepository;
import com.dompetdeadline.util.*;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TasksPanel extends JPanel {

    private final TaskRepository repo;
    private final Runnable onRefresh;

    private final JTable table = new JTable();
    private List<Task> data = new ArrayList<>();

    private JTextField searchField;
    private JComboBox<String> priorityFilter;
    private JComboBox<String> statusFilter;

    private TableRowSorter<DefaultTableModel> sorter;

    public TasksPanel(
        TaskRepository repo,
        Runnable onRefresh
    ) {
        this.repo = repo;
        this.onRefresh = onRefresh;

        setOpaque(false);

        setBorder(
            BorderFactory.createEmptyBorder(
                28,
                28,
                28,
                28
            )
        );

        setLayout(
            new BorderLayout(0, 16)
        );

        add(
            header(),
            BorderLayout.NORTH
        );

        add(
            buildTableArea(),
            BorderLayout.CENTER
        );

        style();
    }

    private JPanel header() {

        JPanel p =
            new JPanel(
                new BorderLayout()
            );

        p.setOpaque(false);

        JPanel x =
            new JPanel();

        x.setOpaque(false);

        x.setLayout(
            new BoxLayout(
                x,
                BoxLayout.Y_AXIS
            )
        );

        JLabel title =
            new JLabel("Tugas");

        title.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                28
            )
        );

        title.setForeground(
            AppTheme.textColor()
        );

        JLabel subtitle =
            new JLabel(
                "Pantau deadline dan biaya setiap tugas kuliah."
            );

        subtitle.setForeground(
            AppTheme.mutedColor()
        );

        x.add(title);
        x.add(subtitle);

        p.add(
            x,
            BorderLayout.WEST
        );

        JButton add =
            AppUtils.button(
                "Tambah Tugas",
                AppTheme.YELLOW
            );

        add.addActionListener(
            e -> open(null)
        );

        p.add(
            add,
            BorderLayout.EAST
        );

        return p;
    }

    private JPanel buildTableArea() {

        JPanel p =
            new JPanel(
                new BorderLayout(0, 10)
            );

        p.setOpaque(false);

        JPanel filterPanel =
            buildFilterPanel();

        JPanel actions =
            new JPanel(
                new FlowLayout(
                    FlowLayout.RIGHT,
                    8,
                    0
                )
            );

        actions.setOpaque(false);

        JButton done =
            AppUtils.button(
                "Tandai Selesai",
                AppTheme.GREEN
            );

        JButton edit =
            AppUtils.button(
                "Edit",
                AppTheme.BLUE
            );

        JButton del =
            AppUtils.button(
                "Hapus",
                AppTheme.PEACH
            );

        done.addActionListener(
            e -> toggleSelected()
        );

        edit.addActionListener(
            e -> editSelected()
        );

        del.addActionListener(
            e -> deleteSelected()
        );

        actions.add(done);
        actions.add(edit);
        actions.add(del);

        JPanel top =
            new JPanel(
                new BorderLayout()
            );

        top.setOpaque(false);

        top.add(
            filterPanel,
            BorderLayout.CENTER
        );

        top.add(
            actions,
            BorderLayout.EAST
        );

        p.add(
            top,
            BorderLayout.NORTH
        );

        JScrollPane scroll =
            new JScrollPane(table);

        p.add(
            scroll,
            BorderLayout.CENTER
        );

        return p;
    }

    private JPanel buildFilterPanel() {

        JPanel p =
            new JPanel(
                new FlowLayout(
                    FlowLayout.LEFT,
                    8,
                    0
                )
            );

        p.setOpaque(false);

        JLabel searchLabel =
            new JLabel("Cari:");

        searchLabel.setForeground(
            AppTheme.textColor()
        );

        searchField =
            new JTextField(18);

        JLabel priorityLabel =
            new JLabel("Prioritas:");

        priorityLabel.setForeground(
            AppTheme.textColor()
        );

        priorityFilter =
            new JComboBox<>(
                new String[]{
                    "Semua",
                    "TINGGI",
                    "SEDANG",
                    "RENDAH"
                }
            );

        JLabel statusLabel =
            new JLabel("Status:");

        statusLabel.setForeground(
            AppTheme.textColor()
        );

        statusFilter =
            new JComboBox<>(
                new String[]{
                    "Semua",
                    "BELUM",
                    "SELESAI"
                }
            );

        JButton reset =
            AppUtils.button(
                "Reset Filter",
                AppTheme.BLUE
            );

        p.add(searchLabel);
        p.add(searchField);
        p.add(priorityLabel);
        p.add(priorityFilter);
        p.add(statusLabel);
        p.add(statusFilter);
        p.add(reset);

        searchField
            .getDocument()
            .addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(
                        DocumentEvent e
                    ) {
                        applyFilter();
                    }

                    @Override
                    public void removeUpdate(
                        DocumentEvent e
                    ) {
                        applyFilter();
                    }

                    @Override
                    public void changedUpdate(
                        DocumentEvent e
                    ) {
                        applyFilter();
                    }
                }
            );

        priorityFilter.addActionListener(
            e -> applyFilter()
        );

        statusFilter.addActionListener(
            e -> applyFilter()
        );

        reset.addActionListener(
            e -> resetFilter()
        );

        return p;
    }

    private void resetFilter() {

        searchField.setText("");

        priorityFilter.setSelectedIndex(0);

        statusFilter.setSelectedIndex(0);

        applyFilter();
    }

    private void applyFilter() {

        if (sorter == null) {
            return;
        }

        final String search =
            searchField == null
                ? ""
                : searchField
                    .getText()
                    .trim()
                    .toLowerCase();

        final String selectedPriority =
            priorityFilter == null
                ? "Semua"
                : String.valueOf(
                    priorityFilter.getSelectedItem()
                );

        final String selectedStatus =
            statusFilter == null
                ? "Semua"
                : String.valueOf(
                    statusFilter.getSelectedItem()
                );

        sorter.setRowFilter(
            new RowFilter<
                DefaultTableModel,
                Integer
            >() {

                @Override
                public boolean include(
                    Entry<
                        ? extends DefaultTableModel,
                        ? extends Integer
                    > entry
                ) {

                    DefaultTableModel model =
                        entry.getModel();

                    String judul =
                        String.valueOf(
                            model.getValueAt(
                                entry.getIdentifier(),
                                0
                            )
                        );

                    String mataKuliah =
                        String.valueOf(
                            model.getValueAt(
                                entry.getIdentifier(),
                                1
                            )
                        );

                    String deadline =
                        String.valueOf(
                            model.getValueAt(
                                entry.getIdentifier(),
                                2
                            )
                        );

                    String prioritas =
                        String.valueOf(
                            model.getValueAt(
                                entry.getIdentifier(),
                                3
                            )
                        );

                    String status =
                        String.valueOf(
                            model.getValueAt(
                                entry.getIdentifier(),
                                4
                            )
                        );

                    String totalBiaya =
                        String.valueOf(
                            model.getValueAt(
                                entry.getIdentifier(),
                                5
                            )
                        );

                    boolean matchesSearch =
                        search.isEmpty()
                        || judul.toLowerCase()
                            .contains(search)
                        || mataKuliah.toLowerCase()
                            .contains(search)
                        || deadline.toLowerCase()
                            .contains(search)
                        || prioritas.toLowerCase()
                            .contains(search)
                        || status.toLowerCase()
                            .contains(search)
                        || totalBiaya.toLowerCase()
                            .contains(search);

                    boolean matchesPriority =
                        "Semua".equals(
                            selectedPriority
                        )
                        || prioritas.equalsIgnoreCase(
                            selectedPriority
                        );

                    boolean matchesStatus =
                        "Semua".equals(
                            selectedStatus
                        )
                        || status.equalsIgnoreCase(
                            selectedStatus
                        );

                    return matchesSearch
                        && matchesPriority
                        && matchesStatus;
                }
            }
        );
    }

    private void editSelected() {

        int row =
            table.getSelectedRow();

        if (row < 0) {

            AppUtils.info(
                this,
                "Pilih tugas yang ingin diedit."
            );

            return;
        }

        open(
            data.get(
                table.convertRowIndexToModel(
                    row
                )
            )
        );
    }

    private void deleteSelected() {

        int row =
            table.getSelectedRow();

        if (row < 0) {

            AppUtils.info(
                this,
                "Pilih tugas yang ingin dihapus."
            );

            return;
        }

        Task t =
            data.get(
                table.convertRowIndexToModel(
                    row
                )
            );

        if (
            AppUtils.confirm(
                this,
                "Hapus tugas "
                    + t.getTitle()
                    + "?"
            )
        ) {

            try {

                repo.delete(
                    t.getId()
                );

                AppUtils.info(
                    this,
                    "Tugas dihapus."
                );

                onRefresh.run();

            } catch (Exception e) {

                AppUtils.error(
                    TasksPanel.this,
                    "Gagal menghapus tugas.\n"
                        + e.getMessage()
                );
            }
        }
    }

    private void toggleSelected() {

        int row =
            table.getSelectedRow();

        if (row < 0) {

            AppUtils.info(
                this,
                "Pilih tugas terlebih dahulu."
            );

            return;
        }

        Task t =
            data.get(
                table.convertRowIndexToModel(
                    row
                )
            );

        t.setCompleted(
            !t.isCompleted()
        );

        try {

            repo.update(t);

            AppUtils.info(
                this,
                t.isCompleted()
                    ? "Tugas ditandai selesai."
                    : "Tugas dikembalikan menjadi belum selesai."
            );

            onRefresh.run();

        } catch (Exception e) {

            AppUtils.error(
                TasksPanel.this,
                "Gagal mengubah status tugas.\n"
                    + e.getMessage()
            );
        }
    }

    private void style() {

        table.setRowHeight(36);

        table.setFont(
            new Font(
                "SansSerif",
                Font.PLAIN,
                13
            )
        );

        table.setForeground(
            AppTheme.textColor()
        );

        table.setBackground(
            AppTheme.cardColor()
        );

        table.setSelectionBackground(
            AppTheme.YELLOW
        );

        table.setSelectionForeground(
            AppTheme.isDarkMode()
                ? Color.BLACK
                : AppTheme.TEXT
        );

        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                13
            )
        );

        table.getTableHeader().setForeground(
            AppTheme.textColor()
        );

        table.getTableHeader().setBackground(
            AppTheme.cardColor()
        );
    }

    public void refresh() {

        new SwingWorker<List<Task>, Void>() {

            @Override
            protected List<Task> doInBackground()
                throws Exception {

                return repo.findAll();
            }

            @Override
            protected void done() {

                try {

                    data = get();

                    String[] cols = {
                        "Judul",
                        "Mata Kuliah",
                        "Deadline",
                        "Prioritas",
                        "Status",
                        "Total Biaya"
                    };

                    Object[][] rows =
                        new Object[
                            data.size()
                        ][cols.length];

                    for (
                        int i = 0;
                        i < data.size();
                        i++
                    ) {

                        Task t =
                            data.get(i);

                        rows[i] =
                            new Object[]{
                                t.getTitle(),
                                t.getCourse(),
                                AppUtils.DATE_TIME
                                    .format(
                                        t.getDueDate()
                                    ),
                                t.getPriority(),
                                t.isCompleted()
                                    ? "SELESAI"
                                    : "BELUM",
                                AppUtils.money(
                                    t.getTotalCost()
                                )
                            };
                    }

                    DefaultTableModel model =
                        new DefaultTableModel(
                            rows,
                            cols
                        ) {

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
                        new TableRowSorter<>(
                            model
                        );

                    table.setRowSorter(
                        sorter
                    );

                    applyFilter();

                    style();

                } catch (Exception e) {

                    AppUtils.error(
                        TasksPanel.this,
                        "Gagal memuat tugas: "
                            + e.getMessage()
                    );
                }
            }

        }.execute();
    }

    private void open(Task t) {

        new TaskDialog(
            (Frame)
                SwingUtilities
                    .getWindowAncestor(this),
            t,
            ok -> {

                try {

                    if (t == null) {

                        repo.insert(ok);

                    } else {

                        repo.update(ok);
                    }

                    AppUtils.info(
                        this,
                        "Tugas berhasil disimpan."
                    );

                    onRefresh.run();

                } catch (Exception e) {

                    AppUtils.error(
                        TasksPanel.this,
                        "Tidak dapat menyimpan tugas.\n"
                            + e.getMessage()
                    );
                }
            }
        ).setVisible(true);
    }
}