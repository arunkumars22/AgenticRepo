import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;

public class BadPerformanceExample {

    private static List<String> cache = new ArrayList<>(); // Memory leak

    public static void main(String[] args) throws Exception {

        // 1. Unnecessary object creation in loop
        for (int i = 0; i < 100000; i++) {
            String data = new String("Item" + i); // creates new objects always
            processData(data);
        }

        // 2. DB connection for every query (expensive)
        for (int i = 0; i < 500; i++) {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/test","root","password");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM big_table"); // fetches entire table

            while (rs.next()) {
                System.out.println(rs.getString("name")); // Slow IO in loop
            }

            // Forgot to close resources → connection leak
        }

        // 3. Using synchronized for no reason → thread contention
        BadPerformanceExample example = new BadPerformanceExample();
        Thread t1 = new Thread(() -> example.doWork());
        Thread t2 = new Thread(() -> example.doWork());
        t1.start();
        t2.start();

        // 4. Inefficient data structure usage
        Vector<Integer> vector = new Vector<>(); // synchronized, slow
        for (int i = 0; i < 100000; i++) {
            vector.add(i); // unnecessary synchronization
        }

        // 5. Large recursion causing stack overflow
        try {
            recursiveMethod(1);
        } catch (StackOverflowError e) {
            System.out.println("Recursion failed!");
        }
    }

    private static void processData(String s) {
        // 6. Expensive string concatenation in loop
        String result = "";
        for (int i = 0; i < 1000; i++) {
            result += s + i;  // Creates many String objects
        }

        // 7. Growing global cache without cleanup (memory leak)
        cache.add(result);
    }

    // 8. Unnecessary synchronized block
    public synchronized void doWork() {
        try {
            Thread.sleep(1000); // blocks thread
        } catch (Exception e) {}
    }

    // 9. Deep recursion
    public static void recursiveMethod(int count) {
        recursiveMethod(count + 1);
    }
}
