package sto.database;
import java.sql.*;
public class Database {
    public final Connection db;
    public Database() throws Exception {
        if(!java.nio.file.Files.isRegularFile(java.nio.file.Path.of("database/auto_service.db"))) throw new IllegalStateException("Запустите из корня проекта");
        db=DriverManager.getConnection("jdbc:sqlite:database/auto_service.db");
        exec("PRAGMA foreign_keys=ON");
    }
    public PreparedStatement stmt(String sql,Object... args)throws SQLException{
        PreparedStatement p=db.prepareStatement(sql);
        for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);
        return p;
    }
    public void exec(String sql,Object... args)throws SQLException{
        try(var p=stmt(sql,args)){
            p.executeUpdate();
        }
    }
}
