package uniandes.dpoo.cds.interfaz;

import java.nio.file.*;
import java.time.*;
import java.util.*;
import uniandes.dpoo.cds.aplicacion.*;
import uniandes.dpoo.cds.modelo.comercial.*;
import uniandes.dpoo.cds.modelo.conjunto.*;
import uniandes.dpoo.cds.modelo.individuales.*;
import uniandes.dpoo.cds.modelo.entrenamientos.*;
import uniandes.dpoo.cds.modelo.administracion.*;
import uniandes.dpoo.cds.modelo.usuarios.*;
import uniandes.dpoo.cds.proyecto2.*;

/** Carga manual de datos ficticios. No ejecutar desde el constructor de la GUI. */
public class DatosPruebaCDS {
    private static final String CLAVE_DEMO = "DemoCDS2026!";
    private static final LocalDate HOY = LocalDate.now();

    public static void main(String[] args) {
        try (Scanner teclado = new Scanner(System.in)) {
            IntegracionProyecto1 integracion = IntegracionProyecto1.abrir();
            if (!(integracion.getSistemaOriginal() instanceof SistemaClub s))
                throw new IllegalStateException("Sistema original no disponible");
            System.out.println("Carga DEMO: cierre la interfaz antes de continuar.");
            System.out.print("Login administrador del Proyecto 1: ");
            String login = teclado.nextLine().trim();
            System.out.print("Contrasena del administrador del Proyecto 1: ");
            String clave = teclado.nextLine();
            String token;
            try { token = s.getUsuarios().iniciarSesion(login, clave); }
            catch (uniandes.dpoo.cds.excepciones.ReglaNegocioException ex) {
                System.out.println("No se pudo autenticar. Solo si no existe administrador, escriba CREAR para inicializarlo:");
                if (!teclado.nextLine().equals("CREAR")) return;
                s.getUsuarios().registrarAdministradorInicial(new Administrador(login, clave));
                token = s.getUsuarios().iniciarSesion(login, clave);
            }
            try {
                s.getUsuarios().exigirRol(token, GestorUsuarios.Rol.ADMINISTRADOR);
                // El prefijo reservado impide repetir ventas y partidos al ejecutar de nuevo.
                if (s.getUsuarios().getUsuarios(token).stream().anyMatch(u -> u.getLogin().startsWith("demo_cds_")) ||
                    integracion.datos().cuentasRegistradas().stream().anyMatch(c -> c.login.startsWith("demo_cds_"))) {
                    System.out.println("Ya existen usuarios de esta carga DEMO. No se agregaron duplicados.");
                    return;
                }
                Path archivo = Path.of("datos", "sistema-seneca.dat");
                if (Files.exists(archivo)) {
                    Path copia = archivo.resolveSibling("sistema-seneca-antes-demo-" + System.currentTimeMillis() + ".bak");
                    Files.copy(archivo, copia);
                    System.out.println("Copia de seguridad: " + copia.toAbsolutePath());
                }
                cargarCatalogos(s);
                List<Socio> socios = new ArrayList<>();
                List<Empleado> empleados = new ArrayList<>();
                for (int i=1; i<=10; i++) {
                    Socio socio = new Socio("demo_cds_socio"+i, CLAVE_DEMO, LocalDate.of(2000, 1, i));
                    s.getUsuarios().registrarUsuario(token, socio);
                    integracion.datos().agregarCuenta(socio.getLogin(), CLAVE_DEMO, DatosProyecto2.Perfil.SOCIO, GestorTorneos.Rol.SOCIO, "Mayores");
                    socios.add(socio);
                }
                for (int i=1; i<=6; i++) {
                    String nombre = "demo_cds_empleado"+i;
                    Empleado empleado = i<=4 ? new Entrenador(nombre, CLAVE_DEMO, "DEMO-CDS-DESC"+i) : new Fisioterapeuta(nombre, CLAVE_DEMO, "DEMO-CDS-DESC"+i);
                    s.getUsuarios().registrarUsuario(token, empleado);
                    s.getTienda().registrarEmpleado(empleado);
                    integracion.datos().agregarCuenta(nombre, CLAVE_DEMO, DatosProyecto2.Perfil.EMPLEADO, i<=4 ? GestorTorneos.Rol.ENTRENADOR : GestorTorneos.Rol.FISIOTERAPEUTA, "Mayores");
                    empleados.add(empleado);
                }
                cargarDeportes(s, socios, (Entrenador)empleados.get(0));
                cargarVentas(s, socios);
                cargarTurnos(s, empleados);
                s.getSugerencias().proponerArticulo(empleados.get(0), new Articulo("DEMO-CDS-SUG-01", "Conos de entrenamiento", "Accesorios", 18000), "Propuesta ficticia para pruebas");
            } finally { s.getUsuarios().cerrarSesion(token); }
            integracion.guardar();
            System.out.println("DATOS DEMO GUARDADOS CORRECTAMENTE");
            System.out.println("10 socios, 6 empleados, 2 equipos demo, 10 partidos, 5 entrenamientos, 12 registros ranking, 10 reservas, 15 ventas, 10 mensualidades.");
            System.out.println("Usuario de prueba: demo_cds_socio1 / " + CLAVE_DEMO);
        } catch (Exception ex) {
            System.err.println("Carga interrumpida: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private static void cargarCatalogos(SistemaClub s) throws Exception {
        String[] nombres = {"Balon de futbol","Raqueta de tenis","Pelotas de tenis","Camiseta deportiva","Guantes deportivos","Balon de baloncesto","Toalla deportiva","Botella deportiva"};
        String[] categorias = {"Futbol","Tenis","Tenis","Ropa","Accesorios","Baloncesto","Accesorios","Accesorios"};
        int[] precios = {85000,150000,25000,60000,45000,95000,22000,35000};
        int[] stock = {20,10,40,30,15,12,25,35};
        for(int i=0;i<nombres.length;i++) {
            String codigo=String.format("DEMO-ART-%02d",i+1);
            if(s.getTienda().getArticulos().stream().noneMatch(a->a.getCodigo().equalsIgnoreCase(codigo)))
                s.getTienda().registrarArticulo(new Articulo(codigo,nombres[i],categorias[i],precios[i]),stock[i]);
        }
        List<ProductoCafeteria> menu=List.of(
            new Bebida("DEMO-CAF-01","Agua",3000,Bebida.Temperatura.FRIA),
            new Bebida("DEMO-CAF-02","Cafe",5000,Bebida.Temperatura.CALIENTE),
            new Bebida("DEMO-CAF-03","Jugo natural",7000,Bebida.Temperatura.FRIA),
            new Bebida("DEMO-CAF-04","Chocolate caliente",6500,Bebida.Temperatura.CALIENTE),
            new Snack("DEMO-CAF-05","Sandwich",12000,Set.of(Alergeno.GLUTEN,Alergeno.LACTEOS)),
            new Snack("DEMO-CAF-06","Galletas",4000,Set.of(Alergeno.GLUTEN,Alergeno.HUEVO)),
            new Snack("DEMO-CAF-07","Barra de cereal",5500,Set.of(Alergeno.FRUTOS_SECOS)),
            new Snack("DEMO-CAF-08","Yogur",6000,Set.of(Alergeno.LACTEOS)));
        for(var p:menu) if(s.getCafeteria().getProductos().stream().noneMatch(x->x.getCodigo().equalsIgnoreCase(p.getCodigo()))) s.getCafeteria().registrarProducto(p);
    }

    private static void cargarDeportes(SistemaClub s,List<Socio> socios,Entrenador entrenador) throws Exception {
        Deporte futbol=new Deporte("Fútbol",5);
        Categoria mayores=new Categoria("Mayores",18,80);
        Equipo a=new Equipo("DEMO Futbol A",futbol,mayores,15), b=new Equipo("DEMO Futbol B",futbol,mayores,15);
        s.getClub().registrarEquipo(a); s.getClub().registrarEquipo(b);
        for(int i=0;i<10;i++) s.getClub().inscribirSocioEnEquipo(socios.get(i),i<5?a:b,"Jugador",i%5+1);
        int[][] marcadores={{3,1},{1,2},{2,2},{4,0},{0,1}};
        for(int i=0;i<5;i++) s.getPartidosInternos().programarPartido(HOY.minusDays(7L*(5-i)),a,b).registrarResultado(marcadores[i][0],marcadores[i][1]);
        Disciplina tenis=new Disciplina("Tenis",2);
        Instalacion cancha1=new Instalacion("TEN-01",tenis,4,false), cancha2=new Instalacion("TEN-02",tenis,4,true);
        Socio x=socios.get(0),y=socios.get(1);
        var individuales=s.getPartidosIndividuales();
        for(Socio socio:List.of(x,y)) individuales.registrarInscripcion(new InscripcionDisciplina(socio,tenis,Nivel.PRINCIPIANTE));
        LocalDate inicio=HOY.minusWeeks(5);
        for(Socio socio:List.of(x,y)) s.getReportesDeportivos().registrarInstantaneaRanking(inicio,socio,tenis);
        for(int i=1;i<=5;i++) {
            LocalDate fecha=inicio.plusWeeks(i);
            PartidoPractica p=individuales.programarPartido(fecha,tenis,Modalidad.SENCILLOS,x,y);
            individuales.registrarEstadistica(p,new EstadisticaRaqueta(x,i%2==1?2:0,i%2==1?12:6,2,1));
            individuales.registrarEstadistica(p,new EstadisticaRaqueta(y,i%2==1?0:2,i%2==1?6:12,1,3));
            individuales.finalizarPartido(p,i%2==1?x:y);
            for(Socio socio:List.of(x,y)) s.getReportesDeportivos().registrarInstantaneaRanking(fecha,socio,tenis);
            SesionEntrenamiento sesion=new SesionEntrenamiento(fecha,LocalTime.of(10,0),60,entrenador,cancha1);
            s.getEntrenamientos().programarSesion(sesion);
            sesion.convocarSocio(x); sesion.convocarSocio(y); sesion.finalizarSesion(entrenador);
            sesion.registrarAsistencia(entrenador,x,EstadoAsistencia.ASISTIO);
            sesion.registrarAsistencia(entrenador,y,i%2==0?EstadoAsistencia.FALTO:EstadoAsistencia.ASISTIO);
        }
        for(int i=0;i<10;i++) {
            LocalDate fecha=HOY.minusDays(10-i);
            LocalTime hora=LocalTime.of(8,0);
            Instalacion cancha=i<6?cancha1:cancha2;
            // Buscar un horario libre sin modificar reservas existentes.
            boolean creada=false;
            for(int h=0;h<12;h++) {
                LocalTime desde=hora.plusHours(h), hasta=desde.plusHours(1);
                if(s.getClub().getReservas().stream().anyMatch(r->r.getFecha().equals(fecha)&&r.getInstalacion().getCodigo().equalsIgnoreCase(cancha.getCodigo())&&desde.isBefore(r.getHoraFin())&&hasta.isAfter(r.getHoraInicio()))) continue;
                s.getClub().registrarReserva(new Reserva(socios.get(i),cancha,fecha,desde,hasta,2,Modalidad.SENCILLOS)); creada=true; break;
            }
            if(!creada) throw new IllegalStateException("No hay horario libre para reserva demo");
        }
    }

    private static void cargarVentas(SistemaClub s,List<Socio> socios) throws Exception {
        for(int i=0;i<8;i++) {
            String codigo=String.format("DEMO-ART-%02d",i+1);
            if(s.getTienda().getExistencias(codigo)<1) throw new IllegalStateException("Stock insuficiente: "+codigo);
            s.getTienda().vender(socios.get(i),Map.of(codigo,1),"",0);
        }
        for(int i=0;i<7;i++) s.getCafeteria().vender(socios.get(i),Map.of(String.format("DEMO-CAF-%02d",i+1),1),null,true,0,0);
        for(int i=0;i<10;i++) s.getReportesFinancieros().registrarMensualidad(socios.get(i),YearMonth.from(HOY),HOY,100000+i*5000);
    }

    private static void cargarTurnos(SistemaClub s,List<Empleado> empleados) throws Exception {
        var turnos=s.getTurnos();
        for(DayOfWeek dia:turnos.getDiasAtencion()) {
            for(int i:new int[]{0,1,4}) turnos.registrarTurno(new TurnoPersonal(empleados.get(i),dia,turnos.getApertura(),turnos.getCierre()));
        }
        // No activa ni modifica la programación del club sin intervención del administrador.
    }
}
