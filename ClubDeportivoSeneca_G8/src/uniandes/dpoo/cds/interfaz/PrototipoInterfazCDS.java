package uniandes.dpoo.cds.interfaz;

import javax.swing.JOptionPane;
import uniandes.dpoo.cds.modelo.competencias.*;
import uniandes.dpoo.cds.modelo.individuales.*;
import java.util.Locale;

import uniandes.dpoo.cds.proyecto2.HistoriasOficiales;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import uniandes.dpoo.cds.proyecto2.IntegracionProyecto1;
import uniandes.dpoo.cds.proyecto2.DatosProyecto2;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;
import uniandes.dpoo.cds.modelo.entrenamientos.*;
import uniandes.dpoo.cds.modelo.administracion.TurnoPersonal;
import java.time.DayOfWeek;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JTextArea;

import javax.swing.table.DefaultTableModel;
import javax.swing.ListSelectionModel;
import uniandes.dpoo.cds.proyecto2.GestorTorneos;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import uniandes.dpoo.cds.aplicacion.SistemaClub;

import uniandes.dpoo.cds.aplicacion.GestorUsuarios;
import uniandes.dpoo.cds.modelo.usuarios.Administrador;
import uniandes.dpoo.cds.modelo.usuarios.Socio;
import uniandes.dpoo.cds.modelo.usuarios.Entrenador;
import uniandes.dpoo.cds.modelo.usuarios.Fisioterapeuta;

import uniandes.dpoo.cds.modelo.usuarios.Usuario;

import uniandes.dpoo.cds.excepciones.ReglaNegocioException;

import uniandes.dpoo.cds.modelo.conjunto.Equipo;
import uniandes.dpoo.cds.modelo.conjunto.InscripcionEquipo;

import uniandes.dpoo.cds.modelo.conjunto.Deporte;
import uniandes.dpoo.cds.modelo.conjunto.Categoria;

import java.time.LocalTime;
import uniandes.dpoo.cds.modelo.comercial.*;
import uniandes.dpoo.cds.modelo.usuarios.Empleado;

import uniandes.dpoo.cds.modelo.individuales.Reserva;
import uniandes.dpoo.cds.modelo.individuales.Instalacion;
import uniandes.dpoo.cds.modelo.individuales.Disciplina;
import uniandes.dpoo.cds.modelo.individuales.Modalidad;

public class PrototipoInterfazCDS extends JFrame {
	
	private IntegracionProyecto1 integracion;
	private DatosProyecto2 datos;
	
	private final List<Instalacion> instalaciones = new ArrayList<>();
	
	private final List<Socio> sociosReserva = new ArrayList<>();

	private JComboBox<String> selectorSocioReserva;

	private JButton botonCargarSocios;
    private JButton botonRegistrarReserva;
	
	private DatosProyecto2.Cuenta cuentaActual;
	
	private final Map<String, JButton> botonesMenu = new LinkedHashMap<>();

	private final JLabel etiquetaUsuario = new JLabel(" ");
	
    private final CardLayout pantallas = new CardLayout();
    private final JPanel contenedor = new JPanel(pantallas);
    private final CardLayout modulos = new CardLayout();
    private final JPanel centro = new JPanel(modulos);

    public PrototipoInterfazCDS() {
        super("Club Deportivo Séneca | Proyecto 3");
        cargarSistema();
        cargarInstalacionesPrueba();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 780);
        setMinimumSize(new Dimension(950, 640));
        setLocationRelativeTo(null);
        contenedor.add(pantallaAcceso(), "acceso");
        contenedor.add(pantallaPrincipal(), "principal");
        aplicarEstilo(contenedor);
        setContentPane(contenedor);
        pantallas.show(contenedor, "acceso");
    }
    
    private void cargarSistema() {
        try {
            integracion = IntegracionProyecto1.abrir();
            datos = integracion.datos();

            System.out.println("Sistema cargado correctamente");
            System.out.println(
                "Cuentas disponibles: " + datos.cuentasRegistradas().size()
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                "No fue posible cargar el sistema", e
            );
        }
    }

    private JPanel pantallaAcceso() {
    	JTextField campoUsuario = new JTextField();
    	JPasswordField campoClave = new JPasswordField();

    	JComboBox<String> campoPerfil = new JComboBox<>(
    	    new String[]{
    	        "Administrador",
    	        "Socio",
    	        "Empleado",
    	        "Visitante"
    	    }
    	);
    	
        JPanel exterior = new JPanel(new java.awt.GridBagLayout());
        exterior.setBackground(FONDO);
        JPanel acceso = new JPanel(new BorderLayout(0, 24));
        acceso.setBackground(java.awt.Color.WHITE);
        acceso.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE), BorderFactory.createEmptyBorder(32, 36, 32, 36)));
        JLabel marca = titulo("CLUB DEPORTIVO SÉNECA");
        marca.setFont(marca.getFont().deriveFont(Font.BOLD, 24f));
        JPanel encabezado = new JPanel(new GridLayout(2,1,0,8));
        encabezado.setOpaque(false);
        encabezado.add(marca);
        encabezado.add(new JLabel("Acceso al sistema de gestión deportiva"));
        acceso.add(encabezado, BorderLayout.NORTH);
        JPanel formulario = new JPanel(new GridLayout(4, 2, 12, 14));
        formulario.setOpaque(false);
        formulario.setPreferredSize(new Dimension(480, 200));
        formulario.add(new JLabel("Usuario"));
        formulario.add(campoUsuario);
        formulario.add(new JLabel("Contrasena"));
        formulario.add(campoClave);
        formulario.add(new JLabel("Perfil"));
        formulario.add(campoPerfil);
        
        JButton continuar = new JButton("Iniciar sesion");

        continuar.addActionListener(e -> {

            
            String usuario = campoUsuario.getText().trim();
            String clave = new String(campoClave.getPassword());

            String perfilTexto = (String) campoPerfil.getSelectedItem();

          
            if (usuario.isEmpty() || clave.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Debes ingresar usuario y contraseña.",
                    "Error",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            try {

             
                DatosProyecto2.Perfil perfil =
                    DatosProyecto2.Perfil.valueOf(
                        perfilTexto.toUpperCase(Locale.ROOT)
                    );

               
                DatosProyecto2.Cuenta cuenta =
                    datos.autenticar(usuario, clave, perfil);

              
                cuentaActual = cuenta;
                
                actualizarMenuPorPerfil();

                campoClave.setText("");

                JOptionPane.showMessageDialog(
                    this,
                    "Bienvenido, " + cuenta.login
                );

            
                pantallas.show(contenedor, "principal");

            } catch (HistoriasOficiales.ReglaException ex) {

                campoClave.setText("");

                JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Acceso denegado",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
        
        formulario.add(continuar);
        JButton registroVisitante = new JButton("Registro visitante");
        registroVisitante.addActionListener(e -> mostrarRegistroVisitante(campoUsuario, campoPerfil));
        formulario.add(registroVisitante);

        acceso.add(formulario, BorderLayout.CENTER);
        exterior.add(acceso);
        return exterior;
    }

    private JPanel pantallaPrincipal() {
        JPanel principal = new JPanel(new BorderLayout(10, 10));
        principal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel cabecera = new JPanel(new BorderLayout(18, 0));
        cabecera.setBackground(OSCURO);
        cabecera.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JLabel marca = titulo("CLUB DEPORTIVO SÉNECA");
        marca.setForeground(java.awt.Color.WHITE);
        cabecera.add(marca, BorderLayout.WEST);
        etiquetaUsuario.setForeground(java.awt.Color.WHITE);
        cabecera.add(etiquetaUsuario, BorderLayout.CENTER);
        JButton salir = new JButton("Volver al acceso");
        salir.addActionListener(e -> {
        	
        	if (tokenAdministradorOriginal != null) {

        	    if (integracion.getSistemaOriginal() instanceof SistemaClub sistema) {
        	        try {
        	            sistema.getUsuarios().cerrarSesion(tokenAdministradorOriginal);
        	        } catch (ReglaNegocioException ex) {
        	            System.out.println("La sesion original ya no estaba activa.");
        	        }
        	    }

        	    tokenAdministradorOriginal = null;
        	}

            limpiarSociosReserva();
            if (saldoFidelizacion != null) saldoFidelizacion.setText("Consulta tu saldo de puntos.");
            if (modeloInventario != null) modeloInventario.setRowCount(0);
            if (modeloUsuariosAdmin != null) modeloUsuariosAdmin.setRowCount(0);
            if (modeloTurnosAdmin != null) modeloTurnosAdmin.setRowCount(0);
            if (modeloSolicitudesAdmin != null) modeloSolicitudesAdmin.setRowCount(0);
            if (modeloSugerencias != null) modeloSugerencias.setRowCount(0);
            if (reporteAdmin != null) reporteAdmin.setText("");
            cuentaActual = null;

            pantallas.show(contenedor, "acceso");

        });
        cabecera.add(salir, BorderLayout.EAST);
        principal.add(cabecera, BorderLayout.NORTH);

        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setPreferredSize(new Dimension(190, 0));
        lateral.setBackground(OSCURO);
        lateral.setBorder(BorderFactory.createEmptyBorder(16, 10, 16, 10));

        JPanel opciones = new JPanel(new GridLayout(0, 1, 2, 8));
        opciones.setOpaque(false);

        String[] nombres = {
            "Inicio", "Torneos", "Deportes",
            "Reservas", "Comercial",
            "Estadisticas", "Administracion"
        };

        for (String nombre : nombres) {

            JButton boton = new JButton(nombre);
            boton.putClientProperty("menuCDS", Boolean.TRUE);
            boton.setHorizontalAlignment(SwingConstants.LEFT);
            boton.setPreferredSize(new Dimension(165, 42));

            boton.addActionListener(e -> {

                if ("Torneos".equals(nombre)) {
                    actualizarTablaTorneos();
                }
                
                if ("Deportes".equals(nombre)) {
                    actualizarTablaEquipos();
                }

                if ("Inicio".equals(nombre)) actualizarInicio();
                modulos.show(centro, nombre);
                resaltarMenu(nombre);
            });

            botonesMenu.put(nombre, boton);
            opciones.add(boton);
        }

        lateral.add(opciones, BorderLayout.NORTH);
        principal.add(lateral, BorderLayout.WEST);
        
        centro.add(panelInicio(), "Inicio");
        centro.add(panelTorneos(), "Torneos");
        centro.add(panelDeportes(), "Deportes");
        centro.add(panelReservas(), "Reservas");
        centro.add(panelComercial(), "Comercial");
        centro.add(panelEstadisticas(), "Estadisticas");
        centro.add(panelAdministracion(), "Administracion");
        principal.add(centro, BorderLayout.CENTER);
        JLabel pie = new JLabel(
        	    "Club Deportivo Séneca  ·  Sistema de gestión  ·  Proyecto 3"
        	);
        pie.setHorizontalAlignment(SwingConstants.CENTER);
        principal.add(pie, BorderLayout.SOUTH);
        return principal;
    }

    private final JLabel inicioBienvenida = new JLabel("Bienvenido", SwingConstants.CENTER);
    private final JLabel inicioTorneos = new JLabel("-", SwingConstants.CENTER);
    private final JLabel inicioEquipos = new JLabel("-", SwingConstants.CENTER);
    private final JLabel inicioReservas = new JLabel("-", SwingConstants.CENTER);
    private final JLabel inicioInformacion = new JLabel("Selecciona un modulo en el menu lateral.", SwingConstants.CENTER);

    private JPanel tarjetaInicio(String titulo, JLabel valor) {
        JPanel tarjeta = panelVacio(titulo);
        valor.setFont(valor.getFont().deriveFont(Font.BOLD, 24f));
        tarjeta.add(valor, BorderLayout.CENTER);
        tarjeta.setPreferredSize(new Dimension(150, 100));
        return tarjeta;
    }

    private JPanel panelInicio() {
        JPanel panel = panelVacio("Inicio");
        JPanel superior = new JPanel(new BorderLayout(8, 8));
        inicioBienvenida.setFont(inicioBienvenida.getFont().deriveFont(Font.BOLD, 20f));
        superior.add(inicioBienvenida, BorderLayout.NORTH);
        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 10, 10));
        tarjetas.add(tarjetaInicio("Torneos activos", inicioTorneos));
        tarjetas.add(tarjetaInicio("Equipos registrados", inicioEquipos));
        tarjetas.add(tarjetaInicio("Reservas del club", inicioReservas));
        superior.add(tarjetas, BorderLayout.CENTER);
        panel.add(superior, BorderLayout.NORTH);
        panel.add(inicioInformacion, BorderLayout.CENTER);
        JButton actualizar = new JButton("Actualizar indicadores");
        actualizar.addActionListener(e -> actualizarInicio());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        acciones.add(actualizar);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private void actualizarInicio() {
        if (cuentaActual == null) return;
        inicioBienvenida.setText("Bienvenido, " + cuentaActual.login);
        long activos = datos.torneos().consultar().stream()
            .filter(t -> t.getEstado() == GestorTorneos.Estado.INSCRIPCIONES
                      || t.getEstado() == GestorTorneos.Estado.EN_CURSO).count();
        inicioTorneos.setText(Long.toString(activos));
        inicioEquipos.setText("No disponible");
        inicioReservas.setText("No disponible");
        if (integracion.getSistemaOriginal() instanceof SistemaClub sistema) {
            if (cuentaActual.perfil != DatosProyecto2.Perfil.VISITANTE)
                inicioEquipos.setText(Integer.toString(sistema.getClub().getEquipos().size()));
            if (cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR)
                inicioReservas.setText(Integer.toString(sistema.getClub().getReservas().size()));
        }
        inicioInformacion.setText("Selecciona un modulo disponible para tu perfil: " + cuentaActual.perfil);
    }

    private void mostrarRegistroVisitante(JTextField campoUsuario, JComboBox<String> campoPerfil) {
        JTextField login = new JTextField(18);
        JPasswordField clave = new JPasswordField(18);
        JPasswordField confirmar = new JPasswordField(18);
        JComboBox<GestorTorneos.Rol> rol = new JComboBox<>(new GestorTorneos.Rol[]{
            GestorTorneos.Rol.ESTUDIANTE, GestorTorneos.Rol.EXTERNO});
        JTextField categoria = new JTextField("Mayores");
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Usuario:")); formulario.add(login);
        formulario.add(new JLabel("Contrasena (minimo 8 caracteres):")); formulario.add(clave);
        formulario.add(new JLabel("Confirmar contrasena:")); formulario.add(confirmar);
        formulario.add(new JLabel("Tipo de visitante:")); formulario.add(rol);
        formulario.add(new JLabel("Categoria:")); formulario.add(categoria);
        if (JOptionPane.showConfirmDialog(this, formulario, "Registro de visitante",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        char[] primera = clave.getPassword();
        char[] segunda = confirmar.getPassword();
        try {
            if (!java.util.Arrays.equals(primera, segunda)) {
                JOptionPane.showMessageDialog(this, "Las contrasenas no coinciden.");
                return;
            }
            DatosProyecto2.Cuenta nueva = datos.registrarVisitante(login.getText().trim(),
                new String(primera), (GestorTorneos.Rol) rol.getSelectedItem(), categoria.getText().trim());
            campoUsuario.setText(nueva.login);
            campoPerfil.setSelectedItem("Visitante");
            try {
                integracion.guardar();
                JOptionPane.showMessageDialog(this, "Visitante registrado. Ya puedes iniciar sesion.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Cuenta creada en memoria, pero no guardada: " + ex.getMessage(),
                    "Persistencia", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registro rechazado", JOptionPane.ERROR_MESSAGE);
        } finally {
            java.util.Arrays.fill(primera, '\0');
            java.util.Arrays.fill(segunda, '\0');
            clave.setText(""); confirmar.setText("");
        }
    }

    private JButton botonHistorialDeportivo, botonGestionDeportiva, botonMisTurnos;
    private DefaultTableModel modeloEquipos;
    private JTable tablaEquipos;
    private JButton botonRegistrarEquipo;
    
    private JButton botonRegistrarSocio;
    
    private JButton botonAgregarJugador;
    
    private String tokenAdministradorOriginal;
    
    private JLabel detalleEquipo;
    
    private DefaultTableModel modeloTorneos;
    private JTable tablaTorneos;
    private JComboBox<String> filtroEstadoTorneos;
    private JLabel detalleTorneo;

    private JPanel panelTorneos() {

        JPanel panel = panelVacio("Torneos");

        
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));

        barra.add(new JLabel("Estado:"));

        filtroEstadoTorneos = new JComboBox<>(
            new String[]{
                "Todos",
                "Inscripciones",
                "En curso",
                "Finalizados"
            }
        );

        JButton actualizar = new JButton("Actualizar");

        barra.add(filtroEstadoTorneos);
        barra.add(actualizar);
        
        botonCrearTorneo = new JButton("Crear torneo");
        botonCrearTorneo.setVisible(false);

        botonCrearTorneo.addActionListener(
            e -> mostrarFormularioCrearTorneo()
        );

        barra.add(botonCrearTorneo);
        
        botonInscribirTorneo = new JButton("Inscribirme");
        botonInscribirTorneo.setVisible(false);

        botonInscribirTorneo.addActionListener(
            e -> inscribirmeEnTorneo()
        );

        barra.add(botonInscribirTorneo);


        botonRetirarTorneo = new JButton("Retirarme");
        botonRetirarTorneo.setVisible(false);

        botonRetirarTorneo.addActionListener(
            e -> retirarmeDeTorneo()
        );

        barra.add(botonRetirarTorneo);
        
        JButton botonVerInscritos = new JButton("Ver inscritos");

        botonVerInscritos.addActionListener(
            e -> mostrarInscritosTorneo()
        );

        barra.add(botonVerInscritos);
        
        botonInscribirEquipo = new JButton("Inscribir equipo");
        botonInscribirEquipo.setVisible(false);

        botonInscribirEquipo.addActionListener(
            e -> inscribirEquipoSeleccionado()
        );

        barra.add(botonInscribirEquipo);

        panel.add(barra, BorderLayout.NORTH);

       
        modeloTorneos = new DefaultTableModel(
            new String[]{
                "ID", "Nombre", "Deporte",
                "Tipo", "Estado", "Inscritos", "Libres"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaTorneos = new JTable(modeloTorneos);

        tablaTorneos.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        panel.add(new JScrollPane(tablaTorneos), BorderLayout.CENTER);

        
        detalleTorneo = new JLabel("Selecciona un torneo.");

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        abajo.add(detalleTorneo);

        panel.add(abajo, BorderLayout.SOUTH);

        tablaTorneos.getSelectionModel()
            .addListSelectionListener(e -> {

                if (e.getValueIsAdjusting()) {
                    return;
                }

                int fila = tablaTorneos.getSelectedRow();

                if (fila < 0) {
                    return;
                }

                String id = (String) tablaTorneos.getValueAt(fila, 0);

                try {
                    GestorTorneos.Torneo torneo =
                        datos.torneos().buscar(id);

                    detalleTorneo.setText(
                        "Categoria: " + torneo.categoria
                        + " | Formato: " + torneo.formato
                        + " | Fecha: " + torneo.fecha
                    );

                } catch (GestorTorneos.ReglaException ex) {

                    detalleTorneo.setText(ex.getMessage());
                }
            });

        
        actualizar.addActionListener(e -> actualizarTablaTorneos());

        filtroEstadoTorneos.addActionListener(
            e -> actualizarTablaTorneos()
        );

        actualizarTablaTorneos();

        return panel;
    }
    
    private JButton botonCrearTorneo;
    
    private JButton botonInscribirTorneo;
    private JButton botonRetirarTorneo;
    
    private JButton botonInscribirEquipo;
    
    private void actualizarTablaTorneos() {

        modeloTorneos.setRowCount(0);

        String filtro = (String) filtroEstadoTorneos.getSelectedItem();

        int cantidad = 0;

        for (GestorTorneos.Torneo torneo : datos.torneos().consultar()) {

            boolean mostrar = switch (filtro) {

                case "Inscripciones" ->
                    torneo.getEstado() == GestorTorneos.Estado.INSCRIPCIONES;

                case "En curso" ->
                    torneo.getEstado() == GestorTorneos.Estado.EN_CURSO;

                case "Finalizados" ->
                    torneo.getEstado() == GestorTorneos.Estado.FINALIZADO;

                default -> true;
            };

            if (!mostrar) {
                continue;
            }

            modeloTorneos.addRow(new Object[]{
                torneo.id,
                torneo.nombre,
                torneo.deporte,
                torneo.tipo,
                torneo.getEstado(),
                torneo.getOcupados(),
                torneo.getCuposLibres()
            });

            cantidad++;
        }

        detalleTorneo.setText(
            "Mostrando " + cantidad + " torneo(s)."
        );
    }
    
    private String obtenerIdTorneoSeleccionado() {

        int fila = tablaTorneos.getSelectedRow();

        if (fila == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Primero selecciona un torneo de la tabla."
            );

            return null;
        }

        int filaModelo = tablaTorneos.convertRowIndexToModel(fila);

        return modeloTorneos.getValueAt(filaModelo, 0).toString();
    }
    
    
    private void inscribirmeEnTorneo() {

        if (cuentaActual == null ||
            cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR) {

            JOptionPane.showMessageDialog(this, "Acceso no autorizado.");
            return;
        }

        String id = obtenerIdTorneoSeleccionado();

        if (id == null) {
            return;
        }

        try {

            GestorTorneos.Torneo torneo = datos.torneos().buscar(id);

            // Los equipos necesitan un formulario diferente
            if (torneo.formato == GestorTorneos.Formato.EQUIPOS) {

                JOptionPane.showMessageDialog(
                    this,
                    "La inscripción por equipos se realiza con sus integrantes."
                );
                return;
            }

            List<GestorTorneos.Participante> participantes =
                new ArrayList<>();

            // Agregar al usuario que inició sesión
            participantes.add(
                participanteDesdeCuenta(cuentaActual, id)
            );

            // En dobles necesitamos un segundo participante
            if (torneo.formato == GestorTorneos.Formato.DOBLES) {

                DatosProyecto2.Cuenta pareja =
                    seleccionarPareja(torneo);

                if (pareja == null) {
                    return;
                }

                participantes.add(
                    participanteDesdeCuenta(pareja, id)
                );
            }

            GestorTorneos.Inscripcion inscripcion =
                datos.torneos().inscribir(
                    id,
                    cuentaActual.login,
                    participantes
                );

            actualizarTablaTorneos();

            try {

                integracion.guardar();

                JOptionPane.showMessageDialog(
                    this,
                    "Inscripción registrada correctamente.\n"
                    + "Código: " + inscripcion.codigo
                    + "\nValor: $" + inscripcion.valorInscripcion
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Inscripción realizada en memoria, "
                    + "pero no guardada: " + ex.getMessage()
                );
            }

        } catch (GestorTorneos.ReglaException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Error de inscripción",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private GestorTorneos.Participante participanteDesdeCuenta(
            DatosProyecto2.Cuenta cuenta,
            String idTorneo
    ) throws GestorTorneos.ReglaException {

        return new GestorTorneos.Participante(
            cuenta.login,
            cuenta.login,
            cuenta.categoria,
            cuenta.rolTorneo,
            datos.torneos().tienePreferencia(idTorneo, cuenta.login),
            datos.turnos(cuenta.login),
            java.util.Collections.emptyList()
        );
    }
    
    private DatosProyecto2.Cuenta seleccionarPareja(
            GestorTorneos.Torneo torneo) {

        List<DatosProyecto2.Cuenta> disponibles = new ArrayList<>();

        // Buscar otras cuentas registradas
        for (DatosProyecto2.Cuenta cuenta : datos.cuentasRegistradas()) {

            boolean otraPersona =
                !cuenta.login.equalsIgnoreCase(cuentaActual.login);

            boolean categoriaCorrecta =
                cuenta.categoria.equalsIgnoreCase(torneo.categoria);

            botonHistorialDeportivo.setVisible(cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR);
        botonGestionDeportiva.setVisible(cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR || cuentaActual.perfil == DatosProyecto2.Perfil.EMPLEADO);
        botonMisTurnos.setVisible(cuentaActual.perfil == DatosProyecto2.Perfil.EMPLEADO);
        boolean puedeParticipar =
                cuenta.perfil != DatosProyecto2.Perfil.ADMINISTRADOR
                && cuenta.rolTorneo != GestorTorneos.Rol.EQUIPO;

            if (otraPersona && categoriaCorrecta && puedeParticipar) {
                disponibles.add(cuenta);
            }
        }

        if (disponibles.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "No hay parejas registradas para esta categoría."
            );

            return null;
        }

        String[] opciones = disponibles.stream()
            .map(c -> c.login)
            .toArray(String[]::new);

        String seleccion = (String) JOptionPane.showInputDialog(
            this,
            "Selecciona tu pareja:",
            "Inscripción en dobles",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]
        );

        if (seleccion == null) {
            return null;
        }

        for (DatosProyecto2.Cuenta cuenta : disponibles) {

            if (cuenta.login.equals(seleccion)) {
                return cuenta;
            }
        }

        return null;
    }
    
    
    private void retirarmeDeTorneo() {

        if (cuentaActual == null ||
            cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR) {

            JOptionPane.showMessageDialog(this, "Acceso no autorizado.");
            return;
        }

        String id = obtenerIdTorneoSeleccionado();

        if (id == null) {
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(
            this,
            "¿Deseas retirar tu inscripcion del torneo " + id + "?",
            "Confirmar retiro",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            datos.torneos().retirar(id, cuentaActual.login);

            actualizarTablaTorneos();

            try {

                integracion.guardar();

                JOptionPane.showMessageDialog(
                    this,
                    "Retiro realizado correctamente.\n"
                    + "El cupo ha sido liberado."
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "El retiro se realizo en memoria, "
                    + "pero no pudo guardarse: " + ex.getMessage()
                );
            }

        } catch (GestorTorneos.ReglaException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "No se pudo realizar el retiro",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private void mostrarInscritosTorneo() {

        String id = obtenerIdTorneoSeleccionado();

        if (id == null) {
            return;
        }

        try {

            GestorTorneos.Torneo torneo =
                datos.torneos().buscar(id);

            StringBuilder texto = new StringBuilder();

            texto.append("TORNEO: ")
                 .append(torneo.nombre)
                 .append("\n");

            texto.append("Formato: ")
                 .append(torneo.formato)
                 .append("\n");

            texto.append("Estado: ")
                 .append(torneo.getEstado())
                 .append("\n\n");

            texto.append("PARTICIPANTES INSCRITOS\n");
            texto.append("--------------------------\n");

            if (torneo.getInscripciones().isEmpty()) {

                texto.append("No hay inscripciones registradas.\n");

            } else {

                for (GestorTorneos.Inscripcion inscripcion
                        : torneo.getInscripciones().values()) {

                    texto.append("\nCódigo: ")
                         .append(inscripcion.codigo)
                         .append("\n");

                    for (GestorTorneos.Participante participante
                            : inscripcion.miembros) {

                        texto.append(" - ")
                             .append(participante.nombre)
                             .append(" (")
                             .append(participante.rol)
                             .append(")\n");
                    }
                }
            }

            JTextArea area = new JTextArea(texto.toString());

            area.setEditable(false);
            area.setRows(15);
            area.setColumns(45);

            JOptionPane.showMessageDialog(
                this,
                new JScrollPane(area),
                "Inscripciones del torneo",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (GestorTorneos.ReglaException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    

    private void inscribirEquipoSeleccionado() {

    	// Solo el administrador puede usar esta operación.
    	if (cuentaActual == null ||
    			cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR) {

    		JOptionPane.showMessageDialog(this, "Acceso no autorizado.");
    		return;
    	}

    	String id = obtenerIdTorneoSeleccionado();

    	if (id == null) {
        return;
    	}

    	try {

    		GestorTorneos.Torneo torneo =
    				datos.torneos().buscar(id);

    		if (torneo.formato != GestorTorneos.Formato.EQUIPOS) {

    			JOptionPane.showMessageDialog(
    					this,
    					"Selecciona un torneo de formato EQUIPOS."
    					);
    			return;
    		}

    		// Obtener el sistema original del Proyecto 1.
    		Object original = integracion.getSistemaOriginal();

    		if (!(original instanceof SistemaClub)) {

    			JOptionPane.showMessageDialog(
    					this,
    					"No se encuentra conectado el sistema del Proyecto 1."
    					);
    			return;
    		}

    		SistemaClub sistema = (SistemaClub) original;

    		List<Equipo> equiposValidos = new ArrayList<>();
    		List<String> opciones = new ArrayList<>();

    		// Consultar los equipos realmente registrados.
    		for (Equipo equipo : sistema.getClub().getEquipos()) {

    			if (equipo.getDeporte() == null ||
    					equipo.getCategoria() == null) {
    				continue;
    			}

    			boolean mismoDeporte =
    					equipo.getDeporte().getNombre()
    					.equalsIgnoreCase(torneo.deporte);

    			boolean mismaCategoria =
    					equipo.getCategoria().getNombre()
    					.equalsIgnoreCase(torneo.categoria);

    			int cantidadJugadores =
    					equipo.getInscripciones().size();

    			int minimoJugadores =
    					equipo.getDeporte().getMinimoJugadores();

    			boolean equipoCompleto =
    					minimoJugadores > 0 &&
    					cantidadJugadores >= minimoJugadores;

    					if (mismoDeporte && mismaCategoria && equipoCompleto) {

    						equiposValidos.add(equipo);

    						opciones.add(
    								equipo.getNombre() +
    								" (" + cantidadJugadores + " jugadores)"
    								);
    					}
    		}

    		if (equiposValidos.isEmpty()) {

    			JOptionPane.showMessageDialog(
    					this,
    					"No hay equipos completos compatibles con este torneo.\n"
    							+ "Primero registra el equipo y sus jugadores en el club."
    					);
    			return;
    		}

    		String seleccion = (String) JOptionPane.showInputDialog(
    				this,
    				"Selecciona un equipo para inscribir:",
    				"Inscripción de equipos",
    				JOptionPane.QUESTION_MESSAGE,
    				null,
    				opciones.toArray(new String[0]),
    				opciones.get(0)
    				);

    		if (seleccion == null) {
    			return;
    		}

    		int posicion = opciones.indexOf(seleccion);

    		if (posicion < 0) {
    			return;
    		}

    		Equipo equipoElegido = equiposValidos.get(posicion);

    		// Obtener los integrantes reales del equipo.
    		List<String> socios = new ArrayList<>();

    		for (InscripcionEquipo inscripcion
    				: equipoElegido.getInscripciones()) {

    			if (inscripcion.getSocio() == null ||
    					inscripcion.getSocio().getLogin() == null) {

    				JOptionPane.showMessageDialog(
    						this,
    						"El equipo contiene un integrante inválido."
    						);
    				return;
    			}

    			socios.add(inscripcion.getSocio().getLogin());
    		}

    		// Representar el equipo en GestorTorneos.
    		GestorTorneos.Participante participante =
    				new GestorTorneos.Participante(
    						equipoElegido.getNombre(),
    						equipoElegido.getNombre(),
    						equipoElegido.getCategoria().getNombre(),
    						GestorTorneos.Rol.EQUIPO,
    						datos.torneos().tienePreferencia(
    								id, equipoElegido.getNombre()
    								),
    						java.util.Collections.emptySet(),
    						socios
    						);

    		GestorTorneos.Inscripcion nueva =
    				datos.torneos().inscribir(
    						id,
    						equipoElegido.getNombre(),
    						List.of(participante)
    						);

    		actualizarTablaTorneos();

    		try {

    			integracion.guardar();

    			JOptionPane.showMessageDialog(
    					this,
    					"Equipo inscrito correctamente.\n"
    							+ "Código: " + nueva.codigo +
    							"\nIntegrantes: " + socios.size()
    					);

    		} catch (Exception ex) {

    			JOptionPane.showMessageDialog(
    					this,
    					"La inscripción se realizó en memoria, "
    							+ "pero no se pudo guardar: " + ex.getMessage()
    					);
    		}

    	} catch (GestorTorneos.ReglaException ex) {

    		JOptionPane.showMessageDialog(
    				this,
    				ex.getMessage(),
    				"Error de inscripción",
    				JOptionPane.ERROR_MESSAGE
    				);
    	}
    }

    
    private JPanel panelDeportes() {

        JPanel panel = panelVacio("Equipos deportivos");

        // Barra de acciones
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton actualizar = new JButton("Actualizar equipos");

        botonRegistrarEquipo = new JButton("Registrar equipo");
        botonRegistrarEquipo.setVisible(false);

        actualizar.addActionListener(e -> actualizarTablaEquipos());

        botonRegistrarEquipo.addActionListener(
            e -> mostrarFormularioRegistrarEquipo()
        );

        barra.add(actualizar);
        barra.add(botonRegistrarEquipo);
        
        botonRegistrarSocio = new JButton("Registrar socio");
        botonRegistrarSocio.setVisible(false);

        botonRegistrarSocio.addActionListener(
            e -> registrarSocioOriginal()
        );

        barra.add(botonRegistrarSocio);
        
        botonAgregarJugador = new JButton("Añadir jugador");
        botonAgregarJugador.setVisible(false);

        botonAgregarJugador.addActionListener(
            e -> agregarJugadorAlEquipo()
        );

        barra.add(botonAgregarJugador);
        botonHistorialDeportivo = new JButton("Actividad deportiva");
        botonHistorialDeportivo.addActionListener(e -> mostrarActividadDeportiva());
        barra.add(botonHistorialDeportivo);
        botonGestionDeportiva = new JButton("Gestion deportiva");
        botonGestionDeportiva.addActionListener(e -> gestionarActividadDeportiva());
        botonMisTurnos = new JButton("Mis turnos");
        botonMisTurnos.addActionListener(e -> solicitarCambioPropio());
        JPanel accionesExtra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        accionesExtra.add(botonGestionDeportiva); accionesExtra.add(botonMisTurnos);
        JPanel barras = new JPanel(new GridLayout(2, 1));
        barras.add(barra); barras.add(accionesExtra);

        panel.add(barras, BorderLayout.NORTH);

        
        modeloEquipos = new DefaultTableModel(
            new String[]{
                "Nombre", "Deporte", "Categoria",
                "Integrantes", "Minimo", "Cupo maximo", "Estado"
            }, 0
        ) {
          
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaEquipos = new JTable(modeloEquipos);

        tablaEquipos.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tablaEquipos.setAutoCreateRowSorter(true);

        panel.add(new JScrollPane(tablaEquipos), BorderLayout.CENTER);

        // Información inferior
        detalleEquipo = new JLabel("Equipos registrados en el club.");

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        abajo.add(detalleEquipo);

        panel.add(abajo, BorderLayout.SOUTH);

        actualizarTablaEquipos();

        return panel;
    }
    
    private void actualizarTablaEquipos() {

        modeloEquipos.setRowCount(0);

        Object original = integracion.getSistemaOriginal();

        if (!(original instanceof SistemaClub)) {
            detalleEquipo.setText("Sistema original no disponible.");
            return;
        }

        SistemaClub sistema = (SistemaClub) original;

        for (Equipo equipo : sistema.getClub().getEquipos()) {

            int integrantes = equipo.getInscripciones().size();

            int minimo = equipo.getDeporte().getMinimoJugadores();

            String estado = integrantes >= minimo
                ? "Completo"
                : "Incompleto";

            modeloEquipos.addRow(new Object[]{
                equipo.getNombre(),
                equipo.getDeporte().getNombre(),
                equipo.getCategoria().getNombre(),
                integrantes,
                minimo,
                equipo.getCupoMaximo(),
                estado
            });
        }

        detalleEquipo.setText(
            "Equipos registrados: " + modeloEquipos.getRowCount()
        );
    }
    
    private Equipo obtenerEquipoSeleccionado() {

        int fila = tablaEquipos.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Primero selecciona un equipo de la tabla."
            );
            return null;
        }

        int filaModelo = tablaEquipos.convertRowIndexToModel(fila);

        String nombreEquipo =
            modeloEquipos.getValueAt(filaModelo, 0).toString();

        if (!(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) {
            JOptionPane.showMessageDialog(
                this,
                "No se encuentra el sistema original."
            );
            return null;
        }
        
        for (Equipo equipo : sistema.getClub().getEquipos()) {

            if (equipo.getNombre().equalsIgnoreCase(nombreEquipo)) {
                return equipo;
            }
        }

        JOptionPane.showMessageDialog(
            this,
            "No se encontro el equipo seleccionado."
        );

        return null;
    }
    
    
    private void mostrarFormularioRegistrarEquipo() {

        if (cuentaActual == null ||
            cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR) {

            JOptionPane.showMessageDialog(this, "Acceso no autorizado.");
            return;
        }

        JTextField nombre = new JTextField();
        JTextField deporte = new JTextField();
        JTextField categoria = new JTextField();

        JTextField minimo = new JTextField("5");
        JTextField edadMin = new JTextField("18");
        JTextField edadMax = new JTextField("80");
        JTextField cupoMaximo = new JTextField("15");

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));

        formulario.add(new JLabel("Nombre:"));
        formulario.add(nombre);

        formulario.add(new JLabel("Deporte:"));
        formulario.add(deporte);

        formulario.add(new JLabel("Categoria:"));
        formulario.add(categoria);

        formulario.add(new JLabel("Minimo de jugadores:"));
        formulario.add(minimo);

        formulario.add(new JLabel("Edad minima:"));
        formulario.add(edadMin);

        formulario.add(new JLabel("Edad maxima:"));
        formulario.add(edadMax);

        formulario.add(new JLabel("Cupo maximo:"));
        formulario.add(cupoMaximo);

        int opcion = JOptionPane.showConfirmDialog(
            this,
            formulario,
            "Registrar equipo",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String nombreEquipo = nombre.getText().trim();
            String nombreDeporte = deporte.getText().trim();
            String nombreCategoria = categoria.getText().trim();

            int minJugadores = Integer.parseInt(minimo.getText().trim());
            int minEdad = Integer.parseInt(edadMin.getText().trim());
            int maxEdad = Integer.parseInt(edadMax.getText().trim());
            int maxJugadores = Integer.parseInt(cupoMaximo.getText().trim());

            if (nombreEquipo.isBlank() ||
                nombreDeporte.isBlank() ||
                nombreCategoria.isBlank() ||
                minJugadores < 1 ||
                minEdad < 0 ||
                maxEdad < minEdad ||
                maxJugadores < minJugadores) {

                throw new IllegalArgumentException(
                    "Los datos del equipo no son validos."
                );
            }

            SistemaClub sistema =
                (SistemaClub) integracion.getSistemaOriginal();

            if (sistema == null) {
                JOptionPane.showMessageDialog(
                    this, "No se encuentra el sistema original."
                );
                return;
            }

            // Evitar nombres repetidos
            for (Equipo existente : sistema.getClub().getEquipos()) {

                if (existente.getNombre()
                        .equalsIgnoreCase(nombreEquipo)) {

                    JOptionPane.showMessageDialog(
                        this, "Ya existe un equipo con ese nombre."
                    );
                    return;
                }
            }

            Equipo nuevo = new Equipo(
                nombreEquipo,
                new Deporte(nombreDeporte, minJugadores),
                new Categoria(nombreCategoria, minEdad, maxEdad),
                maxJugadores
            );

            sistema.getClub().registrarEquipo(nuevo);

            actualizarTablaEquipos();

            try {

                integracion.guardar();

                JOptionPane.showMessageDialog(
                    this, "Equipo registrado correctamente."
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Equipo creado en memoria, pero no se pudo guardar: "
                        + ex.getMessage()
                );
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Revisa los valores numericos.",
                "Datos incorrectos",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Datos incorrectos",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private void agregarJugadorAlEquipo() {

        if (cuentaActual == null ||
            cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR) {

            JOptionPane.showMessageDialog(this, "Acceso no autorizado.");
            return;
        }

        // Obtener el equipo elegido en la tabla
        Equipo equipo = obtenerEquipoSeleccionado();

        if (equipo == null) {
            return;
        }

        // Validar acceso administrativo del Proyecto 1
        if (!accederComoAdministradorOriginal()) {
            return;
        }

        SistemaClub sistema =
            (SistemaClub) integracion.getSistemaOriginal();

        try {

            List<Socio> sociosDisponibles = new ArrayList<>();

            // Buscar los socios registrados en el Proyecto 1
            for (Usuario usuario : sistema.getUsuarios()
                    .getUsuarios(tokenAdministradorOriginal)) {

                if (usuario instanceof Socio socio) {

                    // No ofrecer socios que ya esten en este equipo
                    if (!equipo.contieneSocio(socio)) {
                        sociosDisponibles.add(socio);
                    }
                }
            }
            if (sociosDisponibles.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "No hay socios disponibles para añadir."
                );

                return;
            }

            // Preparar la lista desplegable
            String[] nombres = sociosDisponibles.stream()
                .map(Socio::getLogin)
                .toArray(String[]::new);

            JComboBox<String> selectorSocio =
                new JComboBox<>(nombres);

            JTextField posicion = new JTextField("Delantero");
            JTextField camiseta = new JTextField("10");

            JPanel formulario =
                new JPanel(new GridLayout(0, 2, 8, 8));

            formulario.add(new JLabel("Equipo:"));
            formulario.add(new JLabel(equipo.getNombre()));

            formulario.add(new JLabel("Socio:"));
            formulario.add(selectorSocio);

            formulario.add(new JLabel("Posicion:"));
            formulario.add(posicion);

            formulario.add(new JLabel("Numero de camiseta:"));
            formulario.add(camiseta);

            int opcion = JOptionPane.showConfirmDialog(
                this,
                formulario,
                "Añadir jugador al equipo",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );
            
            if (opcion != JOptionPane.OK_OPTION) {
                return;
            }

            int indice = selectorSocio.getSelectedIndex();

            if (indice < 0) {
                return;
            }

            Socio elegido = sociosDisponibles.get(indice);

            String posicionElegida = posicion.getText().trim();

            if (posicionElegida.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Debes indicar la posicion del jugador."
                );
                return;
            }

            int numero = Integer.parseInt(
                camiseta.getText().trim()
            );
            
         // Utilizar las reglas originales del Proyecto 1
            sistema.getClub().inscribirSocioEnEquipo(
                elegido,
                equipo,
                posicionElegida,
                numero
            );

            actualizarTablaEquipos();

            // Guardar los cambios
            try {

                integracion.guardar();

                JOptionPane.showMessageDialog(
                    this,
                    "Jugador añadido correctamente.\n"
                    + "Socio: " + elegido.getLogin()
                    + "\nEquipo: " + equipo.getNombre()
                    + "\nCamiseta: " + numero
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Jugador añadido en memoria, "
                    + "pero no se pudo guardar: "
                    + ex.getMessage()
                );
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "El numero de camiseta debe ser un entero.",
                "Datos incorrectos",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (ReglaNegocioException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "No se pudo añadir el jugador",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    

    private boolean accederComoAdministradorOriginal() {

    	if (cuentaActual == null ||
    			cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR) {

    		JOptionPane.showMessageDialog(this, "Acceso no autorizado.");
    		return false;
    	}

    	if (!(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) {

    		JOptionPane.showMessageDialog(
    				this, "No se encontro el sistema del Proyecto 1."
    				);
    		return false;
    	}

    	GestorUsuarios usuarios = sistema.getUsuarios();

    	// Reutilizar una sesion administrativa valida
    	if (tokenAdministradorOriginal != null) {
    		try {
    			usuarios.exigirRol(
    					tokenAdministradorOriginal,
    					GestorUsuarios.Rol.ADMINISTRADOR
    					);
    			return true;

    		} catch (ReglaNegocioException ex) {
    			tokenAdministradorOriginal = null;
    		}
    	}

    	Object[] alternativas = {
    			"Iniciar sesion",
    			"Crear administrador inicial",
    			"Cancelar"
    	};

    	int modo = JOptionPane.showOptionDialog(
    			this,
    			"El Proyecto 1 tiene un registro de usuarios independiente.\n"
    					+ "Crea el administrador inicial solo si todavia no existe uno.",
    					"Administracion del Proyecto 1",
    					JOptionPane.DEFAULT_OPTION,
    					JOptionPane.QUESTION_MESSAGE,
    					null,
    					alternativas,
    					alternativas[0]
    			);

    	if (modo != 0 && modo != 1) {
    		return false;
    	}

    	JTextField login = new JTextField();
    	JPasswordField clave = new JPasswordField();

    	JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));

    	campos.add(new JLabel("Usuario administrador:"));
    	campos.add(login);

    	campos.add(new JLabel("Contrasena:"));
    	campos.add(clave);

    	int opcion = JOptionPane.showConfirmDialog(
    			this,
    			campos,
    			"Credenciales del Proyecto 1",
    			JOptionPane.OK_CANCEL_OPTION,
    			JOptionPane.PLAIN_MESSAGE
    			);

    	if (opcion != JOptionPane.OK_OPTION) {
    		return false;
    	}

    	try {
    		String usuario = login.getText().trim();
    		String contrasena = new String(clave.getPassword());

    		// Solo se permite crear el administrador inicial
    		// cuando el registro original esta vacio.
    		if (modo == 1) {

    			usuarios.registrarAdministradorInicial(
    					new Administrador(usuario, contrasena)
    					);

    			integracion.guardar();
    		}

    		String token = usuarios.iniciarSesion(
    				usuario, contrasena
    				);

    		usuarios.exigirRol(
    				token, GestorUsuarios.Rol.ADMINISTRADOR
    				);

    		tokenAdministradorOriginal = token;

    		return true;

    	} catch (Exception ex) {

    		JOptionPane.showMessageDialog(
    				this,
    				ex.getMessage(),
    				"Acceso al Proyecto 1",
    				JOptionPane.ERROR_MESSAGE
    				);

    		return false;
    	}
    }
    
    private void registrarSocioOriginal() {

        if (!accederComoAdministradorOriginal()) {
            return;
        }

        SistemaClub sistema =
            (SistemaClub) integracion.getSistemaOriginal();

        JTextField login = new JTextField();
        JPasswordField clave = new JPasswordField();
        JTextField fechaNacimiento = new JTextField("2001-04-15");

        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));

        campos.add(new JLabel("Login del nuevo socio:"));
        campos.add(login);

        campos.add(new JLabel("Contrasena (minimo 8 caracteres):"));
        campos.add(clave);

        campos.add(new JLabel("Nacimiento (AAAA-MM-DD):"));
        campos.add(fechaNacimiento);

        int opcion = JOptionPane.showConfirmDialog(
            this,
            campos,
            "Registrar socio del Proyecto 1",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }
        try {

            Socio nuevo = new Socio(
                login.getText().trim(),
                new String(clave.getPassword()),
                LocalDate.parse(fechaNacimiento.getText().trim())
            );

            if (nuevo.getFechaNacimiento().isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                    "La fecha de nacimiento no puede ser futura."
                );
            }

            // Registrar en el gestor original
            sistema.getUsuarios().registrarUsuario(
                tokenAdministradorOriginal,
                nuevo
            );

            // Guardar el sistema
            integracion.guardar();

            long cantidad = sistema.getUsuarios()
                .getUsuarios(tokenAdministradorOriginal)
                .stream()
                .filter(Socio.class::isInstance)
                .count();

            JOptionPane.showMessageDialog(
                this,
                "Socio registrado: " + nuevo.getLogin()
                + "\nSocios del Proyecto 1: " + cantidad
            );

        } catch (ReglaNegocioException |
                 DateTimeParseException |
                 IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "No se registro el socio",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                this,
                "Error al guardar: " + ex.getMessage(),
                "Persistencia",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }


    private void cargarInstalacionesPrueba() {

        instalaciones.clear();

        Disciplina tenis = new Disciplina("Tenis", 2);

        instalaciones.add(
            new Instalacion("TEN-01", tenis, 4, false)
        );

        instalaciones.add(
            new Instalacion("TEN-02", tenis, 4, true)
        );
    }


    private void limpiarSociosReserva() {
        sociosReserva.clear();
        selectorSocioReserva.removeAllItems();
        selectorSocioReserva.addItem("Seleccionar socio");
        botonRegistrarReserva.setEnabled(false);
    }

    private void cargarSociosReserva() {
        limpiarSociosReserva();
        if (cuentaActual == null ||
            !(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) {
            return;
        }
        GestorUsuarios usuarios = sistema.getUsuarios();
        try {
            if (cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR) {
                if (!accederComoAdministradorOriginal()) return;
                for (Usuario usuario : usuarios.getUsuarios(tokenAdministradorOriginal)) {
                    if (usuario instanceof Socio socio) sociosReserva.add(socio);
                }
            } else if (cuentaActual.perfil == DatosProyecto2.Perfil.SOCIO) {
                JTextField login = new JTextField(cuentaActual.login);
                 login.setEditable(false);
                JPasswordField clave = new JPasswordField();
                JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
                formulario.add(new JLabel("Usuario del Proyecto 1:"));
                formulario.add(login);
                formulario.add(new JLabel("Contrasena del Proyecto 1:"));
                formulario.add(clave);
                if (JOptionPane.showConfirmDialog(this, formulario,
                        "Autenticar socio del Proyecto 1", JOptionPane.OK_CANCEL_OPTION)
                        != JOptionPane.OK_OPTION) return;
                String token = usuarios.iniciarSesion(login.getText().trim(),
                        new String(clave.getPassword()));
                try {
                    Usuario usuario = usuarios.usuarioAutenticado(token);
                    if (usuario instanceof Socio socio && socio.getLogin().equalsIgnoreCase(cuentaActual.login)) sociosReserva.add(socio);
                    else JOptionPane.showMessageDialog(this, "La cuenta original no es de un socio.");
                } finally {
                    usuarios.cerrarSesion(token);
                }
            }
            if (sociosReserva.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay socios disponibles.");
                return;
            }
            selectorSocioReserva.removeAllItems();
            for (Socio socio : sociosReserva) selectorSocioReserva.addItem(socio.getLogin());
            botonRegistrarReserva.setEnabled(true);
        } catch (ReglaNegocioException ex) {
            limpiarSociosReserva();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Acceso", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel panelReservas() {

    JPanel panel = panelVacio("Reservas de instalaciones");

    JPanel campos = new JPanel(
        new GridLayout(7, 2, 10, 10)
    );

    // Componentes del formulario

    selectorSocioReserva = new JComboBox<>();
    selectorSocioReserva.addItem("Seleccionar socio");

    JComboBox<String> selectorInstalacion = new JComboBox<>();

    for (Instalacion instalacion : instalaciones) {

        selectorInstalacion.addItem(
            instalacion.getCodigo()
            + " - "
            + instalacion.getDisciplina().getNombre()
        );
    }

    JTextField campoFecha = new JTextField(
        LocalDate.now().plusDays(1).toString()
    );

    JTextField campoHoraInicio = new JTextField("10:00");

    JTextField campoHoraFin = new JTextField("11:00");

    JTextField campoJugadores = new JTextField("2");

    JComboBox<Modalidad> selectorModalidad = new JComboBox<>(Modalidad.values());

    // Organizacion de los campos

    botonCargarSocios = new JButton("Cargar socios");

    botonCargarSocios.addActionListener(
        e -> cargarSociosReserva()
    );

    JPanel panelSelectorSocio = new JPanel(
        new BorderLayout(5, 5)
    );

    panelSelectorSocio.add(
        selectorSocioReserva,
        BorderLayout.CENTER
    );

    panelSelectorSocio.add(
        botonCargarSocios,
        BorderLayout.EAST
    );

    campos.add(new JLabel("Socio responsable:"));
    campos.add(panelSelectorSocio);

    campos.add(new JLabel("Instalacion:"));
    campos.add(selectorInstalacion);

    campos.add(new JLabel("Fecha (AAAA-MM-DD):"));
    campos.add(campoFecha);

    campos.add(new JLabel("Hora de inicio (HH:MM):"));
    campos.add(campoHoraInicio);

    campos.add(new JLabel("Hora de finalizacion (HH:MM):"));
    campos.add(campoHoraFin);

    campos.add(new JLabel("Numero de jugadores:"));
    campos.add(campoJugadores);

    campos.add(new JLabel("Modalidad:"));
    campos.add(selectorModalidad);

    panel.add(campos, BorderLayout.NORTH);

    // Informacion del formulario

    JLabel mensajeReserva = new JLabel(
        "Completa los datos para registrar una reserva.",
        SwingConstants.CENTER
    );

    panel.add(mensajeReserva, BorderLayout.CENTER);

    // Botones del formulario

    botonRegistrarReserva = new JButton("Registrar reserva");
    botonRegistrarReserva.setEnabled(false);
    botonRegistrarReserva.addActionListener(e -> {
        if (cuentaActual == null || (cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR
                && cuentaActual.perfil != DatosProyecto2.Perfil.SOCIO)) return;
        int socioIndice = selectorSocioReserva.getSelectedIndex();
        int instalacionIndice = selectorInstalacion.getSelectedIndex();
        if (socioIndice < 0 || socioIndice >= sociosReserva.size() ||
                instalacionIndice < 0 || instalacionIndice >= instalaciones.size()) {
            JOptionPane.showMessageDialog(this, "Selecciona un socio y una instalacion.");
            return;
        }
        if (!(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) return;
        if (cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR &&
                !accederComoAdministradorOriginal()) return;
        try {
            Reserva nueva = new Reserva(sociosReserva.get(socioIndice),
                    instalaciones.get(instalacionIndice),
                    LocalDate.parse(campoFecha.getText().trim()),
                    LocalTime.parse(campoHoraInicio.getText().trim()),
                    LocalTime.parse(campoHoraFin.getText().trim()),
                    Integer.parseInt(campoJugadores.getText().trim()),
                    (Modalidad) selectorModalidad.getSelectedItem());
            sistema.getClub().registrarReserva(nueva);
            try {
                integracion.guardar();
                mensajeReserva.setText("Reserva registrada y guardada correctamente.");
                JOptionPane.showMessageDialog(this, "Reserva registrada correctamente.");
            } catch (Exception ex) {
                mensajeReserva.setText("Reserva registrada en memoria, no guardada.");
                JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(),
                        "Persistencia", JOptionPane.ERROR_MESSAGE);
            }
        } catch (DateTimeParseException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Revisa la fecha, las horas y el numero de jugadores.",
                    "Datos incorrectos", JOptionPane.ERROR_MESSAGE);
        } catch (ReglaNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Reserva rechazada", JOptionPane.ERROR_MESSAGE);
        }
    });

    JButton botonLimpiar =
        new JButton("Limpiar formulario");

    botonLimpiar.addActionListener(e -> {

    	if (selectorSocioReserva.getItemCount() > 0) {
    	    selectorSocioReserva.setSelectedIndex(0);
    	}
        selectorInstalacion.setSelectedIndex(0);

        campoFecha.setText(
            LocalDate.now().plusDays(1).toString()
        );

        campoHoraInicio.setText("");
        campoHoraFin.setText("");
        campoJugadores.setText("");

        selectorModalidad.setSelectedIndex(0);

        mensajeReserva.setText(
            "Completa los datos para registrar una reserva."
        );
    });

    JPanel acciones = new JPanel(
        new FlowLayout(FlowLayout.CENTER)
    );

    acciones.add(botonRegistrarReserva);
    acciones.add(botonLimpiar);
    JButton consultar = new JButton("Consultar reservas");
    consultar.addActionListener(e -> mostrarReservasRegistradas());
    acciones.add(consultar);

    panel.add(acciones, BorderLayout.SOUTH);

    return panel;
}



private DefaultTableModel modeloInventario;

private JPanel panelInventario() {

    JPanel panel = panelVacio("Inventario de la tienda");

    DefaultTableModel modelo = new DefaultTableModel(
        new String[]{
            "Fecha",
            "Tipo",
            "Articulo",
            "Origen",
            "Destino",
            "Cantidad",
            "Responsable"
        }, 0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    modeloInventario = modelo;
    JTable tabla = new JTable(modelo);

    tabla.setAutoCreateRowSorter(true);

    JLabel estado = new JLabel(
        "Consulta los movimientos de inventario."
    );

    JButton actualizar = new JButton("Actualizar inventario");

    actualizar.addActionListener(e -> {

        modelo.setRowCount(0);

        if (cuentaActual == null ||
            (cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR
            && cuentaActual.perfil != DatosProyecto2.Perfil.EMPLEADO)) {

            estado.setText("Acceso no autorizado.");
            return;
        }

        if (!(integracion.getSistemaOriginal()
                instanceof SistemaClub sistema)) {

            estado.setText("Sistema no disponible.");
            return;
        }

        for (var movimiento : sistema.getTienda().getMovimientos()) {

            modelo.addRow(new Object[]{
                movimiento.getFecha(),
                movimiento.getTipo(),
                movimiento.getCodigoArticulo(),
                movimiento.getOrigen(),
                movimiento.getDestino(),
                movimiento.getCantidad(),
                movimiento.getResponsable()
            });
        }

        estado.setText(
            "Movimientos registrados: " + modelo.getRowCount()
        );
    });

    JPanel barra = new JPanel(
        new FlowLayout(FlowLayout.LEFT)
    );

    barra.add(actualizar);
    JButton gestionar = new JButton("Gestionar stock");
    gestionar.addActionListener(e -> gestionarInventario(actualizar::doClick));
    JButton existencias = new JButton("Existencias y alertas");
    existencias.addActionListener(e -> mostrarExistencias());
    barra.add(gestionar);
    barra.add(existencias);

    panel.add(barra, BorderLayout.NORTH);
    panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
    panel.add(estado, BorderLayout.SOUTH);

    return panel;
}


    private Usuario autenticarComprador(SistemaClub sistema, boolean soloSocio) {
        if (cuentaActual == null || (cuentaActual.perfil != DatosProyecto2.Perfil.SOCIO
                && (soloSocio || cuentaActual.perfil != DatosProyecto2.Perfil.EMPLEADO))) {
            JOptionPane.showMessageDialog(this, "Operacion no autorizada para este perfil.");
            return null;
        }
        JTextField login = new JTextField(cuentaActual.login);
                 login.setEditable(false);
        JPasswordField clave = new JPasswordField();
        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
        campos.add(new JLabel("Usuario del Proyecto 1:")); campos.add(login);
        campos.add(new JLabel("Contrasena del Proyecto 1:")); campos.add(clave);
        if (JOptionPane.showConfirmDialog(this, campos, "Autenticar comprador",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return null;
        GestorUsuarios gestor = sistema.getUsuarios();
        try {
            String token = gestor.iniciarSesion(login.getText().trim(), new String(clave.getPassword()));
            try {
                Usuario usuario = gestor.usuarioAutenticado(token);
                if (usuario.getLogin().equalsIgnoreCase(cuentaActual.login) && ((cuentaActual.perfil == DatosProyecto2.Perfil.SOCIO && usuario instanceof Socio)
                    || (!soloSocio && cuentaActual.perfil == DatosProyecto2.Perfil.EMPLEADO && usuario instanceof Empleado))) {
                    return usuario;
                }
                JOptionPane.showMessageDialog(this, "El perfil original no coincide.");
            } finally { gestor.cerrarSesion(token); }
        } catch (ReglaNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        return null;
    }

    private void comprarProducto(boolean cafeteria, JTable tabla, Runnable actualizar) {
        if (!(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) return;
        int[] filas = tabla.getSelectedRows();
        if (filas.length == 0) { JOptionPane.showMessageDialog(this, "Selecciona uno o varios productos."); return; }
        Map<String, JTextField> cantidades = new LinkedHashMap<>();
        for (int fila : filas) cantidades.put(tabla.getValueAt(fila, 0).toString(), new JTextField("1"));
        Usuario comprador = autenticarComprador(sistema, cafeteria);
        if (comprador == null) return;
        JTextField puntos = new JTextField("0");
        JTextField descuento = new JTextField();
        JTextField propina = new JTextField("0");
        javax.swing.JCheckBox informado = new javax.swing.JCheckBox("Alergenos informados");
        JComboBox<String> ubicacion = new JComboBox<>();
        ubicacion.addItem("Cafeteria");
        for (Instalacion i : instalaciones) ubicacion.addItem(i.getCodigo());
        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
        for (var entrada : cantidades.entrySet()) {
            campos.add(new JLabel(entrada.getKey() + " (cantidad):")); campos.add(entrada.getValue());
        }
        campos.add(new JLabel("Puntos a redimir:")); campos.add(puntos);
        if (cafeteria) {
            campos.add(new JLabel("Propina (%):")); campos.add(propina);
            campos.add(new JLabel("Lugar de consumo:")); campos.add(ubicacion);
            for (ProductoCafeteria p : sistema.getCafeteria().getProductos()) {
                if (cantidades.containsKey(p.getCodigo()) && p instanceof Snack snack) {
                    campos.add(new JLabel("Alergenos: " + p.getNombre())); campos.add(new JLabel(snack.getAlergenos().toString()));
                }
            }
            campos.add(new JLabel("Confirmacion:")); campos.add(informado);
        } else {
            campos.add(new JLabel("Codigo descuento (opcional):")); campos.add(descuento);
        }
        if (JOptionPane.showConfirmDialog(this, campos, "Confirmar compra",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            Map<String, Integer> carrito = new LinkedHashMap<>();
            for (var entrada : cantidades.entrySet()) carrito.put(entrada.getKey(), Integer.parseInt(entrada.getValue().getText().trim()));
            int redimir = Integer.parseInt(puntos.getText().trim());
            Venta venta;
            if (cafeteria) {
                int indice = ubicacion.getSelectedIndex();
                Instalacion lugar = indice <= 0 ? null : instalaciones.get(indice - 1);
                venta = sistema.getCafeteria().vender((Socio) comprador, carrito, lugar,
                    informado.isSelected(), Double.parseDouble(propina.getText().trim()), redimir);
            } else {
                venta = sistema.getTienda().vender(comprador, carrito, descuento.getText().trim(), redimir);
            }
            actualizar.run();
            String resumen = String.format("Subtotal: %.2f\nDescuento: %.2f\nImpuesto: %.2f\nPuntos redimidos: %.2f\nTotal pagado: %.2f",
                venta.getSubtotal(), venta.getDescuento(), venta.getImpuesto(), venta.getPuntosRedimidos(), venta.getTotalPagado());
            if (venta instanceof VentaCafeteria v) resumen += String.format("\nPropina: %.2f", v.getPropina());
            try { integracion.guardar(); }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Venta registrada en memoria, no guardada: " + ex.getMessage() + "\n" + resumen);
                return;
            }
            JOptionPane.showMessageDialog(this, resumen, "Compra registrada", JOptionPane.INFORMATION_MESSAGE);
        } catch (ReglaNegocioException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Compra rechazada", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel saldoFidelizacion;

    private JPanel panelFidelizacion() {
        JPanel panel = panelVacio("Puntos de fidelizacion");
        JLabel saldo = new JLabel("Consulta tu saldo de puntos.", SwingConstants.CENTER);
        saldoFidelizacion = saldo;
        JButton consultar = new JButton("Consultar saldo");
        consultar.addActionListener(e -> {
            saldo.setText("Consulta tu saldo de puntos.");
            if (!(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) return;
            Usuario comprador = autenticarComprador(sistema, false);
            if (comprador != null) saldo.setText(String.format("Saldo de %s: %.2f puntos", comprador.getLogin(), sistema.getFidelidad().getSaldo(comprador)));
        });
        panel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentHidden(java.awt.event.ComponentEvent e) { saldo.setText("Consulta tu saldo de puntos."); }
        });
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(consultar); panel.add(barra, BorderLayout.NORTH); panel.add(saldo, BorderLayout.CENTER);
        return panel;
    }

private JPanel panelCatalogoComercial(boolean cafeteria) {
    JPanel panel = panelVacio(cafeteria ? "Cafeteria" : "Tienda deportiva");
    DefaultTableModel modelo = new DefaultTableModel(
        cafeteria ? new String[]{"Codigo", "Producto", "Precio base", "Tipo"}
                  : new String[]{"Codigo", "Articulo", "Precio base", "Categoria", "Existencias"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    JTable tabla = new JTable(modelo);
    tabla.setAutoCreateRowSorter(true);
    JLabel estado = new JLabel("Pulsa Actualizar catalogo.");
    JButton actualizar = new JButton("Actualizar catalogo");
    Runnable cargar = () -> {
        modelo.setRowCount(0);
        if (cuentaActual == null || cuentaActual.perfil == DatosProyecto2.Perfil.VISITANTE ||
            !(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) {
            estado.setText("Catalogo no disponible.");
            return;
        }
        try {
            if (cafeteria) {
                for (var producto : sistema.getCafeteria().getProductos()) {
                    modelo.addRow(new Object[]{producto.getCodigo(), producto.getNombre(),
                        producto.getPrecio(), producto.getClass().getSimpleName()});
                }
            } else {
                for (var articulo : sistema.getTienda().getArticulos()) {
                    modelo.addRow(new Object[]{articulo.getCodigo(), articulo.getNombre(),
                        articulo.getPrecio(), articulo.getCategoria(),
                        sistema.getTienda().getExistencias(articulo.getCodigo())});
                }
            }
            estado.setText("Productos registrados: " + modelo.getRowCount());
        } catch (ReglaNegocioException ex) {
            estado.setText(ex.getMessage());
        }
    };
    actualizar.addActionListener(e -> cargar.run());
    panel.addComponentListener(new java.awt.event.ComponentAdapter() {
        @Override
        public void componentShown(java.awt.event.ComponentEvent e) { cargar.run(); }
        @Override
        public void componentHidden(java.awt.event.ComponentEvent e) { modelo.setRowCount(0); }
    });
    JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
    barra.add(actualizar);
    JButton comprar = new JButton("Comprar seleccionados (Cmd/Ctrl)");
    comprar.addActionListener(e -> comprarProducto(cafeteria, tabla, cargar));
    barra.add(comprar);
    panel.add(barra, BorderLayout.NORTH);
    panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
    panel.add(estado, BorderLayout.SOUTH);
    return panel;
}

    private DefaultTableModel modeloSugerencias;

    private Administrador administradorComercial(SistemaClub sistema) throws ReglaNegocioException {
        if (!accederComoAdministradorOriginal()) return null;
        Usuario usuario = sistema.getUsuarios().usuarioAutenticado(tokenAdministradorOriginal);
        return usuario instanceof Administrador admin ? admin : null;
    }

    private void guardarComercial(String mensaje) {
        try {
            integracion.guardar();
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cambio realizado en memoria, no guardado: " + ex.getMessage());
        }
    }

    private void mostrarExistencias() {
        if (cuentaActual == null || (cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR
                && cuentaActual.perfil != DatosProyecto2.Perfil.EMPLEADO)) {
            JOptionPane.showMessageDialog(this, "Acceso no autorizado."); return;
        }
        if (!(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) return;
        var tienda = sistema.getTienda();
        DefaultTableModel modelo = new DefaultTableModel(new String[]{"Codigo", "Articulo", "Tienda", "Bodega", "Reposicion sugerida"}, 0) {
            @Override public boolean isCellEditable(int f, int c) { return false; }
        };
        try {
            var alertas = tienda.getSugerenciasReposicion();
            for (Articulo a : tienda.getArticulos()) modelo.addRow(new Object[]{a.getCodigo(), a.getNombre(),
                tienda.getExistencias(a.getCodigo(), UbicacionInventario.TIENDA),
                tienda.getExistencias(a.getCodigo(), UbicacionInventario.BODEGA), alertas.getOrDefault(a.getCodigo(), 0)});
            JOptionPane.showMessageDialog(this, new JScrollPane(new JTable(modelo)), "Existencias y alertas", JOptionPane.INFORMATION_MESSAGE);
        } catch (ReglaNegocioException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void gestionarInventario(Runnable actualizar) {
        if (!(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) return;
        try {
            Administrador admin = administradorComercial(sistema);
            if (admin == null) return;
            var tienda = sistema.getTienda();
            JComboBox<String> codigo = new JComboBox<>(tienda.getArticulos().stream().map(Articulo::getCodigo).toArray(String[]::new));
            if (codigo.getItemCount() == 0) { JOptionPane.showMessageDialog(this, "No hay articulos registrados."); return; }
            JComboBox<String> operacion = new JComboBox<>(new String[]{"Reabastecer", "Trasladar", "Configurar minimo"});
            JComboBox<UbicacionInventario> origen = new JComboBox<>(UbicacionInventario.values());
            JComboBox<UbicacionInventario> destino = new JComboBox<>(UbicacionInventario.values());
            destino.setSelectedItem(UbicacionInventario.BODEGA);
            JTextField cantidad = new JTextField("1");
            JPanel campos = new JPanel(new GridLayout(0,2,8,8));
            campos.add(new JLabel("Articulo")); campos.add(codigo);
            campos.add(new JLabel("Operacion")); campos.add(operacion);
            campos.add(new JLabel("Origen (solo traslado)")); campos.add(origen);
            campos.add(new JLabel("Destino / ubicacion")); campos.add(destino);
            campos.add(new JLabel("Cantidad / minimo")); campos.add(cantidad);
            if (JOptionPane.showConfirmDialog(this, campos, "Gestionar inventario", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            String c = (String) codigo.getSelectedItem(); int n = Integer.parseInt(cantidad.getText().trim());
            switch (operacion.getSelectedIndex()) {
                case 0 -> tienda.reabastecer(admin,c,(UbicacionInventario) destino.getSelectedItem(),n);
                case 1 -> tienda.trasladar(admin,c,(UbicacionInventario) origen.getSelectedItem(),(UbicacionInventario) destino.getSelectedItem(),n);
                case 2 -> tienda.configurarMinimo(admin,c,n);
            }
            guardarComercial("Inventario actualizado."); actualizar.run();
        } catch (ReglaNegocioException | IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private JPanel panelSugerencias() {
        JPanel panel = panelVacio("Sugerencias de productos");
        modeloSugerencias = new DefaultTableModel(new String[]{"Numero", "Area", "Codigo", "Solicitante", "Justificacion", "Estado", "Respuesta"},0) {
            @Override public boolean isCellEditable(int f,int c) { return false; }
        };
        JTable tabla = new JTable(modeloSugerencias); tabla.setAutoCreateRowSorter(true);
        Runnable cargar = () -> {
            modeloSugerencias.setRowCount(0);
            if (cuentaActual == null || (cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR && cuentaActual.perfil != DatosProyecto2.Perfil.EMPLEADO)) return;
            if (!(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) return;
            for (SugerenciaProducto item : sistema.getSugerencias().getSugerencias()) {
                if (cuentaActual.perfil == DatosProyecto2.Perfil.EMPLEADO && !item.getSolicitante().getLogin().equalsIgnoreCase(cuentaActual.login)) continue;
                modeloSugerencias.addRow(new Object[]{item.getNumero(),item.getArea(),item.getCodigoProducto(),item.getSolicitante().getLogin(),item.getJustificacion(),item.getEstado(),item.getRespuesta()});
            }
        };
        JButton actualizar = new JButton("Actualizar"); actualizar.addActionListener(e -> cargar.run());
        JButton proponer = new JButton("Proponer producto"); proponer.addActionListener(e -> { proponerProducto(); cargar.run(); });
        JButton aprobar = new JButton("Aprobar"); aprobar.addActionListener(e -> { resolverSugerencia(tabla,true); cargar.run(); });
        JButton rechazar = new JButton("Rechazar"); rechazar.addActionListener(e -> { resolverSugerencia(tabla,false); cargar.run(); });
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(actualizar); barra.add(proponer); barra.add(aprobar); barra.add(rechazar);
        panel.add(barra,BorderLayout.NORTH); panel.add(new JScrollPane(tabla),BorderLayout.CENTER);
        return panel;
    }

    private void proponerProducto() {
        if (cuentaActual == null || cuentaActual.perfil != DatosProyecto2.Perfil.EMPLEADO) { JOptionPane.showMessageDialog(this,"Solo empleados pueden proponer productos."); return; }
        if (!(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) return;
        Usuario usuario = autenticarComprador(sistema,false);
        if (!(usuario instanceof Empleado empleado)) return;
        if (!empleado.getLogin().equalsIgnoreCase(cuentaActual.login)) { JOptionPane.showMessageDialog(this,"Para sugerencias, los usuarios de ambos proyectos deben coincidir."); return; }
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Articulo de tienda","Bebida fria","Bebida caliente","Snack"});
        JTextField codigo = new JTextField(), nombre = new JTextField(), precio = new JTextField(), categoria = new JTextField(), justificacion = new JTextField();
        JPanel campos = new JPanel(new GridLayout(0,2,8,8));
        campos.add(new JLabel("Tipo")); campos.add(tipo); campos.add(new JLabel("Codigo")); campos.add(codigo);
        campos.add(new JLabel("Nombre")); campos.add(nombre); campos.add(new JLabel("Precio base")); campos.add(precio);
        campos.add(new JLabel("Categoria (tienda)")); campos.add(categoria); campos.add(new JLabel("Justificacion")); campos.add(justificacion);
        javax.swing.JList<Alergeno> alergenos = new javax.swing.JList<>(Alergeno.values());
        campos.add(new JLabel("Alergenos (snack; seleccion multiple)")); campos.add(new JScrollPane(alergenos));
        if (JOptionPane.showConfirmDialog(this,campos,"Proponer producto",JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            double p = Double.parseDouble(precio.getText().trim()); String c = codigo.getText(), n = nombre.getText(), j = justificacion.getText();
            var gestor = sistema.getSugerencias();
            if (tipo.getSelectedIndex()==0) gestor.proponerArticulo(empleado,new Articulo(c,n,categoria.getText(),p),j);
            else if (tipo.getSelectedIndex()==3) gestor.proponerProductoCafeteria(empleado,new Snack(c,n,p,new java.util.HashSet<>(alergenos.getSelectedValuesList())),j);
            else gestor.proponerProductoCafeteria(empleado,new Bebida(c,n,p,tipo.getSelectedIndex()==1 ? Bebida.Temperatura.FRIA : Bebida.Temperatura.CALIENTE),j);
            guardarComercial("Sugerencia registrada.");
        } catch (ReglaNegocioException | IllegalArgumentException ex) { JOptionPane.showMessageDialog(this,ex.getMessage()); }
    }

    private void resolverSugerencia(JTable tabla, boolean aprobar) {
        if (!(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) return;
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this,"Selecciona una sugerencia."); return; }
        try {
            Administrador admin = administradorComercial(sistema); if (admin == null) return;
            int numero = (Integer) tabla.getModel().getValueAt(tabla.convertRowIndexToModel(fila),0);
            String respuesta = JOptionPane.showInputDialog(this, aprobar ? "Observacion de aprobacion" : "Motivo de rechazo");
            if (respuesta == null) return;
            if (aprobar) sistema.getSugerencias().aprobar(admin,numero,respuesta);
            else sistema.getSugerencias().rechazar(admin,numero,respuesta);
            guardarComercial("Sugerencia resuelta.");
        } catch (ReglaNegocioException ex) { JOptionPane.showMessageDialog(this,ex.getMessage()); }
    }

private JPanel panelComercial() {

    JPanel panel = panelVacio("Gestion comercial");

    JTabbedPane pestanas = new JTabbedPane();

    pestanas.addTab("Tienda", panelCatalogoComercial(false));

    pestanas.addTab("Cafeteria", panelCatalogoComercial(true));

    pestanas.addTab("Inventario", panelInventario());

    pestanas.addTab("Fidelizacion", panelFidelizacion());

    pestanas.addTab("Sugerencias", panelSugerencias());

    panel.add(pestanas, BorderLayout.CENTER);

    return panel;
}

    private DefaultTableModel modeloUsuariosAdmin, modeloTurnosAdmin, modeloSolicitudesAdmin;
    private JTextArea reporteAdmin;

    private DefaultTableModel tablaSoloLectura(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int f, int c) { return false; }
        };
    }

    private SistemaClub sistemaAdmin() {
        if (cuentaActual == null || cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR
                || !(integracion.getSistemaOriginal() instanceof SistemaClub sistema)) return null;
        return accederComoAdministradorOriginal() ? sistema : null;
    }

    private void mostrarReservasRegistradas() {
        if (cuentaActual == null || !(integracion.getSistemaOriginal() instanceof SistemaClub s)) return;
        String titular = null;
        if (cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR) {
            if (!accederComoAdministradorOriginal()) return;
        } else if (cuentaActual.perfil == DatosProyecto2.Perfil.SOCIO) {
            Usuario u = autenticarComprador(s, true);
            if (!(u instanceof Socio)) return;
            titular = u.getLogin();
        } else return;
        DefaultTableModel m = tablaSoloLectura("Socio", "Instalacion", "Fecha", "Inicio", "Fin", "Jugadores", "Modalidad");
        for (Reserva r : s.getClub().getReservas()) {
            if (titular != null && !titular.equalsIgnoreCase(r.getSocio().getLogin())) continue;
            m.addRow(new Object[]{r.getSocio().getLogin(), r.getInstalacion().getCodigo(), r.getFecha(), r.getHoraInicio(), r.getHoraFin(), r.getNumeroJugadores(), r.getModalidad()});
        }
        mostrarTablaConsulta(m, "Reservas registradas: " + m.getRowCount());
    }

    private void mostrarTablaConsulta(DefaultTableModel modelo, String nombre) {
        JTable tabla = new JTable(modelo);
        tabla.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(760, 300));
        JOptionPane.showMessageDialog(this, scroll, nombre, JOptionPane.PLAIN_MESSAGE);
    }

    private void mostrarActividadDeportiva() {
        if (cuentaActual == null || cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR) {
            JOptionPane.showMessageDialog(this, "Consulta general disponible para administradores."); return;
        }
        SistemaClub s = sistemaAdmin(); if (s == null) return;
        DefaultTableModel internos = tablaSoloLectura("Fecha", "Local", "Visitante", "Marcador", "Estado");
        for (var p : s.getPartidosInternos().getPartidos()) internos.addRow(new Object[]{p.getFecha(), p.getEquipoLocal().getNombre(), p.getEquipoVisitante().getNombre(), p.estaFinalizado() ? p.getMarcadorLocal()+" - "+p.getMarcadorVisitante() : "Pendiente", p.estaFinalizado()?"Finalizado":"Programado"});
        DefaultTableModel individuales = tablaSoloLectura("Fecha", "Disciplina", "Modalidad", "Participantes", "Estado");
        for (var p : s.getPartidosIndividuales().getPartidos()) individuales.addRow(new Object[]{p.getFecha(), p.getDisciplina().getNombre(), p.getModalidad(), p.getParticipantes().stream().map(Socio::getLogin).collect(java.util.stream.Collectors.joining(", ")), p.isFinalizado()?"Finalizado":"Programado"});
        DefaultTableModel sesiones = tablaSoloLectura("Fecha", "Hora", "Entrenador", "Instalacion", "Convocados", "Estado");
        for (var t : s.getEntrenamientos().getSesiones()) sesiones.addRow(new Object[]{t.getFecha(), t.getHora(), t.getEntrenador().getLogin(), t.getInstalacion().getCodigo(), t.getConvocados().size(), t.isFinalizada()?"Finalizada":"Programada"});
        JTabbedPane tabs = new JTabbedPane();
        for (var entrada : java.util.List.of(internos, individuales, sesiones)) {
            JTable tabla = new JTable(entrada); tabla.setAutoCreateRowSorter(true);
            tabs.addTab(entrada == internos ? "Partidos internos" : entrada == individuales ? "Partidos individuales" : "Entrenamientos", new JScrollPane(tabla));
        }
        tabs.setPreferredSize(new Dimension(850, 320));
        JOptionPane.showMessageDialog(this, tabs, "Actividad deportiva", JOptionPane.PLAIN_MESSAGE);
    }

    private void gestionarActividadDeportiva() {
        if (cuentaActual == null) return;
        if (cuentaActual.perfil == DatosProyecto2.Perfil.EMPLEADO) {
            registrarAsistenciaPropia(); return;
        }
        SistemaClub s = sistemaAdmin(); if (s == null) return;
        String[] opciones = {"Programar partido interno", "Registrar resultado interno", "Programar entrenamiento", "Competencias oficiales", "Partidos individuales"};
        int opcion = JOptionPane.showOptionDialog(this, "Selecciona la operacion", "Gestion deportiva", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);
        try {
            if (opcion == 0) {
                List<Equipo> equipos = s.getClub().getEquipos();
                if (equipos.size() < 2) { JOptionPane.showMessageDialog(this,"Se necesitan dos equipos."); return; }
                String[] nombres = equipos.stream().map(Equipo::getNombre).toArray(String[]::new);
                JComboBox<String> local = new JComboBox<>(nombres), visitante = new JComboBox<>(nombres);
                visitante.setSelectedIndex(1);
                JTextField fecha = new JTextField(LocalDate.now().plusDays(1).toString());
                JPanel f = new JPanel(new GridLayout(0,2,8,8));
                f.add(new JLabel("Local")); f.add(local); f.add(new JLabel("Visitante")); f.add(visitante); f.add(new JLabel("Fecha")); f.add(fecha);
                if (JOptionPane.showConfirmDialog(this,f,"Programar partido",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
                s.getPartidosInternos().programarPartido(LocalDate.parse(fecha.getText().trim()), equipos.get(local.getSelectedIndex()), equipos.get(visitante.getSelectedIndex()));
            } else if (opcion == 1) {
                var pendientes = s.getPartidosInternos().getPartidos().stream().filter(p -> !p.estaFinalizado()).toList();
                if (pendientes.isEmpty()) { JOptionPane.showMessageDialog(this,"No hay partidos pendientes."); return; }
                JComboBox<String> partido = new JComboBox<>(pendientes.stream().map(p -> p.getFecha()+" | "+p.getEquipoLocal().getNombre()+" vs "+p.getEquipoVisitante().getNombre()).toArray(String[]::new));
                JTextField local = new JTextField("0"), visitante = new JTextField("0");
                JPanel f = new JPanel(new GridLayout(0,2,8,8)); f.add(new JLabel("Partido")); f.add(partido); f.add(new JLabel("Marcador local")); f.add(local); f.add(new JLabel("Marcador visitante")); f.add(visitante);
                if (JOptionPane.showConfirmDialog(this,f,"Resultado",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
                var p = pendientes.get(partido.getSelectedIndex());
                if (p.getFecha().isAfter(LocalDate.now())) { JOptionPane.showMessageDialog(this,"El partido aun no se ha realizado."); return; }
                p.registrarResultado(Integer.parseInt(local.getText().trim()),Integer.parseInt(visitante.getText().trim()));
            } else if (opcion == 2) {
                List<Entrenador> entrenadores = new ArrayList<>(); List<Socio> socios = new ArrayList<>();
                for (Usuario u : s.getUsuarios().getUsuarios(tokenAdministradorOriginal)) { if (u instanceof Entrenador t) entrenadores.add(t); if (u instanceof Socio a) socios.add(a); }
                if (entrenadores.isEmpty() || socios.isEmpty() || instalaciones.isEmpty()) { JOptionPane.showMessageDialog(this,"Faltan entrenadores, socios o instalaciones."); return; }
                JComboBox<String> entrenador = new JComboBox<>(entrenadores.stream().map(Usuario::getLogin).toArray(String[]::new));
                JComboBox<String> lugar = new JComboBox<>(instalaciones.stream().map(Instalacion::getCodigo).toArray(String[]::new));
                javax.swing.JList<String> convocados = new javax.swing.JList<>(socios.stream().map(Usuario::getLogin).toArray(String[]::new)); convocados.setVisibleRowCount(6);
                JTextField fecha = new JTextField(LocalDate.now().plusDays(1).toString()), hora = new JTextField("10:00"), duracion = new JTextField("60");
                JPanel f = new JPanel(new GridLayout(0,2,8,8)); f.add(new JLabel("Entrenador")); f.add(entrenador); f.add(new JLabel("Instalacion")); f.add(lugar); f.add(new JLabel("Fecha")); f.add(fecha); f.add(new JLabel("Hora")); f.add(hora); f.add(new JLabel("Minutos")); f.add(duracion); f.add(new JLabel("Convocados (seleccion multiple)")); f.add(new JScrollPane(convocados));
                if (JOptionPane.showConfirmDialog(this,f,"Programar entrenamiento",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
                if (convocados.isSelectionEmpty()) { JOptionPane.showMessageDialog(this,"Selecciona al menos un socio."); return; }
                var sesion = new SesionEntrenamiento(LocalDate.parse(fecha.getText().trim()),LocalTime.parse(hora.getText().trim()),Integer.parseInt(duracion.getText().trim()),entrenadores.get(entrenador.getSelectedIndex()),instalaciones.get(lugar.getSelectedIndex()));
                for(int i:convocados.getSelectedIndices()) sesion.convocarSocio(socios.get(i));
                s.getEntrenamientos().programarSesion(sesion);
            } else if (opcion == 3) { gestionarOficiales(s); return; }
            else if (opcion == 4) { gestionarIndividuales(s); return; }
            else return;
            guardarComercial("Operacion deportiva registrada.");
        } catch (ReglaNegocioException | IllegalArgumentException | DateTimeParseException ex) { JOptionPane.showMessageDialog(this,ex.getMessage()); }
    }

    // Operaciones adicionales: formularios que delegan en el dominio.
    private <T> T elegirDeLista(String titulo, List<T> items, java.util.function.Function<T,String> etiqueta) {
        if (items.isEmpty()) { JOptionPane.showMessageDialog(this, "No hay registros disponibles."); return null; }
        JComboBox<String> selector = new JComboBox<>(items.stream().map(etiqueta).toArray(String[]::new));
        return JOptionPane.showConfirmDialog(this, selector, titulo, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION
            ? items.get(selector.getSelectedIndex()) : null;
    }

    private JPanel formularioDeportivo(Object... pares) {
        JPanel f = new JPanel(new GridLayout(0,2,8,8));
        for (int i=0;i<pares.length;i+=2) { f.add(new JLabel(pares[i].toString())); f.add((java.awt.Component) pares[i+1]); }
        aplicarEstilo(f); return f;
    }

    private boolean confirmarDeportivo(String titulo, JPanel f) {
        return JOptionPane.showConfirmDialog(this,f,titulo,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION;
    }

    private String etiquetaOficial(PartidoCompetencia p) {
        return p.getFecha()+" | "+p.getInscripcion().getEquipo().getNombre()+" vs "+p.getRival().getNombre();
    }

    private void gestionarOficiales(SistemaClub s) throws ReglaNegocioException {
        String[] acciones={"Registrar competencia", "Inscribir equipo", "Gestionar nomina", "Programar partido", "Gestionar alineacion", "Registrar resultado", "Consultar partidos"};
        String accion=(String)JOptionPane.showInputDialog(this,"Operacion oficial", "Competencias",JOptionPane.PLAIN_MESSAGE,null,acciones,acciones[0]);
        if(accion==null)return;
        var gestor=s.getCompetencias();
        var partidos=s.getPartidosOficiales();
        switch(accion) {
            case "Registrar competencia" -> {
                Equipo e=elegirDeLista("Equipo de referencia (deporte y categoria)",s.getClub().getEquipos(),Equipo::getNombre); if(e==null)return;
                JTextField nombre=new JTextField(), entidad=new JTextField(), temporada=new JTextField(Integer.toString(LocalDate.now().getYear())), formato=new JTextField("Liga"), minimo=new JTextField(Integer.toString(e.getDeporte().getMinimoJugadores()));
                if(!confirmarDeportivo(accion,formularioDeportivo("Nombre",nombre,"Organizador",entidad,"Temporada",temporada,"Formato",formato,"Minimo nomina",minimo)))return;
                gestor.registrarCompetencia(new Competencia(nombre.getText().trim(),entidad.getText().trim(),temporada.getText().trim(),e.getDeporte(),e.getCategoria(),formato.getText().trim(),Integer.parseInt(minimo.getText().trim())));
            }
            case "Inscribir equipo" -> {
                Competencia c=elegirDeLista("Competencia",gestor.getCompetencias(),x->x.getNombre()+" / "+x.getTemporada()); if(c==null)return;
                Equipo e=elegirDeLista("Equipo",s.getClub().getEquipos(),Equipo::getNombre);if(e==null)return;
                gestor.inscribirEquipo(e,c);
            }
            case "Gestionar nomina" -> {
                var i=elegirDeLista("Inscripcion",gestor.getInscripciones().stream().filter(x->!x.isOficial()).toList(),x->x.getEquipo().getNombre()+" / "+x.getCompetencia().getNombre());if(i==null)return;
                String[] opciones={"Agregar jugador", "Oficializar nomina"};
                String op=(String)JOptionPane.showInputDialog(this,"Nomina actual: "+i.getNomina().size(),accion,JOptionPane.PLAIN_MESSAGE,null,opciones,opciones[0]);if(op==null)return;
                if(op.equals(opciones[0])) {
                    Socio socio=elegirDeLista("Jugador",i.getEquipo().getInscripciones().stream().map(InscripcionEquipo::getSocio).filter(x->i.getNomina().stream().noneMatch(y->y.getLogin().equals(x.getLogin()))).toList(),Socio::getLogin);if(socio==null)return;
                    i.agregarJugador(socio);
                } else i.oficializarNomina();
            }
            case "Programar partido" -> {
                var i=elegirDeLista("Nomina oficial",gestor.getInscripciones().stream().filter(InscripcionCompetencia::isOficial).toList(),x->x.getEquipo().getNombre()+" / "+x.getCompetencia().getNombre());if(i==null)return;
                JTextField rival=new JTextField(), escenario=new JTextField(), fecha=new JTextField(LocalDate.now().plusDays(1).toString()), fase=new JTextField("Regular");
                if(!confirmarDeportivo(accion,formularioDeportivo("Rival",rival,"Escenario",escenario,"Fecha",fecha,"Fase",fase)))return;
                partidos.programarPartido(i,new InstitucionRival(rival.getText()),new Escenario(escenario.getText()),LocalDate.parse(fecha.getText().trim()),fase.getText().trim());
            }
            case "Gestionar alineacion" -> {
                var p=elegirDeLista("Partido",partidos.getPartidos().stream().filter(x->!x.isAlineacionConfirmada()).toList(),this::etiquetaOficial);if(p==null)return;
                String[] opciones={"Agregar jugador", "Confirmar alineacion"};
                String op=(String)JOptionPane.showInputDialog(this,"Jugadores alineados: "+p.getAlineacion().size(),accion,JOptionPane.PLAIN_MESSAGE,null,opciones,opciones[0]);if(op==null)return;
                if(op.equals(opciones[0])) {
                    Socio socio=elegirDeLista("Jugador",p.getInscripcion().getNomina().stream().filter(x->p.getAlineacion().stream().noneMatch(y->y.getLogin().equals(x.getLogin()))).toList(),Socio::getLogin);if(socio==null)return;
                    p.alinearJugador(socio);
                } else p.confirmarAlineacion();
            }
            case "Registrar resultado" -> {
                var p=elegirDeLista("Partido pendiente",partidos.getPartidos().stream().filter(x->x.isAlineacionConfirmada()&&!x.estaFinalizado()&&!x.getFecha().isAfter(LocalDate.now())).toList(),this::etiquetaOficial);if(p==null)return;
                JTextField club=new JTextField("0"), rival=new JTextField("0");if(!confirmarDeportivo(accion,formularioDeportivo("Marcador club",club,"Marcador rival",rival)))return;
                p.registrarResultado(Integer.parseInt(club.getText().trim()),Integer.parseInt(rival.getText().trim()));
            }
            case "Consultar partidos" -> {
                DefaultTableModel m=tablaSoloLectura("Fecha","Equipo","Rival","Competencia","Marcador","Alineacion");
                for(var p:partidos.getPartidos())m.addRow(new Object[]{p.getFecha(),p.getInscripcion().getEquipo().getNombre(),p.getRival().getNombre(),p.getInscripcion().getCompetencia().getNombre(),p.estaFinalizado()?p.getMarcadorClub()+" - "+p.getMarcadorRival():"Pendiente",p.isAlineacionConfirmada()?"Confirmada":"Pendiente"});
                mostrarTablaConsulta(m,"Partidos oficiales");return;
            }
        }
        guardarComercial("Operacion oficial registrada.");
    }

    private String etiquetaPractica(PartidoPractica p) {
        return p.getFecha()+" | "+p.getDisciplina().getNombre()+" | "+p.getParticipantes().stream().map(Socio::getLogin).collect(java.util.stream.Collectors.joining(", "));
    }

    private void gestionarIndividuales(SistemaClub s) throws ReglaNegocioException {
        String[] acciones={"Inscribir socio en disciplina","Programar practica","Registrar estadistica","Finalizar practica y actualizar ranking","Consultar ranking actual"};
        String op=(String)JOptionPane.showInputDialog(this,"Operacion individual", "Partidos de practica",JOptionPane.PLAIN_MESSAGE,null,acciones,acciones[0]);if(op==null)return;
        var gestor=s.getPartidosIndividuales();
        List<Socio> socios=new ArrayList<>();for(Usuario u:s.getUsuarios().getUsuarios(tokenAdministradorOriginal))if(u instanceof Socio a)socios.add(a);
        if(op.equals(acciones[0])||op.equals(acciones[1])||op.equals(acciones[4])) {
            String[] deportes={"Tenis","Padel","Tenis de mesa"};
            String deporte=(String)JOptionPane.showInputDialog(this,"Disciplina",op,JOptionPane.PLAIN_MESSAGE,null,deportes,deportes[0]);if(deporte==null)return;
            Disciplina d=new Disciplina(deporte,2);
            if(op.equals(acciones[0])) {
                Socio a=elegirDeLista("Socio",socios,Socio::getLogin);if(a==null)return;
                Nivel nivel=(Nivel)JOptionPane.showInputDialog(this,"Nivel",op,JOptionPane.PLAIN_MESSAGE,null,Nivel.values(),Nivel.PRINCIPIANTE);if(nivel==null)return;
                gestor.registrarInscripcion(new InscripcionDisciplina(a,d,nivel));
            } else if(op.equals(acciones[4])) {
                Socio a=elegirDeLista("Socio",socios,Socio::getLogin);if(a==null)return;
                JOptionPane.showMessageDialog(this,"Ranking actual: "+gestor.getRanking(a,d));return;
            } else {
                Modalidad modalidad=(Modalidad)JOptionPane.showInputDialog(this,"Modalidad",op,JOptionPane.PLAIN_MESSAGE,null,Modalidad.values(),Modalidad.SENCILLOS);if(modalidad==null)return;
                int n=modalidad==Modalidad.SENCILLOS?2:4;
                List<Socio> disponibles=new ArrayList<>(socios);Socio[] jugadores=new Socio[n];
                for(int i=0;i<n;i++){Socio a=elegirDeLista("Lado "+(i<n/2?"A":"B")+" - jugador "+(i+1),disponibles,Socio::getLogin);if(a==null)return;jugadores[i]=a;disponibles.remove(a);}
                String fecha=JOptionPane.showInputDialog(this,"Fecha AAAA-MM-DD",LocalDate.now().toString());if(fecha==null)return;
                gestor.programarPartido(LocalDate.parse(fecha.trim()),d,modalidad,jugadores);
            }
        } else {
            PartidoPractica p=elegirDeLista("Practica realizada",gestor.getPartidos().stream().filter(x->!x.isFinalizado()&&!x.getFecha().isAfter(LocalDate.now())).toList(),this::etiquetaPractica);if(p==null)return;
            if(op.equals(acciones[2])) {
                Socio a=elegirDeLista("Jugador sin estadistica",p.getParticipantes().stream().filter(x->p.getEstadisticas().stream().noneMatch(y->y.getJugador().getLogin().equals(x.getLogin()))).toList(),Socio::getLogin);if(a==null)return;
                boolean mesa=p.getDisciplina().getNombre().equalsIgnoreCase("Tenis de mesa")||p.getDisciplina().getNombre().equalsIgnoreCase("Ping pong");
                JTextField sets=new JTextField("0"), games=new JTextField("0"), aces=new JTextField("0"), errores=new JTextField("0");
                JPanel f=mesa?formularioDeportivo("Sets ganados",sets,"Puntos totales",games):formularioDeportivo("Sets ganados",sets,"Games ganados",games,"Aces",aces,"Errores no forzados",errores);
                if(!confirmarDeportivo(op,f))return;
                EstadisticaPractica estadistica=mesa?new EstadisticaTenisMesa(a,Integer.parseInt(sets.getText().trim()),Integer.parseInt(games.getText().trim())):new EstadisticaRaqueta(a,Integer.parseInt(sets.getText().trim()),Integer.parseInt(games.getText().trim()),Integer.parseInt(aces.getText().trim()),Integer.parseInt(errores.getText().trim()));
                gestor.registrarEstadistica(p,estadistica);
            } else {
                var todos=p.getParticipantes();int mitad=todos.size()/2;
                String[] lados={"A: "+todos.subList(0,mitad).stream().map(Socio::getLogin).toList(),"B: "+todos.subList(mitad,todos.size()).stream().map(Socio::getLogin).toList()};
                String lado=(String)JOptionPane.showInputDialog(this,"Ganadores",op,JOptionPane.PLAIN_MESSAGE,null,lados,lados[0]);if(lado==null)return;
                gestor.finalizarPartido(p,(lado.equals(lados[0])?todos.subList(0,mitad):todos.subList(mitad,todos.size())).toArray(Socio[]::new));
                List<String> avisos=new ArrayList<>();
                for(Socio a:todos) {
                    try {s.getReportesDeportivos().registrarInstantaneaRanking(LocalDate.now(),a,p.getDisciplina());}
                    catch(ReglaNegocioException ex){avisos.add(a.getLogin()+": "+ex.getMessage());}
                }
                if(!avisos.isEmpty())JOptionPane.showMessageDialog(this,"Ranking actualizado; algunas instantaneas no se agregaron:\n"+String.join("\n",avisos));
            }
        }
        guardarComercial("Operacion individual registrada.");
    }

    private void registrarAsistenciaPropia() {
        if (cuentaActual == null || cuentaActual.perfil != DatosProyecto2.Perfil.EMPLEADO || !(integracion.getSistemaOriginal() instanceof SistemaClub s)) return;
        if (!(autenticarComprador(s,false) instanceof Entrenador entrenador)) { JOptionPane.showMessageDialog(this,"Solo entrenadores pueden registrar asistencia."); return; }
        var sesiones = s.getEntrenamientos().getSesiones().stream().filter(t -> t.getEntrenador().getLogin().equalsIgnoreCase(entrenador.getLogin()) && !t.getFecha().isAfter(LocalDate.now())).toList();
        if(sesiones.isEmpty()) { JOptionPane.showMessageDialog(this,"No tienes sesiones realizadas."); return; }
        JComboBox<String> elegir = new JComboBox<>(sesiones.stream().map(t -> t.getFecha()+" "+t.getHora()+" "+t.getInstalacion().getCodigo()).toArray(String[]::new));
        if(JOptionPane.showConfirmDialog(this,elegir,"Selecciona sesion",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        var sesion=sesiones.get(elegir.getSelectedIndex());
        try {
            if(!sesion.isFinalizada()) { if(JOptionPane.showConfirmDialog(this,"Finalizar sesion?","Confirmar",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return; sesion.finalizarSesion(entrenador); guardarComercial("Sesion finalizada."); }
            var socios=sesion.getConvocados();
            if(socios.isEmpty())return;
            JComboBox<String> socio=new JComboBox<>(socios.stream().map(Usuario::getLogin).toArray(String[]::new));
            JComboBox<EstadoAsistencia> estado=new JComboBox<>(EstadoAsistencia.values());
            JPanel f=new JPanel(new GridLayout(0,2,8,8));f.add(new JLabel("Socio"));f.add(socio);f.add(new JLabel("Asistencia"));f.add(estado);
            if(JOptionPane.showConfirmDialog(this,f,"Registrar asistencia",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
            sesion.registrarAsistencia(entrenador,socios.get(socio.getSelectedIndex()),(EstadoAsistencia)estado.getSelectedItem()); guardarComercial("Asistencia registrada.");
        }catch(ReglaNegocioException ex){JOptionPane.showMessageDialog(this,ex.getMessage());}
    }

    private void solicitarCambioPropio() {
        if(cuentaActual==null || cuentaActual.perfil!=DatosProyecto2.Perfil.EMPLEADO || !(integracion.getSistemaOriginal() instanceof SistemaClub s)) { JOptionPane.showMessageDialog(this,"Solo empleados."); return; }
        if(!(autenticarComprador(s,false) instanceof Empleado empleado))return;
        List<TurnoPersonal> turnos=s.getTurnos().getTurnos().stream().filter(t->t.getEmpleado().getLogin().equalsIgnoreCase(empleado.getLogin())).toList();
        if(turnos.isEmpty()){JOptionPane.showMessageDialog(this,"No tienes turnos registrados.");return;}
        JComboBox<String> turno=new JComboBox<>(turnos.stream().map(t->t.getDia()+" "+t.getInicio()+" - "+t.getFin()).toArray(String[]::new));
        JComboBox<DayOfWeek> dia=new JComboBox<>(s.getTurnos().getDiasAtencion().toArray(DayOfWeek[]::new));
        JTextField inicio=new JTextField("08:00"), fin=new JTextField("12:00"), motivo=new JTextField();
        JPanel f=new JPanel(new GridLayout(0,2,8,8));f.add(new JLabel("Turno actual"));f.add(turno);f.add(new JLabel("Nuevo dia"));f.add(dia);f.add(new JLabel("Inicio"));f.add(inicio);f.add(new JLabel("Fin"));f.add(fin);f.add(new JLabel("Motivo"));f.add(motivo);
        if(JOptionPane.showConfirmDialog(this,f,"Solicitar cambio de turno",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        try{s.getTurnos().solicitarCambio(empleado,turnos.get(turno.getSelectedIndex()),(DayOfWeek)dia.getSelectedItem(),LocalTime.parse(inicio.getText().trim()),LocalTime.parse(fin.getText().trim()),motivo.getText().trim());guardarComercial("Solicitud registrada.");}
        catch(ReglaNegocioException | DateTimeParseException ex){JOptionPane.showMessageDialog(this,ex.getMessage());}
    }

    private void consultarMensualidades() {
        SistemaClub s = sistemaAdmin(); if (s == null) return;
        DefaultTableModel m = tablaSoloLectura("Socio", "Periodo", "Fecha de pago", "Valor COP");
        for (var pago : s.getReportesFinancieros().getMensualidades()) m.addRow(new Object[]{pago.getSocio().getLogin(), pago.getPeriodoCorrespondiente(), pago.getFechaPago(), pago.getValorPagado()});
        mostrarTablaConsulta(m, "Mensualidades registradas: " + m.getRowCount());
    }

    private void registrarMensualidadAdmin() {
        SistemaClub s = sistemaAdmin(); if (s == null) return;
        try {
            List<Socio> socios = new ArrayList<>();
            for (Usuario u : s.getUsuarios().getUsuarios(tokenAdministradorOriginal)) if (u instanceof Socio socio) socios.add(socio);
            if (socios.isEmpty()) { JOptionPane.showMessageDialog(this, "No hay socios registrados."); return; }
            JComboBox<String> persona = new JComboBox<>(socios.stream().map(Socio::getLogin).toArray(String[]::new));
            JTextField periodo = new JTextField(java.time.YearMonth.now().toString());
            JTextField fecha = new JTextField(LocalDate.now().toString());
            JTextField valor = new JTextField();
            JPanel f = new JPanel(new GridLayout(0,2,8,8));
            f.add(new JLabel("Socio:")); f.add(persona);
            f.add(new JLabel("Periodo (AAAA-MM):")); f.add(periodo);
            f.add(new JLabel("Fecha de pago (AAAA-MM-DD):")); f.add(fecha);
            f.add(new JLabel("Valor COP:")); f.add(valor);
            if (JOptionPane.showConfirmDialog(this, f, "Registrar mensualidad", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            s.getReportesFinancieros().registrarMensualidad(socios.get(persona.getSelectedIndex()), java.time.YearMonth.parse(periodo.getText().trim()), LocalDate.parse(fecha.getText().trim()), Double.parseDouble(valor.getText().trim()));
            guardarComercial("Mensualidad registrada.");
        } catch (ReglaNegocioException | DateTimeParseException | IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private JPanel panelAdministracion() {
        JPanel panel = panelVacio("Administracion del club");
        JTabbedPane tabs = new JTabbedPane();
        modeloUsuariosAdmin = tablaSoloLectura("Usuario", "Tipo");
        modeloTurnosAdmin = tablaSoloLectura("Empleado", "Cargo", "Dia", "Inicio", "Fin");
        modeloSolicitudesAdmin = tablaSoloLectura("Numero", "Empleado", "Dia actual", "Inicio actual", "Fin actual", "Dia propuesto", "Inicio propuesto", "Fin propuesto", "Motivo", "Estado");
        JPanel usuarios = new JPanel(new BorderLayout());
        JPanel accionesUsuarios = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton consultar = new JButton("Consultar usuarios");
        consultar.addActionListener(e -> actualizarUsuariosAdmin());
        JButton socio = new JButton("Registrar socio");
        socio.addActionListener(e -> { registrarSocioOriginal(); actualizarUsuariosAdmin(); });
        JButton empleado = new JButton("Registrar empleado");
        empleado.addActionListener(e -> registrarEmpleadoAdmin());
        accionesUsuarios.add(consultar); accionesUsuarios.add(socio); accionesUsuarios.add(empleado);
        usuarios.add(accionesUsuarios, BorderLayout.NORTH);
        usuarios.add(new JScrollPane(new JTable(modeloUsuariosAdmin)), BorderLayout.CENTER);
        tabs.addTab("Usuarios", usuarios);
        JPanel turnos = new JPanel(new BorderLayout());
        JPanel accionesTurnos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel cobertura = new JLabel("Consulta la programacion.");
        Runnable cargar = () -> actualizarTurnosAdmin(cobertura);
        JButton ver = new JButton("Actualizar"); ver.addActionListener(e -> cargar.run());
        JButton nuevo = new JButton("Registrar turno"); nuevo.addActionListener(e -> registrarTurnoAdmin(cargar));
        JButton activar = new JButton("Activar programacion"); activar.addActionListener(e -> {
            SistemaClub s = sistemaAdmin(); if (s == null) return;
            try { s.getTurnos().activarProgramacion(); guardarComercial("Programacion activada."); cargar.run(); }
            catch (ReglaNegocioException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        accionesTurnos.add(ver); accionesTurnos.add(nuevo); accionesTurnos.add(activar);
        turnos.add(accionesTurnos, BorderLayout.NORTH); turnos.add(new JScrollPane(new JTable(modeloTurnosAdmin)), BorderLayout.CENTER); turnos.add(cobertura, BorderLayout.SOUTH);
        tabs.addTab("Turnos", turnos);
        JPanel solicitudes = new JPanel(new BorderLayout());
        JTable tabla = new JTable(modeloSolicitudesAdmin); tabla.setAutoCreateRowSorter(true);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refrescar = new JButton("Actualizar"); refrescar.addActionListener(e -> cargar.run());
        JButton aprobar = new JButton("Aprobar"); aprobar.addActionListener(e -> resolverTurnoAdmin(tabla, true, cargar));
        JButton rechazar = new JButton("Rechazar"); rechazar.addActionListener(e -> resolverTurnoAdmin(tabla, false, cargar));
        acciones.add(refrescar); acciones.add(aprobar); acciones.add(rechazar);
        solicitudes.add(acciones, BorderLayout.NORTH); solicitudes.add(new JScrollPane(tabla), BorderLayout.CENTER);
        tabs.addTab("Solicitudes", solicitudes);
        JPanel reportes = new JPanel(new BorderLayout());
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField desde = new JTextField(LocalDate.now().minusDays(6).toString(), 10);
        JTextField hasta = new JTextField(LocalDate.now().toString(), 10);
        reporteAdmin = new JTextArea(); reporteAdmin.setEditable(false);
        JButton generar = new JButton("Generar reporte");
        generar.addActionListener(e -> {
            reporteAdmin.setText(""); SistemaClub s = sistemaAdmin(); if (s == null) return;
            try {
                var r = s.getReportesFinancieros().reporteEntre(LocalDate.parse(desde.getText().trim()), LocalDate.parse(hasta.getText().trim()));
                reporteAdmin.setText(String.format(Locale.ROOT, "Periodo: %s a %s%n%nVentas tienda: %d%nVentas cafeteria: %d%nPagos mensualidad: %d%n%nRecaudo tienda: $%,.2f%nRecaudo cafeteria: $%,.2f%nRecaudo mensualidades: $%,.2f%nTOTAL: $%,.2f", r.getInicio(), r.getFin(), r.getVentasTienda(), r.getVentasCafeteria(), r.getPagosMensualidad(), r.getRecaudoTienda(), r.getRecaudoCafeteria(), r.getRecaudoMensualidades(), r.getRecaudoTotal()));
            } catch (ReglaNegocioException | DateTimeParseException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        filtros.add(new JLabel("Desde:")); filtros.add(desde); filtros.add(new JLabel("Hasta:")); filtros.add(hasta); filtros.add(generar);
        reportes.add(filtros, BorderLayout.NORTH); reportes.add(new JScrollPane(reporteAdmin), BorderLayout.CENTER);
        tabs.addTab("Reportes", reportes);
        JPanel mensualidades = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton consultarPagos = new JButton("Consultar mensualidades"); consultarPagos.addActionListener(e -> consultarMensualidades());
        JButton registrarPago = new JButton("Registrar mensualidad"); registrarPago.addActionListener(e -> registrarMensualidadAdmin());
        mensualidades.add(consultarPagos); mensualidades.add(registrarPago);
        tabs.addTab("Mensualidades", mensualidades);
        panel.add(tabs, BorderLayout.CENTER); return panel;
    }

    private void actualizarUsuariosAdmin() {
        modeloUsuariosAdmin.setRowCount(0);
        SistemaClub s = sistemaAdmin(); if (s == null) return;
        try { for (Usuario u : s.getUsuarios().getUsuarios(tokenAdministradorOriginal))
            modeloUsuariosAdmin.addRow(new Object[]{u.getLogin(), u.getClass().getSimpleName()});
        } catch (ReglaNegocioException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void registrarEmpleadoAdmin() {
        SistemaClub s = sistemaAdmin(); if (s == null) return;
        JTextField login = new JTextField(), codigo = new JTextField(); JPasswordField clave = new JPasswordField();
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Empleado", "Entrenador", "Fisioterapeuta"});
        JPanel f = new JPanel(new GridLayout(0,2,8,8));
        f.add(new JLabel("Usuario:")); f.add(login); f.add(new JLabel("Contrasena:")); f.add(clave); f.add(new JLabel("Codigo de descuento:")); f.add(codigo); f.add(new JLabel("Cargo:")); f.add(tipo);
        if (JOptionPane.showConfirmDialog(this,f,"Registrar empleado del Proyecto 1",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;
        try {
            String l=login.getText().trim(), c=new String(clave.getPassword()), d=codigo.getText().trim();
            if(d.isBlank()) throw new IllegalArgumentException("Codigo obligatorio.");
            Empleado nuevo = switch(tipo.getSelectedIndex()) { case 1 -> new Entrenador(l,c,d); case 2 -> new Fisioterapeuta(l,c,d); default -> new Empleado(l,c,d); };
            s.getUsuarios().registrarUsuario(tokenAdministradorOriginal,nuevo);
            guardarComercial("Empleado registrado en el Proyecto 1."); actualizarUsuariosAdmin();
        } catch(ReglaNegocioException | IllegalArgumentException ex) { JOptionPane.showMessageDialog(this,ex.getMessage()); }
    }

    private void actualizarTurnosAdmin(JLabel cobertura) {
        modeloTurnosAdmin.setRowCount(0); modeloSolicitudesAdmin.setRowCount(0);
        SistemaClub s = sistemaAdmin(); if(s==null) return;
        for(var t:s.getTurnos().getTurnos()) modeloTurnosAdmin.addRow(new Object[]{t.getEmpleado().getLogin(),t.getCargo(),t.getDia(),t.getInicio(),t.getFin()});
        for(var x:s.getTurnos().getSolicitudes()) modeloSolicitudesAdmin.addRow(new Object[]{x.getNumero(),x.getOriginal().getEmpleado().getLogin(),x.getOriginal().getDia(),x.getOriginal().getInicio(),x.getOriginal().getFin(),x.getPropuesto().getDia(),x.getPropuesto().getInicio(),x.getPropuesto().getFin(),x.getMotivo(),x.getEstado()});
        cobertura.setText("Cobertura minima: " + (s.getTurnos().tieneCoberturaMinima()?"Completa":"Incompleta") + " | Programacion: " + (s.getTurnos().isProgramacionActiva()?"Activa":"Inactiva"));
    }

    private void registrarTurnoAdmin(Runnable actualizar) {
        SistemaClub s=sistemaAdmin(); if(s==null) return;
        try {
            List<Empleado> personal=new ArrayList<>();
            for(Usuario u:s.getUsuarios().getUsuarios(tokenAdministradorOriginal)) if(u instanceof Entrenador || u instanceof Fisioterapeuta) personal.add((Empleado)u);
            if(personal.isEmpty()){JOptionPane.showMessageDialog(this,"Registra primero entrenadores o fisioterapeutas.");return;}
            JComboBox<String> persona=new JComboBox<>(personal.stream().map(Usuario::getLogin).toArray(String[]::new));
            JComboBox<java.time.DayOfWeek> dia=new JComboBox<>(s.getTurnos().getDiasAtencion().toArray(java.time.DayOfWeek[]::new));
            JTextField inicio=new JTextField(s.getTurnos().getApertura().toString()), fin=new JTextField(s.getTurnos().getCierre().toString());
            JPanel f=new JPanel(new GridLayout(0,2,8,8)); f.add(new JLabel("Empleado:"));f.add(persona);f.add(new JLabel("Dia:"));f.add(dia);f.add(new JLabel("Inicio:"));f.add(inicio);f.add(new JLabel("Fin:"));f.add(fin);
            if(JOptionPane.showConfirmDialog(this,f,"Registrar turno",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
            s.getTurnos().registrarTurno(new uniandes.dpoo.cds.modelo.administracion.TurnoPersonal(personal.get(persona.getSelectedIndex()),(java.time.DayOfWeek)dia.getSelectedItem(),LocalTime.parse(inicio.getText().trim()),LocalTime.parse(fin.getText().trim())));
            guardarComercial("Turno registrado."); actualizar.run();
        }catch(ReglaNegocioException | DateTimeParseException | IllegalArgumentException ex){JOptionPane.showMessageDialog(this,ex.getMessage());}
    }

    private void resolverTurnoAdmin(JTable tabla, boolean aprobar, Runnable actualizar) {
        SistemaClub s=sistemaAdmin();if(s==null)return;
        int fila=tabla.getSelectedRow();if(fila<0){JOptionPane.showMessageDialog(this,"Selecciona una solicitud.");return;}
        int numero=(Integer)modeloSolicitudesAdmin.getValueAt(tabla.convertRowIndexToModel(fila),0);
        try {
            Administrador admin=administradorComercial(s);if(admin==null)return;
            if(aprobar)s.getTurnos().aprobarCambio(admin,numero);
            else {String motivo=JOptionPane.showInputDialog(this,"Motivo del rechazo:");if(motivo==null)return;s.getTurnos().rechazarCambio(admin,numero,motivo);}
            guardarComercial("Solicitud resuelta.");actualizar.run();
        }catch(ReglaNegocioException ex){JOptionPane.showMessageDialog(this,ex.getMessage());}
    }


private JPanel panelEstadisticas() {
    JPanel panel = panelVacio("Estadisticas del club");
    JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JComboBox<String> equipos = new JComboBox<>();
    JComboBox<String> jugadores = new JComboBox<>();
    JComboBox<String> competencia = new JComboBox<>(new String[]{"Todos", "Internos", "Oficiales"});
    JTextField desde = new JTextField(LocalDate.now().minusWeeks(8).toString(), 10);
    JTextField hasta = new JTextField(LocalDate.now().toString(), 10);
    JButton actualizar = new JButton("Actualizar");
    filtros.add(new JLabel("Equipo:")); filtros.add(equipos);
    filtros.add(new JLabel("Partidos:")); filtros.add(competencia);
    filtros.add(new JLabel("Ranking:")); filtros.add(jugadores);
    filtros.add(new JLabel("Desde:")); filtros.add(desde);
    filtros.add(new JLabel("Hasta:")); filtros.add(hasta);
    filtros.add(actualizar);
    // Dos filas para que los filtros sean visibles en ventanas pequenas.
    JPanel cabecera = new JPanel(new BorderLayout());
    JPanel fechas = new JPanel(new FlowLayout(FlowLayout.LEFT));
    fechas.add(new JLabel("Desde:")); fechas.add(desde);
    fechas.add(new JLabel("Hasta:")); fechas.add(hasta); fechas.add(actualizar);
    // Retirar las etiquetas de fecha originales que ya no se necesitan.
    filtros.removeAll();
    filtros.add(new JLabel("Equipo:")); filtros.add(equipos);
    filtros.add(new JLabel("Partidos:")); filtros.add(competencia);
    filtros.add(new JLabel("Ranking:")); filtros.add(jugadores);
    cabecera.add(filtros, BorderLayout.NORTH); cabecera.add(fechas, BorderLayout.SOUTH);
    panel.add(cabecera, BorderLayout.NORTH);
    JTabbedPane tabs = new JTabbedPane();
    GraficaDinamica pastel = new GraficaDinamica("Resultados del equipo", "pastel");
    GraficaDinamica barras = new GraficaDinamica("Ingresos sin impuestos (COP)", "barras");
    GraficaDinamica linea = new GraficaDinamica("Ranking: ultimo registro de cada semana", "linea");
    GraficaDinamica reservas = new GraficaDinamica("Reservas por instalacion", "barras");
    tabs.addTab("Resultados", pastel); tabs.addTab("Ingresos", barras);
    tabs.addTab("Ranking", linea); tabs.addTab("Reservas", reservas);
    panel.add(tabs, BorderLayout.CENTER);
    JLabel estado = new JLabel("Selecciona los filtros y actualiza."); panel.add(estado, BorderLayout.SOUTH);
    Map<String, String[]> clavesRanking = new LinkedHashMap<>();
    Runnable cargarFiltros = () -> {
        if (!(integracion.getSistemaOriginal() instanceof SistemaClub s)) return;
        Object equipoPrevio = equipos.getSelectedItem(), jugadorPrevio = jugadores.getSelectedItem();
        equipos.removeAllItems(); clavesRanking.clear(); jugadores.removeAllItems();
        for (Equipo equipo : s.getClub().getEquipos()) equipos.addItem(equipo.getNombre());
        for (var r : s.getReportesDeportivos().getHistorialRankings()) {
            String clave = r.getLoginSocio() + " / " + r.getNombreDisciplina();
            clavesRanking.putIfAbsent(clave, new String[]{r.getLoginSocio(), r.getNombreDisciplina()});
        }
        for (String clave : clavesRanking.keySet()) jugadores.addItem(clave);
        if (equipoPrevio != null) equipos.setSelectedItem(equipoPrevio);
        if (jugadorPrevio != null) jugadores.setSelectedItem(jugadorPrevio);
    };
    Runnable cargar = () -> {
        if (cuentaActual == null || cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR ||
            !(integracion.getSistemaOriginal() instanceof SistemaClub s)) return;
        try {
            LocalDate inicio = LocalDate.parse(desde.getText().trim());
            LocalDate fin = LocalDate.parse(hasta.getText().trim());
            if (inicio.isAfter(fin)) throw new IllegalArgumentException("La fecha inicial debe ser anterior o igual a la final.");
            cargarFiltros.run();
            String equipo = (String) equipos.getSelectedItem();
            double[] resultados = new double[3];
            if (equipo != null && !"Oficiales".equals(competencia.getSelectedItem())) {
                for (var p : s.getPartidosInternos().getPartidos()) {
                    if (!p.estaFinalizado() || !enRangoGrafica(p.getFecha(), inicio, fin)) continue;
                    if (equipo.equals(p.getEquipoLocal().getNombre())) contarResultado(resultados, p.getMarcadorLocal(), p.getMarcadorVisitante());
                    else if (equipo.equals(p.getEquipoVisitante().getNombre())) contarResultado(resultados, p.getMarcadorVisitante(), p.getMarcadorLocal());
                }
            }
            if (equipo != null && !"Internos".equals(competencia.getSelectedItem())) {
                for (var p : s.getPartidosOficiales().getPartidos()) {
                    if (p.estaFinalizado() && equipo.equals(p.getInscripcion().getEquipo().getNombre()) && enRangoGrafica(p.getFecha(), inicio, fin))
                        contarResultado(resultados, p.getMarcadorClub(), p.getMarcadorRival());
                }
            }
            pastel.datos(new String[]{"Victorias", "Derrotas", "Empates"}, resultados);
            LocalDate cinco = fin.minusDays(4);
            double[] ingresos = new double[3];
            for (var v : s.getTienda().getVentas()) if (enRangoGrafica(v.getFecha(), cinco, fin)) ingresos[0] += v.getTotalPagado()-v.getImpuesto();
            for (var v : s.getCafeteria().getVentas()) if (enRangoGrafica(v.getFecha(), cinco, fin)) ingresos[1] += v.getTotalPagado()-v.getImpuesto()-v.getPropina();
            for (var p : s.getReportesFinancieros().getMensualidades()) if (enRangoGrafica(p.getFechaPago(), cinco, fin)) ingresos[2] += p.getValorPagado();
            barras.titulo = "Ingresos sin impuestos ni propinas (COP): " + cinco + " a " + fin;
            barras.datos(new String[]{"Tienda", "Cafeteria", "Mensualidades"}, ingresos);
            String[] clave = clavesRanking.get(jugadores.getSelectedItem());
            java.util.TreeMap<LocalDate, uniandes.dpoo.cds.modelo.individuales.RegistroRanking> semanas = new java.util.TreeMap<>();
            if (clave != null) for (var r : s.getReportesDeportivos().getHistorialRankings()) {
                if (!clave[0].equals(r.getLoginSocio()) || !clave[1].equals(r.getNombreDisciplina()) || !enRangoGrafica(r.getFecha(), inicio, fin)) continue;
                LocalDate lunes = r.getFecha().minusDays(r.getFecha().getDayOfWeek().getValue()-1);
                var previo = semanas.get(lunes);
                if (previo == null || !r.getFecha().isBefore(previo.getFecha())) semanas.put(lunes, r);
            }
            linea.datos(semanas.keySet().stream().map(LocalDate::toString).toArray(String[]::new), semanas.values().stream().mapToDouble(r -> r.getPuntos()).toArray());
            Map<String, Double> uso = new java.util.TreeMap<>();
            for (Reserva r : s.getClub().getReservas()) if (enRangoGrafica(r.getFecha(), inicio, fin)) uso.merge(r.getInstalacion().getCodigo(), 1.0, Double::sum);
            reservas.datos(uso.keySet().toArray(String[]::new), uso.values().stream().mapToDouble(Double::doubleValue).toArray());
            estado.setText("Actualizado. Ingresos: cinco dias terminados en Hasta; demas graficas: Desde - Hasta.");
        } catch (RuntimeException ex) {
            estado.setText("Revisa los filtros: " + ex.getMessage());
        }
    };
    actualizar.addActionListener(e -> cargar.run());
    panel.addComponentListener(new java.awt.event.ComponentAdapter() {
        @Override public void componentShown(java.awt.event.ComponentEvent e) { cargar.run(); }
    });
    return panel;
}

private static boolean enRangoGrafica(LocalDate fecha, LocalDate inicio, LocalDate fin) {
    return fecha != null && !fecha.isBefore(inicio) && !fecha.isAfter(fin);
}
private static void contarResultado(double[] valores, int a, int b) {
    valores[a > b ? 0 : a < b ? 1 : 2]++;
}

private static class GraficaDinamica extends JPanel {
    private String titulo;
    private final String tipo;
    private String[] etiquetas = new String[0];
    private double[] valores = new double[0];
    private final java.awt.Color[] colores = {new java.awt.Color(45, 125, 95), new java.awt.Color(184, 75, 68), new java.awt.Color(210, 159, 55), new java.awt.Color(55, 110, 170)};
    GraficaDinamica(String titulo, String tipo) {
        this.titulo = titulo; this.tipo = tipo; setBackground(java.awt.Color.WHITE);
    }
    void datos(String[] etiquetas, double[] valores) {
        this.etiquetas = etiquetas.clone(); this.valores = valores.clone(); repaint();
    }
    @Override protected void paintComponent(java.awt.Graphics g) {
        super.paintComponent(g);
        java.awt.Graphics2D d = (java.awt.Graphics2D) g.create();
        try {
            d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if (w < 180 || h < 140) return;
            d.setColor(java.awt.Color.DARK_GRAY); d.setFont(getFont().deriveFont(Font.BOLD, 13f));
            d.drawString(titulo, 16, 24); d.setFont(getFont().deriveFont(11f));
            if (valores.length == 0 || (tipo.equals("pastel") && java.util.Arrays.stream(valores).sum() == 0)) {
                d.drawString("No hay registros para los filtros seleccionados.", 18, h/2); return;
            }
            if (tipo.equals("pastel")) {
                double total = java.util.Arrays.stream(valores).sum();
                int diam = Math.min(h-65, w/2-20), inicio = 90; double acumulado = 0;
                for (int i=0; i<valores.length; i++) {
                    int anterior = (int)Math.round(acumulado*360/total); acumulado += valores[i];
                    int arco = (int)Math.round(acumulado*360/total)-anterior;
                    d.setColor(colores[i%colores.length]); d.fillArc(20, 42, diam, diam, inicio, -arco); inicio -= arco;
                    int y = 65+i*30; d.fillRect(diam+38,y-11,12,12); d.setColor(java.awt.Color.DARK_GRAY);
                    d.drawString(etiquetas[i]+": "+String.format(Locale.ROOT,"%.0f (%.1f%%)",valores[i],100*valores[i]/total),diam+57,y);
                }
                return;
            }
            int x0=100, y0=h-65, alto=h-125, ancho=w-140;
            boolean esLinea = tipo.equals("linea");
            double minimo = java.util.Arrays.stream(valores).min().orElse(0);
            double maximo = java.util.Arrays.stream(valores).max().orElse(0);
            double margen = Math.max(2, (maximo-minimo)*0.15);
            double min = esLinea ? minimo-margen : Math.min(0,minimo);
            double max = esLinea ? maximo+margen : Math.max(0,maximo);
            if (max==min) max=min+1;
            double bruto = (max-min)/4;
            double potencia = Math.pow(10, Math.floor(Math.log10(bruto)));
            double factor = bruto/potencia;
            double paso = Math.max(1, potencia*(factor<=1?1:factor<=2?2:factor<=5?5:10));
            min = Math.floor(min/paso)*paso;
            max = Math.ceil(max/paso)*paso;
            final double inferior=min, rango=max-min;
            java.util.function.DoubleToIntFunction y = v -> y0-(int)Math.round((v-inferior)/rango*alto);
            java.text.NumberFormat formato = java.text.NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CO"));
            for(double v=min;v<=max+paso*0.00001;v+=paso) {
                int yy=y.applyAsInt(v);
                d.setColor(new java.awt.Color(225,229,232)); d.drawLine(x0,yy,x0+ancho,yy);
                d.setColor(java.awt.Color.DARK_GRAY); d.drawString(formato.format(v),5,yy+4);
            }
            d.drawLine(x0,y0,x0+ancho,y0);
            if (!esLinea && min<0) d.drawLine(x0,y.applyAsInt(0),x0+ancho,y.applyAsInt(0));
            int n=valores.length; int previoX=0, previoY=0;
            for(int i=0;i<n;i++) {
                int xx=tipo.equals("linea")?(n==1?x0+ancho/2:x0+i*ancho/(n-1)):x0+(int)((i+0.5)*ancho/n);
                int yy=y.applyAsInt(valores[i]);
                d.setColor(colores[tipo.equals("linea")?3:i%colores.length]);
                if(tipo.equals("linea")) {
                    if(i>0) { d.setStroke(new java.awt.BasicStroke(2f)); d.drawLine(previoX,previoY,xx,yy); }
                    d.fillOval(xx-4,yy-4,8,8);
                } else {
                    int bw=Math.max(1,Math.min(65,ancho/n*2/3)); int cero=y.applyAsInt(0);
                    d.fillRect(xx-bw/2,Math.min(yy,cero),bw,Math.abs(cero-yy));
                }
                d.setColor(java.awt.Color.DARK_GRAY);
                if(n<=10 || i%Math.max(1,(n+5)/6)==0 || i==n-1) {
                    String etiqueta=etiquetas[i]; d.drawString(etiqueta,Math.max(2,Math.min(w-d.getFontMetrics().stringWidth(etiqueta)-2,xx-d.getFontMetrics().stringWidth(etiqueta)/2)),y0+18);
                    if(n<=10) d.drawString(formato.format(valores[i]),Math.max(2,Math.min(w-d.getFontMetrics().stringWidth(formato.format(valores[i]))-2,xx-d.getFontMetrics().stringWidth(formato.format(valores[i]))/2)),Math.max(42,yy-8));
                }
                previoX=xx; previoY=yy;
            }
        } finally { d.dispose(); }
    }
}

private JPanel panelBasico(String titulo, String explicacion) {
        JPanel panel = panelVacio(titulo);
        panel.add(new JLabel(explicacion, SwingConstants.CENTER), BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelVacio(String titulo) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(java.awt.Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDE), titulo, 0, 0, new Font("SansSerif", Font.BOLD, 14), OSCURO),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        return panel;
    }

    private JPanel caja(String titulo, String detalle) {
        JPanel panel = new JPanel(new GridLayout(2, 1, 3, 3));
        panel.setBackground(java.awt.Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDE), titulo, 0, 0, new Font("SansSerif", Font.BOLD, 14), OSCURO),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        panel.add(new JLabel(detalle, SwingConstants.CENTER));
        panel.add(new JLabel("-", SwingConstants.CENTER));
        return panel;
    }

    private JLabel titulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 16f));
        return label;
    }

    // Estilo visual: no modifica las reglas del dominio.
    private static final java.awt.Color OSCURO = new java.awt.Color(24, 45, 59);
    private static final java.awt.Color ACENTO = new java.awt.Color(0, 109, 92);
    private static final java.awt.Color FONDO = new java.awt.Color(241, 245, 247);
    private static final java.awt.Color BORDE = new java.awt.Color(215, 224, 230);

    private void resaltarMenu(String activo) {
        botonesMenu.forEach((nombre, boton) -> {
            boton.setBackground(nombre.equals(activo) ? ACENTO : OSCURO);
            boton.setForeground(java.awt.Color.WHITE);
        });
    }

    private void aplicarEstilo(java.awt.Component c) {
        if (c instanceof JTable tabla) {
            tabla.setRowHeight(29);
            tabla.setShowGrid(false);
            tabla.setIntercellSpacing(new Dimension(0, 1));
            tabla.setSelectionBackground(new java.awt.Color(207, 235, 227));
            tabla.setSelectionForeground(OSCURO);
            tabla.getTableHeader().setBackground(OSCURO);
            tabla.getTableHeader().setForeground(java.awt.Color.WHITE);
            tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
            if (tabla.getColumnCount() > 7) {
                tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
                for (int i=0;i<tabla.getColumnCount();i++) tabla.getColumnModel().getColumn(i).setPreferredWidth(125);
            } else if (tabla.getColumnCount()>1 && "Nombre".equals(tabla.getColumnName(1))) {
                tabla.getColumnModel().getColumn(1).setPreferredWidth(220);
            }
        } else if (c instanceof JButton b) {
            b.setOpaque(true);
            b.setContentAreaFilled(true);
            b.setBackground(Boolean.TRUE.equals(b.getClientProperty("menuCDS")) ? OSCURO : ACENTO);
            b.setForeground(java.awt.Color.WHITE);
            b.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));
            b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }
        if (c instanceof java.awt.Container cont) {
            for (java.awt.Component hijo : cont.getComponents()) aplicarEstilo(hijo);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getCrossPlatformLookAndFeelClassName()); }
            catch (Exception ex) { System.err.println(ex.getMessage()); }
            javax.swing.UIManager.put("Panel.background", FONDO);
            javax.swing.UIManager.put("OptionPane.background", FONDO);
            javax.swing.UIManager.put("Label.foreground", OSCURO);
            javax.swing.UIManager.put("OptionPane.okButtonText", "Aceptar");
            javax.swing.UIManager.put("OptionPane.cancelButtonText", "Cancelar");
            new PrototipoInterfazCDS().setVisible(true);
        });
    }
    
    private void actualizarMenuPorPerfil() {

        if (cuentaActual == null) {
            return;
        }

        Set<String> visibles;

        switch (cuentaActual.perfil) {

            case ADMINISTRADOR ->
                visibles = Set.of(
                    "Inicio", "Torneos", "Deportes",
                    "Reservas", "Comercial",
                    "Estadisticas", "Administracion"
                );

            case SOCIO ->
                visibles = Set.of(
                    "Inicio", "Torneos",
                    "Deportes", "Reservas", "Comercial"
                );

            case EMPLEADO ->
                visibles = Set.of(
                    "Inicio", "Torneos",
                    "Deportes", "Comercial"
                );

            case VISITANTE ->
                visibles = Set.of(
                    "Inicio", "Torneos"
                );

            default ->
                throw new IllegalStateException("Perfil desconocido");
        }
        
        botonCrearTorneo.setVisible(
        	    cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR
        	);
        
        botonInscribirEquipo.setVisible(
        	    cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR
        	);
        
        botonRegistrarEquipo.setVisible(
        	    cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR
        	);
        
        botonRegistrarSocio.setVisible(
        	    cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR
        	);
        
        botonAgregarJugador.setVisible(
        	    cuentaActual.perfil == DatosProyecto2.Perfil.ADMINISTRADOR
        	);
        
        boolean puedeParticipar =
        	    cuentaActual.perfil == DatosProyecto2.Perfil.SOCIO
        	    || cuentaActual.perfil == DatosProyecto2.Perfil.EMPLEADO
        	    || cuentaActual.perfil == DatosProyecto2.Perfil.VISITANTE;

        	botonInscribirTorneo.setVisible(puedeParticipar);
        	botonRetirarTorneo.setVisible(puedeParticipar);

        for (Map.Entry<String, JButton> entrada
                : botonesMenu.entrySet()) {

            boolean permitido =
                visibles.contains(entrada.getKey());

            entrada.getValue().setVisible(permitido);
        }

        etiquetaUsuario.setText(
            "   Usuario: " + cuentaActual.login
            + " (" + cuentaActual.perfil + ")"
        );

        actualizarInicio();
        modulos.show(centro, "Inicio");
        resaltarMenu("Inicio");

        contenedor.revalidate();
        contenedor.repaint();
    }
    
    private void mostrarFormularioCrearTorneo() {

        if (cuentaActual == null ||
            cuentaActual.perfil != DatosProyecto2.Perfil.ADMINISTRADOR) {

            JOptionPane.showMessageDialog(this, "Acceso no autorizado.");
            return;
        }

        JTextField nombre = new JTextField();
        JTextField deporte = new JTextField();
        JTextField categoria = new JTextField();

        JComboBox<GestorTorneos.Tipo> tipo =
            new JComboBox<>(GestorTorneos.Tipo.values());

        JComboBox<GestorTorneos.Formato> formato =
            new JComboBox<>(GestorTorneos.Formato.values());

        JTextField fecha = new JTextField(
            LocalDate.now().plusDays(7).toString()
        );

        JTextField cupos = new JTextField("8");
        JTextField tarifa = new JTextField("0");
        JTextField premio = new JTextField("0");
        JTextField bono = new JTextField("0");

        JPanel formulario = new JPanel(
            new GridLayout(0, 2, 8, 8)
        );

        formulario.add(new JLabel("Nombre:"));
        formulario.add(nombre);

        formulario.add(new JLabel("Deporte:"));
        formulario.add(deporte);

        formulario.add(new JLabel("Categoria:"));
        formulario.add(categoria);

        formulario.add(new JLabel("Tipo:"));
        formulario.add(tipo);

        formulario.add(new JLabel("Formato:"));
        formulario.add(formato);

        formulario.add(new JLabel("Fecha (AAAA-MM-DD):"));
        formulario.add(fecha);

        formulario.add(new JLabel("Cupos:"));
        formulario.add(cupos);

        formulario.add(new JLabel("Tarifa:"));
        formulario.add(tarifa);

        formulario.add(new JLabel("Premio (0 a 1):"));
        formulario.add(premio);

        formulario.add(new JLabel("Descuento bono (0 a 1):"));
        formulario.add(bono);

        int opcion = JOptionPane.showConfirmDialog(
            this,
            formulario,
            "Crear torneo",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            GestorTorneos.Tipo tipoElegido =
                (GestorTorneos.Tipo) tipo.getSelectedItem();

            GestorTorneos.Formato formatoElegido =
                (GestorTorneos.Formato) formato.getSelectedItem();

            double valorTarifa =
                tipoElegido == GestorTorneos.Tipo.COMPETITIVO
                    ? Double.parseDouble(tarifa.getText().trim()) : 0;

            double valorPremio =
                tipoElegido == GestorTorneos.Tipo.COMPETITIVO
                    ? Double.parseDouble(premio.getText().trim()) : 0;

            double valorBono =
                tipoElegido == GestorTorneos.Tipo.RECREATIVO
                    ? Double.parseDouble(bono.getText().trim()) : 0;

            GestorTorneos.Torneo nuevo = datos.torneos().crear(
                nombre.getText().trim(),
                deporte.getText().trim(),
                categoria.getText().trim(),
                tipoElegido,
                formatoElegido,
                LocalDate.parse(fecha.getText().trim()),
                Integer.parseInt(cupos.getText().trim()),
                valorTarifa,
                valorPremio,
                valorBono
            );

            filtroEstadoTorneos.setSelectedItem("Todos");
            actualizarTablaTorneos();

            try {
                integracion.guardar();

                JOptionPane.showMessageDialog(
                    this,
                    "Torneo creado correctamente: " + nuevo.id
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "El torneo se creo en memoria, pero no se pudo guardar: "
                        + ex.getMessage(),
                    "Error de guardado",
                    JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (NumberFormatException | DateTimeParseException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Revisa la fecha y los valores numericos.",
                "Datos incorrectos",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (GestorTorneos.ReglaException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "No se pudo crear el torneo",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
}

