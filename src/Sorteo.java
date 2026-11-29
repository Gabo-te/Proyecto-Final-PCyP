public class Sorteo extends Thread{
    private MonitorBingou monitor;

    public Sorteo(String nombre, MonitorBingou monitor){
        super(nombre);
        this.monitor=monitor;
    }

    @Override
    public void run() {
        while (monitor.generarYEnviarElNumeroGanador()){
            //mientras el juego se esté jugando, sorteo continua genrando sorteos
        }
    }
}
