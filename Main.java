import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
 class pet{

        public String name;

   /*void Pet(String name){
        this.name=name;
    }*/


    public void setName(String name) {
        this.name = name;
        System.out.println("His name is" +" "+ this.name);
    }
}
public class Main {
    public static void main(String[] args) {


        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        System.out.println("Hello and welcome!");

        //for (int i = 1; i <= 5; i++) {
            //TIP Press <shortcut actionId="Debug"/> to start debugging your code. We have set one <icon src="AllIcons.Debugger.Db_set_breakpoint"/> breakpoint
            // for you, but you can always add more by pressing <shortcut actionId="ToggleLineBreakpoint"/>.
           // System.out.println("i = " + i);
            Scanner input = new Scanner(System.in);
           // System.out.println("enter a number: ");

            System.out.println("enter a name: ");
            String name = input.next();
           // int num =input.nextInt();
            System.out.println("the name is: " + name);
            pet pet1,pet2,pet3;
            pet1=new pet();
            pet2=new pet();
            pet3=new pet();
            pet1.setName("rex");
            pet2.setName("bear");
            pet3.setName("max");
        }
    }
