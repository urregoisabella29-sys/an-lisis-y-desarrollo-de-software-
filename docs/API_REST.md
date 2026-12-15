# API REST - FIX ELEVATOR SAS

La API REST conserva la sesión HTTP utilizada por la aplicación JSP existente. Antes de consumir rutas `/api/*`, el usuario debe iniciar sesión en `/login`.

Las operaciones que cambian datos requieren el token CSRF actual en el encabezado:

```http
X-CSRF-Token: <token>
Content-Type: application/json
```

Las respuestas y errores usan formato JSON.

## Usuarios

### Listar usuarios administrativos

- **Método:** `GET`
- **Ruta:** `/api/users`
- **Permiso:** `ADMINISTRADOR`
- **Parámetros:** Ninguno
- **Respuesta exitosa:** `200 OK`

```json
[
  {
    "id": 1,
    "nombre": "Administrador",
    "correo": "admin@fixelevator.com",
    "rol": "ADMINISTRADOR"
  }
]
```

### Consultar usuario administrativo

- **Método:** `GET`
- **Ruta:** `/api/users/{id}`
- **Permiso:** `ADMINISTRADOR`
- **Parámetro de ruta:** `id`, entero positivo.
- **Respuesta exitosa:** `200 OK`
- **Respuesta si no existe:** `404 Not Found`

### Crear usuario administrativo

- **Método:** `POST`
- **Ruta:** `/api/users`
- **Permiso:** `ADMINISTRADOR`
- **Solicitud:** `nombre`, `correo`, `clave`, `rol`.
- `rol` solo admite `ADMINISTRADOR` o `ASESOR_COMERCIAL`.
- `clave` debe tener entre 12 y 256 caracteres.

```json
{
  "nombre": "Andrea Asesora",
  "correo": "andrea@fixelevator.com",
  "clave": "ClaveSegura2026",
  "rol": "ASESOR_COMERCIAL"
}
```

### Modificar usuario administrativo

- **Método:** `PUT`
- **Ruta:** `/api/users/{id}`
- **Permiso:** `ADMINISTRADOR`
- **Parámetros:** `nombre`, `correo`, `rol` y opcionalmente `clave`.

### Eliminar usuario administrativo

- **Método:** `DELETE`
- **Ruta:** `/api/users/{id}`
- **Permiso:** `ADMINISTRADOR`
- **Parámetro de ruta:** `id`.

Las respuestas administrativas no incluyen contraseñas ni hashes.

## Técnicos

### Listar técnicos

- **Método:** `GET`
- **Ruta:** `/api/technicians`
- **Permiso:** `ADMINISTRADOR`

Ejemplo de respuesta:

```json
[
  {
    "id": 8,
    "nombre": "Carlos Técnico",
    "correo": "carlos@fixelevator.com",
    "especialidad": "Ascensores hidráulicos",
    "disponibilidad": true
  }
]
```

### Consultar técnico

- **Método:** `GET`
- **Ruta:** `/api/technicians/{id}`
- **Permiso:** `ADMINISTRADOR`

### Crear técnico

- **Método:** `POST`
- **Ruta:** `/api/technicians`
- **Permiso:** `ADMINISTRADOR`

```json
{
  "nombre": "Carlos Técnico",
  "correo": "carlos@fixelevator.com",
  "clave": "ClaveSegura2026",
  "especialidad": "Ascensores hidráulicos",
  "disponibilidad": "true"
}
```

### Modificar técnico

- **Método:** `PUT`
- **Ruta:** `/api/technicians/{id}`
- **Permiso:** `ADMINISTRADOR`
- **Campos:** `nombre`, `correo`, `especialidad`, `disponibilidad`; `clave` es opcional al modificar.

### Eliminar técnico

- **Método:** `DELETE`
- **Ruta:** `/api/technicians/{id}`
- **Permiso:** `ADMINISTRADOR`

## Clientes

### Listar clientes

- **Método:** `GET`
- **Rutas:** `/api/clients`
- **Permisos:**
  - `ADMINISTRADOR`: todos los clientes.
  - `ASESOR_COMERCIAL`: todos los clientes.
  - `CLIENTE`: solo su propio registro.

Ejemplo de respuesta:

```json
[
  {
    "id": 12,
    "nombre": "Empresa SAS",
    "correo": "empresa@ejemplo.com",
    "direccionFacturacion": "Calle 10",
    "telefono": "3001234567",
    "nitCedula": "900123456"
  }
]
```

### Consultar cliente

- **Método:** `GET`
- **Ruta:** `/api/clients/{id}`
- **Permisos:** `ADMINISTRADOR`, `ASESOR_COMERCIAL`; un `CLIENTE` solo puede consultar su propio ID.

### Crear cliente

- **Método:** `POST`
- **Ruta:** `/api/clients`
- **Permiso:** `ADMINISTRADOR`
- **Campos:** `nombre`, `correo`, `clave`, `direccionFacturacion`, `telefono`, `nitCedula`, `ascensorSerial`, `ascensorModelo`, `ascensorUbicacion`, `ascensorEstado`, `ascensorCapacidad`, `ascensorFechaInstalacion`.

`ascensorFechaInstalacion` debe usar el formato `AAAA-MM-DD`.

```json
{
  "nombre": "Empresa SAS",
  "correo": "empresa@ejemplo.com",
  "clave": "ClaveSegura2026",
  "direccionFacturacion": "Calle 10",
  "telefono": "3001234567",
  "nitCedula": "900123456",
  "ascensorSerial": "ASC-001",
  "ascensorModelo": "M-200",
  "ascensorUbicacion": "Torre norte",
  "ascensorEstado": "OPERATIVO",
  "ascensorCapacidad": "8",
  "ascensorFechaInstalacion": "2026-01-15"
}
```

### Modificar cliente

- **Método:** `PUT`
- **Ruta:** `/api/clients/{id}`
- **Permiso:** `ADMINISTRADOR`
- **Campos:** `nombre`, `correo`, `direccionFacturacion`, `telefono`, `nitCedula`; `clave` es opcional al modificar.

### Eliminar cliente

- **Método:** `DELETE`
- **Ruta:** `/api/clients/{id}`
- **Permiso:** `ADMINISTRADOR`

## Ascensores

### Listar ascensores

- **Método:** `GET`
- **Ruta:** `/api/elevators`
- **Permisos:**
  - `ADMINISTRADOR`: todos.
  - `ASESOR_COMERCIAL`: todos.
  - `TECNICO`: solo ascensores asociados.
  - `CLIENTE`: solo ascensores propios.

Ejemplo de respuesta:

```json
[
  {
    "serial": "ASC-001",
    "modelo": "M-200",
    "ubicacion": "Torre norte",
    "estado": "OPERATIVO",
    "capacidad": 8,
    "fechaInstalacion": "2026-01-15",
    "clienteId": 12,
    "clienteNombre": "Empresa SAS"
  }
]
```

### Consultar ascensor

- **Método:** `GET`
- **Ruta:** `/api/elevators/{serial}`
- **Permisos:** `ADMINISTRADOR`, `ASESOR_COMERCIAL`, `TECNICO` asociado y `CLIENTE` propietario.
- La consulta individual de un administrador incluye `technicianIds`.

### Crear ascensor

- **Método:** `POST`
- **Ruta:** `/api/elevators`
- **Permiso:** `ADMINISTRADOR`

```json
{
  "serial": "ASC-002",
  "modelo": "M-300",
  "ubicacion": "Torre sur",
  "estado": "OPERATIVO",
  "capacidad": "10",
  "fechaInstalacion": "2026-12-15",
  "clienteId": "12",
  "tecnicoIds": ["8", "9"]
}
```

### Modificar ascensor

- **Método:** `PUT`
- **Ruta:** `/api/elevators/{serial}`
- **Permiso:** `ADMINISTRADOR`
- **Campos:** `serial`, `modelo`, `ubicacion`, `estado`, `capacidad`, `fechaInstalacion`, `clienteId`, `tecnicoIds`.

### Cambiar estado de ascensor

- **Método:** `PATCH`
- **Ruta:** `/api/elevators/{serial}/status`
- **Permiso:** `TECNICO` asociado al ascensor

```json
{
  "estado": "FUERA_DE_SERVICIO"
}
```

### Eliminar ascensor

- **Método:** `DELETE`
- **Ruta:** `/api/elevators/{serial}`
- **Permiso:** `ADMINISTRADOR`
- La operación conserva la regla que impide retirar el último ascensor de un cliente.

## Mantenimientos

### Listar mantenimientos

- **Método:** `GET`
- **Ruta:** `/api/maintenance`
- **Permisos:**
  - `ADMINISTRADOR`: todos.
  - `TECNICO`: solo mantenimientos propios.
  - `CLIENTE`: solo mantenimientos de sus ascensores.

Ejemplo de respuesta:

```json
[
  {
    "idTicket": 31,
    "fecha": "2026-12-15",
    "descripcion": "Revisión periódica",
    "tipo": "PREVENTIVO",
    "stockMinimo": 2,
    "tecnicoId": 8,
    "tecnicoNombre": "Carlos Técnico",
    "ascensorSerial": "ASC-001"
  }
]
```

### Consultar mantenimiento

- **Método:** `GET`
- **Ruta:** `/api/maintenance/{id}`
- **Permisos:** `ADMINISTRADOR`, técnico propietario o cliente propietario del ascensor.
- La respuesta individual incluye `repuestoCodes`.

### Crear mantenimiento

- **Método:** `POST`
- **Ruta:** `/api/maintenance`
- **Permisos:** `ADMINISTRADOR`, `TECNICO`

```json
{
  "fecha": "2026-12-15",
  "descripcion": "Revisión periódica",
  "tipo": "PREVENTIVO",
  "stockMinimo": "2",
  "ascensorSerial": "ASC-001",
  "tecnicoId": "8",
  "repuestoCodes": ["REP-001", "REP-002"]
}
```

Para un técnico autenticado, el identificador se asigna automáticamente al usuario de la sesión y no se puede usar otro técnico.

### Modificar mantenimiento

- **Método:** `PUT`
- **Ruta:** `/api/maintenance/{id}`
- **Permisos:** `ADMINISTRADOR`, técnico propietario
- **Campos:** `fecha`, `descripcion`, `tipo`, `stockMinimo`, `ascensorSerial`, `tecnicoId`, `repuestoCodes`.

### Eliminar mantenimiento

- **Método:** `DELETE`
- **Ruta:** `/api/maintenance/{id}`
- **Permiso:** `ADMINISTRADOR`

## Repuestos

### Listar repuestos

- **Método:** `GET`
- **Ruta:** `/api/spares`
- **Permisos:** `ADMINISTRADOR`, `TECNICO`

Ejemplo de respuesta:

```json
[
  {
    "codigo": "REP-001",
    "cantidadStock": 25
  }
]
```

### Consultar repuesto

- **Método:** `GET`
- **Ruta:** `/api/spares/{codigo}`
- **Permisos:** `ADMINISTRADOR`, `TECNICO`

### Crear repuesto

- **Método:** `POST`
- **Ruta:** `/api/spares`
- **Permiso:** `ADMINISTRADOR`

```json
{
  "codigo": "REP-001",
  "cantidadStock": "25"
}
```

### Modificar repuesto

- **Método:** `PUT`
- **Ruta:** `/api/spares/{codigo}`
- **Permiso:** `ADMINISTRADOR`

```json
{
  "codigo": "REP-001",
  "cantidadStock": "30"
}
```

### Eliminar repuesto

- **Método:** `DELETE`
- **Ruta:** `/api/spares/{codigo}`
- **Permiso:** `ADMINISTRADOR`

## Respuestas de error

Ejemplo:

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "La contraseña debe tener entre 12 y 256 caracteres."
  }
}
```

Códigos utilizados:

- `400 Bad Request`: JSON o datos inválidos.
- `401 Unauthorized`: sesión ausente.
- `403 Forbidden`: rol insuficiente, token inválido o recurso no autorizado.
- `404 Not Found`: recurso inexistente.
- `409 Conflict`: duplicados o relaciones existentes.
- `503 Service Unavailable`: MySQL no disponible.
