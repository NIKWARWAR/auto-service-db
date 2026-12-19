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
public class MainFrame extends JFrame {
    final Database database;
    final TableRepository repo;
    final UiSupport ui;
    final CartService cart=new CartService();
    UserSession session;
    final LoginView loginView;
    final TableView tableView;
    final CartView cartView;
    final OrdersView ordersView;
    public MainFrame()throws Exception {
        super("СТО • Автосервис");
        database=new Database();
        repo=new TableRepository(database);
        ui=new UiSupport(this);
        loginView=new LoginView(this,new AuthService(database));
        tableView=new TableView(this);
        cartView=new CartView(this);
        ordersView=new OrdersView(this);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050,650);
        setLocationRelativeTo(null);
        loginView.login();
    }
    public void home()throws Exception{
        JPanel root=new JPanel(new BorderLayout(8,8));
        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Автосервис | "+session.role()));
        top.add(ui.button("Выход",loginView::login));
        root.add(top,BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane();
        boolean staff=!session.role().equals("CLIENT"),admin=session.role().equals("ADMIN");
        tabs.addTab("Услуги",tableView.table("Services",new String[]{
            "name","description","price"
        }
        ,admin,"",true));
        if(staff){
            tabs.addTab("Клиенты",tableView.table("Clients",new String[]{
                "full_name","phone","email"
            }
            ,true,"",false));
            tabs.addTab("Автомобили",tableView.table("Cars",new String[]{
                "client_id","brand","model","year","vin","license_plate"
            }
            ,true,"",false));
        }
        else tabs.addTab("Мои автомобили",tableView.table("Cars",new String[]{
            "client_id","brand","model","year","vin","license_plate"
        }
        ,false," WHERE client_id="+session.client(),false));
        if(admin){
            tabs.addTab("Сотрудники",tableView.table("Employees",new String[]{
                "position_id","full_name","phone","hire_date"
            }
            ,true,"",false));
            tabs.addTab("Должности",tableView.table("Positions",new String[]{
                "title","base_salary"
            }
            ,true,"",false));
            tabs.addTab("Пользователи",tableView.table("Users",new String[]{
                "username","role_id","employee_id","client_id"
            }
            ,false,"",false));
        }
        tabs.addTab("Заказы",ordersView.orders(staff));
        root.add(tabs);
        setContentPane(root);
        revalidate();
        repaint();
    }
}
