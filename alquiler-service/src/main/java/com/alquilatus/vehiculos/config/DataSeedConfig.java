package com.alquilatus.vehiculos.config;

import com.alquilatus.vehiculos.model.*;
import com.alquilatus.vehiculos.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataSeedConfig {
    @Bean
    CommandLineRunner initDatabase(VehiculoRepository vehiculoRepo,
                                   ClienteRepository clienteRepo) {
        return args -> {
            if (vehiculoRepo.count() == 0) {
                System.out.println("Cargando datos iniciales...");


                Vehiculo v1 = new Vehiculo();
                v1.setMatricula("1234-ABC");
                v1.setMarca("Toyota");
                v1.setModelo("Yaris");
                v1.setPrecioDia(new BigDecimal("45.50"));
                v1.setEstado(EstadoVehiculo.DISPONIBLE);
                vehiculoRepo.save(v1);


                Cliente c1 = new Cliente();
                c1.setNombre("Tony");
                c1.setDni("99887766Z");
                c1.setApellidos("Mendoza");
                clienteRepo.save(c1);

                System.out.println("Datos cargados con éxito.");
            } else {
                System.out.println("La base de datos ya tiene datos, saltando carga.");
            }
        };
    }
}
