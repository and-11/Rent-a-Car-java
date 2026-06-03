import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class ContractRepository implements GenericRepository<ContractInchiriere, Integer> {

    private static ContractRepository instance;

    private ContractRepository() {}

    public static ContractRepository getInstance() {
        if (instance == null) {
            instance = new ContractRepository();
        }
        return instance;
    }

    @Override
    public void create(ContractInchiriere c) {
        String sql = "INSERT INTO contracte (client_cnp, masina_numar, angajat_cnp, zile, cost_total) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, c.getClient().getCnp());
            pstmt.setString(2, c.getMasina().getNumarInmatriculare());
            pstmt.setString(3, c.getAngajat().getCnp());
            pstmt.setInt(4, c.getZile());
            pstmt.setDouble(5, c.getCostTotal());
            
            pstmt.executeUpdate();
            System.out.println("Contractul a fost salvat in baza de date.");
            
            AuditService.getInstance().logAction("Creare Contract");
            
        } catch (SQLException e) {
            System.err.println("Eroare la salvarea contractului: " + e.getMessage());
        }
    }

    @Override
    public Optional<ContractInchiriere> read(Integer id) {
        String sql = "SELECT * FROM contracte WHERE id = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String clientCnp = rs.getString("client_cnp");
                    String masinaNumar = rs.getString("masina_numar");
                    String angajatCnp = rs.getString("angajat_cnp");
                    int zile = rs.getInt("zile");
                    double costTotal = rs.getDouble("cost_total");
                    
                    AuditService.getInstance().logAction("Citire Contract");
                    
                    
                    Optional<Persoana> clientOpt = PersoanaRepository.getInstance().read(clientCnp);
                    Optional<Masina> masinaOpt = MasinaRepository.getInstance().read(masinaNumar);
                    Optional<Persoana> angajatOpt = PersoanaRepository.getInstance().read(angajatCnp);
                    
                    if (clientOpt.isPresent() && masinaOpt.isPresent() && angajatOpt.isPresent()) {
                        Client client = (Client) clientOpt.get();
                        Masina masina = masinaOpt.get();
                        Angajat angajat = (Angajat) angajatOpt.get();
                        
                        ContractInchiriere contract = new ContractInchiriere(id, client, masina, angajat, zile, costTotal);
                        return Optional.of(contract);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Eroare la citirea contractului: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    @Override
    public void update(ContractInchiriere c) {
        String sql = "UPDATE contracte SET client_cnp = ?, masina_numar = ?, angajat_cnp = ?, zile = ?, cost_total = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, c.getClient().getCnp());
            pstmt.setString(2, c.getMasina().getNumarInmatriculare());
            pstmt.setString(3, c.getAngajat().getCnp());
            pstmt.setInt(4, c.getZile());
            pstmt.setDouble(5, c.getCostTotal());
            pstmt.setInt(6, c.getId());
            
            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Contractul #" + c.getId() + " a fost actualizat.");
                AuditService.getInstance().logAction("Actualizare Contract");
            } else {
                System.out.println("Nu s-a gasit contractul #" + c.getId() + ".");
            }
            
        } catch (SQLException e) {
            System.err.println("Eroare la actualizarea contractului: " + e.getMessage());
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM contracte WHERE id = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rowsDeleted = pstmt.executeUpdate();
            
            if (rowsDeleted > 0) {
                System.out.println("Contractul #" + id + " a fost sters.");
                AuditService.getInstance().logAction("Stergere Contract");
            } else {
                System.out.println("Nu s-a gasit niciun contract cu ID-ul #" + id + ".");
            }
            
        } catch (SQLException e) {
            System.err.println("Eroare la stergerea contractului: " + e.getMessage());
        }
    }
}