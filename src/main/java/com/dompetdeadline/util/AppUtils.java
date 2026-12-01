package com.dompetdeadline.util;

import com.dompetdeadline.model.Transaction;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Utilitas umum UI, format uang/tanggal, dan ekspor CSV. */
public final class AppUtils {
    private AppUtils() {}
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static String money(long value) { return "Rp" + NumberFormat.getNumberInstance(new Locale("id", "ID")).format(value); }
    public static long parseMoney(String text) { return Long.parseLong(text.replaceAll("[^0-9]", "")); }
    public static LocalDate date(String text) { return LocalDate.parse(text.trim(), DATE); }
    public static LocalDateTime dateTime(String text) { return LocalDateTime.parse(text.trim(), DATE_TIME); }
    public static JLabel label(String text) { JLabel l=new JLabel(text); l.setForeground(AppTheme.MUTED); l.setFont(new Font("SansSerif",Font.PLAIN,13)); return l; }
    public static JButton button(String text, Color bg) { JButton b=new JButton(text); b.setBackground(bg); b.setForeground(AppTheme.TEXT); b.setFocusPainted(false); b.setBorder(BorderFactory.createEmptyBorder(10,16,10,16)); b.setFont(new Font("SansSerif",Font.BOLD,13)); return b; }
    public static void info(Component parent,String msg) { JOptionPane.showMessageDialog(parent,msg,"Dompet Deadline",JOptionPane.INFORMATION_MESSAGE); }
    public static boolean confirm(Component parent,String msg) { return JOptionPane.showConfirmDialog(parent,msg,"Konfirmasi",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION; }
    public static void error(Component parent,String msg) { JOptionPane.showMessageDialog(parent,msg,"Terjadi Kesalahan",JOptionPane.ERROR_MESSAGE); }
    public static void exportCsv(File file,List<Transaction> rows) throws IOException {
        try(BufferedWriter w=new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            w.write("tanggal,kategori,jenis,jumlah,tugas terkait,catatan\n");
            for(Transaction t:rows) w.write(q(t.getDate().toString())+","+q(t.getCategoryName())+","+q(t.getType().name())+","+t.getAmount()+","+q(t.getTaskTitle())+","+q(t.getNote())+"\n");
        }
    }
    private static String q(String s) { return s==null?"":"\""+s.replace("\"","\"\"")+"\""; }
}
