package sn.isep.isepcash;



public class Compte {
    private  String numero;
    private  String titulaire;
    private  String type;
    private long solde;
    public Compte(String num, String titu, String type ,long solde){
        this.numero = num;
        this.titulaire = titu;
        this.type = type;
        this.solde = solde;
    }
    public String getNumero(){
        return this.numero;
    }
    public String getTitulaire(){
        return this.titulaire;
    }
    public String getType(){
        return this.type;
    }
    public long getSolde(){
        return this.solde;
    }
    @Override 
    public String toString(){
        return String.format("[%s] %s %s %d FCFA%n",
                                this.getType(),
                                this.getNumero(),
                                this.getTitulaire(),
                                this.getSolde());
    }
    
}
