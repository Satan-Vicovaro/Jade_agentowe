package pl.gda.pg.eti.kask.sa.migration.behaviours;

import jade.content.lang.sl.SLCodec;
import jade.content.onto.basic.Action;
import jade.core.ContainerID;
import jade.core.Location;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.behaviours.TickerBehaviour;
import jade.domain.JADEAgentManagement.JADEManagementOntology;
import jade.domain.JADEAgentManagement.KillContainer;
import jade.lang.acl.ACLMessage;
import jade.proto.AchieveREInitiator;
import pl.gda.pg.eti.kask.sa.migration.agents.MigratingAgent;

import java.util.List;
import java.util.Random;

public class DeleteContainerBehaviour extends TickerBehaviour {

    public  DeleteContainerBehaviour(MigratingAgent agent, long period) {
        super(agent,period);
    }

    @Override
    public void onTick() {
        try {

            MigratingAgent myAgent = (MigratingAgent) getAgent();
            List<Location> locations = myAgent.getLocations();
            myAgent.canIMove = false;

            KillContainer kill = new KillContainer();
            ContainerID cid = new ContainerID();
            Random rng = new Random();

            int indexToKill = Math.abs(rng.nextInt()) % locations.size();
            String myContainerName = myAgent.getContainerController().getContainerName();
            String containerToKillName = locations.get(indexToKill).getName();
            if(containerToKillName.equals("Main-Container")) {
                System.out.println("I dont want to delete Main-Container quiting");
                myAgent.canIMove = true;
                return;
            }
            if (containerToKillName.equals(myContainerName)) {
                System.out.println("I dont want to delete container user is currently in");
                myAgent.canIMove = true;
                return;
            }

            cid.setName(containerToKillName);
            kill.setContainer(cid);

            // ontologia na zabijanie
            myAgent.getContentManager().registerLanguage(new SLCodec());
            myAgent.getContentManager().registerOntology(JADEManagementOntology.getInstance());

            ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
            request.addReceiver(getAgent().getAMS());
            request.setLanguage(new SLCodec().getName());
            request.setOntology(JADEManagementOntology.getInstance().getName());

            getAgent().getContentManager().fillContent(request, new Action(getAgent().getAMS(), kill));
            getAgent().send(request);

            System.out.println(getAgent().getLocalName() 
                + " requested to kill container: " + containerToKillName);

            myAgent.addBehaviour(new AchieveREInitiator(myAgent, request) {
                @Override
                protected void handleInform(ACLMessage inform) {
                    System.out.println("Container deleted ;3");
                    MigratingAgent myAgent = (MigratingAgent) getAgent();
                    myAgent.canIMove = true;
                }
                @Override
                protected void handleFailure(ACLMessage failure) {
                    System.out.println("Failed to delete lol");
                    MigratingAgent myAgent = (MigratingAgent) getAgent();
                    myAgent.canIMove = true;
                }
            });

        } catch (Exception e) {
//            MigratingAgent myAgent = (MigratingAgent) getAgent();
//            myAgent.canIMove = true;
            throw new RuntimeException(e);
        }
    }
}
