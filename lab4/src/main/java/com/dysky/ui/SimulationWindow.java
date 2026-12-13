package com.dysky.ui;

import com.dysky.model.BoundingBox;
import com.dysky.model.FireUnit;
import com.dysky.model.Incident;
import com.dysky.model.UnitCollection;
import com.dysky.model.Vehicle;
import com.dysky.observer.Observer;
import com.dysky.simulation.IncidentGenerator;
import com.dysky.simulation.SKKM;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Okno symulacji. Zdarzenia losują się same co {@link #INTERVAL_MS} ms.
 * Okno jest obserwatorem samochodów (wzorzec Obserwator) – po każdej zmianie stanu odświeża mapę.
 */
public class SimulationWindow extends JFrame implements Observer<Vehicle> {
    private static final long INTERVAL_MS = 2500;
    private static final int MAX_INCIDENTS_ON_MAP = 40;
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final UnitCollection units;
    private final SKKM skkm;
    private final IncidentGenerator generator;
    private final List<Vehicle> vehicles = new ArrayList<>();
    private final List<Incident> incidents = new CopyOnWriteArrayList<>();

    private final MapPanel map;
    private final JTextArea log = new JTextArea();
    private final JLabel status = new JLabel();

    public SimulationWindow(UnitCollection units, SKKM skkm, IncidentGenerator generator, BoundingBox area) {
        super("SKKM Kraków – symulacja");
        this.units = units;
        this.skkm = skkm;
        this.generator = generator;

        for (FireUnit u : units) {
            for (Vehicle v : u.getVehicles()) {
                vehicles.add(v);
                v.addObserver(this);
            }
        }

        map = new MapPanel(units, incidents, area);

        log.setEditable(false);
        log.setLineWrap(false);   // każde zgłoszenie zawsze w jednej linii
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(log);
        logScroll.setBorder(BorderFactory.createTitledBorder("Log zgłoszeń"));

        JSplitPane center = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, map, logScroll);
        center.setResizeWeight(0.55);

        status.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        setLayout(new BorderLayout());
        add(status, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 760);
        setLocationRelativeTo(null);
        refresh();
        startGenerating();
    }

    /** Wątek, który co INTERVAL_MS losuje nowe zdarzenie i zgłasza je do SKKM. */
    private void startGenerating() {
        Thread t = new Thread(() -> {
            try {
                while (true) {
                    SwingUtilities.invokeLater(() -> report(generator.next()));
                    Thread.sleep(INTERVAL_MS);
                }
            } catch (InterruptedException ignored) {
                // koniec programu
            }
        }, "incident-generator");
        t.setDaemon(true);
        t.start();
    }

    private void report(Incident incident) {
        incidents.add(incident);
        if (incidents.size() > MAX_INCIDENTS_ON_MAP) {
            incidents.remove(0);
        }

        skkm.report(incident);

        // Jedna linia: które jednostki (od najbliższej) wysłały ile samochodów i z jakiej odległości (haversine).
        // Jednostka bez wolnych wozów jest pomijana – SKKM dobiera z następnej najbliższej.
        StringBuilder line = new StringBuilder(String.format("#%d %s:", incident.getId(), incident.getType()));
        Iterator<FireUnit> nearest = units.nearestFirst(incident.getLocation());
        boolean any = false;
        while (nearest.hasNext()) {
            FireUnit u = nearest.next();
            long sent = u.getVehicles().stream().filter(v -> v.getIncident() == incident).count();
            if (sent > 0) {
                line.append(any ? ", " : " ")
                    .append(String.format("%s ×%d (%.1f km)", u.getName(), sent,
                            u.getLocation().distanceTo(incident.getLocation())));
                any = true;
            }
        }
        if (!any) {
            line.append(" brak wolnych samochodów");
        }
        if (incident.needsMoreVehicles()) {
            line.append("  [brakuje ").append(incident.getMissingVehicles()).append("]");
        }
        log(line.toString());
        refresh();
    }

    /** Wywoływane z wątku samochodu – przekazujemy odświeżenie do wątku Swinga. */
    @Override
    public void update(Vehicle vehicle) {
        SwingUtilities.invokeLater(this::refresh);
    }

    private void refresh() {
        long free = vehicles.stream().filter(Vehicle::isFree).count();
        status.setText(String.format("Wolne samochody: %d / %d", free, vehicles.size()));
        map.repaint();
    }

    private void log(String line) {
        log.append(LocalTime.now().format(TIME) + " " + line + "\n");
        log.setCaretPosition(log.getDocument().getLength());
    }
}
