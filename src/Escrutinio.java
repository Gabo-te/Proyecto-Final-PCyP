public class Escrutinio extends Thread {
    private MonitorBingou monitor;

    public Escrutinio(String nombre, MonitorBingou monitor) {
        super(nombre);
        this.monitor = monitor;
    }

    @Override
    public void run() {
        for (int ronda = 1; ronda <= monitor.getTotalDeRondas(); ronda++) {

            //esperar los datos que envia Administracion
            monitor.esperarDatosDeEscrutinio();

            //obtener los numeros de los jugadores
            int[] numeros = monitor.getCopiaDeNumeros();

            //obtener el numero ganador
            int numeroGanador = monitor.getNumeroGanador();

            //arreglo para almacenar los resultados
            boolean[] resultados = new boolean[numeros.length];

            //comparar los numeros
            for (int i = 0; i < numeros.length; i++) {
                resultados[i] = (numeros[i] == numeroGanador);
            }

            //enviar los resultados a Administracion
            monitor.recibirResultadosDeEscrutinio(resultados);

            System.out.println("Escrutinio termina de revisar la ronda " + ronda);
        }
    }
}