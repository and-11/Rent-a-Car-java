import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditService {

    private static AuditService instance;
    private final String fisierLog = "audit.csv";

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AuditService() {
    }

    public static AuditService getInstance() {
        if (instance == null) {
            instance = new AuditService();
        }
        return instance;
    }

    public void logAction(String numeActiune) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fisierLog, true))) {
            
            String timestamp = LocalDateTime.now().format(formatter);
            writer.write(numeActiune + "," + timestamp);
            writer.newLine(); 
            
        } catch (IOException e) {
            System.err.println("Eroare la scrierea in fisierul de audit: " + e.getMessage());
        }
    }
}