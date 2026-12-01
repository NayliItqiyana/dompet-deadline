package com.dompetdeadline;
import com.dompetdeadline.util.AppTheme; import com.dompetdeadline.view.MainFrame; import javax.swing.*;
public class Main {public static void main(String[] args){SwingUtilities.invokeLater(()->{AppTheme.install();try{new MainFrame().setVisible(true);}catch(Exception e){e.printStackTrace();JOptionPane.showMessageDialog(null,"Aplikasi gagal dimulai:\n"+e.getMessage(),"Dompet Deadline",JOptionPane.ERROR_MESSAGE);}});}}
