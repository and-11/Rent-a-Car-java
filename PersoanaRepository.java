import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class PersoanaRepository implements GenericRepository<Persoana, String> {

    private static PersoanaRepository instance;

    private PersoanaRepository() {}

    public static PersoanaRepository getInstance() {
        if (instance == null) {
            instance = new PersoanaRepository();
        }
        return instance;
    }

    @Override
    public void create(Persoana p) {
        String sql = "INSERT INTO persoane (cnp, nume, tip_persoana, salariu, functie, numar_permis) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, p.getCnp());
            pstmt.setString(2, p.getNume());
            
            if (p instanceof Angajat) {
                pstmt.setString(3, "ANGAJAT");
                pstmt.setDouble(4, ((Angajat) p).getSalariu());
                pstmt.setString(5, ((Angajat) p).getFunctie());
                pstmt.setNull(6, java.sql.Types.VARCHAR);
            } else if (p instanceof Client) {
                pstmt.setString(3, "CLIENT");
                pstmt.setNull(4, java.sql.Types.DOUBLE);
                pstmt.setNull(5, java.sql.Types.VARCHAR);
                pstmt.setString(6, ((Client) p).getNumarPermis());
            }
            
            pstmt.executeUpdate();
            System.out.println("Persoana " + p.getNume() + " a fost salvata in baza de date.");
            
            AuditService.getInstance().logAction("Creare Persoana");
            
        } catch (SQLException e) {
            System.err.println("Eroare la salvarea persoanei: " + e.getMessage());
        }
    }

    @Override
    public Optional<Persoana> read(String id) {
        String sql = "SELECT * FROM persoane WHERE cnp = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String nume = rs.getString("nume");
                    String tip = rs.getString("tip_persoana");
                    
                    
                    AuditService.getInstance().logAction("Citire Persoana");
                    
                    if ("ANGAJAT".equals(tip)) {
                        double salariu = rs.getDouble("salariu");
                        String functie = rs.getString("functie");
                        return Optional.of(new Angajat(nume, id, salariu, functie));
                    } else if ("CLIENT".equals(tip)) {
                        String numarPermis = rs.getString("numar_permis");
                        return Optional.of(new Client(nume, id, numarPermis));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Eroare la citirea persoanei: " + e.getMessage());
        }
        
        return Optional.empty();
    }

    @Override
    public void update(Persoana p) {
        String sql = "UPDATE persoane SET nume = ?, tip_persoana = ?, salariu = ?, functie = ?, numar_permis = ? WHERE cnp = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, p.getNume());
            
            if (p instanceof Angajat) {
                pstmt.setString(2, "ANGAJAT");
                pstmt.setDouble(3, ((Angajat) p).getSalariu());
                pstmt.setString(4, ((Angajat) p).getFunctie());
                pstmt.setNull(5, java.sql.Types.VARCHAR);
            } else if (p instanceof Client) {
                pstmt.setString(2, "CLIENT");
                pstmt.setNull(3, java.sql.Types.DOUBLE);
                pstmt.setNull(4, java.sql.Types.VARCHAR);
                pstmt.setString(5, ((Client) p).getNumarPermis());
            }
            
            pstmt.setString(6, p.getCnp());
            
            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Persoana " + p.getNume() + " a fost actualizata.");

                AuditService.getInstance().logAction("Actualizare Persoana");
            } else {
                System.out.println("Nu s-a gasit persoana cu CNP " + p.getCnp() + " pentru actualizare.");
            }
            
        } catch (SQLException e) {
            System.err.println("Eroare la actualizarea persoanei: " + e.getMessage());
        }
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM persoane WHERE cnp = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, id);
            int rowsDeleted = pstmt.executeUpdate();
            
            if (rowsDeleted > 0) {
                System.out.println("Persoana cu CNP " + id + " a fost stearsa.");
                
                AuditService.getInstance().logAction("Stergere Persoana");
            } else {
                System.out.println("Nu s-a gasit nicio persoana cu CNP " + id + ".");
            }
            
        } catch (SQLException e) {
            System.err.println("Eroare la stergerea persoanei: " + e.getMessage());
        }
    }
}