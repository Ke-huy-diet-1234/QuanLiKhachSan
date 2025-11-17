
import ui.*;
import  database.*;
public class Main {
    public static void main(String[] args) {

    DatabaseManager.createDatabase();
        new LoginUI(); // Mở giao diện đăng nhập
    }
}
