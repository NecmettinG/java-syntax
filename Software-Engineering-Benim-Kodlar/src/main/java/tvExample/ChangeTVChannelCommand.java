package tvExample;

public class ChangeTVChannelCommand implements Command{

    private Television tv = null;

    public ChangeTVChannelCommand(Television tv){

        this.tv = tv;
    }

    @Override
    public void execute(){

        tv.changeChannel();
    }
}
