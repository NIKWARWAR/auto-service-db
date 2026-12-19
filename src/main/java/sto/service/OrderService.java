package sto.service;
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
public class OrderService {
    private final Database database;
    public OrderService(Database database){
        this.database=database;
    }
    public int createOrder(int carId,UserSession session,Map<Integer,Integer> cart)throws Exception{
        int cid=carId,owner;
        try(var p=database.stmt("SELECT client_id FROM Cars WHERE id=?",cid);var r=p.executeQuery()){
            if(!r.next())throw new IllegalArgumentException("Автомобиль не найден");
            owner=r.getInt(1);
        }
        if(session.role().equals("CLIENT")&&owner!=session.client())throw new IllegalArgumentException("Чужой автомобиль");
        int emp=session.employee();
        if(emp==0){
            try(var p=database.stmt("SELECT min(id) FROM Employees");var r=p.executeQuery()){
                r.next();
                emp=r.getInt(1);
            }
        }
        database.db.setAutoCommit(false);
        try{
            database.exec("INSERT INTO Orders(client_id,car_id,employee_id,status) VALUES(?,?,?,'Принят')",owner,cid,emp);
            int oid;
            try(var p=database.stmt("SELECT last_insert_rowid()");var r=p.executeQuery()){
                r.next();
                oid=r.getInt(1);
            }
            for(var e:cart.entrySet())database.exec("INSERT INTO Order_Services(order_id,service_id,quantity,fixed_price) SELECT ?,id,?,price FROM Services WHERE id=?",oid,e.getValue(),e.getKey());
            database.exec("UPDATE Orders SET total_cost=(SELECT sum(quantity*fixed_price) FROM Order_Services WHERE order_id=?) WHERE id=?",oid,oid);
            database.db.commit();
            return oid;
        }
        catch(Exception e){
            database.db.rollback();
            throw e;
        }
        finally{
            database.db.setAutoCommit(true);
        }
    }
}
