package com.ups.proyecto_seguros.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ups.proyecto_seguros.exception.ClienteNoEncontradoException;
import com.ups.proyecto_seguros.model.Cliente;
import com.ups.proyecto_seguros.service.DatosTemporalesService;

@Controller
public class ClienteController {

    private final DatosTemporalesService datosService;

    public ClienteController(DatosTemporalesService datosService) {
        this.datosService = datosService;
    }

    @GetMapping("/clientes")
    public String listarClientes(Model model) {
        model.addAttribute("clientes", datosService.listarClientes());
        return "clientes";
    }

    @GetMapping("/clientes/nuevo")
    public String mostrarFormularioCliente(Model model) {
        model.addAttribute("cliente", new Cliente());
        model.addAttribute("errores", new HashMap<>());
        return "cliente-formulario";
    }

    @PostMapping("/clientes/guardar")
    public String guardarCliente(
            @ModelAttribute Cliente cliente,
            Model model,
            RedirectAttributes redirectAttributes) {

        Map<String, String> errores = validarCliente(cliente);

        if (!errores.isEmpty()) {
            model.addAttribute("cliente", cliente);
            model.addAttribute("errores", errores);
            model.addAttribute("mensajeError", "Revise los campos marcados antes de guardar el cliente.");
            return "cliente-formulario";
        }

        datosService.guardarCliente(cliente);

        redirectAttributes.addFlashAttribute("mensaje", "Cliente registrado correctamente.");
        return "redirect:/clientes";
    }

    @GetMapping("/clientes/editar/{id}")
    public String mostrarFormularioEditar(
            @PathVariable Long id,
            Model model) {

        Cliente cliente = datosService.obtenerClientePorId(id);
        model.addAttribute("cliente", cliente);
        model.addAttribute("errores", new HashMap<>());
        return "cliente-editar";
    }

    @PostMapping("/clientes/actualizar")
    public String actualizarCliente(
            @ModelAttribute Cliente cliente,
            Model model,
            RedirectAttributes redirectAttributes) {

        datosService.obtenerClientePorId(cliente.getId());

        Map<String, String> errores = validarCliente(cliente);

        if (!errores.isEmpty()) {
            model.addAttribute("cliente", cliente);
            model.addAttribute("errores", errores);
            model.addAttribute("mensajeError", "Revise los campos marcados antes de actualizar el cliente.");
            return "cliente-editar";
        }

        datosService.actualizarCliente(cliente);

        redirectAttributes.addFlashAttribute("mensaje", "Cliente actualizado correctamente.");
        return "redirect:/clientes";
    }

    @GetMapping("/clientes/eliminar/{id}")
    public String eliminarCliente(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        datosService.obtenerClientePorId(id);

        if (datosService.clienteTienePolizas(id)) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "No se puede eliminar este cliente porque tiene una o más pólizas relacionadas."
            );

            return "redirect:/clientes";
        }

        datosService.eliminarCliente(id);

        redirectAttributes.addFlashAttribute("mensaje", "Cliente eliminado correctamente.");
        return "redirect:/clientes";
    }

    private Map<String, String> validarCliente(Cliente cliente) {
        Map<String, String> errores = new HashMap<>();

        if (estaVacio(cliente.getNombre())) {
            errores.put("nombre", "El nombre completo es obligatorio.");
        } else if (cliente.getNombre().trim().length() < 3) {
            errores.put("nombre", "El nombre debe tener mínimo 3 caracteres.");
        }

        if (estaVacio(cliente.getCedula())) {
            errores.put("cedula", "La cédula es obligatoria.");
        } else if (!cliente.getCedula().trim().matches("\\d{10}")) {
            errores.put("cedula", "La cédula debe tener exactamente 10 dígitos numéricos.");
        }

        if (estaVacio(cliente.getCorreo())) {
            errores.put("correo", "El correo electrónico es obligatorio.");
        } else if (!cliente.getCorreo().trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            errores.put("correo", "Ingrese un correo electrónico válido.");
        }

        if (estaVacio(cliente.getTelefono())) {
            errores.put("telefono", "El teléfono es obligatorio.");
        } else if (!cliente.getTelefono().trim().matches("\\d{7,10}")) {
            errores.put("telefono", "El teléfono debe contener entre 7 y 10 dígitos numéricos.");
        }

        return errores;
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    @ExceptionHandler(ClienteNoEncontradoException.class)
    public String manejarClienteNoEncontrado(
            ClienteNoEncontradoException ex,
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        return "redirect:/clientes";
    }

    @ExceptionHandler(Exception.class)
    public String manejarErrorGeneral(
            Exception ex,
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute(
                "mensajeError",
                "No se pudo completar la operación. Intente nuevamente."
        );

        return "redirect:/clientes";
    }
}