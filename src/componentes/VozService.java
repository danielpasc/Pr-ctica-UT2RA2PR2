package componentes;

import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.LibVosk;

import javax.sound.sampled.*;

public class VozService extends Thread {

    private NuiController controller;
    private Model model;

    public VozService(NuiController controller) {
        this.controller = controller;
        try {
            String base = System.getProperty("user.dir");
            this.model = new Model(base + "/vosk-es");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    @Override
    public void run() {
        try {
            AudioFormat format = new AudioFormat(16000, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);

            TargetDataLine line = (TargetDataLine) AudioSystem.getLine(info);
            line.open(format);
            line.start();

            Recognizer recognizer = new Recognizer(model, 16000);

            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = line.read(buffer, 0, buffer.length)) != -1) {
                if (recognizer.acceptWaveForm(buffer, bytesRead)) {
                    String result = recognizer.getResult();
                    procesarTexto(result);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void procesarTexto(String json) {
        // extrae el texto desde el JSON
        String text = json.replaceAll("(?s).*\"text\"\\s*:\\s*\"(.*?)\".*", "$1").trim();

        // si no hay texto real, no hacemos nada
        if (text.isEmpty()) return;

        System.out.println("🎤 Detectado: " + text);

        // enviamos a NUI
        controller.sendCommandByText(text);
    }

}
