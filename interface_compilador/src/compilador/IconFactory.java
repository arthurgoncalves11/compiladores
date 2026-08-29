package compilador;

import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.BasicStroke;

public final class IconFactory {

    private static final int SIZE = 22;

    private IconFactory() { }

    private static BufferedImage newCanvas() {
        return new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    }

    private static Graphics2D prepare(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g;
    }

    public static ImageIcon novoIcon() {
        BufferedImage img = newCanvas();
        Graphics2D g = prepare(img);
        Path2D page = new Path2D.Double();
        page.moveTo(4, 2);
        page.lineTo(13, 2);
        page.lineTo(18, 7);
        page.lineTo(18, 20);
        page.lineTo(4, 20);
        page.closePath();
        g.setColor(Color.WHITE);
        g.fill(page);
        g.setColor(new Color(60, 60, 60));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(page);
        g.drawLine(13, 2, 13, 7);
        g.drawLine(13, 7, 18, 7);
        g.setColor(new Color(40, 140, 60));
        g.setStroke(new BasicStroke(1.8f));
        g.drawLine(11, 12, 11, 17);
        g.drawLine(8, 14, 14, 14);
        g.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon abrirIcon() {
        BufferedImage img = newCanvas();
        Graphics2D g = prepare(img);
        g.setColor(new Color(255, 193, 90));
        g.fillRoundRect(2, 6, 8, 4, 2, 2);
        Path2D body = new Path2D.Double();
        body.moveTo(2, 8);
        body.lineTo(19, 8);
        body.lineTo(17, 19);
        body.lineTo(3, 19);
        body.closePath();
        g.setColor(new Color(255, 176, 59));
        g.fill(body);
        g.setColor(new Color(150, 105, 20));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(body);
        g.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon salvarIcon() {
        BufferedImage img = newCanvas();
        Graphics2D g = prepare(img);
        g.setColor(new Color(50, 90, 160));
        g.fillRoundRect(3, 3, 16, 16, 2, 2);
        g.setColor(Color.WHITE);
        g.fillRect(6, 3, 10, 6);
        g.setColor(new Color(50, 90, 160));
        g.fillRect(8, 4, 4, 4);
        g.setColor(Color.WHITE);
        g.fillRect(6, 12, 10, 6);
        g.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon copiarIcon() {
        BufferedImage img = newCanvas();
        Graphics2D g = prepare(img);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.4f));
        g.setColor(new Color(230, 230, 230));
        g.fillRect(7, 3, 11, 13);
        g.setColor(new Color(80, 80, 80));
        g.drawRect(7, 3, 11, 13);
        g.setColor(Color.WHITE);
        g.fillRect(3, 7, 11, 13);
        g.setColor(new Color(60, 60, 60));
        g.drawRect(3, 7, 11, 13);
        g.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon colarIcon() {
        BufferedImage img = newCanvas();
        Graphics2D g = prepare(img);
        g.setColor(new Color(222, 184, 135));
        g.fillRoundRect(4, 3, 14, 17, 2, 2);
        g.setColor(new Color(140, 100, 60));
        g.drawRoundRect(4, 3, 14, 17, 2, 2);
        g.setColor(new Color(120, 120, 120));
        g.fillRoundRect(8, 1, 6, 4, 2, 2);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.2f));
        g.drawLine(7, 9, 15, 9);
        g.drawLine(7, 12, 15, 12);
        g.drawLine(7, 15, 12, 15);
        g.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon recortarIcon() {
        BufferedImage img = newCanvas();
        Graphics2D g = prepare(img);
        g.setColor(new Color(70, 70, 70));
        g.setStroke(new BasicStroke(1.6f));
        g.drawLine(4, 4, 18, 18);
        g.drawLine(18, 4, 8, 14);
        g.drawLine(8, 14, 4, 18);
        Ellipse2D c1 = new Ellipse2D.Double(2, 2, 5, 5);
        Ellipse2D c2 = new Ellipse2D.Double(2, 15, 5, 5);
        g.setColor(new Color(200, 60, 60));
        g.draw(c1);
        g.draw(c2);
        g.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon compilarIcon() {
        BufferedImage img = newCanvas();
        Graphics2D g = prepare(img);
        g.setColor(new Color(40, 150, 70));
        Path2D play = new Path2D.Double();
        play.moveTo(5, 3);
        play.lineTo(19, 11);
        play.lineTo(5, 19);
        play.closePath();
        g.fill(play);
        g.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon equipeIcon() {
        BufferedImage img = newCanvas();
        Graphics2D g = prepare(img);
        g.setColor(new Color(70, 120, 200));
        g.fill(new Ellipse2D.Double(2, 3, 8, 8));
        g.fillArc(1, 10, 10, 10, 0, 180);
        g.setColor(new Color(220, 140, 40));
        g.fill(new Ellipse2D.Double(11, 3, 8, 8));
        g.fillArc(10, 10, 10, 10, 0, 180);
        g.dispose();
        return new ImageIcon(img);
    }
}
