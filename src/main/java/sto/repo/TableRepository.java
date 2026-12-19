package sto.repo;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.util.*;
import sto.database.Database;
public class TableRepository {
    private final Database database;
    public TableRepository(Database database){
        this.database=database;
    }
    public DefaultTableModel model(String sql)throws Exception{
        try(var p=database.stmt(sql);var r=p.executeQuery()){
            var m=r.getMetaData();
            String[] cols=new String[m.getColumnCount()];
            for(int i=0;i<cols.length;i++)cols[i]=m.getColumnLabel(i+1);
            DefaultTableModel t=new DefaultTableModel(cols,0){
                public boolean isCellEditable(int r,int c){
                    return false;
                }
                public Class<?> getColumnClass(int c){
                    for(int i=0;i<getRowCount();i++){
                        Object v=getValueAt(i,c);
                        if(v!=null)return v.getClass();
                    }
                    return Object.class;
                }
            }
            ;
            while(r.next()){
                Object[] row=new Object[cols.length];
                for(int i=0;i<row.length;i++)row[i]=r.getObject(i+1);
                t.addRow(row);
            }
            return t;
        }
    }
    public void save(String name,String[] cols,Integer id,Object[] a)throws Exception {
        if(id==null)database.exec("INSERT INTO "+name+"("+String.join(",",cols)+") VALUES("+String.join(",",Collections.nCopies(cols.length,"?"))+")",a);
        else{
            a[cols.length]=id;
            database.exec("UPDATE "+name+" SET "+String.join("=?,",cols)+"=? WHERE id=?",a);
        }
    }
    public void delete(String name, int id) throws Exception {
        if (!Set.of("Clients", "Cars").contains(name)) {
            throw new IllegalArgumentException(
                    "Удаление из этой таблицы запрещено");
        }

        try {
            database.exec("DELETE FROM " + name + " WHERE id=?", id);
        } catch (SQLException e) {
            if (e.getErrorCode() == 19) {
                throw new IllegalArgumentException(
                        "Нельзя удалить запись: она связана с другими данными", e);
            }
            throw e;
        }
    }
}
