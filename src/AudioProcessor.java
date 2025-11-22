import javax.sound.sampled.*;
import java.io.ByteArrayOutputStream;

public class AudioProcessor {

    public static byte[] recordAudio(int seconds) throws Exception {
        AudioFormat format = new AudioFormat(44100, 8, 1, true, true);
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
        TargetDataLine line = (TargetDataLine) AudioSystem.getLine(info);
        line.open(format);
        line.start();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int totalBytes = 0;

        System.out.println("Recording for " + seconds + " seconds...");
        long endTime = System.currentTimeMillis() + seconds * 1000;

        while (System.currentTimeMillis() < endTime) {
            int count = line.read(buffer, 0, buffer.length);
            if (count > 0) {
                out.write(buffer, 0, count);
                totalBytes += count;
            }
        }

        line.stop();
        line.close();
        System.out.println("Recording stopped. Captured " + totalBytes + " bytes.");
        return out.toByteArray();
    }

    public static Complex[][] computeFFTChunks(byte[] audio, int chunkSize) {
        int totalChunks = audio.length / chunkSize;
        Complex[][] results = new Complex[totalChunks][chunkSize];

        for (int t = 0; t < totalChunks; t++) {
            Complex[] chunk = new Complex[chunkSize];
            for (int i = 0; i < chunkSize; i++) {
                chunk[i] = new Complex(audio[t * chunkSize + i], 0);
            }
            results[t] = FFT.fft(chunk);
        }
        return results;
    }
}
