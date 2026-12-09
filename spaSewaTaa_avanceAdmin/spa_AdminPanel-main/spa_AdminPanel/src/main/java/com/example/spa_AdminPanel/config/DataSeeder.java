package com.example.spa_AdminPanel.config;

import com.example.spa_AdminPanel.model.Cita;
import com.example.spa_AdminPanel.model.EstadoCita;
import com.example.spa_AdminPanel.model.Sala;
import com.example.spa_AdminPanel.model.Servicio;
import com.example.spa_AdminPanel.model.Sucursal;
import com.example.spa_AdminPanel.model.Terapeuta;
import com.example.spa_AdminPanel.model.Usuario;
import com.example.spa_AdminPanel.repository.CitaRepository;
import com.example.spa_AdminPanel.repository.SalaRepository;
import com.example.spa_AdminPanel.repository.ServicioRepository;
import com.example.spa_AdminPanel.repository.SucursalRepository;
import com.example.spa_AdminPanel.repository.TerapeutaRepository;
import com.example.spa_AdminPanel.repository.UsuarioRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Profile("demo")
public class DataSeeder implements ApplicationRunner {

    private static final String ADMIN_EMAIL = "admin@spasowataa.com";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String DEMO_PASSWORD = "prueba123";

    private static final List<ServicioDemo> SERVICIOS_DEMO = List.of(
            new ServicioDemo("Masaje relajante", 60, "Masaje corporal para liberar tensión", "Masajes", 850.0),
            new ServicioDemo("Masaje con piedras calientes", 90, "Masaje relajante con piedras calientes", "Masajes", 1200.0),
            new ServicioDemo("Facial hidratante", 60, "Limpieza e hidratación facial", "Faciales", 700.0),
            new ServicioDemo("Aromaterapia", 45, "Tratamiento de relajación con aceites esenciales", "Bienestar", 600.0)
    );

    private static final List<UsuarioDemo> USUARIOS_DEMO = List.of(
            new UsuarioDemo("Mariana López", "mariana.lopez@demo.com"),
            new UsuarioDemo("Carlos Ruiz", "carlos.ruiz@demo.com"),
            new UsuarioDemo("Valeria Gómez", "valeria.gomez@demo.com"),
            new UsuarioDemo("Diego Hernández", "diego.hernandez@demo.com")
    );

    private static final List<TerapeutaDemo> TERAPEUTAS_DEMO = List.of(
            new TerapeutaDemo("Ana Torres", "ana.torres@demo.com",
                    List.of("Masaje relajante", "Masaje con piedras calientes")),
            new TerapeutaDemo("Luis Mendoza", "luis.mendoza@demo.com",
                    List.of("Facial hidratante", "Aromaterapia")),
            new TerapeutaDemo("Sofía Ramírez", "sofia.ramirez@demo.com",
                    List.of("Masaje relajante", "Facial hidratante"))
    );

    private static final List<CitaDemo> CITAS_DEMO = List.of(
            new CitaDemo("mariana.lopez@demo.com", "ana.torres@demo.com", "Masaje relajante", 0, 10, 0, 1),
            new CitaDemo("carlos.ruiz@demo.com", "luis.mendoza@demo.com", "Facial hidratante", 1, 11, 0, 2),
            new CitaDemo("valeria.gomez@demo.com", "sofia.ramirez@demo.com", "Masaje relajante", 2, 12, 0, 3),
            new CitaDemo("diego.hernandez@demo.com", "ana.torres@demo.com",
                    "Masaje con piedras calientes", 3, 9, 0, 1)
    );

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ServicioRepository servicioRepository;
    private final SucursalRepository sucursalRepository;
    private final SalaRepository salaRepository;
    private final TerapeutaRepository terapeutaRepository;
    private final CitaRepository citaRepository;

    public DataSeeder(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                      ServicioRepository servicioRepository, SucursalRepository sucursalRepository,
                      SalaRepository salaRepository, TerapeutaRepository terapeutaRepository,
                      CitaRepository citaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.servicioRepository = servicioRepository;
        this.sucursalRepository = sucursalRepository;
        this.salaRepository = salaRepository;
        this.terapeutaRepository = terapeutaRepository;
        this.citaRepository = citaRepository;
    }

    @Override
    @Transactional
    public void run(@NonNull ApplicationArguments args) {
        obtenerOCrearUsuario("Administrador de pruebas", ADMIN_EMAIL, ADMIN_PASSWORD);

        Map<String, Servicio> servicios = SERVICIOS_DEMO.stream()
                .map(this::obtenerOCrearServicio)
                .collect(Collectors.toMap(servicio -> normalizar(servicio.getNombre()), servicio -> servicio));

        Sucursal sucursal = obtenerOCrearSucursal();
        List<Sala> salas = List.of(
                obtenerOCrearSala(sucursal, 1),
                obtenerOCrearSala(sucursal, 2),
                obtenerOCrearSala(sucursal, 3)
        );

        Map<String, Usuario> usuarios = USUARIOS_DEMO.stream()
                .map(demo -> obtenerOCrearUsuario(demo.nombre(), demo.email(), DEMO_PASSWORD))
                .collect(Collectors.toMap(Usuario::getEmail, usuario -> usuario));
        Map<String, Terapeuta> terapeutas = TERAPEUTAS_DEMO.stream()
                .map(demo -> obtenerOCrearTerapeuta(demo, sucursal, servicios))
                .collect(Collectors.toMap(terapeuta -> terapeuta.getUsuario().getEmail(), terapeuta -> terapeuta));

        Set<Long> usuariosConCitas = citaRepository.findAll().stream()
                .map(Cita::getUsuario)
                .map(Usuario::getIdUsuario)
                .collect(Collectors.toSet());
        LocalDate proximoLunes = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        for (CitaDemo demo : CITAS_DEMO) {
            Usuario usuario = usuarios.get(demo.usuarioEmail());
            if (usuariosConCitas.contains(usuario.getIdUsuario())) {
                continue;
            }

            Servicio servicio = servicios.get(normalizar(demo.servicioNombre()));
            LocalDateTime inicio = proximoLunes.plusDays(demo.diaOffset())
                    .atTime(demo.hora(), demo.minuto());
            Cita cita = new Cita();
            cita.setUsuario(usuario);
            cita.setServicio(servicio);
            cita.setTerapeuta(terapeutas.get(demo.terapeutaEmail()));
            cita.setSala(salas.get(demo.numeroSala() - 1));
            cita.setFecha_hora_inicio(inicio);
            cita.setFecha_hora_fin(inicio.plusMinutes(servicio.getDuracion()));
            cita.setEstado(EstadoCita.CONFIRMADA);
            cita.setFecha_creada(LocalDateTime.now());
            cita.setPrecio_total(servicio.getPrecio());
            citaRepository.save(cita);
            usuariosConCitas.add(usuario.getIdUsuario());
        }
    }

    private Servicio obtenerOCrearServicio(ServicioDemo demo) {
        return servicioRepository.findAll().stream()
                .filter(servicio -> servicio.getNombre().equalsIgnoreCase(demo.nombre()))
                .findFirst()
                .orElseGet(() -> servicioRepository.save(Servicio.builder()
                        .nombre(demo.nombre())
                        .duracion(demo.duracion())
                        .descripcion(demo.descripcion())
                        .categoria(demo.categoria())
                        .precio(demo.precio())
                        .build()));
    }

    private Sucursal obtenerOCrearSucursal() {
        return sucursalRepository.findAll().stream()
                .filter(sucursal -> "Sucursal de pruebas".equalsIgnoreCase(sucursal.getNombre()))
                .findFirst()
                .orElseGet(() -> sucursalRepository.save(Sucursal.builder()
                        .nombre("Sucursal de pruebas")
                        .direccion("Av. Siempre Viva 123")
                        .colonia("Centro")
                        .codigo_postal("06000")
                        .telefono("5550000000")
                        .hora_apertura("09:00")
                        .hora_cierre("20:00")
                        .build()));
    }

    private Sala obtenerOCrearSala(Sucursal sucursal, int numero) {
        String numeroSala = "DEMO-" + numero;
        return salaRepository.findAll().stream()
                .filter(sala -> numeroSala.equals(sala.getNumero_sala())
                        && sala.getSucursal().getId_sucursal().equals(sucursal.getId_sucursal()))
                .findFirst()
                .orElseGet(() -> salaRepository.save(Sala.builder()
                        .sucursal(sucursal)
                        .numero_sala(numeroSala)
                        .activa(true)
                        .build()));
    }

    private Terapeuta obtenerOCrearTerapeuta(TerapeutaDemo demo, Sucursal sucursal,
                                              Map<String, Servicio> servicios) {
        Usuario usuario = obtenerOCrearUsuario(demo.nombre(), demo.email(), DEMO_PASSWORD);
        return terapeutaRepository.findById(usuario.getIdUsuario())
                .orElseGet(() -> terapeutaRepository.save(Terapeuta.builder()
                        .usuario(usuario)
                        .sucursal(sucursal)
                        .fecha_contratacion(LocalDate.now().minusYears(2))
                        .servicios(demo.servicios().stream()
                                .map(nombre -> servicios.get(normalizar(nombre)))
                                .toList())
                        .build()));
    }

    private Usuario obtenerOCrearUsuario(String nombre, String email, String password) {
        return usuarioRepository.findUsuarioByEmail(email)
                .orElseGet(() -> usuarioRepository.save(Usuario.builder()
                        .nombre(nombre)
                        .email(email)
                        .contrasenia(passwordEncoder.encode(password))
                        .fechaRegistro(new Date())
                        .build()));
    }

    private String normalizar(String value) {
        return value.toLowerCase(Locale.ROOT);
    }

    private record ServicioDemo(String nombre, int duracion, String descripcion, String categoria, double precio) {}

    private record UsuarioDemo(String nombre, String email) {}

    private record TerapeutaDemo(String nombre, String email, List<String> servicios) {}

    private record CitaDemo(String usuarioEmail, String terapeutaEmail, String servicioNombre,
                            int diaOffset, int hora, int minuto, int numeroSala) {}
}
