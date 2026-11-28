public class Jugador extends Thread{
    private int id;
    private MonitorBingou monitor;

    public Jugador(String nombre,int id, MonitorBingou monitor){
        super(nombre);
        this.id=id;
        this.monitor=monitor;
    }

    public void run() {
        for (int ronda=1;ronda<=monitor.getTotalDeRondas();ronda++){
            try{
                sleep((int) (Math.random()*80)+10);
            } catch (InterruptedException e) {;}

            int numeroElegido=(int) (Math.random()*20)+1;
            monitor.enviarNumero(id,numeroElegido,ronda);

            try{
                sleep((int) (Math.random()*80)+10);
            } catch (InterruptedException e) {;}

            monitor.revisarResultado(id,ronda);
        }
    }
}
