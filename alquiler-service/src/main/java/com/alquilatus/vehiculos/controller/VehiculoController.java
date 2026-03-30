package com.alquilatus.vehiculos.controller;

import com.alquilatus.vehiculos.model.Vehiculo;
import com.alquilatus.vehiculos.repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class VehiculoController {
    @Autowired
    private VehiculoRepository vehiculoRepository;

    @GetMapping("/vehiculos")
    public String listarVehiculos(Model model) {

        var listaDeVehiculos = vehiculoRepository.findAll();

        model.addAttribute("vehiculos", listaDeVehiculos);

        return "lista-vehiculos";
    }

    @GetMapping("/vehiculos/nuevo")
    public String mostrarFormularioRegistro(Model model) {

        model.addAttribute("vehiculo", new Vehiculo());
        return "form-vehiculo";
    }

    @PostMapping("/vehiculos/guardar")
    public String guardarVehiculo(@ModelAttribute("vehiculo") Vehiculo vehiculo) {

        vehiculoRepository.save(vehiculo);

        return "redirect:/vehiculos";
    }

    @GetMapping("/vehiculos/eliminar/{id}")
    public String eliminarVehiculo(@PathVariable("id") Long id) {

        vehiculoRepository.deleteById(id);

        return "redirect:/vehiculos";
    }
}
