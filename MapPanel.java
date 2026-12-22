import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

// View only: the zones, the miles on each edge, and the drivers below their zone.
public class MapPanel extends JPanel {
    private static final int ZONE_RADIUS = 25;
    private static final int MARGIN = 60;
    private static final int LABEL_DISTANCE = 50;  // pixels from the start zone's center
    private static final int ROW_HEIGHT = 15;

    private static final Color AVAILABLE = new Color(0, 140, 0);
    private static final Color UNAVAILABLE = Color.GRAY;

    private final RideShare rideShare;

    public MapPanel(RideShare rideShare) {
        this.rideShare = rideShare;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.GRAY));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graph graph = rideShare.getGraph();
        List<String> zones = new ArrayList<String>(graph.getZones());
        int n = zones.size();
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        int radius = Math.min(getWidth(), getHeight()) / 2 - ZONE_RADIUS - MARGIN;

        // zone positions on the big circle
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n - Math.PI / 2;
            xs[i] = centerX + (int) (radius * Math.cos(angle));
            ys[i] = centerY + (int) (radius * Math.sin(angle));
        }

        FontMetrics metrics = g.getFontMetrics();

        // edges first, so the zone circles are drawn on top of the lines
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (graph.hasEdge(zones.get(i), zones.get(j))) {
                    g.setColor(Color.GRAY);
                    g.drawLine(xs[i], ys[i], xs[j], ys[j]);

                    String label = String.valueOf(graph.getDistance(zones.get(i), zones.get(j)));
                    double length = Math.hypot(xs[j] - xs[i], ys[j] - ys[i]);
                    int labelX = xs[i] + (int) ((xs[j] - xs[i]) / length * LABEL_DISTANCE);
                    int labelY = ys[i] + (int) ((ys[j] - ys[i]) / length * LABEL_DISTANCE);
                    int width = metrics.stringWidth(label);
                    int height = metrics.getHeight();
                    g.setColor(getBackground());
                    g.fillRect(labelX - width / 2 - 2, labelY - height / 2, width + 4, height);
                    g.setColor(Color.BLACK);
                    g.drawString(label, labelX - width / 2, labelY + metrics.getAscent() / 2);
                }
            }
        }

        List<Driver> drivers = rideShare.allDrivers();

        for (int i = 0; i < n; i++) {
            String zone = zones.get(i);

            g.setColor(Color.ORANGE);
            g.fillOval(xs[i] - ZONE_RADIUS, ys[i] - ZONE_RADIUS, 2 * ZONE_RADIUS, 2 * ZONE_RADIUS);

            g.setColor(Color.BLACK);
            int textX = xs[i] - metrics.stringWidth(zone) / 2;
            int textY = ys[i] + metrics.getAscent() / 2;
            g.drawString(zone, textX, textY);

            // drivers stacked downward from the circle
            int k = 0;
            for (Driver driver : drivers) {
                if (driver.getZone().equals(zone)) {
                    g.setColor(driver.isAvailable() ? AVAILABLE : UNAVAILABLE);
                    drawCentered(g, driver.getName(), xs[i], ys[i] + ZONE_RADIUS + ROW_HEIGHT * (k + 1));
                    k++;
                }
            }
        }
    }

    private static void drawCentered(Graphics g, String text, int x, int y) {
        g.drawString(text, x - g.getFontMetrics().stringWidth(text) / 2, y);
    }
}
