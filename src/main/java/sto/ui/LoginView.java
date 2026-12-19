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
public class LoginView {
    private final MainFrame frame;
    private final AuthService auth;
    public LoginView(MainFrame frame,AuthService auth){
        this.frame=frame;
        this.auth=auth;
    }
    public void login(){
        frame.cart.items.clear();
        frame.session=null;
        JPanel p=new JPanel(new GridBagLayout());
        JPanel f=new JPanel(new GridLayout(0,1,8,8));
        JTextField u=new JTextField(22);
        JPasswordField pw=new JPasswordField();
        f.add(new JLabel("ИС Автосервис — вход"));
        f.add(new JLabel("Логин"));
        f.add(u);
        f.add(new JLabel("Пароль"));
        f.add(pw);
        f.add(frame.ui.button("Войти",()->{
            frame.session=auth.login(u.getText(),pw.getPassword());frame.home();
        }
        ));
        p.add(f);
        frame.setContentPane(p);
        frame.revalidate();
        frame.repaint();
    }
}
