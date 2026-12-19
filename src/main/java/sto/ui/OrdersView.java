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
public class OrdersView {
    private final MainFrame frame;
    public OrdersView(MainFrame frame){
        this.frame=frame;
    }
    public JPanel orders(boolean staff)throws Exception{
        String sql="SELECT id,client_id,car_id,employee_id,created_at,status,total_cost FROM Orders"+(staff?"":" WHERE client_id="+frame.session.client());
        JTable t=new JTable(frame.repo.model(sql));
        t.setAutoCreateRowSorter(true);
        JPanel p=new JPanel(new BorderLayout());
        JPanel b=new JPanel();
        b.add(frame.ui.button("Обновить",()->t.setModel(frame.repo.model(sql))));
        b.add(frame.ui.button("Состав заказа",()->{
            int id=frame.ui.selected(t);JOptionPane.showMessageDialog(frame,new JScrollPane(new JTable(frame.repo.model("SELECT s.name,os.quantity,os.fixed_price FROM Order_Services os JOIN Services s ON s.id=os.service_id WHERE os.order_id="+id))));
        }
        ));
        if(staff)b.add(frame.ui.button("Изменить статус",()->{
            int id=frame.ui.selected(t);String status=(String)JOptionPane.showInputDialog(frame,"Статус","Заказ",1,null,new String[]{
                "Принят","В работе","Готов","Выдан","Отменён"
            }
            ,"В работе");if(status!=null){
                frame.database.exec("UPDATE Orders SET status=? WHERE id=?",status,id);t.setModel(frame.repo.model(sql));
            }
        }
        ));
        p.add(b,BorderLayout.NORTH);
        p.add(new JScrollPane(t));
        return p;
    }
}
