package com.espe.citas;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;
public class GestionCitasServiceTest {
	private GestionCitasService servicio;

    @BeforeEach
    void setUp() {
        servicio = new GestionCitasService();
    }

    @Test
    void testCrearPacienteExitoso() {
        Paciente p = new Paciente("171", "Juan", "j@m.com", "099");
        servicio.crearPaciente(p);
        assertTrue(servicio.buscarPaciente("171").isPresent());
    }

    @Test
    void testCrearPacienteDuplicado() {
        servicio.crearPaciente(new Paciente("171", "Juan", "j@m.com", "099"));
        assertThrows(IllegalArgumentException.class, () -> {
            servicio.crearPaciente(new Paciente("171", "Pedro", "p@m.com", "098"));
        });
    }

    @Test
    void testAgendarCitaSinPaciente() {
        assertThrows(IllegalArgumentException.class, () -> {
            servicio.agendarCita("999", "Medico", "2025-10-10");
        });
    }
}
