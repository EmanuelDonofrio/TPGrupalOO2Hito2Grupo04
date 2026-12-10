package com.epicentroGourmet.controllers.api;

import com.epicentroGourmet.dto.RegistroUnidadVentaDTO;
import com.epicentroGourmet.dto.ReporteUnidadVentaDTO;
import com.epicentroGourmet.services.IUnidadVentaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/unidades-venta")
public class UnidadVentaRestController {

    private final IUnidadVentaService unidadVentaService;

    public UnidadVentaRestController(IUnidadVentaService unidadVentaService){
        this.unidadVentaService = unidadVentaService;
    }

    //POST -- Crear nueva unidad de venta
    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody RegistroUnidadVentaDTO dto) {

        try {
            unidadVentaService.registrarUnidadConResponsable(dto);
            // Codigo 201 --> creado con exito
            return ResponseEntity.status(HttpStatus.CREATED).body("La unidad de venta fue creada con éxito.");
        }catch(IllegalArgumentException | IllegalStateException e){
            // Codigo 400 --> algo fallo de parte del cliente (datos inválidos o repetidos)
            return ResponseEntity.badRequest().body(e.getMessage());
        }catch(Exception e){
            // COdigo 500 --> error del servidor (algo inesperado)
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    //GET -- Ver unidad de venta
    @GetMapping
    public ResponseEntity<List<ReporteUnidadVentaDTO>> buscar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) Double minimoSuperficie){

        List<ReporteUnidadVentaDTO> unidades = unidadVentaService.buscarConFiltros(nombre, tipo, minimoSuperficie);
        return ResponseEntity.ok(unidades);
    }

    //DELETE -- Eliminar unidad de venta
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(Long idUnidadVenta){
        try{
            unidadVentaService.eliminarUnidad(idUnidadVenta);
            return ResponseEntity.noContent().build();
        }catch(IllegalArgumentException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

}
