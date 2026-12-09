package com.example.spa_AdminPanel.controller;

import com.example.spa_AdminPanel.service.CitaService;
import com.example.spa_AdminPanel.service.UsuarioService;
import com.example.spa_AdminPanel.model.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private CitaService citaService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.obtenerUsuarios());
        return "admin/historial-usuario";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("usuarios", usuarioService.obtenerUsuarios());
        Usuario usuario = usuarioService.obtenerUsuarioPorId(id);
        model.addAttribute("usuario", usuario);
        model.addAttribute("citas", citaService.obtenerCitasDeUsuario(id));
        return "admin/historial-usuario";
    }
}
