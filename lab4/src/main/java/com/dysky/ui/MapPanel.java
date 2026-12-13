package com.dysky.ui;

import com.dysky.model.BoundingBox;
import com.dysky.model.Coordinates;
import com.dysky.model.FireUnit;
import com.dysky.model.Incident;
import com.dysky.model.UnitCollection;
import com.dysky.model.Vehicle;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.List;

/** Prosta "mapa": jednostki, zdarzenia i linie od jednostek do zdarzeń, które obsługują. */
public class MapPanel extends JPanel {
    private static final int MARGIN = 30;
    private static final int LABEL_SPACE = 130;

    private final UnitCollection units;
    private final List<Incident> incidents;
    private final BoundingBox area;

    // granice widoku (obszar zdarzeń + wszystkie jednostki)
    private double minLat, maxLat, minLon, maxLon;

    public MapPanel(UnitCollection units, List<Incident> incidents, BoundingBox area) {
        this.units = units;
        this.incidents = incidents;
        this.area = area;
        computeBounds();
        setPreferredSize(new Dimension(700, 550));
        setBackground(new Color(245, 245, 240));
    }

    private void computeBounds() {
        minLat = area.getMinLat();
        maxLat = area.getMaxLat();
        minLon = area.getMinLon();
        maxLon = area.getMaxLon();
        for (FireUnit u : units) {
            minLat = Math.min(minLat, u.getLocation().lat());
            maxLat = Math.max(maxLat, u.getLocation().lat());
            minLon = Math.min(minLon, u.getLocation().lon());
            maxLon = Math.max(maxLon, u.getLocation().lon());
        }
    }

    // --- rzutowanie współrzędnych na piksele (długość skalowana przez cos szerokości) ---

    private double kx() {
        return Math.cos(Math.toRadians((minLat + maxLat) / 2));
    }

    private double scale() {
        double w = (maxLon - minLon) * kx();
        double h = maxLat - minLat;
        // z prawej zostawiamy więcej miejsca na nazwy jednostek
        return Math.min((getWidth() - MARGIN - LABEL_SPACE) / w, (getHeight() - 2.0 * MARGIN) / h);
    }

    private Point toPoint(Coordinates c) {
        double s = scale();
        int x = (int) (MARGIN + (c.lon() - minLon) * kx() * s);
        int y = (int) (MARGIN + (maxLat - c.lat()) * s);
        return new Point(x, y);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // obszar losowania zdarzeń
        Point a = toPoint(new Coordinates(area.getMaxLat(), area.getMinLon()));
        Point b = toPoint(new Coordinates(area.getMinLat(), area.getMaxLon()));
        g.setColor(new Color(220, 225, 235));
        g.fillRect(a.x, a.y, b.x - a.x, b.y - a.y);
        g.setColor(new Color(160, 170, 190));
        g.drawRect(a.x, a.y, b.x - a.x, b.y - a.y);

        // linie: jednostka -> zdarzenie, do którego jadą jej samochody
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6f, 4f}, 0f));
        g.setColor(new Color(200, 60, 40, 150));
        for (FireUnit u : units) {
            Point up = toPoint(u.getLocation());
            for (Vehicle v : u.getVehicles()) {
                Incident inc = v.getIncident();
                if (inc != null) {
                    Point ip = toPoint(inc.getLocation());
                    g.drawLine(up.x, up.y, ip.x, ip.y);
                }
            }
        }
        g.setStroke(new BasicStroke(1f));

        // zdarzenia
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        for (Incident inc : incidents) {
            Point p = toPoint(inc.getLocation());
            boolean active = isActive(inc);
            Color c = switch (inc.getType()) {
                case PZ -> new Color(220, 40, 30);
                case MZ -> new Color(30, 110, 220);
                case AF -> new Color(130, 130, 130);
            };
            int r = active ? 7 : 4;
            g.setColor(active ? c : new Color(c.getRed(), c.getGreen(), c.getBlue(), 90));
            g.fillOval(p.x - r, p.y - r, 2 * r, 2 * r);
            if (active) {
                g.setColor(Color.DARK_GRAY);
                g.drawString("#" + inc.getId() + " " + inc.getType(), p.x + 9, p.y + 4);
            }
        }

        // jednostki: kwadrat + nazwa + liczba wolnych samochodów
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        for (FireUnit u : units) {
            Point p = toPoint(u.getLocation());
            long free = u.getVehicles().stream().filter(Vehicle::isFree).count();
            g.setColor(free == 0 ? new Color(200, 60, 40) : free < FireUnit.VEHICLES_PER_UNIT ? new Color(230, 150, 20) : new Color(40, 150, 60));
            g.fillRect(p.x - 6, p.y - 6, 12, 12);
            g.setColor(Color.BLACK);
            g.drawRect(p.x - 6, p.y - 6, 12, 12);
            g.drawString(u.getName() + " (" + free + "/" + FireUnit.VEHICLES_PER_UNIT + ")", p.x + 9, p.y - 6);
        }

        // legenda
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        g.setColor(Color.DARK_GRAY);
        g.drawString("Czerwone = PZ, niebieskie = MZ, szare = AF.  Jednostka: wolne/wszystkie.", 8, getHeight() - 8);
    }

    /** Zdarzenie jest aktywne, dopóki jakikolwiek samochód jest do niego przypisany. */
    private boolean isActive(Incident inc) {
        for (FireUnit u : units) {
            for (Vehicle v : u.getVehicles()) {
                if (v.getIncident() == inc) {
                    return true;
                }
            }
        }
        return false;
    }
}
