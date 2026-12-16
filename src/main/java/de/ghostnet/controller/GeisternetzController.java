package de.ghostnet.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import de.ghostnet.service.GeisternetzService;

@Controller
public class GeisternetzController {

    private final GeisternetzService service;

    public GeisternetzController(GeisternetzService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String start() {
        return "index";
    }

    // MUST 1: Netz melden
    @GetMapping("/melden")
    public String meldenFormular() {
        return "melden";
    }

    @PostMapping("/melden")
    public String melden(@RequestParam(required = false) Double breitengrad,
                         @RequestParam(required = false) Double laengengrad,
                         @RequestParam(required = false) Integer groesse,
                         @RequestParam(required = false) String name,
                         @RequestParam(required = false) String telefonnummer,
                         Model model, RedirectAttributes redirect) {
        try {
            service.melden(breitengrad, laengengrad, groesse, name, telefonnummer);
            redirect.addFlashAttribute("meldung", "Danke! Das Netz wurde gemeldet.");
            return "redirect:/netze";
        } catch (IllegalArgumentException e) {
            model.addAttribute("fehler", e.getMessage());
            return "melden";
        }
    }

    // MUST 3: noch nicht geborgene Netze
    @GetMapping("/netze")
    public String netze(Model model) {
        model.addAttribute("netze", service.nochNichtGeborgen());
        return "netze";
    }

    // MUST 2: für Bergung eintragen
    @PostMapping("/netze/{id}/bergen")
    public String bergen(@PathVariable Long id,
                         @RequestParam(required = false) String name,
                         @RequestParam(required = false) String telefonnummer,
                         RedirectAttributes redirect) {
        try {
            service.bergungUebernehmen(id, name, telefonnummer);
            redirect.addFlashAttribute("meldung", "Du bist für die Bergung von Netz Nr. " + id + " eingetragen.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("fehler", e.getMessage());
        }
        return "redirect:/netze";
    }

    // MUST 4: als geborgen melden
    @PostMapping("/netze/{id}/geborgen")
    public String geborgen(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.alsGeborgenMelden(id);
            redirect.addFlashAttribute("meldung", "Netz Nr. " + id + " ist geborgen. Danke!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("fehler", e.getMessage());
        }
        return "redirect:/netze";
    }

    // COULD: Weltkarte
    @GetMapping("/karte")
    public String karte() {
        return "karte";
    }

    // liefert die Netze als JSON für die Karte
    @GetMapping("/api/netze")
    @ResponseBody
    public List<NetzPunkt> netzPunkte() {
        return service.nochNichtGeborgen().stream()
                .map(netz -> new NetzPunkt(netz.getId(), netz.getBreitengrad(), netz.getLaengengrad(),
                        netz.getGroesse(), netz.getStatus().getAnzeigeName()))
                .toList();
    }
}