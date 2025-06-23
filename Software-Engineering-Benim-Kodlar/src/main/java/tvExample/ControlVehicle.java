package tvExample;

public class ControlVehicle{

    private Command[] pushButton = new Command[3];

    public ControlVehicle(){

        Television tv = new Television();

        pushButton[0] = new TVOnCommand(tv);
        pushButton[1] = new ChangeTVChannelCommand(tv);
        pushButton[2] = new TVOffCommand(tv);

    }

    public void press(int button){


        switch(button){

            case 0:
                pushButton[0].execute();
                break;

            case 1:
                pushButton[1].execute();
                break;

            case 2:
                pushButton[2].execute();
                break;

            default:
                System.out.println("Invalid button");
        }

    }
}
