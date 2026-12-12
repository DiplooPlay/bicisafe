package pe.edu.untels.bicisafe.incidentes.admin.service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.untels.bicisafe.incidentes.admin.domain.CambioParametro;
import pe.edu.untels.bicisafe.incidentes.admin.domain.ParametroComunitario;
import pe.edu.untels.bicisafe.incidentes.admin.dto.ActualizarParametroRequest;
import pe.edu.untels.bicisafe.incidentes.admin.dto.CambioParametroResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.ParametroResponse;
import pe.edu.untels.bicisafe.incidentes.admin.repository.CambioParametroRepository;
import pe.edu.untels.bicisafe.incidentes.admin.repository.ParametroComunitarioRepository;
import pe.edu.untels.bicisafe.compartido.excepcion.EntradaInvalidaExcepcion;
import pe.edu.untels.bicisafe.compartido.excepcion.RecursoNoEncontradoExcepcion;
import pe.edu.untels.bicisafe.usuarios.seguridad.UsuarioAutenticado;

/**
 * ADMIN parameter and audit service (HU-18).
 *
 * <p>Each parameter change is recorded in the audit log so ADMIN can track who
 * changed what and when.
 */
@Service
@Transactional
public class ServicioAdminImpl implements ServicioAdmin {

    private final ParametroComunitarioRepository parametroRepository;
    private final CambioParametroRepository cambioRepository;

    public ServicioAdminImpl(
            ParametroComunitarioRepository parametroRepository,
            CambioParametroRepository cambioRepository) {
        this.parametroRepository = parametroRepository;
        this.cambioRepository = cambioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParametroResponse> listarParametros() {
        return parametroRepository.findAll().stream()
                .sorted(Comparator.comparing(ParametroComunitario::getClave))
                .map(p -> new ParametroResponse(p.getClave(), p.getValor(), p.getDescripcion()))
                .toList();
    }

    @Override
    public ParametroResponse actualizarParametro(
            String clave, ActualizarParametroRequest solicitud, UsuarioAutenticado admin) {
        if (clave == null || clave.isBlank()) {
            throw new EntradaInvalidaExcepcion("La clave del parámetro es obligatoria.");
        }
        ParametroComunitario parametro = parametroRepository.findById(clave)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("clave", "Parámetro no encontrado: " + clave));

        String valorNuevo = solicitud.valor() == null ? "" : solicitud.valor().trim();
        validarValor(clave, valorNuevo);

        CambioParametro cambio = new CambioParametro();
        cambio.setClave(clave);
        cambio.setValorAnterior(parametro.getValor());
        cambio.setValorNuevo(valorNuevo);
        cambio.setUsuarioId(admin == null ? null : admin.id());
        cambio.setUsuarioNombre(admin == null ? "sistema" : admin.correo());
        cambio.setFechaCambio(Instant.now());
        cambioRepository.save(cambio);

        parametro.setValor(valorNuevo);
        ParametroComunitario guardado = parametroRepository.save(parametro);
        return new ParametroResponse(guardado.getClave(), guardado.getValor(), guardado.getDescripcion());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CambioParametroResponse> historialParametros() {
        return cambioRepository.findAllByOrderByFechaCambioDesc().stream()
                .map(c -> new CambioParametroResponse(
                        c.getId(), c.getClave(), c.getValorAnterior(), c.getValorNuevo(),
                        c.getUsuarioNombre(), c.getFechaCambio()))
                .toList();
    }

    private static void validarValor(String clave, String valor) {
        if (valor.isEmpty()) {
            throw new EntradaInvalidaExcepcion("El valor del parámetro no puede estar vacío.");
        }
        try {
            double numero = Double.parseDouble(valor);
            if (numero < 0) {
                throw new EntradaInvalidaExcepcion("El valor del parámetro no puede ser negativo.");
            }
        } catch (NumberFormatException ex) {
            throw new EntradaInvalidaExcepcion("El parámetro '" + clave + "' debe ser numérico.");
        }
    }
}
