import java.awt.BorderLayout;
import componentes.VozService; 
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.text.AttributeSet;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import javax.swing.undo.UndoManager;

import componentes.NuiCommand;
import componentes.NuiController;
import componentes.NuiListener;
import componentes.ProgressLabel;

public class EditorTexto {

    // clase principal que representa la ventana del editor
	public static class EditorTextoFrame extends JFrame implements NuiListener {
		
		static {
		    try {
		        String base = System.getProperty("user.dir");
		        System.load(base + "\\native\\libwinpthread-1.dll");
		        System.load(base + "\\native\\libgcc_s_seh-1.dll");
		        System.load(base + "\\native\\libstdc++-6.dll");
		        System.load(base + "\\native\\libvosk.dll");
		    } catch (Throwable e) {
		        e.printStackTrace();
		    }
		}


		
		



        
        // componentes principales del editor
    	private JTextPane textArea;         // area donde se escribe texto
        private JLabel lblResumen;          // etiqueta con informacion estadistica del texto
        private UndoManager undoManager;    // gestor para deshacer y rehacer acciones
        private ProgressLabel progress;     // componente personalizado de progreso
        private NuiController nuiController;


        // constructor de la ventana
        public EditorTextoFrame() {
        	
        	// Crear controlador NUI
        	nuiController = new NuiController();
        	nuiController.addListener(this);
        	
        	VozService voz = new VozService(nuiController);
    		voz.start();
        	
        	// panel comandos de voz
        	JPanel voicePanel = new JPanel(new BorderLayout());
        	JTextField voiceField = new JTextField();
        	JButton sendButton = new JButton("Enviar comando");

        	// diseño del panel
        	voicePanel.add(new JLabel("Comando de voz: "), BorderLayout.WEST);
        	voicePanel.add(voiceField, BorderLayout.CENTER);
        	voicePanel.add(sendButton, BorderLayout.EAST);

        	// añadimos el panel a la ventana
        	add(voicePanel, BorderLayout.SOUTH);


        	// evento para enviar comando con botón o tecla ENTER
        	ActionListener sendAction = e -> {
        	    procesarVoz(voiceField.getText());
        	    voiceField.setText("");
        	};

        	sendButton.addActionListener(sendAction);
        	voiceField.addActionListener(sendAction);


            
            // configuracion basica de la ventana
            setTitle("Editor de texto - Swing");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setSize(850, 600);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout(10, 10));

            // inicializamos el componente de progreso
            progress = new ProgressLabel();
            
            // creamos la barra de menus
            crearMenuSuperior();

            // definimos estilo visual general
            UIManager.put("Button.focus", new Color(0, 0, 0, 0));
            UIManager.put("Panel.background", new Color(245, 247, 250));
            UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 14));
            UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 13));

            // configuracion del area de escritura
            textArea = new JTextPane();
            StyledDocument doc = textArea.getStyledDocument();
            textArea.setFont(new Font("Consolas", Font.PLAIN, 15));
            textArea.setMargin(new Insets(10, 10, 10, 10));

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 1, true));

            // etiqueta que muestra estadisticas en tiempo real
            lblResumen = new JLabel("caracteres: 0 | palabras: 0 | lineas: 0");
            lblResumen.setHorizontalAlignment(SwingConstants.CENTER);

            // creamos botones de funciones rapidas
            JButton btnMayus = crearBoton("Mayúsculas", new Color(90, 140, 255));
            JButton btnMinus = crearBoton("Minúsculas", new Color(90, 140, 255));
            JButton btnInvertir = crearBoton("Invertir texto", new Color(90, 140, 255));
            JButton btnEspacios = crearBoton("Eliminar espacios dobles", new Color(100, 180, 255));
            JButton btnBuscar = crearBoton("Buscar/Reemplazar", new Color(70, 200, 160));
            JButton btnNegrita = crearBoton("Negrita", new Color(240, 180, 50));
            JButton btnCursiva = crearBoton("Cursiva", new Color(240, 150, 100));
            JButton btnRojo = crearBoton("Color rojo", new Color(255, 100, 100));
            JButton btnAbrir = crearBoton("Abrir archivo", new Color(120, 180, 120));
            JButton btnGuardar = crearBoton("Guardar archivo", new Color(120, 180, 120));
            JButton btnLimpiar = crearBoton("Limpiar", new Color(180, 180, 180));


            JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            panelBotones.add(btnMayus);
            panelBotones.add(btnMinus);
            panelBotones.add(btnInvertir);
            panelBotones.add(btnEspacios);
            panelBotones.add(btnBuscar);
            panelBotones.add(btnNegrita);
            panelBotones.add(btnCursiva);
            panelBotones.add(btnRojo);
            panelBotones.add(btnAbrir);
            panelBotones.add(btnGuardar);
            panelBotones.add(btnLimpiar);

            add(panelBotones, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);

            // panel inferior con progreso, resumen y comando de voz
            JPanel panelInferior = new JPanel(new BorderLayout());
            panelInferior.add(progress, BorderLayout.NORTH);
            panelInferior.add(lblResumen, BorderLayout.CENTER);
            panelInferior.add(voicePanel, BorderLayout.SOUTH);

            add(panelInferior, BorderLayout.SOUTH);


            // activa soporte para deshacer y rehacer acciones
            undoManager = new UndoManager();
            textArea.getDocument().addUndoableEditListener(undoManager);

            // asignacion de eventos a los botones
            btnMayus.addActionListener(e -> convertirMayusculas());
            btnMinus.addActionListener(e -> convertirMinusculas());
            btnInvertir.addActionListener(e -> invertirTexto());
            btnEspacios.addActionListener(e -> eliminarEspaciosDobles());
            btnBuscar.addActionListener(e -> new BuscarReemplazarDialog(this, textArea).setVisible(true));
            btnNegrita.addActionListener(e -> aplicarNegrita());
            btnCursiva.addActionListener(e -> aplicarCursiva());
            btnRojo.addActionListener(e -> aplicarRojo());
            btnAbrir.addActionListener(e -> abrirArchivo());
            btnGuardar.addActionListener(e -> guardarArchivo());
            btnLimpiar.addActionListener(e -> limpiarFormato());


            crearMenuContextual();
            configurarAtajos();

            // actualiza el resumen cuando se escribe
            textArea.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    actualizarResumen();
                }
            });

            // mensaje al hacer doble click
            textArea.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        JOptionPane.showMessageDialog(EditorTextoFrame.this, "doble click detectado.");
                    }
                }
            });
        }

        // metodos funcionales
        
        @Override
        public void onCommand(NuiCommand command, String payload) {

            switch (command) {

                case NUEVO:
                    textArea.setText("");
                    break;

                case ABRIR:
                    accionAbrirArchivo();
                    break;

                case GUARDAR:
                    accionGuardarArchivo();
                    break;

                case NEGRITA:
                    textArea.setFont(textArea.getFont().deriveFont(Font.BOLD));
                    break;

                case CURSIVA:
                    textArea.setFont(textArea.getFont().deriveFont(Font.ITALIC));
                    break;

                case COLOR_ROJO:
                    textArea.setForeground(Color.RED);
                    break;

                case COLOR_AZUL:
                    textArea.setForeground(Color.BLUE);
                    break;
                    
                case MAYUSCULAS:
                    textArea.setText(textArea.getText().toUpperCase());
                    break;

                case MINUSCULAS:
                    textArea.setText(textArea.getText().toLowerCase());
                    break;

                case INVERTIR:
                    textArea.setText(new StringBuilder(textArea.getText()).reverse().toString());
                    break;

                case ESPACIOS:
                    textArea.setText(textArea.getText().replaceAll("\\s{2,}", " "));
                    break;

                case LIMPIAR:
                    textArea.setText("");
                    break;

                case BUSCAR:
                    new BuscarReemplazarDialog(this, textArea).setVisible(true);
                    break;


                case DICTAR:
                    try {
                        textArea.getDocument().insertString(
                            textArea.getDocument().getLength(),
                            payload + " ",
                            null
                        );
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    break;
            }
        }




        private void procesarVoz(String text) {
            text = text.trim().toLowerCase();

            NuiCommand cmd = null;
            String payload = null;

            switch(text) {
                case "nuevo": cmd = NuiCommand.NUEVO; break;
                case "abrir": cmd = NuiCommand.ABRIR; break;
                case "guardar": cmd = NuiCommand.GUARDAR; break;
                case "negrita": cmd = NuiCommand.NEGRITA; break;
                case "cursiva": cmd = NuiCommand.CURSIVA; break;
                case "rojo": cmd = NuiCommand.COLOR_ROJO; break;
                case "azul": cmd = NuiCommand.COLOR_AZUL; break;

                default:
                    if(text.startsWith("dictar ")) {
                        cmd = NuiCommand.DICTAR;
                        payload = text.replace("dictar ", "");
                    }
            }

            if(cmd != null){
                nuiController.sendCommand(cmd, payload);
            } else {
                JOptionPane.showMessageDialog(this, "❌ Comando no reconocido: " + text);
            }
        }
        
        private void accionAbrirArchivo() {
            JFileChooser fileChooser = new JFileChooser();
            int option = fileChooser.showOpenDialog(this);

            if(option == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();

                try {
                    String contenido = new String(java.nio.file.Files.readAllBytes(file.toPath()), "UTF-8");
                    textArea.setText(contenido);
                    JOptionPane.showMessageDialog(this, "📂 Archivo cargado correctamente: " + file.getName());
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "❌ Error al abrir el archivo: " + e.getMessage());
                }
            }
        }

        private void accionGuardarArchivo() {
            JFileChooser fileChooser = new JFileChooser();
            int option = fileChooser.showSaveDialog(this);

            if(option == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();

                try (FileWriter writer = new FileWriter(file)) {
                    writer.write(textArea.getText());
                    JOptionPane.showMessageDialog(this, "💾 Archivo guardado correctamente: " + file.getName());
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "❌ Error al guardar el archivo: " + e.getMessage());
                }
            }
        }

        
        
        

        
        
        

        private JButton crearBoton(String texto, Color color) {
            JButton b = new JButton(texto);
            b.setBackground(color);
            return b;
        }

        private void convertirMayusculas() {
            textArea.setText(textArea.getText().toUpperCase());
            actualizarResumen();
        }

        private void convertirMinusculas() {
            textArea.setText(textArea.getText().toLowerCase());
            actualizarResumen();
        }

        private void invertirTexto() {
            textArea.setText(new StringBuilder(textArea.getText()).reverse().toString());
            actualizarResumen();
        }

        private void eliminarEspaciosDobles() {
            textArea.setText(textArea.getText().replaceAll("\\s{2,}", " ").trim());
            actualizarResumen();
        }

        private void aplicarEstilo(AttributeSet estilo) {
            int inicio = textArea.getSelectionStart();
            int fin = textArea.getSelectionEnd();

            if (inicio == fin) return;

            StyledDocument doc = (StyledDocument) textArea.getDocument();
            doc.setCharacterAttributes(inicio, fin - inicio, estilo, false);
        }
        
        private void aplicarNegrita() {
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            StyleConstants.setBold(attrs, true);
            aplicarEstilo(attrs);
        }

        private void aplicarCursiva() {
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            StyleConstants.setItalic(attrs, true);
            aplicarEstilo(attrs);
        }

        private void aplicarRojo() {
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            StyleConstants.setForeground(attrs, Color.RED);
            aplicarEstilo(attrs);
        }
        
        private void limpiarFormato() {
            StyledDocument doc = textArea.getStyledDocument();
            
            // crear estilo vacío 
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            StyleConstants.setBold(attrs, false);
            StyleConstants.setItalic(attrs, false);
            StyleConstants.setForeground(attrs, Color.BLACK);

            // aplicarlo a todo el texto
            doc.setCharacterAttributes(0, textArea.getText().length(), attrs, true);
        }




        private void actualizarResumen() {
            String texto = textArea.getText();

            int caracteres = texto.length();
            int palabras = texto.isBlank() ? 0 : texto.trim().split("\\s+").length;
            int lineas = texto.split("\r\n|\r|\n").length;

            lblResumen.setText("Carácteres: " + caracteres + " | Palabras: " + palabras + " | Líneas: " + lineas);
        }

        private void crearMenuContextual() {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem cortar = new JMenuItem("Cortar");
            JMenuItem copiar = new JMenuItem("Copiar");
            JMenuItem pegar = new JMenuItem("Pegar");

            cortar.addActionListener(e -> textArea.cut());
            copiar.addActionListener(e -> textArea.copy());
            pegar.addActionListener(e -> textArea.paste());

            menu.add(cortar);
            menu.add(copiar);
            menu.add(pegar);
            textArea.setComponentPopupMenu(menu);
        }

        private void configurarAtajos() {
            InputMap im = textArea.getInputMap(JComponent.WHEN_FOCUSED);
            ActionMap am = textArea.getActionMap();

            im.put(KeyStroke.getKeyStroke("control X"), "cortar");
            im.put(KeyStroke.getKeyStroke("control C"), "copiar");
            im.put(KeyStroke.getKeyStroke("control V"), "pegar");
            im.put(KeyStroke.getKeyStroke("control Z"), "deshacer");
            im.put(KeyStroke.getKeyStroke("control Y"), "rehacer");
            im.put(KeyStroke.getKeyStroke("control F"), "buscar");

            am.put("cortar", new AbstractAction() {
                public void actionPerformed(ActionEvent e) { textArea.cut(); }
            });

            am.put("copiar", new AbstractAction() {
                public void actionPerformed(ActionEvent e) { textArea.copy(); }
            });

            am.put("pegar", new AbstractAction() {
                public void actionPerformed(ActionEvent e) { textArea.paste(); }
            });

            am.put("deshacer", new AbstractAction() {
                public void actionPerformed(ActionEvent e) { if (undoManager.canUndo()) undoManager.undo(); }
            });

            am.put("rehacer", new AbstractAction() {
                public void actionPerformed(ActionEvent e) { if (undoManager.canRedo()) undoManager.redo(); }
            });

            am.put("buscar", new AbstractAction() {
                public void actionPerformed(ActionEvent e) {
                    new BuscarReemplazarDialog(EditorTextoFrame.this, textArea).setVisible(true);
                }
            });
        }

        // metodo para abrir archivo con barra de progreso
        private void abrirArchivo() {
            JFileChooser chooser = new JFileChooser();
            int resultado = chooser.showOpenDialog(EditorTextoFrame.this);

            if (resultado == JFileChooser.APPROVE_OPTION) {
                File archivo = chooser.getSelectedFile();

                try {
                    progress.reset();
                    progress.setState(ProgressLabel.State.WORKING);

                    java.util.List<String> lineas = java.nio.file.Files.readAllLines(archivo.toPath());

                    StringBuilder contenido = new StringBuilder();

                    int total = lineas.size();
                    int count = 0;

                    for (String linea : lineas) {
                        contenido.append(linea).append("\n");
                        count++;

                        // actualiza barra
                        progress.setProgress((count * 100) / total);
                        Thread.sleep(3);
                    }

                    textArea.setText(contenido.toString());
                    actualizarResumen();
                    progress.setState(ProgressLabel.State.DONE);

                } catch (Exception e) {
                    progress.setState(ProgressLabel.State.ERROR);
                    JOptionPane.showMessageDialog(this, "error al abrir archivo");
                }
            }
        }

        // metodo para guardar archivo con barra de progreso
        private void guardarArchivo() {
            JFileChooser chooser = new JFileChooser();
            int resultado = chooser.showSaveDialog(EditorTextoFrame.this);

            if (resultado == JFileChooser.APPROVE_OPTION) {
                File archivo = chooser.getSelectedFile();

                try {
                    progress.reset();
                    progress.setState(ProgressLabel.State.WORKING);

                    String contenido = textArea.getText();
                    String[] lineas = contenido.split("\n");

                    java.io.BufferedWriter writer =
                        java.nio.file.Files.newBufferedWriter(archivo.toPath());

                    int total = lineas.length;
                    int count = 0;

                    for (String linea : lineas) {
                        writer.write(linea);
                        writer.newLine();
                        count++;
                        progress.setProgress((count * 100) / total);
                        Thread.sleep(3);
                    }

                    writer.close();
                    progress.setState(ProgressLabel.State.DONE);

                } catch (Exception e) {
                    progress.setState(ProgressLabel.State.ERROR);
                    JOptionPane.showMessageDialog(this, "error al guardar archivo");
                }
            }
        }

        // metodo para crear la barra superior del menu
        private void crearMenuSuperior() {

            JMenuBar menuBar = new JMenuBar();

            // menu archivo
            JMenu menuArchivo = new JMenu("Archivo");
            JMenuItem nuevo = new JMenuItem("Nuevo");
            JMenuItem abrir = new JMenuItem("Abrir...");
            JMenuItem guardar = new JMenuItem("Guardar");
            JMenuItem guardarComo = new JMenuItem("Guardar como...");
            JMenuItem salir = new JMenuItem("Salir");

            abrir.addActionListener(e -> abrirArchivo());
            guardar.addActionListener(e -> guardarArchivo());
            nuevo.addActionListener(e -> textArea.setText(""));
            salir.addActionListener(e -> dispose());
            guardarComo.addActionListener(e -> guardarArchivo());


            menuArchivo.add(nuevo);
            menuArchivo.add(abrir);
            menuArchivo.add(guardar);
            menuArchivo.add(guardarComo);
            menuArchivo.addSeparator();
            menuArchivo.add(salir);

            // menu edicion
            JMenu menuEdicion = new JMenu("Edición");
            JMenuItem cortar = new JMenuItem("Cortar");
            JMenuItem copiar = new JMenuItem("Copiar");
            JMenuItem pegar = new JMenuItem("Pegar");
            JMenuItem deshacer = new JMenuItem("Deshacer");
            JMenuItem rehacer = new JMenuItem("Rehacer");

            cortar.addActionListener(e -> textArea.cut());
            copiar.addActionListener(e -> textArea.copy());
            pegar.addActionListener(e -> textArea.paste());
            deshacer.addActionListener(e -> { if (undoManager.canUndo()) undoManager.undo(); });
            rehacer.addActionListener(e -> { if (undoManager.canRedo()) undoManager.redo(); });

            menuEdicion.add(cortar);
            menuEdicion.add(copiar);
            menuEdicion.add(pegar);
            menuEdicion.addSeparator();
            menuEdicion.add(deshacer);
            menuEdicion.add(rehacer);

            // menu formato
            JMenu menuFormato = new JMenu("Formato");
            JMenuItem negrita = new JMenuItem("Negrita");
            JMenuItem cursiva = new JMenuItem("Cursiva");
            JMenuItem rojo = new JMenuItem("Color rojo");

            negrita.addActionListener(e -> aplicarNegrita());
            cursiva.addActionListener(e -> aplicarCursiva());
            rojo.addActionListener(e -> aplicarRojo());


            menuFormato.add(negrita);
            menuFormato.add(cursiva);
            menuFormato.add(rojo);

            menuBar.add(menuArchivo);
            menuBar.add(menuEdicion);
            menuBar.add(menuFormato);

            setJMenuBar(menuBar);
        }

    }

    // metodo main para lanzar la aplicacion
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EditorTextoFrame().setVisible(true));
    }
}


// clase buscar y reemplazar

class BuscarReemplazarDialog extends JDialog {

    private JTextField txtBuscar, txtReemplazar;
    private JTextPane textArea;

    public BuscarReemplazarDialog(JFrame parent, JTextPane textArea) {

        super(parent, "buscar y reemplazar", true);
        this.textArea = textArea;

        setSize(400, 180);
        setLayout(new GridLayout(3, 2, 10, 10));
        setLocationRelativeTo(parent);

        txtBuscar = new JTextField();
        txtReemplazar = new JTextField();
        JButton btnBuscar = new JButton("buscar");
        JButton btnReemplazar = new JButton("reemplazar todo");

        add(new JLabel("buscar:"));
        add(txtBuscar);
        add(new JLabel("reemplazar por:"));
        add(txtReemplazar);
        add(btnBuscar);
        add(btnReemplazar);

        btnBuscar.addActionListener(e -> buscar());
        btnReemplazar.addActionListener(e -> reemplazar());
    }

    private void buscar() {

        String buscar = txtBuscar.getText();
        int index = textArea.getText().indexOf(buscar);

        if (index >= 0) {
            textArea.requestFocus();
            textArea.select(index, index + buscar.length());
        } else {
            JOptionPane.showMessageDialog(this, "no se encontro: " + buscar);
        }
    }

    private void reemplazar() {
        textArea.setText(textArea.getText().replace(txtBuscar.getText(), txtReemplazar.getText()));
        JOptionPane.showMessageDialog(this, "reemplazo completado.");
    }
}
