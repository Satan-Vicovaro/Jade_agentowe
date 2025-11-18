package pl.gda.pg.eti.kask.sa.migration.behaviours;

import jade.content.lang.sl.SLCodec;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.domain.JADEAgentManagement.JADEManagementOntology;
import jade.lang.acl.ACLMessage;
import pl.gda.pg.eti.kask.sa.migration.agents.MigratingAgent;

public class CreateContainerBehaviour extends TickerBehaviour {

    private final String containerName;
    private int containerIdNumber = 1;
    private final int maxContainers = 10;

    public  CreateContainerBehaviour(MigratingAgent agent, long period, String containerName) {
        super(agent,period);
        this.containerName = containerName;
    }

    @Override
    public void onTick() {
        try {
            MigratingAgent myAgent = (MigratingAgent) getAgent();
            if(myAgent.getLocations().size() > maxContainers) {
                System.out.println("To many containers at once, skipping");
                return;
            }

            ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
            request.addReceiver(getAgent().getAMS());
            request.setLanguage(new SLCodec().getName());
            request.setOntology(JADEManagementOntology.getInstance().getName());

            jade.core.Runtime rt = jade.core.Runtime.instance();
            Profile profile = new ProfileImpl();
            profile.setParameter(Profile.MAIN_HOST, "localhost");
            profile.setParameter(Profile.MAIN_PORT, "1099");
            profile.setParameter(Profile.CONTAINER_NAME, containerName + " " + containerIdNumber);
            rt.createAgentContainer(profile);
            containerIdNumber ++;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
