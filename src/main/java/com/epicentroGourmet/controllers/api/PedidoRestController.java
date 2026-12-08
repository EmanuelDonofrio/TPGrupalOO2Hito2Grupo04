
package com.epicentroGourmet.controllers.api;

import java.util.Map;
import java.util.List;
import java.time.LocalDate;

import com.epicentroGourmet.dto.PedidoApiRequestDTO;
import com.epicentroGourmet.dto.PedidoApiResponseDTO;
import com.epicentroGourmet.entities.Pedido;
import com.epicentroGourmet.services.implementation.PedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/pedidos")
@PreAuthorize("hasRole('EMPLEADO')")
@Tag(name = "Pedidos", description = "API REST para gestionar pedidos")
public class PedidoRestController {

    private final PedidoService pedidoService;

    public PedidoRestController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /// ENDPOINT POST
    
    @Operation(
        summary = "Crear pedido",
        description = "Permite a un cajero crear un pedido con la caja abierta"
    )
    @ApiResponse(
        responseCode = "201",
        description = "Pedido creado correctamente"
    )
    @ApiResponse(
        responseCode = "400",
        description = "Datos del pedido inválidos"
    )
    @PostMapping
    public ResponseEntity<?> crearPedido(
            @Valid @RequestBody PedidoApiRequestDTO request,
            Authentication authentication) {

        try {

            Pedido pedido = pedidoService.crearPedido(
                    authentication.getName(),
                    request.getIdsPlatos(),
                    request.getCantidades(),
                    request.getObservaciones()
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(PedidoApiResponseDTO.desdeEntidad(pedido));

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    
    ///ENDPOINT GET

    @Operation(
        summary = "Consultar pedidos",
        description = "Busca pedidos por unidad de venta y rango de fechas"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Pedidos encontrados correctamente"
    )
    @ApiResponse(
        responseCode = "400",
        description = "Filtros inválidos"
    )
    @GetMapping
    public ResponseEntity<?> consultarPedidos(

            @Parameter(description = "ID de unidad de venta")
            @RequestParam Long idUnidadVenta,

            @Parameter(description = "Fecha inicial")
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesde,

            @Parameter(description = "Fecha final")
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHasta,

            Authentication authentication) {

        try {
            List<PedidoApiResponseDTO> pedidos =
                    pedidoService.buscarPedidosApi(
                        authentication.getName(),
                        idUnidadVenta,
                        fechaDesde,
                        fechaHasta
                    );

            return ResponseEntity.ok(pedidos);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

}
