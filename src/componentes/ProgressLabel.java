package componentes;

// importamos las librerias necesarias para crear interfaces graficas
import java.awt.*;
import javax.swing.*;

public class ProgressLabel extends JPanel {

    // enum que representa los estados posibles del componente
    // esto facilita controlar el comportamiento visual
    public enum State {
        IDLE, WORKING, DONE, ERROR
    }

    // declaramos los elementos internos del componente
    private JLabel label;          // etiqueta que muestra el estado en texto
    private JProgressBar progressBar; // barra de progreso visual
    private State state;           // variable que guarda el estado actual

    // constructor del componente
    public ProgressLabel() {
        // definimos un layout para organizar la barra y la etiqueta
        setLayout(new BorderLayout(5, 5));
        
        // asignamos un tamano recomendado para que el componente sea visible
        setPreferredSize(new Dimension(400, 25));
        
        // inicializamos los componentes internos
        label = new JLabel("listo");              // texto inicial
        progressBar = new JProgressBar(0, 100);   // barra con rango de 0 a 100
        progressBar.setValue(0);

        // agregamos la etiqueta y la barra al panel
        add(label, BorderLayout.WEST);
        add(progressBar, BorderLayout.CENTER);

        // establecemos el estado inicial como inactivo
        setState(State.IDLE);
    }

    // metodo que actualiza el estado del componente
    public void setState(State s) {
        this.state = s;

        // dependiendo del estado cambiamos el texto, color y progreso
        switch (s) {
            case IDLE:
                label.setText("listo");
                label.setForeground(Color.GRAY);
                progressBar.setValue(0);
                break;

            case WORKING:
                label.setText("procesando...");
                label.setForeground(Color.BLUE);
                break;

            case DONE:
                label.setText("completado");
                label.setForeground(new Color(0, 150, 0));
                progressBar.setValue(100);
                break;

            case ERROR:
                label.setText("error");
                label.setForeground(Color.RED);
                break;
        }
    }

    // metodo que actualiza el valor numerico de la barra de progreso
    public void setProgress(int p) {
        progressBar.setValue(p);
    }

    // metodo que reinicia el componente a estado inicial
    public void reset() {
        setState(State.IDLE);
    }
}
