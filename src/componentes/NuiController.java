package componentes;

import java.util.ArrayList;
import java.util.List;

public class NuiController {

    private final List<NuiListener> listeners = new ArrayList<>();

    public void addListener(NuiListener listener) {
        listeners.add(listener);
    }

    public void removeListener(NuiListener listener) {
        listeners.remove(listener);
    }

    public void sendCommand(NuiCommand command, String payload) {
        for (NuiListener l : listeners) {
            l.onCommand(command, payload);
        }
    }

    /**
     * Interpreta texto (reconocido por voz) y lo convierte en un comando NUI.
     */
    public void sendCommandByText(String text) {
        if (text == null || text.trim().isEmpty())
            return;

        text = text.toLowerCase().trim();

        NuiCommand cmd = null;
        String payload = null;

        switch (text) {
            case "nuevo":
            case "nuevo documento":
                cmd = NuiCommand.NUEVO;
                break;

            case "abrir":
            case "abrir documento":
                cmd = NuiCommand.ABRIR;
                break;

            case "guardar":
            case "guardar documento":
                cmd = NuiCommand.GUARDAR;
                break;

            case "negrita":
                cmd = NuiCommand.NEGRITA;
                break;

            case "cursiva":
                cmd = NuiCommand.CURSIVA;
                break;

            case "rojo":
            case "color rojo":
                cmd = NuiCommand.COLOR_ROJO;
                break;

            case "azul":
            case "color azul":
                cmd = NuiCommand.COLOR_AZUL;
                break;

            case "mayusculas":
            case "mayúsculas":
                cmd = NuiCommand.MAYUSCULAS;
                break;

            case "minusculas":
            case "minúsculas":
                cmd = NuiCommand.MINUSCULAS;
                break;

            case "invertir":
            case "invertir texto":
                cmd = NuiCommand.INVERTIR;
                break;

            case "eliminar espacios":
            case "eliminar espacios dobles":
                cmd = NuiCommand.ESPACIOS;
                break;

            case "limpiar":
                cmd = NuiCommand.LIMPIAR;
                break;

            case "buscar":
            case "buscar reemplazar":
            case "buscar reemplazar texto":
                cmd = NuiCommand.BUSCAR;
                break;

                
                
            default:
                // dictado de texto
                if (text.startsWith("dictar ")) {
                    cmd = NuiCommand.DICTAR;
                    payload = text.replace("dictar", "").trim();
                }
        }

        // Si existe comando → notificar a la UI
        if (cmd != null) {
            sendCommand(cmd, payload);
        } else {
            // Podrías mostrar info en consola o en barra de estado
            System.out.println("❌ Comando no reconocido: " + text);
        }
    }
}
