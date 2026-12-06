package com.epicentroGourmet.controllers.api;

import com.epicentroGourmet.dto.PlatoDTO;
import com.epicentroGourmet.dto.PlatoRequestDTO;
import com.epicentroGourmet.entities.Plato;
import com.epicentroGourmet.services.negocio.IPlatoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platos")
@Tag(name = "Platos", description = "Endpoints REST para la gestión y consulta de platos del menú")
public class PlatoRestController {
    private final IPlatoService platoService;

    public PlatoRestController(IPlatoService platoService){
        this.platoService = platoService;
    }


    @Operation(
            summary = "Crear un nuevo plato",
            description = "Registra un nuevo plato en el sistema y opcionalmente lo vincula al menú de una Unidad de Venta."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Plato creado exitosamente"),
            @ApiResponse(responseCode =  "400", description =  "Datos inválidos o unidad de venta inexistente")
    })
    @PostMapping
    public ResponseEntity<?> crearPlato(@Valid @RequestBody PlatoRequestDTO request){
        try{
            Plato nuevoPlato = new Plato(
                    request.getNombre(),
                    request.getPrecioVenta(),
                    request.getPrecioCosto()
            );

            Plato guardado = platoService.crearDesdeApi(nuevoPlato, request.getIdUnidadVenta());

            PlatoDTO respuesta = new PlatoDTO(
                    guardado.getIdPlato(),
                    guardado.getNombre(),
                    guardado.getPrecioVenta(),
                    guardado.getPrecioCosto(),
                    0L
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
        }catch(IllegalArgumentException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(
            summary = "Filtrar platos",
            description = "Devuelve los platos registrados filtrando opcionalmente por nombre parcial, precio mínimo y precio máximo."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado de platos obtenido correctamente"),
            @ApiResponse(responseCode = "400", description = "Rango de precios inválido (precioMin mayor que precioMax)")
    })
    @GetMapping
    public ResponseEntity<?> filtrarPlatos(
            @Parameter(description = "Texto contenido en el nombre del plato ( ej: hamburguesa)", example = "hamburguesa")
            @RequestParam(required = false) String nombre,

            @Parameter(description = "Precio de venta mínimo", example = "2000")
            @RequestParam(required = false) Double precioMin,

            @Parameter(description = "Precio de venta máximo", example = "15000")
            @RequestParam(required = false) Double precioMax
    ){
        try{
            List<PlatoDTO> resultado = platoService.buscarConFiltros(nombre,precioMin,precioMax)
                    .stream()
                    .map(p-> new PlatoDTO(
                            p.getIdPlato(),
                            p.getNombre(),
                            p.getPrecioVenta(),
                            p.getPrecioCosto(),
                            0L
                    ))
                    .toList();
            return ResponseEntity.ok(resultado);

        }catch(IllegalArgumentException e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }


}
