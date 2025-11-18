package pl.gda.pg.eti.kask.sa.migration.agents;

import jade.content.ContentManager;
import jade.content.lang.sl.SLCodec;
import jade.core.Agent;
import jade.core.Location;
import jade.core.behaviours.SequentialBehaviour;
import jade.domain.JADEAgentManagement.JADEManagementOntology;
import jade.domain.mobility.MobilityOntology;

import java.util.*;

import lombok.Getter;
import lombok.Setter;
import pl.gda.pg.eti.kask.sa.migration.behaviours.*;

import javax.swing.*;


/**
 *
 * @author psysiu and Kołak
 */
// goated linijka: mvn -f pom.xml clean install -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true -Dmaven.wagon.http.ssl.ignore.validity.dates=true
public class MigratingAgent extends Agent {

    @Setter
    @Getter
    private List<Location> locations;
    @Setter
    @Getter
    private long jumpTime = 500; // millis

    private long deleteContainerTime = 3200; // millis

    private long createContainerTime = 3000; // millis

    @Setter
    @Getter
    private int currentContainerIndex = 0;

    public volatile boolean canIMove = true;
    public volatile Location destination;
    public volatile String conversationId = UUID.randomUUID().toString();

    public MigratingAgent() {
    }

    @Override
    protected void setup() {
        super.setup();
        ContentManager cm = getContentManager();
        cm.registerLanguage(new SLCodec());
        cm.registerOntology(MobilityOntology.getInstance());

        // ontology for managing containers
        getContentManager().registerOntology(JADEManagementOntology.getInstance());

        SequentialBehaviour seq = new SequentialBehaviour();
        seq.addSubBehaviour(new RequestContainersListBehaviour(this));
        seq.addSubBehaviour(new ReceiveContainersListBehaviour(this,conversationId));
        seq.addSubBehaviour(new MigratingBehaviour(this));
        addBehaviour(seq);

        this.addBehaviour(new CreateContainerBehaviour(this, createContainerTime,"Cool-container "));
        this.addBehaviour(new DeleteContainerBehaviour(this, deleteContainerTime));
        this.addBehaviour(new RefreshMigratingBehaviour(this, jumpTime));
    }

    @Override
    protected void afterMove() {
        try {
            System.out.println("Im in new place! " + getContainerController().getContainerName());
//            JOptionPane.showMessageDialog(null, "Im in new place  " + this.here().getName());
            super.afterMove();
            ContentManager cm = getContentManager();
            cm.registerLanguage(new SLCodec());
            cm.registerOntology(MobilityOntology.getInstance());

            // ontology for managing containers
            getContentManager().registerOntology(JADEManagementOntology.getInstance());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void beforeMove() {
        try {
            System.out.println("Im leaving! " + getContainerController().getContainerName() +  " -> " + destination.getName());
            super.beforeMove();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
