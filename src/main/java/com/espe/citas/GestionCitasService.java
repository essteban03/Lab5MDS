package com.espe.citas;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
public class GestionCitasService {
	private List<Paciente> pacientes = new ArrayList<>();
    private List<String> citasAgendadas = new ArrayList<>(); 

    public void crearPaciente(Paciente paciente) {
        if (paciente == null || paciente.getId().isEmpty()) {
            throw new IllegalArgumentException("Datos inválidos");
        }
        if (buscarPaciente(paciente.getId()).isPresent()) {
            throw new IllegalArgumentException("El paciente ya existe");
        }
        pacientes.add(paciente);
    }

    public Optional<Paciente> buscarPaciente(String id) {
        return pacientes.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    public void actualizarPaciente(String id, String nuevoNombre, String nuevoCorreo) {
        Paciente p = buscarPaciente(id).orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
        p.setNombre(nuevoNombre);
        p.setCorreo(nuevoCorreo);
    }

    public void eliminarPaciente(String id) {
        pacientes.removeIf(p -> p.getId().equals(id));
    }

    public List<Paciente> getPacientes() {
        return new ArrayList<>(pacientes);
    }

    public boolean verificarDisponibilidadMedico(String medico, String fechaHora) {
        String claveCita = medico + "-" + fechaHora;
        return !citasAgendadas.contains(claveCita);
    }

    public void agendarCita(String idPaciente, String medico, String fechaHora) {
        if (!verificarDisponibilidadMedico(medico, fechaHora)) {
            throw new IllegalStateException("El médico no está disponible en ese horario");
        }
        if (buscarPaciente(idPaciente).isEmpty()) {
            throw new IllegalArgumentException("El paciente no está registrado");
        }
        citasAgendadas.add(medico + "-" + fechaHora);
    }
}
