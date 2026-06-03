import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class DaunaRepository implements GenericRepository<Dauna, Integer> {

    private static DaunaRepository instance;

    private DaunaRepository() {}

    public static DaunaRepository getInstance() {
        if (instance == null) {
            instance = new DaunaRepository();
        }
        return instance;
    }

    @Override
    public void create(Dauna d) {
        String sql = "INSERT INTO daune (masina_numar, cost_reparatie, descriere) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, d.getMasina().getNumarInmatriculare());
            pstmt.setDouble(2, d.getCostReparatie());
            pstmt.setString(3, d.getDescriere());
            
            pstmt.executeUpdate();
            System.out.println("Dauna a fost salvata in baza de date.");
            
            AuditService.getInstance().logAction("Creare Dauna");
            
        } catch (SQLException e) {
            System.err.println("Eroare la salvarea daunei: " + e.getMessage());
        }
    }

    @Override
    public Optional<Dauna> read(Integer id) {
        String sql = "SELECT * FROM daune WHERE id = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String masinaNumar = rs.getString("masina_numar");
                    double costReparatie = rs.getDouble("cost_reparatie");
                    String descriere = rs.getString("descriere");
                    
                    AuditService.getInstance().logAction("Citire Dauna");
                    
                    Optional<Masina> masinaOpt = MasinaRepository.getInstance().read(masinaNumar);
                    
                    if (masinaOpt.isPresent()) {
                        Masina masina = masinaOpt.get();
                        Dauna dauna = new Dauna(id, masina, costReparatie, descriere);
                        return Optional.of(dauna);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Eroare la citirea daunei: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    @Override
    public void update(Dauna d) {
        String sql = "UPDATE daune SET masina_numar = ?, cost_reparatie = ?, descriere = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, d.getMasina().getNumarInmatriculare());
            pstmt.setDouble(2, d.getCostReparatie());
            pstmt.setString(3, d.getDescriere());
            pstmt.setInt(4, d.getId());
            
            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Dauna #" + d.getId() + " a fost actualizata.");
                AuditService.getInstance().logAction("Actualizare Dauna");
            } else {
                System.out.println("Nu s-a gasit dauna #" + d.getId() + " pentru actualizare.");
            }
            
        } catch (SQLException e) {
            System.err.println("Eroare la actualizarea daunei: " + e.getMessage());
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM daune WHERE id = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rowsDeleted = pstmt.executeUpdate();
            
            if (rowsDeleted > 0) {
                System.out.println("Dauna #" + id + " a fost stearsa.");
                AuditService.getInstance().logAction("Stergere Dauna");
            } else {
                System.out.println("Nu s-a gasit nicio dauna cu ID-ul #" + id + ".");
            }
            
        } catch (SQLException e) {
            System.err.println("Eroare la stergerea daunei: " + e.getMessage());
        }
    }
}