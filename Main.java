public class Main {
    public static void main(String[] args) {
        ServiceInchiriere service = new ServiceInchiriere();

        Masina m1 = new MasinaNormala("B-10-ABC", "Dacia Logan", 100, 6.5);
        Masina m2 = new MasinaElectrica("CJ-20-coj", "Tesla Model 3", 350, 400);
        Client c1 = new Client("Ion Popescu", "1900101123456", "B123456");
        Angajat a1 = new Angajat("Maria Ionescu", "2900202123456", 3500, "Agent Vanzari");

        service.adaugaMasina(m1);
        service.adaugaMasina(m2);
        service.adaugaClient(c1);
        service.adaugaAngajat(a1);

        service.afiseazaMasiniDisponibileSorted();

        ContractInchiriere contract = service.creeazaContract(c1, m1, a1, 3);
        if (contract != null) {
            System.out.println(contract);
            service.inregistreazaPlata(contract, "Card");
        }

        service.afiseazaMasiniDisponibileSorted();
        service.returneazaMasina(m1);
        service.inregistreazaDauna(m1, 500, "Zgarietura bara fata");
        
        service.afiseazaIstoricClient(c1);
        service.afiseazaIncasariTotale();
    }
}