package com.ups.proyecto_seguros.controller;

import java.time.LocalDate;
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
import com.ups.proyecto_seguros.exception.PolizaNoEncontradaException;
import com.ups.proyecto_seguros.model.Cliente;
import com.ups.proyecto_seguros.model.Poliza;
import com.ups.proyecto_seguros.service.DatosTemporalesService;

@Controller
public class PolizaController {

    private final DatosTemporalesService datosService;

    public PolizaController(DatosTemporalesService datosService) {
        this.datosService = datosService;
    }

    @GetMapping("/polizas")
    public String listarPolizas(Model model) {
        model.addAttribute("polizas", datosService.listarPolizas());
        return "polizas";
    }

    @GetMapping("/polizas/nueva")
    public String mostrarFormulario(Model model) {
        Poliza poliza = new Poliza();
        poliza.setFechaInicio(LocalDate.now());
        poliza.setEstadoPoliza("Activa");
        poliza.setRenovacionAutomatica(true);

        cargarDatosFormulario(model, poliza, new HashMap<>());
        return "poliza-formulario";
    }

    @PostMapping("/polizas/guardar")
    public String guardarPoliza(
            @ModelAttribute Poliza poliza,
            Model model,
            RedirectAttributes redirectAttributes) {

        Map<String, String> errores = validarPoliza(poliza);

        if (!errores.isEmpty()) {
            cargarDatosFormulario(model, poliza, errores);
            model.addAttribute("mensajeError", "Revise los campos marcados antes de guardar la póliza.");
            return "poliza-formulario";
        }

        Cliente clienteSeleccionado = datosService.obtenerClientePorId(poliza.getClienteId());
        poliza.setCliente(clienteSeleccionado);

        datosService.guardarPoliza(poliza);

        redirectAttributes.addFlashAttribute("mensaje", "Póliza registrada correctamente.");
        return "redirect:/polizas";
    }

    @GetMapping("/polizas/editar/{id}")
    public String mostrarFormularioEditar(
            @PathVariable Long id,
            Model model) {

        Poliza poliza = datosService.obtenerPolizaPorId(id);

        if (poliza.getCliente() != null) {
            poliza.setClienteId(poliza.getCliente().getId());
        }

        cargarDatosFormulario(model, poliza, new HashMap<>());
        return "poliza-editar";
    }

    @PostMapping("/polizas/actualizar")
    public String actualizarPoliza(
            @ModelAttribute Poliza polizaActualizada,
            Model model,
            RedirectAttributes redirectAttributes) {

        Poliza polizaExistente = datosService.obtenerPolizaPorId(polizaActualizada.getId());

        Map<String, String> errores = validarPoliza(polizaActualizada);

        if (!errores.isEmpty()) {
            cargarDatosFormulario(model, polizaActualizada, errores);
            model.addAttribute("mensajeError", "Revise los campos marcados antes de actualizar la póliza.");
            return "poliza-editar";
        }

        Cliente clienteSeleccionado = datosService.obtenerClientePorId(polizaActualizada.getClienteId());

        polizaExistente.setNumeroPoliza(polizaActualizada.getNumeroPoliza());
        polizaExistente.setTipoSeguro(polizaActualizada.getTipoSeguro());
        polizaExistente.setMontoAsegurado(polizaActualizada.getMontoAsegurado());
        polizaExistente.setPrimaMensual(polizaActualizada.getPrimaMensual());
        polizaExistente.setFechaInicio(polizaActualizada.getFechaInicio());
        polizaExistente.setEstadoPoliza(polizaActualizada.getEstadoPoliza());
        polizaExistente.setRenovacionAutomatica(polizaActualizada.isRenovacionAutomatica());
        polizaExistente.setDescripcion(polizaActualizada.getDescripcion());
        polizaExistente.setCliente(clienteSeleccionado);

        redirectAttributes.addFlashAttribute("mensaje", "Póliza actualizada correctamente.");
        return "redirect:/polizas";
    }

    @GetMapping("/polizas/eliminar/{id}")
    public String eliminarPoliza(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Poliza poliza = datosService.obtenerPolizaPorId(id);
        datosService.eliminarPoliza(poliza);

        redirectAttributes.addFlashAttribute("mensaje", "Póliza eliminada correctamente.");
        return "redirect:/polizas";
    }

    private void cargarDatosFormulario(Model model, Poliza poliza, Map<String, String> errores) {
        model.addAttribute("poliza", poliza);
        model.addAttribute("clientes", datosService.listarClientes());
        model.addAttribute("errores", errores);
    }

    private Map<String, String> validarPoliza(Poliza poliza) {
        Map<String, String> errores = new HashMap<>();

        if (estaVacio(poliza.getNumeroPoliza())) {
            errores.put("numeroPoliza", "El número de póliza es obligatorio.");
        } else if (poliza.getNumeroPoliza().trim().length() < 5) {
            errores.put("numeroPoliza", "El número de póliza debe tener mínimo 5 caracteres.");
        }

        if (poliza.getClienteId() == null) {
            errores.put("clienteId", "Debe seleccionar un cliente relacionado.");
        } else if (datosService.buscarClientePorId(poliza.getClienteId()) == null) {
            errores.put("clienteId", "El cliente seleccionado no existe.");
        }

        if (estaVacio(poliza.getTipoSeguro())) {
            errores.put("tipoSeguro", "El tipo de seguro es obligatorio.");
        } else if (poliza.getTipoSeguro().trim().length() < 3) {
            errores.put("tipoSeguro", "El tipo de seguro debe tener mínimo 3 caracteres.");
        }

        if (poliza.getMontoAsegurado() == null) {
            errores.put("montoAsegurado", "El monto asegurado es obligatorio.");
        } else if (poliza.getMontoAsegurado() < 0) {
            errores.put("montoAsegurado", "El monto asegurado no puede ser negativo.");
        }

        if (poliza.getPrimaMensual() == null) {
            errores.put("primaMensual", "La prima mensual es obligatoria.");
        } else if (poliza.getPrimaMensual() <= 0) {
            errores.put("primaMensual", "La prima mensual debe ser mayor que cero.");
        }

        if (poliza.getFechaInicio() == null) {
            errores.put("fechaInicio", "La fecha de inicio es obligatoria.");
        }

        if (estaVacio(poliza.getEstadoPoliza())) {
            errores.put("estadoPoliza", "Debe seleccionar el estado de la póliza.");
        }

        if (estaVacio(poliza.getDescripcion())) {
            errores.put("descripcion", "La descripción u observación es obligatoria.");
        } else if (poliza.getDescripcion().trim().length() < 10) {
            errores.put("descripcion", "La descripción debe tener mínimo 10 caracteres.");
        } else if (poliza.getDescripcion().trim().length() > 250) {
            errores.put("descripcion", "La descripción no debe superar los 250 caracteres.");
        }

        if ("Activa".equals(poliza.getEstadoPoliza())
                && (poliza.getMontoAsegurado() == null || poliza.getMontoAsegurado() <= 0)) {
            errores.put("montoAsegurado", "Regla de negocio: si la póliza está activa, el monto asegurado debe ser mayor que cero.");
        }

        if ("Cancelada".equals(poliza.getEstadoPoliza()) && poliza.isRenovacionAutomatica()) {
            errores.put("renovacionAutomatica", "Una póliza cancelada no puede tener renovación automática.");
        }

        return errores;
    }

    private boolean estaVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    @ExceptionHandler(PolizaNoEncontradaException.class)
    public String manejarPolizaNoEncontrada(
            PolizaNoEncontradaException ex,
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        return "redirect:/polizas";
    }

    @ExceptionHandler(ClienteNoEncontradoException.class)
    public String manejarClienteNoEncontrado(
            ClienteNoEncontradoException ex,
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        return "redirect:/polizas";
    }

    @ExceptionHandler(Exception.class)
    public String manejarErrorGeneral(
            Exception ex,
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute(
                "mensajeError",
                "No se pudo completar la operación. Intente nuevamente."
        );

        return "redirect:/polizas";
    }
}