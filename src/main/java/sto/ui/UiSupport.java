package sto.ui;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.*;
import sto.database.Database;
import sto.repo.TableRepository;
import sto.security.AuthService;
import sto.model.UserSession;
import sto.service.CartService;
public class UiSupport {
    private final JFrame frame;
    public UiSupport(JFrame frame){
        this.frame=frame;
    }
    public interface Task{
        void run()throws Exception;
    }
    public void safe(Task t){
        try{
            t.run();
        }
        catch(Exception e){
            JOptionPane.showMessageDialog(frame,e.getMessage(),"Ошибка",JOptionPane.ERROR_MESSAGE);
        }
    }
    public JButton button(String name,Task t){
        JButton b=new JButton(name);
        b.addActionListener(e->safe(t));
        return b;
    }
    public int selected(JTable t){
        if(t.getSelectedRow()<0)throw new IllegalArgumentException("Выберите строку");
        return ((Number)t.getValueAt(t.getSelectedRow(),0)).intValue();
    }
}
