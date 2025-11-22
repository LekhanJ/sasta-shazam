import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class Main {

    public static void main(String[] args) throws Exception {
        byte[] audio = AudioProcessor.recordAudio(30);
        int CHUNK_SIZE = 4096;
        Complex[][] fftChunks = AudioProcessor.computeFFTChunks(audio, CHUNK_SIZE);

        int[] RANGE = {40, 80, 120, 180, 300};
        int numChunks = fftChunks.length;
        int[][] peaks = new int[numChunks][RANGE.length];

        for (int t = 0; t < numChunks; t++) {
            double[] highscores = new double[RANGE.length];
            for (int freq = 40; freq < 300; freq++) {
                double mag = Math.log(fftChunks[t][freq].abs() + 1);
                int index = getRangeIndex(freq, RANGE);
                if (mag > highscores[index]) {
                    highscores[index] = mag;
                    peaks[t][index] = freq;
                }
            }
        }


        long[] hashes = Fingerprint.generateHashes(peaks);
        System.out.println("Generated fingerprints (hashes) for each chunk:");
        System.out.println(Arrays.toString(hashes));

        JFrame frame = new JFrame("Spectrogram with Peaks");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 600);
        frame.add(new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int width = getWidth();
                int height = getHeight();
                int chunkWidth = width / numChunks;

                for (int t = 0; t < numChunks; t++) {
                    for (int f = 0; f < CHUNK_SIZE / 2; f++) {
                        double mag = Math.log(fftChunks[t][f].abs() + 1);
                        int colorValue = (int) Math.min(255, mag * 20);
                        g.setColor(new Color(0, colorValue, 0));
                        int x = t * chunkWidth;
                        int y = height - (int)((f / (double)(CHUNK_SIZE / 2)) * height);
                        g.fillRect(x, y, chunkWidth, 1);
                    }
                }

                g.setColor(Color.RED);
                for (int t = 0; t < numChunks; t++) {
                    for (int r = 0; r < RANGE.length; r++) {
                        int freq = peaks[t][r];
                        int x = t * chunkWidth;
                        int y = height - (int)((freq / 300.0) * height);
                        g.fillOval(x, y, 2, 2);
                    }
                }
            }
        });
        frame.setVisible(true);
    }

    private static int getRangeIndex(int freq, int[] RANGE) {
        int i = 0;
        while (i < RANGE.length && RANGE[i] < freq) i++;
        return i == RANGE.length ? RANGE.length - 1 : i;
    }
}
