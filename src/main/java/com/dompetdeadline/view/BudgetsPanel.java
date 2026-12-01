package com.dompetdeadline.view;

import com.dompetdeadline.model.Budget;
import com.dompetdeadline.model.Category;
import com.dompetdeadline.model.TransactionType;
import com.dompetdeadline.repository.BudgetRepository;
import com.dompetdeadline.repository.CategoryRepository;
import com.dompetdeadline.util.AppTheme;
import com.dompetdeadline.util.AppUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BudgetsPanel extends JPanel {

    private final BudgetRepository budgetRepo;
    private final CategoryRepository categoryRepo;
    private final Runnable onRefresh;

    private final JTable table = new JTable();
    private final JComboBox<String> monthBox = new JComboBox<>();
    private List<Budget> data = new ArrayList<>();

    private final DateTimeFormatter monthFormatter =
        DateTimeFormatter.ofPattern("MMMM yyyy");

    public BudgetsPanel(
        BudgetRepository budgetRepo,
        CategoryRepository categoryRepo,
        Runnable onRefresh
    ) {
        this.budgetRepo = budgetRepo;
        this.categoryRepo = categoryRepo;
        this.onRefresh = onRefresh;

        setOpaque(false);
        setBorder(
            BorderFactory.createEmptyBorder(
                28, 28, 28, 28
            )
        );
        setLayout(new BorderLayout(0, 16));

        buildMonthOptions();

        add(header(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);

        style();
    }

    private void buildMonthOptions() {
        YearMonth now = YearMonth.now();

        for (int i = -6; i <= 6; i++) {
            YearMonth month = now.plusMonths(i);

            monthBox.addItem(
                month.toString()
                + " - "
                + month.format(monthFormatter)
            );
        }

        monthBox.setSelectedIndex(6);

        monthBox.addActionListener(
            e -> refresh()
        );
    }

    private YearMonth selectedMonth() {
        String value =
            (String) monthBox.getSelectedItem();

        if (
            value == null
            || value.length() < 7
        ) {
            return YearMonth.now();
        }

        return YearMonth.parse(
            value.substring(0, 7)
        );
    }

    private JPanel header() {
        JPanel panel =
            new JPanel(new BorderLayout());

        panel.setOpaque(false);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(
            new BoxLayout(
                left,
                BoxLayout.Y_AXIS
            )
        );

        JLabel title =
            new JLabel("Anggaran Bulanan");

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
                "Atur batas pengeluaran berdasarkan kategori."
            );

        subtitle.setForeground(
            AppTheme.mutedColor()
        );

        left.add(title);
        left.add(subtitle);

        JPanel right =
            new JPanel(
                new FlowLayout(
                    FlowLayout.RIGHT,
                    8,
                    0
                )
            );

        right.setOpaque(false);

        right.add(monthBox);

        JButton add =
            AppUtils.button(
                "+ Tambah Anggaran",
                AppTheme.YELLOW
            );

        add.addActionListener(
            e -> open(null)
        );

        right.add(add);

        panel.add(
            left,
            BorderLayout.WEST
        );

        panel.add(
            right,
            BorderLayout.EAST
        );

        return panel;
    }

    private JPanel buildTableArea() {
        JPanel panel =
            new JPanel(
                new BorderLayout(0, 10)
            );

        panel.setOpaque(false);

        JPanel actions =
            new JPanel(
                new FlowLayout(
                    FlowLayout.RIGHT,
                    8,
                    0
                )
            );

        actions.setOpaque(false);

        JButton edit =
            AppUtils.button(
                "Edit",
                AppTheme.BLUE
            );

        JButton delete =
            AppUtils.button(
                "Hapus",
                AppTheme.PEACH
            );

        edit.addActionListener(
            e -> editSelected()
        );

        delete.addActionListener(
            e -> deleteSelected()
        );

        actions.add(edit);
        actions.add(delete);

        panel.add(
            actions,
            BorderLayout.NORTH
        );

        panel.add(
            new JScrollPane(table),
            BorderLayout.CENTER
        );

        return panel;
    }

    private void editSelected() {
        int row =
            table.getSelectedRow();

        if (row < 0) {
            AppUtils.info(
                this,
                "Pilih anggaran yang ingin diedit."
            );
            return;
        }

        Budget budget =
            data.get(
                table.convertRowIndexToModel(row)
            );

        open(budget);
    }

    private void deleteSelected() {
        int row =
            table.getSelectedRow();

        if (row < 0) {
            AppUtils.info(
                this,
                "Pilih anggaran yang ingin dihapus."
            );
            return;
        }

        Budget budget =
            data.get(
                table.convertRowIndexToModel(row)
            );

        if (
            AppUtils.confirm(
                this,
                "Hapus anggaran kategori "
                + budget.getCategoryName()
                + "?"
            )
        ) {
            try {
                budgetRepo.delete(
                    budget.getId()
                );

                AppUtils.info(
                    this,
                    "Anggaran berhasil dihapus."
                );

                refresh();

            } catch (Exception e) {
                AppUtils.error(
                    this,
                    "Gagal menghapus anggaran.\n"
                    + e.getMessage()
                );
            }
        }
    }

    private void open(Budget budget) {
        Window window =
            SwingUtilities.getWindowAncestor(this);

        JDialog dialog =
            new JDialog(
                window,
                budget == null
                    ? "Tambah Anggaran"
                    : "Edit Anggaran",
                Dialog.ModalityType.APPLICATION_MODAL
            );

        dialog.setSize(430, 330);
        dialog.setLocationRelativeTo(this);

        JPanel root = new JPanel();

        root.setBackground(
            AppTheme.backgroundColor()
        );

        root.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 20, 20
            )
        );

        root.setLayout(
            new BoxLayout(
                root,
                BoxLayout.Y_AXIS
            )
        );

        JLabel title =
            new JLabel(
                budget == null
                    ? "Tambah Anggaran"
                    : "Edit Anggaran"
            );

        title.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                20
            )
        );

        title.setForeground(
            AppTheme.textColor()
        );

        root.add(title);
        root.add(
            Box.createVerticalStrut(16)
        );

        JLabel monthLabel =
            new JLabel("Bulan");

        monthLabel.setForeground(
            AppTheme.textColor()
        );

        root.add(monthLabel);

        JComboBox<String> dialogMonth =
            new JComboBox<>();

        YearMonth now =
            YearMonth.now();

        for (int i = -12; i <= 12; i++) {
            YearMonth month =
                now.plusMonths(i);

            dialogMonth.addItem(
                month.toString()
                + " - "
                + month.format(
                    monthFormatter
                )
            );
        }

        YearMonth selected =
            budget == null
                ? selectedMonth()
                : budget.getMonth();

        for (
            int i = 0;
            i < dialogMonth.getItemCount();
            i++
        ) {
            String item =
                dialogMonth.getItemAt(i);

            if (
                item.startsWith(
                    selected.toString()
                )
            ) {
                dialogMonth.setSelectedIndex(i);
                break;
            }
        }

        root.add(dialogMonth);
        root.add(
            Box.createVerticalStrut(10)
        );

        JLabel categoryLabel =
            new JLabel(
                "Kategori Pengeluaran"
            );

        categoryLabel.setForeground(
            AppTheme.textColor()
        );

        root.add(categoryLabel);

        JComboBox<Category> categoryBox =
            new JComboBox<>();

        try {
            for (
                Category category :
                categoryRepo.findAll()
            ) {
                if (
                    category.getType()
                    == TransactionType.PENGELUARAN
                ) {
                    categoryBox.addItem(
                        category
                    );
                }
            }

        } catch (Exception e) {
            AppUtils.error(
                this,
                "Gagal memuat kategori.\n"
                + e.getMessage()
            );

            return;
        }

        if (budget != null) {
            for (
                int i = 0;
                i < categoryBox.getItemCount();
                i++
            ) {
                Category category =
                    categoryBox.getItemAt(i);

                if (
                    category.getId()
                    == budget.getCategoryId()
                ) {
                    categoryBox.setSelectedIndex(i);
                    break;
                }
            }
        }

        root.add(categoryBox);
        root.add(
            Box.createVerticalStrut(10)
        );

        JLabel amountLabel =
            new JLabel(
                "Jumlah Anggaran"
            );

        amountLabel.setForeground(
            AppTheme.textColor()
        );

        root.add(amountLabel);

        JTextField amountField =
            new JTextField();

        amountField.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                34
            )
        );

        if (budget != null) {
            amountField.setText(
                String.valueOf(
                    budget.getAmount()
                )
            );
        }

        root.add(amountField);
        root.add(
            Box.createVerticalStrut(18)
        );

        JPanel buttons =
            new JPanel(
                new FlowLayout(
                    FlowLayout.RIGHT,
                    8,
                    0
                )
            );

        buttons.setOpaque(false);

        JButton cancel =
            AppUtils.button(
                "Batal",
                AppTheme.cardColor()
            );

        JButton save =
            AppUtils.button(
                "Simpan",
                AppTheme.YELLOW
            );

        cancel.addActionListener(
            e -> dialog.dispose()
        );

        save.addActionListener(e -> {
            try {
                String amountText =
                    amountField
                        .getText()
                        .trim();

                if (amountText.isEmpty()) {
                    throw new IllegalArgumentException(
                        "Jumlah anggaran wajib diisi."
                    );
                }

                long amount =
                    Long.parseLong(
                        amountText
                    );

                if (amount < 0) {
                    throw new IllegalArgumentException(
                        "Jumlah anggaran tidak boleh negatif."
                    );
                }

                Category category =
                    (Category)
                        categoryBox
                            .getSelectedItem();

                if (category == null) {
                    throw new IllegalArgumentException(
                        "Pilih kategori pengeluaran."
                    );
                }

                String monthValue =
                    (String)
                        dialogMonth
                            .getSelectedItem();

                YearMonth month =
                    YearMonth.parse(
                        monthValue.substring(0, 7)
                    );

                Budget value;

                if (budget == null) {

                    value =
                        new Budget(
                            month,
                            category.getId(),
                            amount
                        );

                    budgetRepo.insert(value);

                } else {

                    value =
                        new Budget(
                            budget.getId(),
                            month,
                            category.getId(),
                            category.getName(),
                            amount,
                            budget.getSpent()
                        );

                    budgetRepo.update(value);
                }

                AppUtils.info(
                    this,
                    "Anggaran berhasil disimpan."
                );

                dialog.dispose();
                refresh();

            } catch (
                NumberFormatException ex
            ) {

                AppUtils.error(
                    this,
                    "Jumlah anggaran harus berupa angka."
                );

            } catch (Exception ex) {

                AppUtils.error(
                    this,
                    "Tidak dapat menyimpan anggaran.\n"
                    + ex.getMessage()
                );
            }
        });

        buttons.add(cancel);
        buttons.add(save);

        root.add(buttons);

        dialog.setContentPane(root);

        dialog.setBackground(
            AppTheme.backgroundColor()
        );

        dialog.setVisible(true);
    }

    private void style() {
        table.setRowHeight(38);

        table.setFont(
            new Font(
                "SansSerif",
                Font.PLAIN,
                13
            )
        );

        table.getTableHeader().setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                13
            )
        );

        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);

        table.setBackground(
            AppTheme.cardColor()
        );

        table.setForeground(
            AppTheme.textColor()
        );

        table.setGridColor(
            AppTheme.isDarkMode()
                ? Color.decode("#444444")
                : new Color(235, 226, 205)
        );

        table.setSelectionBackground(
            AppTheme.YELLOW
        );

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
        new SwingWorker<List<Budget>, Void>() {

            @Override
            protected List<Budget> doInBackground()
                throws Exception {

                return budgetRepo.findByMonth(
                    selectedMonth()
                );
            }

            @Override
            protected void done() {
                try {
                    data = get();

                    String[] columns = {
                        "Kategori",
                        "Anggaran",
                        "Terpakai",
                        "Sisa",
                        "Persentase"
                    };

                    Object[][] rows =
                        new Object[
                            data.size()
                        ][columns.length];

                    for (
                        int i = 0;
                        i < data.size();
                        i++
                    ) {
                        Budget b =
                            data.get(i);

                        rows[i] =
                            new Object[] {
                                b.getCategoryName(),

                                AppUtils.money(
                                    b.getAmount()
                                ),

                                AppUtils.money(
                                    b.getSpent()
                                ),

                                AppUtils.money(
                                    b.getRemaining()
                                ),

                                String.format(
                                    "%.1f%%",
                                    b.getPercentage()
                                )
                            };
                    }

                    table.setModel(
                        new DefaultTableModel(
                            rows,
                            columns
                        ) {

                            @Override
                            public boolean isCellEditable(
                                int row,
                                int column
                            ) {
                                return false;
                            }
                        }
                    );

                    style();

                } catch (Exception e) {

                    AppUtils.error(
                        BudgetsPanel.this,
                        "Gagal memuat anggaran: "
                        + e.getMessage()
                    );
                }
            }
        }.execute();
    }
}