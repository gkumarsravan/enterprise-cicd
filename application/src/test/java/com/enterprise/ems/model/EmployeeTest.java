package com.enterprise.ems.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmployeeTest {

    @Test
    void testEmployeeModelProperties() {
        Employee emp = new Employee(1, "John Doe", "john@example.com", "Middleware", "Architect");
        assertEquals(1, emp.getId());
        assertEquals("John Doe", emp.getFullName());
        assertEquals("john@example.com", emp.getEmail());
        assertEquals("Middleware", emp.getDepartment());
        assertEquals("Architect", emp.getRole());
    }
}
