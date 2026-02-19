import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

public class DigitalClock extends JFrame {

    AnimatedLabel timeLabel;
    AnimatedLabel dateLabel;
    MatrixPanel matrixPanel;

    SimpleDateFormat timeFormat;
    SimpleDateFormat dateFormat;

    DigitalClock() {

        setTitle("Matrix Neon Digital Clock");

        // Matrix background panel
        matrixPanel = new MatrixPanel();
        matrixPanel.setLayout(new GridLayout(2,1));
        setContentPane(matrixPanel);

        timeFormat = new SimpleDateFormat("HH:mm:ss");
        dateFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy");

        // Clock labels
        timeLabel = new AnimatedLabel("", 65);
        dateLabel = new AnimatedLabel("", 26);

        matrixPanel.add(timeLabel);
        matrixPanel.add(dateLabel);

        setSize(750,350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);

        startClock();
        startAnimation();
    }

    void startClock() {
        new Thread(() -> {
            while(true){
                Date now = new Date();
                timeLabel.setText(timeFormat.format(now));
                dateLabel.setText(dateFormat.format(now));
                try { Thread.sleep(1000);} catch(Exception e){}
            }
        }).start();
    }

    void startAnimation(){
        new Thread(() -> {
            float hue = 0;
            float alpha = 0.6f;
            boolean increase = true;

            while(true){

                Color animatedColor = Color.getHSBColor(hue,1f,1f);
                timeLabel.setGlowColor(animatedColor);
                dateLabel.setGlowColor(animatedColor);

                if(increase) alpha += 0.05f;
                else alpha -= 0.05f;

                if(alpha >= 1f) increase = false;
                if(alpha <= 0.4f) increase = true;

                timeLabel.setAlpha(alpha);
                dateLabel.setAlpha(alpha);

                hue += 0.01f;
                if(hue > 1) hue = 0;

                try{Thread.sleep(80);}catch(Exception e){}
            }
        }).start();
    }

    public static void main(String[] args) {
        new DigitalClock();
    }
}


// Matrix rain background panel
class MatrixPanel extends JPanel implements Runnable {

    int width = 0;
    int height = 0;
    int columns;
    int[] drops;
    Random random = new Random();

    MatrixPanel(){
        setBackground(Color.BLACK);
        new Thread(this).start();
    }

    public void run(){
        while(true){
            repaint();
            try{Thread.sleep(50);}catch(Exception e){}
        }
    }

    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        width = getWidth();
        height = getHeight();

        int fontSize = 18;
        columns = width / fontSize;

        if(drops == null || drops.length != columns){
            drops = new int[columns];
            for(int i=0;i<columns;i++)
                drops[i] = random.nextInt(height);
        }

        g.setFont(new Font("Monospaced", Font.BOLD, fontSize));

        for(int i=0;i<columns;i++){
            char c = (char)(random.nextInt(93)+33);

            g.setColor(new Color(0,255,70));
            g.drawString(String.valueOf(c), i*fontSize, drops[i]*fontSize);

            if(drops[i]*fontSize > height && random.nextDouble()>0.975)
                drops[i] = 0;

            drops[i]++;
        }
    }
}


// Neon animated label
class AnimatedLabel extends JLabel {

    float alpha = 1f;
    Color glowColor = Color.GREEN;

    AnimatedLabel(String text, int size){
        super(text, CENTER);
        setFont(new Font("Verdana", Font.BOLD, size));
        setOpaque(false);
    }

    void setAlpha(float a){
        alpha = a;
        repaint();
    }

    void setGlowColor(Color c){
        glowColor = c;
        repaint();
    }

    protected void paintComponent(Graphics g){

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        for(int i=10;i>=2;i--){
            g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 25));
            g2.drawString(getText(),
                    (getWidth()-g2.getFontMetrics().stringWidth(getText()))/2,
                    getHeight()/2+g2.getFontMetrics().getAscent()/2-5);
        }

        g2.setColor(glowColor);
        g2.drawString(getText(),
                (getWidth()-g2.getFontMetrics().stringWidth(getText()))/2,
                getHeight()/2+g2.getFontMetrics().getAscent()/2-5);

        g2.dispose();
    }
}
