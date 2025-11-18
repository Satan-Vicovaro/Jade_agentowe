package pl.gda.pg.eti.kask.sa.migration.behaviours;

import jade.core.Location;
import jade.core.behaviours.Behaviour;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import java.util.List;

import jade.core.behaviours.TickerBehaviour;
import pl.gda.pg.eti.kask.sa.migration.agents.MigratingAgent;

import java.util.Random;

/**
 *
 * @author psysiu
 */
public class MigratingBehaviour extends Behaviour {
    boolean done = false;
    public MigratingBehaviour(MigratingAgent agent) {
        super(agent);
    }

    @Override
    public void action() {
        MigratingAgent myAgent = (MigratingAgent) getAgent();

        try {
        List<Location> locations = myAgent.getLocations();
        locations.sort((loc1,loc2) -> loc1.getName().compareTo(loc2.getName()));
            if (!myAgent.canIMove) {
//                System.out.println("Cant move, skipping this tick");
                return;
            }
            System.out.println("Locations: " + locations);
            int nextLocation  = (myAgent.getCurrentContainerIndex()) % locations.size();

            myAgent.setCurrentContainerIndex(nextLocation + 1);

            Location location = locations.get(nextLocation);
            myAgent.destination = location;
            myAgent.doMove(location);
            done = true;
        } catch (Exception e) {
            System.out.println("-----I FAILED");
            done = true;
        }
    }

    @Override
    public boolean done() {
        return done;
    }

}
