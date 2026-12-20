package org.almuatsam.oop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Modifier;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

class RelationshipsTest {

    @Test
    void personIsAbstract() {
        assertTrue(Modifier.isAbstract(Person.class.getModifiers()));
    }

    @Test
    void employeeExtendsOneClassAndImplementsThreeInterfaces() {
        assertEquals(Person.class, Employee.class.getSuperclass());
        assertEquals(3, Employee.class.getInterfaces().length);
    }

    @Test
    void managerDutiesExtendsReportable() {
        assertTrue(Arrays.asList(ManagerDuties.class.getInterfaces()).contains(Reportable.class));
    }

    @Test
    void managerIsAnEmployeeAndHasManagerDuties() {
        Manager manager = new Manager("m-1", "Aisha", 1200.0);
        assertInstanceOf(Employee.class, manager);
        assertInstanceOf(ManagerDuties.class, manager);
        assertEquals("Manager", manager.getRole());
        assertEquals(1200.0, manager.calculateMonthlyPay());
    }
}
