package com.example.kerberosinspector.service;

import com.example.kerberosinspector.model.KerberosTicketInfo;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class KerberosTicketService {

    // Formato de fecha que produce klist: "08/03/26 12:20:31"
    private static final DateTimeFormatter KLIST_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yy HH:mm:ss");

    // Patrón para la línea del ticket: "08/03/26 12:20:31  08/03/26 22:20:31  krbtgt/..."
    private static final Pattern TICKET_LINE_PATTERN =
            Pattern.compile("^(\\d{2}/\\d{2}/\\d{2}\\s+\\d{2}:\\d{2}:\\d{2})\\s+" +
                            "(\\d{2}/\\d{2}/\\d{2}\\s+\\d{2}:\\d{2}:\\d{2})\\s+(.+)$");

    /**
     * Lee el ticket Kerberos activo ejecutando 'klist' como proceso del sistema.
     * Devuelve null si no hay ticket activo o si ocurre algún error.
     */
    public KerberosTicketInfo getCurrentTicket() {
        try {
            ProcessBuilder pb = new ProcessBuilder("klist");
            pb.redirectErrorStream(true);
            Process process = pb.start();

            List<String> lines = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            }
            process.waitFor();

            return parseKlistOutput(lines);

        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parsea la salida de klist y construye el objeto KerberosTicketInfo.
     *
     * Ejemplo de salida de klist:
     *   Ticket cache: FILE:/tmp/krb5cc_1000
     *   Default principal: alejandro@PRUEBA.LOCAL
     *
     *   Valid starting     Expires            Service principal
     *   08/03/26 12:20:31  08/03/26 22:20:31  krbtgt/PRUEBA.LOCAL@PRUEBA.LOCAL
     *       renew until 09/03/26 12:20:26
     */
    private KerberosTicketInfo parseKlistOutput(List<String> lines) {
        String principal = null;
        String realm = null;
        LocalDateTime validFrom = null;
        LocalDateTime validUntil = null;

        for (String line : lines) {
            line = line.trim();

            // Extraer principal y realm
            if (line.startsWith("Default principal:")) {
                String fullPrincipal = line.replace("Default principal:", "").trim();
                principal = fullPrincipal;
                // Separar realm: "alejandro@PRUEBA.LOCAL" → realm = "PRUEBA.LOCAL"
                int atIndex = fullPrincipal.lastIndexOf('@');
                if (atIndex >= 0) {
                    realm = fullPrincipal.substring(atIndex + 1);
                }
                continue;
            }

            // Extraer validez del ticket TGT (línea que contiene krbtgt/)
            if (line.contains("krbtgt/")) {
                Matcher matcher = TICKET_LINE_PATTERN.matcher(line);
                if (matcher.matches()) {
                    validFrom  = parseKlistDate(matcher.group(1).trim());
                    validUntil = parseKlistDate(matcher.group(2).trim());
                }
            }
        }

        // Si no encontramos principal, no hay ticket activo
        if (principal == null) {
            return null;
        }

        // Determinar estado
        String status = determineStatus(validFrom, validUntil);

        return new KerberosTicketInfo(principal, realm, validFrom, validUntil, status);
    }

    private LocalDateTime parseKlistDate(String dateStr) {
        try {
            return LocalDateTime.parse(dateStr, KLIST_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }

    private String determineStatus(LocalDateTime validFrom, LocalDateTime validUntil) {
        if (validFrom == null || validUntil == null) {
            return "UNKNOWN";
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(validFrom)) {
            return "NOT_YET_VALID";
        }
        if (now.isAfter(validUntil)) {
            return "EXPIRED";
        }
        return "VALID";
    }
}
