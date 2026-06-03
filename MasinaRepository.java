import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

public class MasinaRepository implements GenericRepository<Masina, String> {
    
    private static MasinaRepository instance;

    private MasinaRepository() {}

    public static MasinaRepository getInstance() {
        if (instance == null) {
            instance = new MasinaRepository();
        }
        return instance;
    }

    @Override
    public void create(Masina m) {
        String sql = "INSERT INTO masini (numar_inmatriculare, marca, pret_pe_zi, disponibila, tip_masina, autonomie_baterie, consum_combustibil) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, m.getNumarInmatriculare());
            pstmt.setString(2, m.getMarca());
            pstmt.setDouble(3, m.getPretPeZi());
            pstmt.setBoolean(4, m.isDisponibila());
            
            if (m instanceof MasinaElectrica) {
                pstmt.setString(5, "ELECTRICA");
                pstmt.setInt(6, ((MasinaElectrica) m).getAutonomieBaterie());
                pstmt.setNull(7, java.sql.Types.DOUBLE);
            } else if (m instanceof MasinaNormala) {
                pstmt.setString(5, "NORMALA");
                pstmt.setNull(6, java.sql.Types.INTEGER);
                pstmt.setDouble(7, ((MasinaNormala) m).getConsumCombustibil());
            }
            
            pstmt.executeUpdate();
            System.out.println("Masina " + m.getNumarInmatriculare() + " a fost salvata in baza de date!");
            
            AuditService.getInstance().logAction("Creare Masina");
            
        } catch (SQLException e) {
            System.err.println("Eroare la salvarea masinii: " + e.getMessage());
        }
    }

    @Override
    public Optional<Masina> read(String id) {
        String sql = "SELECT * FROM masini WHERE numar_inmatriculare = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String marca = rs.getString("marca");
                    double pret = rs.getDouble("pret_pe_zi");
                    boolean disponibila = rs.getBoolean("disponibila");
                    String tip = rs.getString("tip_masina");
                    
                    AuditService.getInstance().logAction("Citire Masina");
                    
                    Masina masina = null;
                    
                    if ("ELECTRICA".equals(tip)) {
                        int autonomie = rs.getInt("autonomie_baterie");
                        masina = new MasinaElectrica(id, marca, pret, autonomie);
                    } else if ("NORMALA".equals(tip)) {
                        double consum = rs.getDouble("consum_combustibil");
                        masina = new MasinaNormala(id, marca, pret, consum);
                    }
                    
                    if (masina != null) {
                        masina.setDisponibila(disponibila);
                        return Optional.of(masina);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Eroare la citirea masinii: " + e.getMessage());
        }
        
        return Optional.empty(); 
    }

    @Override
    public void update(Masina m) {
        String sql = "UPDATE masini SET marca = ?, pret_pe_zi = ?, disponibila = ?, tip_masina = ?, autonomie_baterie = ?, consum_combustibil = ? WHERE numar_inmatriculare = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, m.getMarca());
            pstmt.setDouble(2, m.getPretPeZi());
            pstmt.setBoolean(3, m.isDisponibila());
            
            if (m instanceof MasinaElectrica) {
                pstmt.setString(4, "ELECTRICA");
                pstmt.setInt(5, ((MasinaElectrica) m).getAutonomieBaterie());
                pstmt.setNull(6, java.sql.Types.DOUBLE);
            } else if (m instanceof MasinaNormala) {
                pstmt.setString(4, "NORMALA");
                pstmt.setNull(5, java.sql.Types.INTEGER);
                pstmt.setDouble(6, ((MasinaNormala) m).getConsumCombustibil());
            }
            
            pstmt.setString(7, m.getNumarInmatriculare());
            
            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Masina " + m.getNumarInmatriculare() + " a fost actualizata.");
                AuditService.getInstance().logAction("Actualizare Masina");
            } else {
                System.out.println("Nu s-a gasit masina " + m.getNumarInmatriculare() + " pentru actualizare.");
            }
            
        } catch (SQLException e) {
            System.err.println("Eroare la actualizarea masinii: " + e.getMessage());
        }
    }


    @Override
    public void delete(String id) {
        String sql = "DELETE FROM masini WHERE numar_inmatriculare = ?";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, id);
            int rowsDeleted = pstmt.executeUpdate();
            
            if (rowsDeleted > 0) {
                System.out.println("Masina " + id + " a fost stearsa din baza de date.");
                AuditService.getInstance().logAction("Stergere Masina");
            } else {
                System.out.println("Nu s-a gasit nicio masina cu numarul " + id + ".");
            }
            
        } catch (SQLException e) {
            System.err.println("Eroare la stergerea masinii: " + e.getMessage());
        }
    }

        public List<Masina> readAll() {
        List<Masina> masini = new ArrayList<>();
        String sql = "SELECT * FROM masini";
        
        try (Connection conn = DatabaseConfiguration.getDatabaseConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            AuditService.getInstance().logAction("Citire Toate Masinile");
            
            while (rs.next()) {
                String id = rs.getString("numar_inmatriculare");
                String marca = rs.getString("marca");
                double pret = rs.getDouble("pret_pe_zi");
                boolean disponibila = rs.getBoolean("disponibila");
                String tip = rs.getString("tip_masina");
                
                Masina masina = null;
                
                if ("ELECTRICA".equals(tip)) {
                    int autonomie = rs.getInt("autonomie_baterie");
                    masina = new MasinaElectrica(id, marca, pret, autonomie);
                } else if ("NORMALA".equals(tip)) {
                    double consum = rs.getDouble("consum_combustibil");
                    masina = new MasinaNormala(id, marca, pret, consum);
                }
                
                if (masina != null) {
                    masina.setDisponibila(disponibila);
                    masini.add(masina);
                }
            }
        } catch (SQLException e) {
            System.err.println("Eroare la citirea tuturor masinilor: " + e.getMessage());
        }
        
        return masini;
    }


}