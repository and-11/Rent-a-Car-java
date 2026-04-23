import java.util.*;

public class ServiceInchiriere {
    private List<Client> clienti = new ArrayList<>();
    private List<Angajat> angajati = new ArrayList<>();
    private Set<Masina> flotaAuto = new TreeSet<>();
    private List<ContractInchiriere> contracte = new ArrayList<>();
    private List<Plata> plati = new ArrayList<>();
    private List<Dauna> daune = new ArrayList<>();

    public void adaugaMasina(Masina m) { flotaAuto.add(m); }
    public void adaugaClient(Client c) { clienti.add(c); }
    public void adaugaAngajat(Angajat a) { angajati.add(a); }
    
    public void afiseazaMasiniDisponibileSorted() {
        System.out.println("--- Masini disponibile (Sortate dupa pret) ---");
        for (Masina m : flotaAuto) {
            if (m.isDisponibila()) System.out.println(m);
        }
    }
    
    public ContractInchiriere creeazaContract(Client c, Masina m, Angajat a, int zile) {
        if (!m.isDisponibila()) {
            System.out.println("Masina indisponibila!");
            return null;
        }
        ContractInchiriere contract = new ContractInchiriere(c, m, a, zile);
        contracte.add(contract);
        return contract;
    }
    
    public void inregistreazaPlata(ContractInchiriere contract, String metoda) {
        Plata p = new Plata(contract.getCostTotal(), metoda);
        plati.add(p);
        System.out.println("Plata de " + p.getSuma() + " RON inregistrata prin " + metoda);
    }
    
    public void returneazaMasina(Masina m) {
        m.setDisponibila(true);
        System.out.println("Masina " + m.getNumarInmatriculare() + " a fost returnata.");
    }
    
    public void inregistreazaDauna(Masina m, double cost, String descriere) {
        daune.add(new Dauna(m, cost, descriere));
        System.out.println("Dauna inregistrata pentru masina: " + m.getNumarInmatriculare());
    }
    
    public void afiseazaIstoricClient(Client c) {
        System.out.println("--- Istoric contracte pentru: " + c.getNume() + " ---");
        for (ContractInchiriere contract : contracte) {
            if (contract.getClient().equals(c)) {
                System.out.println(contract);
            }
        }
    }
    
    public void afiseazaIncasariTotale() {
        double total = 0;
        for (Plata p : plati) total += p.getSuma();
        System.out.println("Incasari totale: " + total + " RON");
    }
}