package id.ac.unsil.smartkebun.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Milik 120. */
@Controller
public class DashboardController {

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("pesan", "SmartKebun - skeleton siap dikembangkan");
        return "dashboard";
    }
}
