import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.sound.sampled.*;

public class MorseTranslator extends JFrame {   `
    private static final long serialVersionUID = 1L;
    private JTextArea inputArea;
    private JTextArea outputArea;
    private JButton encodeBtn;
    private JButton decodeBtn;
    private JButton clearBtn;
    private JButton playSoundBtn;

    private static final Map<Character, String> TEXT_TO_MORSE = new HashMap<>();
    private static final Map<String, Character> MORSE_TO_TEXT = new HashMap<>();

    // Sound parameters
    private static final float SAMPLE_RATE = 8000f;
    private static final int DOT_DURATION = 150;   // ms
    private static final int DASH_DURATION = 400;  // ms
    private static final int GAP = 100;           // gap between dots/dashes

    static {
        TEXT_TO_MORSE.put('A', ".-");    TEXT_TO_MORSE.put('B', "-...");
        TEXT_TO_MORSE.put('C', "-.-.");  TEXT_TO_MORSE.put('D', "-..");
        TEXT_TO_MORSE.put('E', ".");     TEXT_TO_MORSE.put('F', "..-.");
        TEXT_TO_MORSE.put('G', "--.");   TEXT_TO_MORSE.put('H', "....");
        TEXT_TO_MORSE.put('I', "..");    TEXT_TO_MORSE.put('J', ".---");
        TEXT_TO_MORSE.put('K', "-.-");   TEXT_TO_MORSE.put('L', ".-..");
        TEXT_TO_MORSE.put('M', "--");    TEXT_TO_MORSE.put('N', "-.");
        TEXT_TO_MORSE.put('O', "---");   TEXT_TO_MORSE.put('P', ".--.");
        TEXT_TO_MORSE.put('Q', "--.-");  TEXT_TO_MORSE.put('R', ".-.");
        TEXT_TO_MORSE.put('S', "...");   TEXT_TO_MORSE.put('T', "-");
        TEXT_TO_MORSE.put('U', "..-");   TEXT_TO_MORSE.put('V', "...-");
        TEXT_TO_MORSE.put('W', ".--");   TEXT_TO_MORSE.put('X', "-..-");
        TEXT_TO_MORSE.put('Y', "-.--");  TEXT_TO_MORSE.put('Z', "--..");

        TEXT_TO_MORSE.put('0', "-----"); TEXT_TO_MORSE.put('1', ".----");
        TEXT_TO_MORSE.put('2', "..---"); TEXT_TO_MORSE.put('3', "...--");
        TEXT_TO_MORSE.put('4', "....-"); TEXT_TO_MORSE.put('5', ".....");
        TEXT_TO_MORSE.put('6', "-...."); TEXT_TO_MORSE.put('7', "--...");
        TEXT_TO_MORSE.put('8', "---.."); TEXT_TO_MORSE.put('9', "----.");

        for (Map.Entry<Character, String> e : TEXT_TO_MORSE.entrySet()) {
            MORSE_TO_TEXT.put(e.getValue(), e.getKey());
        }
    }

    public MorseTranslator() {
        super("Morse Code Translator");
        initUI();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(750, 470);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initUI() {
        inputArea = new JTextArea(8, 40);
        outputArea = new JTextArea(8, 40);
        outputArea.setEditable(false);

        encodeBtn = new JButton("Text → Morse");
        decodeBtn = new JButton("Morse → Text");
        clearBtn  = new JButton("Clear");
        playSoundBtn = new JButton("Play Morse Sound");

        encodeBtn.addActionListener(e -> {
            String out = encodeTextToMorse(inputArea.getText());
            outputArea.setText(out);
        });

        decodeBtn.addActionListener(e -> {
            String out = decodeMorseToText(inputArea.getText());
            outputArea.setText(out);
        });

        clearBtn.addActionListener(e -> {
            inputArea.setText("");
            outputArea.setText("");
        });

        playSoundBtn.addActionListener(e -> {
            new Thread(() -> playMorse(outputArea.getText())).start();
        });

        JPanel buttons = new JPanel();
        buttons.add(encodeBtn);
        buttons.add(decodeBtn);
        buttons.add(playSoundBtn);
        buttons.add(clearBtn);

        setLayout(new BorderLayout());
        add(new JScrollPane(inputArea), BorderLayout.NORTH);
        add(buttons, BorderLayout.CENTER);
        add(new JScrollPane(outputArea), BorderLayout.SOUTH);
    }

    private static String encodeTextToMorse(String text) {
        if (text == null || text.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        text = text.toUpperCase(Locale.ROOT);

        for (String word : text.split("\\s+")) {
            for (char c : word.toCharArray()) {
                String m = TEXT_TO_MORSE.get(c);
                if (m != null) sb.append(m).append(" ");
            }
            sb.append("/ ");
        }
        return sb.toString().trim();
    }

    private static String decodeMorseToText(String morse) {
        StringBuilder sb = new StringBuilder();
        for (String word : morse.split("/")) {
            for (String sym : word.trim().split(" ")) {
                Character c = MORSE_TO_TEXT.get(sym);
                if (c != null) sb.append(c);
            }
            sb.append(" ");
        }
        return sb.toString().trim();
    }

    private void playTone(int ms, int hz) {
        try {
            byte[] buf = new byte[1];
            AudioFormat af = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
            SourceDataLine line = AudioSystem.getSourceDataLine(af);
            line.open(af);
            line.start();

            for (int i = 0; i < ms * 8; i++) {
                double angle = i / (SAMPLE_RATE / hz) * 2.0 * Math.PI;
                buf[0] = (byte)(Math.sin(angle) * 127.0);
                line.write(buf, 0, 1);
            }

            line.drain();
            line.stop();
            line.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void playMorse(String morse) {
        for (char c : morse.toCharArray()) {
            if (c == '.') {
                playTone(DOT_DURATION, 800);
            } else if (c == '-') {
                playTone(DASH_DURATION, 800);
            }
            try { Thread.sleep(GAP); } catch (Exception ignored) {}
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MorseTranslator());
    }
}

