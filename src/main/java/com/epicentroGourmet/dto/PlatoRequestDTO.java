package com.epicentroGourmet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlatoRequestDTO {

    @Schema(description = "Nombre del plato", example = "Hamburguesa Completa")
    @NotBlank(message = "El nombre del plato es obligatorio")
    private String nombre;

    @Schema(description = "Precio de venta al público", example = "9500.0")
    @Positive(message = "El precio de venta debe ser mayor a 0 ")
    private double precioVenta;

    @Schema(description = "Costo de elaboración del plato", example ="3800.0")
    @PositiveOrZero(message =  "El precio de costo no puede ser negativo")
    private double precioCosto;

    @Schema(description = "ID opcional de la Unidad de Venta a cuyo menú se agregará el plato", example ="1")
    private Long idUnidadVenta;
}
