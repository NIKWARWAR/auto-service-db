package sto;
import javax.swing.*;
import sto.ui.MainFrame;
public class Main {
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            try{
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());new MainFrame().setVisible(true);
            }
            catch(Exception e){
                JOptionPane.showMessageDialog(null,e.toString());
            }
        }
        );
    }
}
