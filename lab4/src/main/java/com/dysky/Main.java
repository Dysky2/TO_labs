package com.dysky;

import com.dysky.model.BoundingBox;
import com.dysky.model.Coordinates;
import com.dysky.model.FireUnit;
import com.dysky.model.UnitCollection;
import com.dysky.model.Vehicle;
import com.dysky.observer.ConsoleLogger;
import com.dysky.simulation.IncidentGenerator;
import com.dysky.simulation.SKKM;
import com.dysky.strategy.NearestUnitStrategy;
import com.dysky.strategy.RandomTime;
import com.dysky.strategy.TimeStrategy;

public class Main {
    private static final int INCIDENTS = 25;          // ile zdarzeń wylosować
    private static final long INTERVAL_MS = 2500;     // odstęp między zgłoszeniami

    public static void main(String[] args) throws InterruptedException {
        TimeStrategy travelTime = new RandomTime(0, 3);   // dojazd / powrót: 0-3 s
        TimeStrategy workTime = new RandomTime(5, 25);    // działania: 5-25 s

        // Współrzędne jednostek pobrane z internetu (WGS-84)
        UnitCollection units = new UnitCollection();
        units.add(new FireUnit("JRG-1", new Coordinates(50.05996105846273, 19.943257961615355), travelTime, workTime));
        units.add(new FireUnit("JRG-2", new Coordinates(50.03339478958418, 19.935830197850606), travelTime, workTime));
        units.add(new FireUnit("JRG-3", new Coordinates(50.07569946813906, 19.887332670308673), travelTime, workTime));
        units.add(new FireUnit("JRG-4", new Coordinates(50.03772899856938, 20.005734416458434), travelTime, workTime));
        units.add(new FireUnit("JRG-5", new Coordinates(50.09169885240225, 19.919986506555894), travelTime, workTime));
        units.add(new FireUnit("JRG-6", new Coordinates(50.01588485702555, 20.015635171386453), travelTime, workTime));
        units.add(new FireUnit("JRG-7", new Coordinates(50.094104508951375, 19.97741995575402), travelTime, workTime));
        units.add(new FireUnit("JRG SA PSP", new Coordinates(50.077323051414574, 20.03302023222496), travelTime, workTime));
        units.add(new FireUnit("JRG Skawina", new Coordinates(49.968359487891284, 19.799507846837415), travelTime, workTime));
        units.add(new FireUnit("LSP Balice", new Coordinates(50.07352261716724, 19.801051918701052), travelTime, workTime));

        // Obserwator podpięty do wszystkich samochodów
        ConsoleLogger logger = new ConsoleLogger();
        for (FireUnit unit : units) {
            for (Vehicle v : unit.getVehicles()) {
                v.addObserver(logger);
            }
        }

        // Obszar Krakowa
        BoundingBox krakow = new BoundingBox(
                new Coordinates(50.154564013341734, 19.688292482742394),
                new Coordinates(49.95855025648944, 20.02470275868903));

        IncidentGenerator generator = new IncidentGenerator(krakow);
        SKKM skkm = new SKKM(units, new NearestUnitStrategy());

        for (int i = 0; i < INCIDENTS; i++) {
            skkm.report(generator.next());
            Thread.sleep(INTERVAL_MS);
        }
    }
}
