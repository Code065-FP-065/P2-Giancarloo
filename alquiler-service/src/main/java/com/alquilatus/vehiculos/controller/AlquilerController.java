package com.alquilatus.vehiculos.controller;

import com.alquilatus.vehiculos.model.Alquiler;
import com.alquilatus.vehiculos.model.EstadoAlquiler;
import com.alquilatus.vehiculos.model.EstadoVehiculo;
import com.alquilatus.vehiculos.model.Vehiculo;
import com.alquilatus.vehiculos.repository.AlquilerRepository;
import com.alquilatus.vehiculos.repository.ClienteRepository;
import com.alquilatus.vehiculos.repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.math.BigDecimal;

@Controller
@RequestMapping("/alquileres")
public class AlquilerController {
    @Autowired private AlquilerRepository alquilerRepo;
    @Autowired
    private ClienteRepository clienteRepo;
    @Autowired private VehiculoRepository vehiculoRepo;

    @GetMapping
    public String listarAlquileres(Model model) {
        // Recuperamos todos los alquileres (N:M en acción)
        model.addAttribute("alquileres", alquilerRepo.findAll());
        return "lista-alquileres";
    }

    @GetMapping("/nuevo")
    public String nuevoAlquiler(Model model) {
        model.addAttribute("alquiler", new Alquiler());

        model.addAttribute("clientes", clienteRepo.findAll());
        model.addAttribute("vehiculos", vehiculoRepo.findAll());
        return "form-alquiler";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Alquiler alquiler, Model model) {
        Vehiculo v = vehiculoRepo.findById(alquiler.getVehiculo().getIdVehiculo()).orElse(null);

        if (v == null || v.getEstado() != EstadoVehiculo.DISPONIBLE) {
            model.addAttribute("error", "El vehículo no está disponible.");
            model.addAttribute("clientes", clienteRepo.findAll());
            model.addAttribute("vehiculos", vehiculoRepo.findAll());
            return "form-alquiler";
        }

        if (alquiler.getFechaInicio() != null && alquiler.getFechaFin() != null) {
            long dias = java.time.temporal.ChronoUnit.DAYS.between(
                    alquiler.getFechaInicio(),
                    alquiler.getFechaFin()
            );

            if (dias <= 0) {
                model.addAttribute("error", "La fecha de fin debe ser posterior a la de inicio.");
                model.addAttribute("clientes", clienteRepo.findAll());
                model.addAttribute("vehiculos", vehiculoRepo.findAll());
                return "form-alquiler";
            }

            alquiler.setDias((int) dias);
            alquiler.setTotal(v.getPrecioDia().multiply(new BigDecimal(dias)));
        }

        java.time.LocalDate hoy = java.time.LocalDate.now();
        if (hoy.isBefore(alquiler.getFechaInicio())) {
            alquiler.setEstado(EstadoAlquiler.PENDIENTE);
        } else if (hoy.isAfter(alquiler.getFechaFin())) {
            alquiler.setEstado(EstadoAlquiler.FINALIZADO);
        } else {
            alquiler.setEstado(EstadoAlquiler.EN_CURSO);
        }

        alquilerRepo.save(alquiler);
        return "redirect:/alquileres";
    }
    @GetMapping("/eliminar/{id}")
    public String eliminarAlquiler(@PathVariable Long id) {
        alquilerRepo.deleteById(id);
        return "redirect:/alquileres";
    }
}
