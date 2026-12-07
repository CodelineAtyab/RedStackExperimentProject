
package org.example;
//inherits the customer information from person class and implements notifiable to receives message
public class employee extends person implements payable, notifiable, reportable {

    public employee(String id, String name) {
        // super >> it calls the constructor of the parent class Person and passes the values to it.
        super(id, name);
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    @Override
    public double calculateMonthlyPay() {
        return 650.0;
    }

    @Override
    public void notify(String message) {
        System.out.println("[to " + getName() + "] " + message);
    }

    @Override
    public String writeReport() {
        return "Work report by " + getName();
    }
}
