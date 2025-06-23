package tvExample;

import java.util.Scanner;

public class TestTelevision{

    public static void main(String[] args){

        ControlVehicle remoteControl = new ControlVehicle();
        Scanner input = new Scanner(System.in);
        System.out.println("0: Open the tv, 1: Change channel, 2: Close the tv.");
        System.out.println("Tv is closed currently. press 0 to open.");

        int choice = 2;

        while(choice == 2){

            choice = input.nextInt();

            if (choice == 1){

                choice = 2;
                continue;
            }

            if(choice == 0){

                break;
            }
        }


        while(true){

            if(choice == 0 || choice == 1){

                remoteControl.press(choice);
                choice = input.nextInt();

            }

            if(choice == 2){
                remoteControl.press(choice);
                break;
            }
        }
    }
}
