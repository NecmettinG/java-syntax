package tvExample;

public class TVOffCommand implements Command{

    private Television tv = null;

    public TVOffCommand(Television tv){

        this.tv = tv;
    }

    @Override
    public void execute(){

        tv.turnOff();
    }
}
