package com.epicentroGourmet.controllers.api;

import com.epicentroGourmet.dto.EmpleadoDTOForm;
import com.epicentroGourmet.entities.Cajero;
import com.epicentroGourmet.entities.Cocinero;
import com.epicentroGourmet.entities.Empleado;
import com.epicentroGourmet.services.implementation.EmpleadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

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
}
