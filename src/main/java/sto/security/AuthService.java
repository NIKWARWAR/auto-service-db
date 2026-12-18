package sto.security;
import sto.database.Database;
import sto.model.UserSession;
public class AuthService {
    private final Database database;
    public AuthService(Database database){
        this.database=database;
    }
    public UserSession login(String username,char[] password)throws Exception {
        try(var q=database.stmt("SELECT u.*,r.name FROM Users u JOIN Roles r ON r.id=u.role_id WHERE username=?",username.trim());var r=q.executeQuery()){
            if(!r.next()||!PasswordService.verify(password,r.getString("password_hash")))throw new IllegalArgumentException("Неверный логин или пароль");
            return new UserSession(r.getString("name"),r.getInt("client_id"),r.getInt("employee_id"));
        }
    }
}
