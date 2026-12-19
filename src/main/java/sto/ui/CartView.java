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
public class CartView {
    private final MainFrame frame;
    private final sto.service.OrderService orders;
    private final Map<Integer,Integer> cart;
    public CartView(MainFrame frame){
        this.frame=frame;
        orders=new sto.service.OrderService(frame.database);
        cart=frame.cart.items;
    }
    public void checkout()throws Exception{
        if(cart.isEmpty())throw new IllegalArgumentException("Корзина пуста");
        StringBuilder s=new StringBuilder();
        for(var e:cart.entrySet()){
            try(var p=frame.database.stmt("SELECT name,price FROM Services WHERE id=?",e.getKey());var r=p.executeQuery()){
                if(r.next())s.append(r.getString(1)).append(" × ").append(e.getValue()).append(" = ").append(r.getDouble(2)*e.getValue()).append(" руб.\n");
            }
        }
        String[] opts={
            "Оформить","Очистить","Назад"
        }
        ;
        int choice=JOptionPane.showOptionDialog(frame,s.toString(),"Корзина",0,1,null,opts,opts[0]);
        if(choice==1){
            cart.clear();
            return;
        }
        if(choice!=0)return;
        String car=JOptionPane.showInputDialog(frame,"ID автомобиля (см. вкладку Автомобили)");
        if(car==null)return;
        int oid=orders.createOrder(Integer.parseInt(car),frame.session,cart);
        cart.clear();
        JOptionPane.showMessageDialog(frame,"Заказ №"+oid+" создан");
    }
}
