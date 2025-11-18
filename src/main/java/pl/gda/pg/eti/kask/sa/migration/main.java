package pl.gda.pg.eti.kask.sa.migration;

import jade.core.Runtime;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;

import pl.gda.pg.eti.kask.sa.migration.agents.MigratingAgent;

public class main {
    public static void main(String[] args) {
        try {
            // Get the JADE runtime
            Runtime runtime = Runtime.instance();

            // Create a profile for the agent container
            Profile profile = new ProfileImpl();
            profile.setParameter(Profile.MAIN_HOST, "localhost");
            profile.setParameter(Profile.MAIN_PORT, "1099"); // Default port for the JADE platform
            profile.setParameter(Profile.GUI, "true");

            // Create the main container (the platform)
            AgentContainer container = runtime.createMainContainer(profile);

            // --- First Secondary Container ---
            // Set up profile for the first secondary container
            Profile container1Profile = new ProfileImpl();
            container1Profile.setParameter(Profile.MAIN_HOST, "localhost");
            container1Profile.setParameter(Profile.MAIN_PORT, "1099");
            container1Profile.setParameter(Profile.CONTAINER_NAME, "container1");

            // --- Second Secondary Container ---
            // Set up profile for the second secondary container
            Profile container2Profile = new ProfileImpl();
            container2Profile.setParameter(Profile.MAIN_HOST, "localhost");
            container2Profile.setParameter(Profile.MAIN_PORT, "1099");
            container2Profile.setParameter(Profile.CONTAINER_NAME, "container2");

            // --- Third Secondary Container ---
            // Set up profile for the first secondary container
            Profile container3Profile = new ProfileImpl();
            container3Profile.setParameter(Profile.MAIN_HOST, "localhost");
            container3Profile.setParameter(Profile.MAIN_PORT, "1099");
            container3Profile.setParameter(Profile.CONTAINER_NAME, "container3");

            // Create the second secondary container
//            AgentContainer container3 = runtime.createAgentContainer(container3Profile);

            // Create the second secondary container
//            AgentContainer container2 = runtime.createAgentContainer(container2Profile);

            // Create the first secondary container
//            AgentContainer container1 = runtime.createAgentContainer(container1Profile);

            // Create and start your agent in the container
            AgentController agentController = container.createNewAgent("myAgent", MigratingAgent.class.getName(), new Object[]{});
            agentController.start();

            System.out.println("Agent " + agentController.getName() + " has been started.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
