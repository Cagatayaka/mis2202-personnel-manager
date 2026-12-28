import com.hrms.datastructures.DataManager;
import com.hrms.file.FileManager;
import com.hrms.models.Employee;
import java.nio.file.Files;

public class RoundTrip {
    public static void main(String[] args) throws Exception {
        var store = DataManager.getInstance();
        var file = Files.createTempFile("personnel-test", ".bin");
        try {
            var example = new Employee("T1", "Test Ç", "Design", "Lead", 1200);
            store.addEmployee(example);
            new FileManager().saveToFile(store, file.toFile());
            store.clear();
            new FileManager().loadFromFile(store, file.toFile());
            if (store.getAllEmployees().size() != 1 ||
                    !example.toString().equals(store.getEmployee("T1").toString()))
                throw new AssertionError("Record changed after reload");
            System.out.println("Compressed record round trip passed");
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
