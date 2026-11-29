import java.io.File;
public class Main {
    public static void main(String[] args){
        int numJugadores=10;
        int totalRondas=3;
        String archivoResutados="resultados_bingo.txt";

        //Limpia al archivo anterior si es qu este existe
        File archivo=new File(archivoResutados);
        if(archivo.exists()){
            archivo.delete();
        }

        System.out.println("Juego de Bingou");
        System.out.println("    Jugadores: "+numJugadores+" | Rondas: " +totalRondas);
        System.out.println("Iniciando ronda 1 de "+totalRondas);

        MonitorBingou monitor=new MonitorBingou(numJugadores,totalRondas);

        Administracion administracion=new Administracion("Administración",monitor,archivoResutados);
        Sorteo sorteo=new Sorteo("Sorteo",monitor);
        Escrutinio escrutinio=new Escrutinio("Escrutinio",monitor);
        Jugador[] jugadores=new Jugador[numJugadores];

        administracion.start();
        sorteo.start();
        escrutinio.start();

        for(int i=0;i<numJugadores;i++){
            //Hacemos que el jugador 1 intente enviar un segundo número en la ronda 1
            boolean probarTurnoDuplicado=(i==0);
            jugadores[i]=new Jugador("Jugador"+(i+1),i,monitor,probarTurnoDuplicado);
            jugadores[i].start();
        }
        try{
            for(int i=0;i<numJugadores;i++){
                jugadores[i].join();
            }
            administracion.join();
            sorteo.join();
            escrutinio.join();
        }catch (InterruptedException e){;}
        System.out.println("Archivo de bitácora generado: "+archivo.getAbsolutePath());
    }
}
