package com.epicentroGourmet.services.implementation;
import com.epicentroGourmet.entities.Plato;
import com.epicentroGourmet.entities.UnidadVenta;
import com.epicentroGourmet.entities.Empleado;
import com.epicentroGourmet.repositories.IEmpleadoRepository;
import com.epicentroGourmet.repositories.IPlatoRepository;
import com.epicentroGourmet.repositories.IUnidadVentaRepository;
import com.epicentroGourmet.services.negocio.IPlatoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlatoService implements IPlatoService {

    private final IPlatoRepository platoRepository;
    private final IEmpleadoRepository empleadoRepository;
    private final IUnidadVentaRepository unidadVentaRepository;

    public PlatoService(IPlatoRepository platoRepository, IEmpleadoRepository empleadoRepository, IUnidadVentaRepository unidadVentaRepository) {
        this.platoRepository = platoRepository;
        this.empleadoRepository = empleadoRepository;
        this.unidadVentaRepository = unidadVentaRepository;
    }

    @Override
    public List<Plato> obtenerPorUnidadVenta(UnidadVenta unidadVenta) {

        if (unidadVenta == null) {
            return List.of();
        }
        return platoRepository.findByUnidadVenta(unidadVenta);
    }

    @Override
    @Transactional
    public void crear(Plato plato, String usernameResponsable) {
        Empleado responsable = empleadoRepository.findByUsuarioUsername(usernameResponsable)
                .orElseThrow(() -> new IllegalStateException(
                        "No existe un empleado asociado al usuario " + usernameResponsable));

        UnidadVenta unidadVenta = responsable.getUnidadVentaACargo();
        if (unidadVenta == null) {
            throw new IllegalStateException(
                    "El responsable no tiene una unidad de venta asignada.");
        }

        Plato platoGuardado = platoRepository.save(plato);
        unidadVenta.getMenu().add(platoGuardado);
    }

    @Override
    @Transactional
    public void modificar(Long id, Plato datos, String usernameResponsable) {
        UnidadVenta unidadVenta = obtenerUnidadVentaResponsable(usernameResponsable);
        Plato plato = obtenerPlatoDeUnidad(id, unidadVenta);

        plato.setNombre(datos.getNombre());
        plato.setPrecioVenta(datos.getPrecioVenta());
        plato.setPrecioCosto(datos.getPrecioCosto());
        platoRepository.save(plato);
    }

    @Override
    @Transactional
    public void eliminar(Long id, String usernameResponsable) {
        UnidadVenta unidadVenta = obtenerUnidadVentaResponsable(usernameResponsable);
        Plato plato = obtenerPlatoDeUnidad(id, unidadVenta);

        unidadVenta.getMenu().removeIf(platoMenu ->
                platoMenu.getIdPlato().equals(plato.getIdPlato()));
        platoRepository.delete(plato);
    }

    private UnidadVenta obtenerUnidadVentaResponsable(String usernameResponsable) {
        Empleado responsable = empleadoRepository.findByUsuarioUsername(usernameResponsable)
                .orElseThrow(() -> new IllegalStateException(
                        "No existe un empleado asociado al usuario " + usernameResponsable));

        if (responsable.getUnidadVentaACargo() == null) {
            throw new IllegalStateException(
                    "El responsable no tiene una unidad de venta asignada.");
        }
        return responsable.getUnidadVentaACargo();
    }

    private Plato obtenerPlatoDeUnidad(Long id, UnidadVenta unidadVenta) {
        Plato plato = platoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un plato con el ID " + id + "."));

        boolean perteneceAUnidad = unidadVenta.getMenu().stream()
                .anyMatch(platoMenu -> platoMenu.getIdPlato().equals(plato.getIdPlato()));
        if (!perteneceAUnidad) {
            throw new IllegalArgumentException(
                    "El plato no pertenece a la unidad de venta del responsable.");
        }
        return plato;
    }

    @Override
    public double calcularMargenPromedioMenu(List<Plato> platos){
        if(platos == null || platos.isEmpty()){
            return 0.0;
        }

        // Filtramos platos con precio > 0 para evitar divisiones por cero
        return platos.stream()
                .filter(p-> p.getPrecioVenta() > 0)
                .mapToDouble(p -> ((p.getPrecioVenta() - p.getPrecioCosto())/ p.getPrecioVenta())* 100.0)
                .average()
                .orElse(0.0);
    }

    @Override
    public List<Plato> obtenerPlatosCriticos(List<Plato> platos, double umbralPorcentual){
        if(platos == null || platos.isEmpty()){
            return List.of();
        }

        return platos.stream()
                .filter(p-> p.getPrecioVenta() > 0)
                .filter(p ->{
                    double margen = ((p.getPrecioVenta() - p.getPrecioCosto()) / p.getPrecioVenta()) * 100.0;
                    return margen < umbralPorcentual;
                })
                .toList();
    }

    @Override
    @Transactional
    public Plato crearDesdeApi(Plato plato, Long idUnidadVenta){
        if(plato.getNombre() == null || plato.getNombre().isBlank()){
            throw new IllegalArgumentException("El nombre del plato es obligatorio.");
        }
        if(plato.getPrecioVenta() <= 0 || plato.getPrecioCosto() < 0){
            throw new IllegalArgumentException("Los precios deben ser valores positivos.");

        }

        Plato platoGuardado = platoRepository.save(plato);

        if(idUnidadVenta != null){
            UnidadVenta unidad = unidadVentaRepository.findById(idUnidadVenta)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe una unidad de venta con ID " + idUnidadVenta));
                    unidad.getMenu().add(platoGuardado);
        }
        return platoGuardado;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Plato> buscarConFiltros(String nombre, Double precioMin, Double precioMax){

        if(precioMin != null && precioMax != null && precioMin > precioMax){
            throw new IllegalArgumentException("El precio mínimo no puede ser mayor que el precio máximo.");
        }

        String[] palabras = (nombre != null && !nombre.isBlank())
                ? nombre.trim().toLowerCase().split("\\s+")
                : new String[0];

        return platoRepository.findAll().stream()
                .filter(p-> {
                    if(palabras.length == 0) return true;
                    if(p.getNombre() == null) return false;
                    String nombrePlato = p.getNombre().toLowerCase();
                    for(String palabra : palabras){
                        if(!nombrePlato.contains(palabra)){
                            return false;
                        }
                    }
                    return true;
                })
                .filter(p-> precioMin == null || p.getPrecioVenta() >= precioMin)
                .filter(p-> precioMax == null || p.getPrecioVenta() <= precioMax)
                .toList();
    }




}
