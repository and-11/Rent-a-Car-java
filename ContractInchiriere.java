public class ContractInchiriere {
    private static int counter = 1;
    private int id;
    private Client client;
    private Masina masina;
    private Angajat angajat;
    private int zile;
    private double costTotal;

    public ContractInchiriere(Client client, Masina masina, Angajat angajat, int zile) {
        this.id = counter++;
        this.client = client;
        this.masina = masina;
        this.angajat = angajat;
        this.zile = zile;
        this.costTotal = masina.getPretPeZi() * zile;
        masina.setDisponibila(false);
    }
    
    public ContractInchiriere(int id, Client client, Masina masina, Angajat angajat, int zile, double costTotal) {
        this.id = id;
        this.client = client;
        this.masina = masina;
        this.angajat = angajat;
        this.zile = zile;
        this.costTotal = costTotal;
    }

    public double getCostTotal() { return costTotal; }
    public Client getClient() { return client; }
    public Masina getMasina() { return masina; }
    public int getId() { return id; }
    public Angajat getAngajat() { return angajat; }
    public int getZile() { return zile; }

    @Override
    public String toString() {
        return "Contract #" + id + " | " + client.getNume() + " a inchiriat " + masina.getNumarInmatriculare() + " pt " + zile + " zile. Cost: " + costTotal;
    }
}