# FIX ELEVATOR SAS

Aplicación web para la gestión de usuarios, clientes, técnicos, ascensores, mantenimientos y repuestos. El proyecto usa Java 17, Servlets/JSP, React, JDBC, MySQL 8, Maven y Tomcat 10.1. React se utiliza en el panel principal; el resto de las vistas continúa en JSP.

## Modelo implementado

- `Usuario`: `id`, `nombre`, `correo`, `clave` (hash). `rol` es el atributo técnico adicional aprobado para autorización.
- `Tecnico` hereda de `Usuario`: `especialidad`, `disponibilidad`.
- `Cliente` hereda de `Usuario`: `direccionFacturacion`, `telefono`, `nit_cedula` y su lista de ascensores.
- `Ascensor`: `serial`, `modelo`, `ubicacion`, `estado`, `capacidad`, `fechaInstalacion`.
- `Mantenimiento`: `id_ticket`, `fecha`, `descripcion`, `tipo`, `stockMinimo`.
- `Repuesto`: `codigo`, `cantidadStock`.
- `Usuario.rol` admite los cuatro roles autorizados: Administrador, Técnico, Asesor Comercial y Cliente.
- Las multiplicidades legibles son: Técnico–Mantenimiento `1` a `0..*`; Cliente–Ascensor `1` a `1..*`; Mantenimiento–Ascensor `1` a `0..*`. Cada mantenimiento requiere un técnico y un ascensor; cada ascensor pertenece a un cliente.
- El alta de un cliente crea su primer ascensor y el sistema impide retirar o reasignar el último, respetando Cliente–Ascensor `1` a `1..*`.
- Las asociaciones Técnico–Ascensor y Mantenimiento–Repuesto se guardan en tablas de relación sin fijar multiplicidades que no se leyeron en el diagrama.
- Las contraseñas se guardan como hashes PBKDF2, nunca como texto plano.

La asociación Mantenimiento–Repuesto se puede registrar sin cambiar las existencias. Los descuentos de stock y alertas, las cotizaciones, las solicitudes de mantenimiento iniciadas por clientes y los certificados quedan aplazados porque faltan reglas o clases en el modelo confirmado.

## Requisitos

- JDK 17
- Apache Maven 3.9 o posterior
- MySQL 8
- Apache Tomcat 10.1
- Conexión a Internet durante la primera compilación para descargar Node.js y dependencias de React.

## Preparación

1. Crear la base de datos ejecutando [`src/main/resources/db/schema.sql`](src/main/resources/db/schema.sql) en MySQL.
2. Configurar estas variables de entorno antes de iniciar Tomcat:

   - `FIX_ELEVATOR_DB_URL`, por ejemplo `jdbc:mysql://localhost:3306/fix_elevator?serverTimezone=UTC`
   - `FIX_ELEVATOR_DB_USER`
   - `FIX_ELEVATOR_DB_PASSWORD`
   - `FIX_ELEVATOR_ADMIN_NAME`
   - `FIX_ELEVATOR_ADMIN_EMAIL`
   - `FIX_ELEVATOR_ADMIN_PASSWORD`

   La aplicación crea una cuenta Administrador inicial si aún no existe ninguna. La contraseña inicial debe tener entre 12 y 256 caracteres. No guardes estas credenciales en Git.

3. Construir el archivo WAR:

   ```powershell
   mvn clean package
   ```

   Maven instala Node.js de forma local bajo `target\node`, instala las dependencias desde `frontend\package-lock.json` y compila React dentro del WAR.

4. Copiar `target\fix-elevator.war` a `webapps` de Tomcat 10.1 e iniciar el servidor. Abrir `http://localhost:8080/fix-elevator/`.

## Roles

| Rol | Acceso |
| --- | --- |
| Administrador | Administración de los módulos del modelo confirmado. |
| Técnico | Consulta de agenda; creación/edición de sus mantenimientos asociados y actualización del estado de ascensores vinculados. |
| Asesor Comercial | Consulta de clientes y ascensores. Cotizaciones pendientes de ampliar el modelo. |
| Cliente | Consulta de sus ascensores y mantenimientos asociados. Las solicitudes y aceptación de cotizaciones están aplazadas. |

## Validación

Ejecuta `mvn clean package` después de configurar JDK/Maven. La base de datos debe estar activa y accesible desde Tomcat. Los datos se validan antes de persistirlos y con restricciones SQL; las consultas usan `PreparedStatement`.
