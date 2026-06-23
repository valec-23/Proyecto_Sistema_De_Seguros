package com.ups.proyecto_seguros.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ups.proyecto_seguros.exception.ClienteNoEncontradoException;
import com.ups.proyecto_seguros.exception.PolizaNoEncontradaException;
import com.ups.proyecto_seguros.model.Cliente;
import com.ups.proyecto_seguros.model.Poliza;

@Service
public class DatosTemporalesService {

    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Poliza> polizas = new ArrayList<>();

    private long siguienteIdCliente = 1;
    private long siguienteIdPoliza = 1;

    public DatosTemporalesService() {

        Cliente cliente1 = new Cliente(
                siguienteIdCliente++,
                "Juan Pérez",
                "0102030405",
                "juan.perez@correo.com",
                "0991112222"
        );

        Cliente cliente2 = new Cliente(
                siguienteIdCliente++,
                "María González",
                "0103040506",
                "maria.gonzalez@correo.com",
                "0983334444"
        );

        Cliente cliente3 = new Cliente(
                siguienteIdCliente++,
                "Carlos Rodríguez",
                "0104050607",
                "carlos.rodriguez@correo.com",
                "0975556666"
        );

        clientes.add(cliente1);
        clientes.add(cliente2);
        clientes.add(cliente3);

        polizas.add(new Poliza(
                siguienteIdPoliza++,
                "POL-001",
                "Vehicular",
                15000.00,
                450.00,
                LocalDate.of(2026, 1, 15),
                "Activa",
                true,
                "Póliza vehicular con cobertura de accidentes, daños materiales y asistencia en carretera.",
                cliente1
        ));

        polizas.add(new Poliza(
                siguienteIdPoliza++,
                "POL-002",
                "Vida",
                25000.00,
                800.00,
                LocalDate.of(2026, 2, 20),
                "Pendiente",
                false,
                "Póliza de vida pendiente de aprobación final por revisión de documentos del cliente.",
                cliente2
        ));

        polizas.add(new Poliza(
                siguienteIdPoliza++,
                "POL-003",
                "Hogar",
                18000.00,
                320.50,
                LocalDate.of(2026, 3, 10),
                "Activa",
                true,
                "Seguro de hogar con protección contra robo, incendio y daños por eventos naturales.",
                cliente3
        ));
    }

    public List<Cliente> listarClientes() {
        return clientes;
    }

    public List<Poliza> listarPolizas() {
        return polizas;
    }

    public Cliente buscarClientePorId(Long id) {
        if (id == null) {
            return null;
        }

        for (Cliente cliente : clientes) {
            if (cliente.getId().equals(id)) {
                return cliente;
            }
        }

        return null;
    }

    public Cliente obtenerClientePorId(Long id) {
        Cliente cliente = buscarClientePorId(id);

        if (cliente == null) {
            throw new ClienteNoEncontradoException(
                    "No se encontró el cliente con ID: " + id
            );
        }

        return cliente;
    }

    public Poliza buscarPolizaPorId(Long id) {
        if (id == null) {
            return null;
        }

        for (Poliza poliza : polizas) {
            if (poliza.getId().equals(id)) {
                return poliza;
            }
        }

        return null;
    }

    public Poliza obtenerPolizaPorId(Long id) {
        Poliza poliza = buscarPolizaPorId(id);

        if (poliza == null) {
            throw new PolizaNoEncontradaException(
                    "No se encontró la póliza con ID: " + id
            );
        }

        return poliza;
    }

    public void guardarCliente(Cliente cliente) {
        cliente.setId(siguienteIdCliente++);
        clientes.add(cliente);
    }

    public void actualizarCliente(Cliente clienteActualizado) {
        Cliente clienteExistente = obtenerClientePorId(clienteActualizado.getId());

        clienteExistente.setNombre(clienteActualizado.getNombre());
        clienteExistente.setCedula(clienteActualizado.getCedula());
        clienteExistente.setCorreo(clienteActualizado.getCorreo());
        clienteExistente.setTelefono(clienteActualizado.getTelefono());
    }

    public boolean clienteTienePolizas(Long idCliente) {
        if (idCliente == null) {
            return false;
        }

        for (Poliza poliza : polizas) {
            if (poliza.getCliente() != null && poliza.getCliente().getId().equals(idCliente)) {
                return true;
            }
        }

        return false;
    }

    public void eliminarCliente(Long id) {
        Cliente cliente = obtenerClientePorId(id);
        clientes.remove(cliente);
    }

    public void guardarPoliza(Poliza poliza) {
        poliza.setId(siguienteIdPoliza++);
        polizas.add(poliza);
    }

    public void eliminarPoliza(Poliza poliza) {
        polizas.remove(poliza);
    }
}