package tvExample;

public class TVOnCommand implements Command{

    private Television tv = null;

    public TVOnCommand(Television tv){

        this.tv = tv;
    }

    @Override
    public void execute(){

        tv.turnOn();
    }
}
