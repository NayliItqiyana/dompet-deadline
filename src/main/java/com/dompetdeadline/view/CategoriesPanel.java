package com.dompetdeadline.view;

import com.dompetdeadline.model.*;
import com.dompetdeadline.repository.CategoryRepository;
import com.dompetdeadline.util.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriesPanel extends JPanel {

    private final CategoryRepository repo;
    private final Runnable onRefresh;

    private final JTable table = new JTable();
    private List<Category> data = new ArrayList<>();

    public CategoriesPanel(
        CategoryRepository repo,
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
            new BorderLayout(
                0,
                16
            )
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

    private JPanel buildTableArea() {

        JPanel p =
            new JPanel(
                new BorderLayout(
                    0,
                    10
                )
            );

        p.setOpaque(false);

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

        JButton del =
            AppUtils.button(
                "Hapus",
                AppTheme.PEACH
            );

        edit.addActionListener(
            e -> editSelected()
        );

        del.addActionListener(
            e -> deleteSelected()
        );

        actions.add(edit);
        actions.add(del);

        p.add(
            actions,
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

    private void editSelected() {

        int row =
            table.getSelectedRow();

        if (row < 0) {

            AppUtils.info(
                this,
                "Pilih kategori yang ingin diedit."
            );

            return;
        }

        open(
            data.get(
                table.convertRowIndexToModel(row)
            )
        );
    }

    private void deleteSelected() {

        int row =
            table.getSelectedRow();

        if (row < 0) {

            AppUtils.info(
                this,
                "Pilih kategori yang ingin dihapus."
            );

            return;
        }

        Category c =
            data.get(
                table.convertRowIndexToModel(row)
            );

        if (
            AppUtils.confirm(
                this,
                "Hapus kategori " +
                c.getName() +
                "?"
            )
        ) {

            try {

                repo.delete(
                    c.getId()
                );

                AppUtils.info(
                    this,
                    "Kategori dihapus."
                );

                onRefresh.run();

            } catch (Exception e) {

                AppUtils.error(
                    CategoriesPanel.this,
                    "Kategori mungkin masih digunakan " +
                    "oleh transaksi.\n" +
                    e.getMessage()
                );
            }
        }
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

        JLabel t =
            new JLabel(
                "Kategori"
            );

        t.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                28
            )
        );

        t.setForeground(
            AppTheme.textColor()
        );

        x.add(t);

        JLabel s =
            new JLabel(
                "Atur kategori pemasukan dan pengeluaran."
            );

        s.setForeground(
            AppTheme.mutedColor()
        );

        x.add(s);

        p.add(
            x,
            BorderLayout.WEST
        );

        JButton add =
            AppUtils.button(
                "Tambah Kategori",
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

    private void style() {

        table.setRowHeight(38);

        table.setAutoCreateRowSorter(true);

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

        new SwingWorker<List<Category>, Void>() {

            protected List<Category> doInBackground()
                throws Exception {

                return repo.findAll();
            }

            protected void done() {

                try {

                    data = get();

                    String[] c = {
                        "Nama",
                        "Jenis"
                    };

                    Object[][] r =
                        new Object[
                            data.size()
                        ][2];

                    for (
                        int i = 0;
                        i < data.size();
                        i++
                    ) {

                        r[i][0] =
                            data.get(i).getName();

                        r[i][1] =
                            data.get(i).getType();
                    }

                    table.setModel(
                        new javax.swing.table.DefaultTableModel(
                            r,
                            c
                        ) {

                            public boolean isCellEditable(
                                int a,
                                int b
                            ) {
                                return false;
                            }
                        }
                    );

                    style();

                } catch (Exception e) {

                    AppUtils.error(
                        CategoriesPanel.this,
                        "Gagal memuat kategori: " +
                        e.getMessage()
                    );
                }
            }

        }.execute();
    }

    private void open(Category c) {

        String name =
            JOptionPane.showInputDialog(
                this,
                "Nama kategori:",
                c == null
                    ? ""
                    : c.getName()
            );

        if (name == null) {
            return;
        }

        name = name.trim();

        if (name.isEmpty()) {

            AppUtils.error(
                CategoriesPanel.this,
                "Nama kategori tidak boleh kosong."
            );

            return;
        }

        TransactionType type =
            (TransactionType)
            JOptionPane.showInputDialog(
                this,
                "Jenis kategori:",
                "Jenis",
                JOptionPane.QUESTION_MESSAGE,
                null,
                TransactionType.values(),
                c == null
                    ? TransactionType.PENGELUARAN
                    : c.getType()
            );

        if (type == null) {
            return;
        }

        try {

            if (c == null) {

                repo.insert(
                    new Category(
                        name,
                        type
                    )
                );

            } else {

                c.setName(name);
                c.setType(type);

                repo.update(c);
            }

            AppUtils.info(
                this,
                "Kategori berhasil disimpan."
            );

            onRefresh.run();

        } catch (Exception e) {

            AppUtils.error(
                CategoriesPanel.this,
                "Kategori tidak dapat disimpan.\n" +
                e.getMessage()
            );
        }
    }
}