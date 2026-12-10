package org.example;

// An interface extending another interface: ManagerDuties IS-A Reportable, plus one more ability.
// Note: an interface *extends* another interface - it never "implements" one.
public interface ManagerDuties extends Reportable {
    void approveLeave(String employeeName);
}
