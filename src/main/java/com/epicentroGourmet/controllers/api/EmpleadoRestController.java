package com.epicentroGourmet.controllers.api;

import com.epicentroGourmet.dto.EmpleadoDTOForm;
import com.epicentroGourmet.entities.Cajero;
import com.epicentroGourmet.entities.Cocinero;
import com.epicentroGourmet.entities.Empleado;
import com.epicentroGourmet.services.implementation.EmpleadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/empleados")
@Tag(name="Empleados", description = "Endpoint rest para gestionar empleados dentro de una UV")
public class EmpleadoRestController {

    private final EmpleadoService empleadoService;

    public EmpleadoRestController(EmpleadoService empleadoService){
        this.empleadoService = empleadoService;
    }

    @Operation(
            summary = "Crear un nuevo empleado en la unidad de venta",
            description = "Crea un usuario y lo asocia al empleado. El tipo debe ser COCINERO o CAJERO; "
                    + "las credenciales se generan y envían por correo."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Empleado creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
            @ApiResponse(responseCode = "403", description = "Se requiere el rol RESPONSABLE")
    })
    @PostMapping
    @PreAuthorize("hasRole('RESPONSABLE')")
    public ResponseEntity<?> crearEmpleado(
            @Valid @RequestBody EmpleadoDTOForm request,
            Authentication authentication) {

        try {
            Empleado empleado = empleadoService.crear(request, authentication.getName());
            Map<String, Object> respuesta = new LinkedHashMap<>();
            respuesta.put("idEmpleado", empleado.getIdEmpleado());
            respuesta.put("username", empleado.getUsuario().getUsername());
            respuesta.put("nombre", empleado.getNombre());
            respuesta.put("apellido", empleado.getApellido());

            if (empleado instanceof Cocinero cocinero) {
                respuesta.put("tipo", "COCINERO");
                respuesta.put("especialidad", cocinero.getEspecialidad());
            } else if (empleado instanceof Cajero cajero) {
                respuesta.put("tipo", "CAJERO");
                respuesta.put("turno", cajero.getTurno());
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
        }
    }

    @Operation(
            summary = "Filtrar empleados por antigüedad, especialidad y edad",
            description = "Todos los filtros son opcionales y se combinan con AND. "
                    + "Antigüedad y edad se comparan por igualdad en años cumplidos."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Empleados obtenidos correctamente"),
            @ApiResponse(responseCode = "400", description = "Parámetro de filtro inválido")
    })
    @GetMapping
    @PreAuthorize("hasRole('RESPONSABLE')")
    public ResponseEntity<?> filtrarEmpleados(
            @Parameter(description = "Antigüedad del empleado", example = "3")
            @RequestParam(required = false) Integer antiguedad,
            @Parameter(description = "Especialidad del empleado", example = "COCINERO")
            @RequestParam(required = false) String especialidad,
            @Parameter(description = "Edad del empleado", example = "30")
            @RequestParam(required = false) Integer edad,
            Authentication authentication
    ) {
        try {
            Empleado responsable = empleadoService.obtenerEmpleado(authentication.getName());
            List<Map<String, Object>> respuesta = empleadoService.filtrarEmpleados(
                            responsable.getUnidadVentaACargo(), antiguedad, especialidad, edad)
                    .stream()
                    .map(this::convertirEmpleadoARespuesta)
                    .toList();
            return ResponseEntity.ok(respuesta);
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
        }
    }

    @Operation(summary = "Obtener todos los empleados activos de la unidad de venta")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Empleados obtenidos correctamente"),
            @ApiResponse(responseCode = "403", description = "Se requiere el rol RESPONSABLE")
    })
    @GetMapping("/todos")
    @PreAuthorize("hasRole('RESPONSABLE')")
    public ResponseEntity<List<Map<String, Object>>> obtenerTodosLosEmpleados(
            Authentication authentication) {
        Empleado responsable = empleadoService.obtenerEmpleado(authentication.getName());
        List<Map<String, Object>> respuesta = empleadoService.obtenerPorUnidadVenta(
                        responsable.getUnidadVentaACargo(), true)
                .stream()
                .map(this::convertirEmpleadoARespuesta)
                .toList();
        return ResponseEntity.ok(respuesta);
    }


    private Map<String, Object> convertirEmpleadoARespuesta(Empleado empleado) {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("idEmpleado", empleado.getIdEmpleado());
        datos.put("username", empleado.getUsuario().getUsername());
        datos.put("nombre", empleado.getNombre());
        datos.put("apellido", empleado.getApellido());
        datos.put("dni", empleado.getDni());
        datos.put("fechaNacimiento", empleado.getFechaNacimiento());
        datos.put("edad", empleado.getFechaNacimiento() == null ? null
                : Period.between(empleado.getFechaNacimiento(), LocalDate.now()).getYears());
        datos.put("fechaIngreso", empleado.getFechaIngreso());
        datos.put("antiguedad", empleado.calcularAntiguedad());

        if (empleado instanceof Cocinero cocinero) {
            datos.put("tipo", "COCINERO");
            datos.put("especialidad", cocinero.getEspecialidad());
        } else if (empleado instanceof Cajero cajero) {
            datos.put("tipo", "CAJERO");
            datos.put("turno", cajero.getTurno());
        }
        return datos;
    }
}
