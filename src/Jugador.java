public class Jugador extends Thread{
    private int id;
    private MonitorBingou monitor;
    private boolean probarDuplicado;

    public Jugador(String nombre,int id, MonitorBingou monitor, boolean probarDuplicado){
        super(nombre);
        this.id=id;
        this.monitor=monitor;
        this.probarDuplicado=probarDuplicado;
    }

    @Override
    public void run() {
        for (int ronda=1;ronda<=monitor.getTotalDeRondas();ronda++){
            try{
                sleep((int) (Math.random()*80)+10);
            } catch (InterruptedException e) {;}

            int numeroElegido=(int) (Math.random()*20)+1;
            monitor.enviarNumero(id,numeroElegido,ronda);

            if (probarDuplicado && ronda == 1) {
                int segundoNumero = (int) (Math.random() * 20) + 1;
                monitor.enviarNumero(id, segundoNumero, ronda);
            }

            try{
                sleep((int) (Math.random()*80)+10);
            } catch (InterruptedException e) {;}

            monitor.revisarResultado(id,ronda);


        }
    }
}
