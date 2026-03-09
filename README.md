# Kerberos Inspector Service

API REST que lee el ticket Kerberos activo del sistema operativo y lo expone como JSON. Útil para integrar autenticación Kerberos en aplicaciones que necesitan conocer el usuario autenticado en el sistema.

## Stack

- Java 21
- Spring Boot 3.5.x
- Spring Security + Spring Security Kerberos 2.1.0
- Maven

## Requisitos previos

- JDK 21 instalado
- Cliente Kerberos instalado en el sistema (`krb5-user` en Debian/Ubuntu)
- KDC Kerberos accesible y configurado en `/etc/krb5.conf`
- Ticket activo obtenido con `kinit <usuario>` antes de llamar al API

## Instalación y arranque

```bash
# Clonar el repositorio
git clone https://github.com/tu-usuario/kerberos-inspector.git
cd kerberos-inspector

# Compilar
mvn clean package -DskipTests

# Arrancar
mvn spring-boot:run
```

El servicio arranca en `http://localhost:8080`.

## Configuración

Edita `src/main/resources/application.properties`:

```properties
server.port=8080

# Debe coincidir con el realm en /etc/krb5.conf
kerberos.realm=PRUEBA.LOCAL
kerberos.kdc=localhost
```

## Endpoints

### `GET /api/kerberos/ticket`

Devuelve el ticket Kerberos activo del usuario del sistema.

**Respuesta 200 — ticket válido:**
```json
{
  "principal": "alejandro@PRUEBA.LOCAL",
  "realm": "PRUEBA.LOCAL",
  "validFrom": "2026-03-09T13:23:58",
  "validUntil": "2026-03-09T23:23:58",
  "status": "VALID"
}
```

**Respuesta 404 — sin ticket activo:**
```json
{
  "error": "NO_TICKET",
  "message": "No hay ticket Kerberos activo. Ejecuta 'kinit <usuario>' primero."
}
```

El campo `status` puede tomar los valores `VALID`, `EXPIRED` o `NOT_YET_VALID`.

### `GET /api/kerberos/health`

Comprobación de estado del servicio.

```json
{ "status": "UP" }
```

## Uso típico

```bash
# 1. Obtener ticket Kerberos
kinit alejandro

# 2. Consultar el servicio
curl http://localhost:8080/api/kerberos/ticket

# 3. Destruir el ticket al terminar
kdestroy
```

## Estructura del proyecto

```
src/main/java/com/example/kerberosinspector/
├── KerberosInspectorApplication.java
├── config/
│   └── SecurityConfig.java        # Deshabilita autenticación HTTP
├── controller/
│   └── KerberosController.java    # Endpoints REST
├── model/
│   └── KerberosTicketInfo.java    # DTO de respuesta
└── service/
    └── KerberosTicketService.java # Lee el ticket via klist
```

## Notas de seguridad

- El API no requiere autenticación HTTP. La autenticación es Kerberos a nivel de sistema operativo.
- No exponer el puerto 8080 fuera de localhost en entornos no controlados.
- El servicio lee el ticket del usuario que ejecuta el proceso Spring Boot.

## Licencia

MIT
