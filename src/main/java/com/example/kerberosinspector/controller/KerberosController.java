package com.example.kerberosinspector.controller;

import com.example.kerberosinspector.model.KerberosTicketInfo;
import com.example.kerberosinspector.service.KerberosTicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/kerberos")
public class KerberosController {

    private final KerberosTicketService ticketService;

    public KerberosController(KerberosTicketService ticketService) {
        this.ticketService = ticketService;
    }

    /**
     * GET /api/kerberos/ticket
     *
     * Devuelve el ticket Kerberos activo del usuario del sistema.
     * 200 OK  → ticket encontrado y parseado
     * 404 Not Found → no hay ticket activo (no se ha hecho kinit)
     */
    @GetMapping("/ticket")
    public ResponseEntity<?> getCurrentTicket() {
        KerberosTicketInfo ticket = ticketService.getCurrentTicket();

        if (ticket == null) {
            return ResponseEntity.status(404)
                    .body(Map.of(
                            "error", "NO_TICKET",
                            "message", "No hay ticket Kerberos activo. Ejecuta 'kinit <usuario>' primero."
                    ));
        }

        return ResponseEntity.ok(ticket);
    }

    /**
     * GET /api/kerberos/health
     *
     * Endpoint de comprobación rápida del servicio.
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
