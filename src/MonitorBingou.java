public class MonitorBingou {
    private int numJugadores;
    private int totalRondas;
    private int rondaActual;

    //Estados en lo que puede estar la ronda
    // 0 - recibiendo número de los jugadores
    // 1 - Esperando el número ganador del Sorteo
    // 2 - El numero del sorteo ha sifo recibido y podemos mandar a escrutinio
    // 3 - Esperando la comprobación de escrutinio
    // 4 - Resultados que mandó escrutinio recibidos
    // 5 - Entregando resultados a los jugadores
    // 6 - El juego se terminó
    private int estado;
    private boolean juegoTerminado;

    //Estructuras compartidas, que serían las tablas indexadas por idJugador
    private int[] numerosJugadores;
    private boolean[] yaEnvio;
    private boolean[] resultados;
    private boolean[] yaSeRecibioResultado;

    //contadores y datos del sorteo de la ronda actual
    private int apuestasRecibidas;
    private int resultadosEntregados;
    private int numeroGanador;

    public MonitorBingou(int numJugadores, int totalRondas) {
        this.numJugadores=numJugadores;
        this.totalRondas=totalRondas;
        this.rondaActual=1;
        this.estado=0;
        this.juegoTerminado=false;

        this.numerosJugadores=new int[numJugadores];
        this.yaEnvio=new boolean[numJugadores];
        this.resultados=new boolean[numJugadores];
        this.yaSeRecibioResultado=new boolean[numJugadores];

        this.apuestasRecibidas=0;
        this.resultadosEntregados=0;
        this.numeroGanador=0;
    }

    //Getter para el total de Rondas, no es synchronized por que es un metodo de solo lectura
    public int getTotalDeRondas(){
        return  totalRondas;
    }

    //Devuelve el numero ganador de la ronda actual
    public synchronized int getNumeroGanador(){
        return numeroGanador;
    }

    //Devuelve una copia de los numeros elegidos por los jugadores
    //se utiliza una copia apra que Escrutinio y Administración puedan trabajar fuera del candado
    //sin exponer el arreglo original
    public synchronized int[] getCopiaDeNumeros(){
        int[] copiaNum=new int[numJugadores];
        for (int i=0;i<numJugadores;i++){
            copiaNum[i]=numerosJugadores[i];
        }
        return copiaNum;
    }

    //Devuelve una copia de los resultados para que Administración la guarde en el archivo de texto
    public synchronized boolean[] getCopiaDeResultados(){
        boolean[] copiaRes=new boolean[numJugadores];
        for(int i=0;i<numJugadores;i++){
            copiaRes[i]=resultados[i];
        }
        return copiaRes;
    }

    //Metodo llamado por cada jugador para que envíe su numero
    public synchronized boolean enviarNumero(int idJugador,int numero,int rondaEsperada){
        //Espera si el jugador se adelantó a la ronda actual
        while(!juegoTerminado && rondaActual < rondaEsperada){
            try{
                wait();
            } catch (InterruptedException e) {;}
        }
        if(juegoTerminado || rondaActual > rondaEsperada) {
            return false;
        }

        //Validación para que un jugador no envie otro numero en la misma ronda
        if (yaEnvio[idJugador]) {
            System.out.println("La Administración bloqueò al jugador "+ (idJugador+1)
                    +" porque quizo hacer trampa en la Ronda "+ rondaActual);
            return false;
        }

        //Espera a que el monitor esté en eatdo 0
        while (!juegoTerminado && rondaActual == rondaEsperada && estado !=0) {
            try{
                wait();
            } catch (InterruptedException e) {;}
        }
        //Juego terminado es true
        if (juegoTerminado) {
            return false;
        }

        numerosJugadores[idJugador]=numero;
        yaEnvio[idJugador]=true;
        apuestasRecibidas++;

        System.out.println("Jugador "+ (idJugador+1) + " envió el numero "+numero+
                " (Ronda "+rondaActual+ " | Recibidos: "+ apuestasRecibidas + "/"+ numJugadores+")");

        //cuando el num de apuestas recibidas sea igual al total de jugadores del juego, notifica a Administració para continuiar la ronda
        if(apuestasRecibidas == numJugadores){
            notifyAll();
        }
        return true;
    }


    //Metodo llamado por Administración
    //espera hasta recibir los numeros de todos los jugadores
    //cambia al estado 1 y despierta al Hilo Sorteo
    public synchronized void esperarTodosLosNumeros() {
        while (apuestasRecibidas < numJugadores) {
            try {
                wait();
            } catch (InterruptedException e) {
                ;
            }
        }

        String tabla = "";
        for (int i = 0; i < numJugadores; i++) {
            tabla = tabla + "J" + (i + 1) + "=" + numerosJugadores[i] + " ";
        }
        System.out.println("\nAdministración recibió los " + numJugadores + " numeros de la ronda "
                + rondaActual + ": " + tabla);
        System.out.println("Administración está esperando el número ganador del sorteo ");
        estado = 1;
        notifyAll();

    }
    //Metodo llamado por la clase Sorteo
    //espera turno, genera numero ganador y lo envía
    public synchronized boolean generarYEnviarElNumeroGanador(){
        while(!juegoTerminado && estado !=1){
            try{
                wait();
            } catch (InterruptedException e) {;}
        }
        if (juegoTerminado){
            return false;
        }

        numeroGanador=(int)(Math.random()*20)+1;
        System.out.println("Numero ganador de la Ronda "+rondaActual+": "+numeroGanador);
        estado=2;
        notifyAll();
        return true;
    }

    //Metodo llamado por administración
    //Recibe el número ganandor y pasa los datos a Escrutinio
    //cambia al estado 3
    public synchronized  void enviarDatosAEscrutinio(){
        while(estado!=2){
            try{
                wait();
            } catch (InterruptedException e) {;}
        }
        System.out.println("Administración Recibió el número "+numeroGanador+
                ". Ahora envía tabla de jugadores y el número ganador a Escrutinio");
        estado=3;
        notifyAll();
    }

    //Metodo llamado por Escrutinio
    //espera hasta que administración envíe los datos y el numero ganador
    public synchronized void esperarDatosDeEscrutinio(){
        while(!juegoTerminado && estado !=3){
            try {
                wait();
            }catch (InterruptedException e){;}
        }
    }

    //Método llamado por Escrutinio
    //guarda la tabla de resultados y le avisa a Administración
    //cambia a estado 4
    public synchronized void recibirResultadosDeEscrutinio(boolean[] resultadosEscrutinio){
        int ganadores=0;
        for(int i=0;i<numJugadores;i++){
            this.resultados[i]=resultadosEscrutinio[i];
            if(this.resultados[i]){
                ganadores++;
            }
        }

        System.out.println("Escrutinio dice: Comprobación de ronda "+rondaActual+" terminada."+
                " Hubo "+ganadores+" ganadores. Devuelvo tabla a administracióm");
        estado=4;
        notifyAll();
    }

    //Metodo llamado por Administración
    //Recibe los resultados de Escrutinio y despierta a todos los jugadores para que reciban su resultado
    public synchronized void habilitarEntregaDeResultados(){
        while(estado !=4){
            try {
                wait();
            } catch (InterruptedException e) {;}
        }

        System.out.println("Administración recibió la tabla de Escrutinio (Ronda "+rondaActual+
                 ")"+ "Comunicando resultados a los jugadores");
        estado=5;
        notifyAll();
    }

    //Metodo llamado por cada jugador
    //Recibe su resultado sin tener un orden fijo, después, despierta a Aministración para cerrar la ronda
    public synchronized boolean revisarResultado(int idJugador,int rondaEsperada){
        while(!juegoTerminado && (rondaActual<rondaEsperada ||
                (rondaActual == rondaEsperada && estado!=5))){
            try{
                wait();
            } catch (InterruptedException e){;}
        }

        boolean gano=resultados[idJugador];
        if(!yaSeRecibioResultado[idJugador]){
            yaSeRecibioResultado[idJugador]=true;
            resultadosEntregados++;

            String textoResultado=gano ? "GANADOR" : "PERDEDOR";
            System.out.println("Jugador "+(idJugador+1)+ " Recibió su resultado: "+ textoResultado+" eligió "+numerosJugadores[idJugador]+". Numero ganador: "
                    + numeroGanador+" | resultados entregados: "+resultadosEntregados+"/"+numJugadores);
            if(resultadosEntregados==numJugadores){
                notifyAll();
            }
        }
        return gano;
    }

    //Metodo llamado por administración
    //Espera a que los jugadores reciban su resultado y avanza de ronda
    public synchronized void finalizarRonda(){
        while(resultadosEntregados<numJugadores){
            try{
                wait();
            } catch (InterruptedException e) {;}
        }

        if(rondaActual<totalRondas){
            rondaActual++;
            apuestasRecibidas=0;
            resultadosEntregados=0;
            numeroGanador=0;
            for(int i=0;i<numJugadores;i++){
                numerosJugadores[i]=0;
                yaEnvio[i]=false;
                resultados[i]=false;
                yaSeRecibioResultado[i]=false;
            }
            estado=0;
            System.out.println("Iniciando la ronda "+ rondaActual+ "de "+totalRondas);
        }else{
            juegoTerminado=true;
            estado=6;
            System.out.println("Administración dice que todas las rondas han terminado");
        }
        notifyAll();
    }
}
