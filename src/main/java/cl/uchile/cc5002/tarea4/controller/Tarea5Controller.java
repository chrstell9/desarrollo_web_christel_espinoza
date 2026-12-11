// controlador de las tres nuevas funcionalidades.
//  GET  /admin-registros           -> galería (solo cc5002)
//  POST /admin-registros/eliminar  -> marca eliminado = 1 y escribe en LOG
//  GET  /mensajes-log              -> tabla del log (cc5002 y auditor)
//  GET  /estadisticas-registros    -> gráfico (público)

package cl.uchile.cc5002.tarea4.controller;

import cl.uchile.cc5002.tarea4.model.Log;
import cl.uchile.cc5002.tarea4.model.Registro;
import cl.uchile.cc5002.tarea4.repository.LogRepository;
import cl.uchile.cc5002.tarea4.repository.RegistroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Optional;

@Controller
public class Tarea5Controller {

    @Autowired
    private RegistroRepository registroRepository;

    @Autowired
    private LogRepository logRepository;

    // ---------- 1: administrador de registros ----------

    @GetMapping({"/admin-registros", "/admin-registros/"})
    public String adminRegistros(Model model) {
        model.addAttribute("registros", registroRepository.listarVigentes());
        return "admin_registros";
    }

    // @Transactional: el UPDATE y el INSERT se guardan juntos o ninguno
    @PostMapping("/admin-registros/eliminar")
    @Transactional
    public String eliminarRegistro(@RequestParam("id") Integer id,
                                   @RequestParam(name = "motivo", defaultValue = "") String motivo,
                                   RedirectAttributes redirect) {

        // validación en el servidor
        String motivoLimpio = motivo.trim();
        if (motivoLimpio.length() < 5 || motivoLimpio.length() > 200) {
            redirect.addFlashAttribute("error", "El motivo debe tener entre 5 y 200 caracteres.");
            return "redirect:/admin-registros";
        }

        Optional<Registro> registroOpt = registroRepository.findById(id);
        if (registroOpt.isEmpty() || registroOpt.get().getEliminado() == 1) {
            redirect.addFlashAttribute("error", "El registro no existe o ya fue eliminado.");
            return "redirect:/admin-registros";
        }

        // 1) UPDATE registro SET eliminado = 1
        Registro registro = registroOpt.get();
        registro.setEliminado(1);
        registroRepository.save(registro);

        // 2) INSERT INTO log
        Log log = new Log();
        log.setFecha(LocalDateTime.now());
        log.setMensaje("eliminado registro " + id + " por usuario admin, motivo: " + motivoLimpio);
        logRepository.save(log);

        redirect.addFlashAttribute("exito", "Registro " + id + " eliminado correctamente.");
        return "redirect:/admin-registros";
    }

    // ---------- 2: mensajes del log ----------

    @GetMapping({"/mensajes-log", "/mensajes-log/"})
    public String mensajesLog(Model model) {
        model.addAttribute("logs", logRepository.findAllByOrderByFechaDescIdDesc());
        return "mensajes_log";
    }

    // ---------- 3: estadísticas (pública) ----------

    @GetMapping({"/estadisticas-registros", "/estadisticas-registros/"})
    public String estadisticasRegistros(Model model) {
        model.addAttribute("vigentes", registroRepository.countByEliminado(0));
        model.addAttribute("eliminados", registroRepository.countByEliminado(1));
        return "estadisticas_registros";
    }

    // página de ingreso propia, con el estilo del sitio
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}