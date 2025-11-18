package pl.gda.pg.eti.kask.sa.migration.behaviours;

import jade.core.Agent;
import jade.core.behaviours.SequentialBehaviour;
import jade.core.behaviours.TickerBehaviour;
import pl.gda.pg.eti.kask.sa.migration.agents.MigratingAgent;

public class RefreshMigratingBehaviour extends TickerBehaviour {


    public RefreshMigratingBehaviour(Agent a, long period) {
        super(a, period);
    }

    @Override
    protected void onTick() {
        MigratingAgent myAgent = (MigratingAgent) getAgent();
        SequentialBehaviour seq = new SequentialBehaviour();
        seq.addSubBehaviour(new RequestContainersListBehaviour(myAgent));
        seq.addSubBehaviour(new ReceiveContainersListBehaviour(myAgent,myAgent.conversationId));
        seq.addSubBehaviour(new MigratingBehaviour(myAgent));
        myAgent.addBehaviour(seq);
    }
}
