import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Administracion extends Thread{
    private MonitorBingou monitor;
    private String nombreDeArchivo;

    public Administracion(String nombre, MonitorBingou monitor,String nombreDeArchivo){
        super(nombre);
        this.monitor=monitor;
        this.nombreDeArchivo=nombreDeArchivo;
    }

    @Override
    public void run(){
        for(int ronda=1;ronda<=monitor.getTotalDeRondas();ronda++){
            monitor.esperarTodosLosNumeros();
            monitor.enviarDatosAEscrutinio();
            monitor.habilitarEntregaDeResultados();

            int ganador=monitor.getNumeroGanador();
            int[] numeros=monitor.getCopiaDeNumeros();
            boolean[] resultados=monitor.getCopiaDeResultados();

            guardarResultadosEnElArchivo(ronda,ganador,numeros,resultados);

            monitor.finalizarRonda();
        }
    }

    private void guardarResultadosEnElArchivo(int ronda,int ganador, int[] numeros,boolean[] resultados) {
        try{
            FileWriter fw=new FileWriter(nombreDeArchivo, true);
            PrintWriter pw=new PrintWriter(fw);

            pw.println("BINGO - RONDA "+ronda);
            pw.println("Numero ganador :) "+ganador);

            for(int i=0;i<numeros.length;i++) {
                String estado=resultados[i]? "GANADOR:)":"PERDEDOR:c";
                pw.println("Jugador "+(i+1)+ " Número elegido: "+numeros[i]+ " Resultado: "+estado);
            }
            pw.println();

            pw.close();
            fw.close();
            System.out.println("Administración dice: Resultados de la ronda "+ronda+" guardaos en "+nombreDeArchivo);
        } catch (IOException e){
            System.out.println("Hubo algún error al guardar el archjvo "+e.getMessage());
        }
    }
}
