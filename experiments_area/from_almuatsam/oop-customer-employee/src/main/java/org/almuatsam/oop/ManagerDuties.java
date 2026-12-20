package org.almuatsam.oop;

/** An interface can extend another interface: ManagerDuties includes writeReport() from Reportable. */
public interface ManagerDuties extends Reportable {
    void approveLeave(String employeeName);
}
