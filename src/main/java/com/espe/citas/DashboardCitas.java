package com.espe.citas;
import javax.swing.*;

import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List; 
public class DashboardCitas extends JFrame {
	// --- 1. REFERENCIA A LA LÓGICA (EL SERVICIO) ---
    private GestionCitasService servicio; 

    Color primario = new Color(44, 62, 80);
    Color accion = new Color(52, 152, 219);
    JPanel contentPanel;

    // Componentes globales para poder manipularlos en el CRUD
    private DefaultTableModel modeloTablaUsuarios;
    private JTable tablaUsuarios;

    public DashboardCitas() {
        // Inicializamos el servicio (la lógica de negocio)
        servicio = new GestionCitasService();
        
        // Datos de prueba iniciales para que la tabla no salga vacía
        servicio.crearPaciente(new Paciente("1710000000", "Juan Perez", "juan@mail.com", "099000000"));

        setTitle("ESPE Healthcare - Prototipo 12 HUs (Laboratorio 5)");
        setSize(1150, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setBackground(primario);
        sidebar.setPreferredSize(new Dimension(260, 750));
        sidebar.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 10));

        JLabel logo = new JLabel("ESPE HEALTHCARE");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 18));
        logo.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        sidebar.add(logo);

        String[] historias = {
            "HU-01: Agendar", "HU-02: Disponibilidad", "HU-03: Cancelar",
            "HU-04: Horarios Personal", "HU-05: Gestion Usuarios", "HU-06: Notificaciones",
            "HU-07: Historial", "HU-08: Marcar Atendida", "HU-09: Validar Error",
            "HU-10: Reportes PDF", "HU-11: Vista Web", "HU-12: Reprogramar"
        };

        for (String h : historias) {
            JButton btn = new JButton(h);
            btn.setPreferredSize(new Dimension(230, 38));
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setBackground(accion);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Arial", Font.BOLD, 12));
            btn.addActionListener(e -> cambiarPantalla(h));
            sidebar.add(btn);
        }

        contentPanel = new JPanel(new BorderLayout());
        cambiarPantalla("HU-01: Agendar");

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private void cambiarPantalla(String historia) {
        contentPanel.removeAll();
        JPanel p = new JPanel(null);
        p.setBackground(new Color(240, 244, 248));
        
        JLabel t = new JLabel(historia);
        t.setFont(new Font("Arial", Font.BOLD, 26));
        t.setBounds(40, 25, 600, 40);
        t.setForeground(primario);
        p.add(t);

        String id = historia.split(":")[0];

        switch (id) {
            case "HU-01": // Agendar (CONECTADO A LÓGICA)
                agregarLabel(p, "Cédula Paciente:", 80); 
                JTextField txtIdAgendar = agregarTextField(p, 105);
                
                agregarLabel(p, "Fecha (AAAA-MM-DD HH:MM):", 160); 
                JTextField txtFechaAgendar = agregarTextField(p, 185);
                
                JButton b1 = crearBoton(p, "RESERVAR CITA", 250, accion);
                
                // LÓGICA REAL
                b1.addActionListener(e -> {
                    try {
                        // Usamos "General" como médico por defecto para el ejemplo
                        servicio.agendarCita(txtIdAgendar.getText(), "MedicoGeneral", txtFechaAgendar.getText());
                        JOptionPane.showMessageDialog(this, "Cita agendada exitosamente en el sistema.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
                break;

            case "HU-02": // Disponibilidad
                String[] col2 = {"Hora", "Especialidad", "Estado"};
                Object[][] dat2 = {{"08:00", "Odontología", "Libre"}, {"10:00", "General", "Ocupado"}, {"11:00", "Pediatría", "Libre"}};
                p.add(crearTablaEstatica(dat2, col2, 40, 90, 600, 200));
                break;

            case "HU-03": // Cancelar
                agregarLabel(p, "Código de Cita a Cancelar:", 80); agregarTextField(p, 105);
                JButton b3 = crearBoton(p, "ELIMINAR RESERVA", 170, new Color(231, 76, 60));
                b3.addActionListener(e -> JOptionPane.showConfirmDialog(this, "¿Está seguro de cancelar?"));
                break;

            case "HU-04": // Horarios Personal
                agregarLabel(p, "Médico:", 80); agregarTextField(p, 105);
                agregarLabel(p, "Jornada:", 160);
                JComboBox<String> jc4 = new JComboBox<>(new String[]{"Matutina", "Vespertina"});
                jc4.setBounds(40, 185, 200, 30); p.add(jc4);
                crearBoton(p, "GUARDAR HORARIO", 250, primario);
                break;

            // ------------------------------------------------------------------
            // HU-05: GESTIÓN DE USUARIOS (CRUD COMPLETO REAL CON LOGICA)
            // ------------------------------------------------------------------
            case "HU-05": 
            	// 1. Campos de Entrada
                agregarLabel(p, "Cédula (No editable al modificar):", 70);
                JTextField txtCedula = new JTextField(); txtCedula.setBounds(40, 95, 150, 30); p.add(txtCedula);

                agregarLabel(p, "Nombre:", 130);
                JTextField txtNombre = new JTextField(); txtNombre.setBounds(40, 155, 150, 30); p.add(txtNombre);
                
                agregarLabel(p, "Correo:", 190);
                JTextField txtCorreo = new JTextField(); txtCorreo.setBounds(40, 215, 150, 30); p.add(txtCorreo);

                // 2. Botones CRUD (Izquierda)
                // Columna 1
                JButton btnAdd = crearBoton(p, "GUARDAR", 360, accion);
                btnAdd.setBounds(40, 270, 150, 35); 

                JButton btnDel = crearBoton(p, "ELIMINAR", 410, new Color(231, 76, 60)); // Rojo
                btnDel.setBounds(40, 320, 150, 35);

                // Columna 2
                JButton btnUpd = crearBoton(p, "MODIFICAR", 360, new Color(243, 156, 18)); // Naranja
                btnUpd.setBounds(200, 270, 150, 35);
                
                JButton btnClean = crearBoton(p, "LIMPIAR", 410, Color.GRAY);
                btnClean.setBounds(200, 320, 150, 35);

                // 3. Tabla Dinámica (MOVIDA A LA DERECHA - X=400)
                modeloTablaUsuarios = new DefaultTableModel(new String[]{"Cédula", "Nombre", "Correo"}, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) { return false; }
                };
                tablaUsuarios = new JTable(modeloTablaUsuarios);
                JScrollPane scrollUsers = new JScrollPane(tablaUsuarios);
                
                // AQUÍ ESTÁ EL CAMBIO: X=400 en lugar de 220
                scrollUsers.setBounds(400, 95, 500, 260); 
                p.add(scrollUsers);

                // 4. Eventos y Lógica
                tablaUsuarios.getSelectionModel().addListSelectionListener(event -> {
                    if (!event.getValueIsAdjusting() && tablaUsuarios.getSelectedRow() != -1) {
                        int fila = tablaUsuarios.getSelectedRow();
                        txtCedula.setText(modeloTablaUsuarios.getValueAt(fila, 0).toString());
                        txtNombre.setText(modeloTablaUsuarios.getValueAt(fila, 1).toString());
                        txtCorreo.setText(modeloTablaUsuarios.getValueAt(fila, 2).toString());
                        txtCedula.setEditable(false); 
                        txtCedula.setBackground(new Color(230, 230, 230));
                    }
                });

                refrescarTablaUsuarios();

                // Listeners de los botones
                btnAdd.addActionListener(e -> {
                    try {
                        txtCedula.setEditable(true);
                        Paciente nuevo = new Paciente(txtCedula.getText(), txtNombre.getText(), txtCorreo.getText(), "000000");
                        servicio.crearPaciente(nuevo); 
                        refrescarTablaUsuarios();
                        limpiarCampos(txtCedula, txtNombre, txtCorreo);
                        JOptionPane.showMessageDialog(this, "Usuario guardado exitosamente.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage());
                    }
                });

                btnUpd.addActionListener(e -> {
                    try {
                        if (txtCedula.getText().isEmpty()) throw new Exception("Seleccione un usuario.");
                        servicio.actualizarPaciente(txtCedula.getText(), txtNombre.getText(), txtCorreo.getText());
                        refrescarTablaUsuarios();
                        limpiarCampos(txtCedula, txtNombre, txtCorreo);
                        JOptionPane.showMessageDialog(this, "Usuario modificado exitosamente.");
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                    }
                });

                btnDel.addActionListener(e -> {
                    int row = tablaUsuarios.getSelectedRow();
                    if (row >= 0) {
                        String idEliminar = modeloTablaUsuarios.getValueAt(row, 0).toString();
                        if (JOptionPane.showConfirmDialog(this, "¿Eliminar a " + idEliminar + "?") == JOptionPane.YES_OPTION) {
                            servicio.eliminarPaciente(idEliminar);
                            refrescarTablaUsuarios();
                            limpiarCampos(txtCedula, txtNombre, txtCorreo);
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "Seleccione un usuario.");
                    }
                });
                
                btnClean.addActionListener(e -> limpiarCampos(txtCedula, txtNombre, txtCorreo));
                break;
            // ------------------------------------------------------------------

            case "HU-06": // Notificaciones
                JTextArea txt6 = new JTextArea("Configuración de SMS/Email:\n- Recordatorio 24h antes: ACTIVADO\n- Confirmación inmediata: ACTIVADO");
                txt6.setBounds(40, 90, 500, 100); p.add(txt6);
                crearBoton(p, "ENVIAR NOTIFICACIÓN DE PRUEBA", 210, accion);
                break;

            case "HU-07": // Historial
                String[] col7 = {"Fecha", "Diagnóstico", "Médico"};
                Object[][] dat7 = {{"12/10/2025", "Gripe común", "Dr. Sosa"}, {"05/11/2025", "Control Anual", "Dra. Lara"}};
                p.add(crearTablaEstatica(dat7, col7, 40, 90, 600, 200));
                break;

            case "HU-08": // Marcar Atendida
                agregarLabel(p, "Cita Actual: Juan Pérez - 09:00 AM", 80);
                crearBoton(p, "MARCAR COMO FINALIZADA", 120, new Color(46, 204, 113));
                break;

            case "HU-09": // Validar Error
                agregarLabel(p, "Simulación de Conflicto de Datos:", 80);
                JButton b9 = crearBoton(p, "PROCESAR DATOS DUPLICADOS", 120, Color.BLACK);
                b9.addActionListener(e -> JOptionPane.showMessageDialog(this, "ERROR crítico: Registro duplicado detectado.", "Validación", JOptionPane.ERROR_MESSAGE));
                break;

            case "HU-10": // Reportes
                p.add(crearBoton(p, "DESCARGAR REPORTE MENSUAL (PDF)", 100, primario));
                p.add(crearBoton(p, "VER GRÁFICA DE ASISTENCIA", 160, accion));
                break;

            case "HU-11": // Vista Web
                JPanel web = new JPanel(); web.setBorder(BorderFactory.createTitledBorder("Navegador: espehealthcare.com"));
                web.setBounds(40, 90, 600, 300); web.add(new JLabel("Vista responsiva para dispositivos móviles y web."));
                p.add(web);
                break;

            case "HU-12": // Reprogramar
                agregarLabel(p, "ID Cita:", 80); agregarTextField(p, 105);
                agregarLabel(p, "Nueva Fecha:", 160); agregarTextField(p, 185);
                crearBoton(p, "ACTUALIZAR FECHA", 250, accion);
                break;
        }

        contentPanel.add(p);
        contentPanel.revalidate(); contentPanel.repaint();
    }
    
    // --- MÉTODOS AUXILIARES ---

    // Método especial para llenar la tabla desde el Servicio (Logic Layer)
    private void refrescarTablaUsuarios() {
        if (modeloTablaUsuarios == null) return;
        modeloTablaUsuarios.setRowCount(0); // Limpiar tabla
        List<Paciente> lista = servicio.getPacientes();
        for (Paciente p : lista) {
            modeloTablaUsuarios.addRow(new Object[]{p.getId(), p.getNombre(), p.getCorreo()});
        }
    }

    private void agregarLabel(JPanel p, String t, int y) {
        JLabel l = new JLabel(t); l.setBounds(40, y, 400, 20); p.add(l);
    }

    private JTextField agregarTextField(JPanel p, int y) {
        JTextField f = new JTextField(); f.setBounds(40, y, 300, 35); p.add(f);
        return f; // Retornamos el objeto para poder usar getText()
    }

    // Renombrado para no confundir con el dinámico
    private JScrollPane crearTablaEstatica(Object[][] d, String[] c, int x, int y, int w, int h) {
        JTable t = new JTable(new DefaultTableModel(d, c));
        JScrollPane s = new JScrollPane(t); s.setBounds(x, y, w, h);
        return s;
    }

    private JButton crearBoton(JPanel p, String t, int y, Color c) {
        JButton b = new JButton(t); b.setBounds(40, y, 350, 45);
        b.setOpaque(true); b.setBorderPainted(false);
        b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        p.add(b); return b;
    }
    private void limpiarCampos(JTextField txtId, JTextField txtNom, JTextField txtMail) {
        txtId.setText("");
        txtNom.setText("");
        txtMail.setText("");
        txtId.setEditable(true); // Desbloqueamos la cédula para nuevos registros
        txtId.setBackground(Color.WHITE);
        tablaUsuarios.clearSelection();
    }

    public static void main(String[] args) {
        // Look and Feel nativo
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new DashboardCitas().setVisible(true));
    }
}
