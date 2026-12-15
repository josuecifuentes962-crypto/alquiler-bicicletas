# BiciQuito · Tema 5

Módulo municipal de alquileres con Angular 19, Spring Boot, Spring Security, JDBC, PostgreSQL y JAX-WS mediante Apache CXF.

## Arranque local

Requiere PostgreSQL, JDK 17 o 21, Maven, Node.js y npm. En este equipo se probó con PostgreSQL 18, JDK 21, Maven 3.10.3 y Node 24.

1. Para una instalación nueva, crea la base vacía `bicicletas` y ejecuta [bd.sql](bd.sql) una vez en DBeaver con **Alt+X** o mediante `psql -U postgres -d bicicletas -f bd.sql`. El script crea las dos tablas, el índice parcial y cinco filas en cada tabla. Si ya tienes las tablas de una versión anterior, ejecuta solo [la migración de cuentas](migraciones/01-cuenta-alquiler.sql).
2. Abre PowerShell en la raíz y ejecuta `.\backend\iniciar.ps1`. El script busca un JDK compatible en Windows. Si ya tienes `JAVA_HOME` configurado con un JDK 17 o 21, también puedes entrar en `backend` y ejecutar `mvn spring-boot:run`.
3. En otra terminal, entra en `frontend`. Ejecuta `npm.cmd ci` para instalar dependencias y luego `npm.cmd start`.
4. Abre [BiciQuito](http://127.0.0.1:4200/login). Elige **Usuario** o **Administrador**. Angular envía las peticiones de `/api` al puerto 8080 y abre el panel que corresponde al rol autenticado.

La conexión predeterminada usa `jdbc:postgresql://localhost:5432/bicicletas` y el usuario `postgres`. En otro equipo, antes de iniciar el backend, configura en PowerShell `$env:DB_PASSWORD = "tu_clave_local"`. Puedes ajustar `DB_URL` y `DB_USER` en esa misma terminal. El equipo de desarrollo también admite una configuración local en `backend/config/bici-local.properties`, excluida de Git. [Configuración del servidor](backend/src/main/resources/application.properties).

## Cuentas de demostración

| Usuario | Contraseña | Rol | Permisos |
| --- | --- | --- | --- |
| usuario | `User123!` | USER | Ver bicicletas y tarifas, alquilar, consultar sus viajes y registrar la devolución en [/usuario](http://127.0.0.1:4200/login/usuario) |
| admin | `Admin123!` | ADMIN | Consultar, registrar, editar y eliminar alquileres de toda la flota en [/admin](http://127.0.0.1:4200/login/admin) |

Spring Security usa cuentas en memoria y BCrypt. Las claves se pueden cambiar con `USER_PASSWORD` y `ADMIN_PASSWORD`. El JWT firmado con HS256 dura una hora. Al omitir `JWT_SECRET`, cada inicio genera una nueva clave e invalida los tokens anteriores. Para conservarlos entre reinicios, configura una clave aleatoria privada de al menos 32 bytes. Las credenciales de demostración son solo para uso local.

## Prueba desde Angular

1. Entra como `usuario`. En **Bicicletas**, elige **Alquilar** en una disponible. En la semilla, dos horas con la bicicleta de montaña cuestan $7,00. Introduce una cédula de prueba de diez dígitos y confirma. El alquiler comienza en ese momento y el servidor asigna el código.
2. En **Mis alquileres**, selecciona el registro recién creado y pulsa **Devolver bicicleta**. Al confirmar, el registro pasa a **Finalizado** y la bicicleta vuelve al catálogo de disponibles. El ejemplo `ALQ-0001` también pertenece a esta cuenta.
3. Sal y entra como `admin`. En **Nuevo alquiler**, escribe un código libre, por ejemplo `ALQ-0098`, y selecciona la bicicleta en la lista que se carga desde PostgreSQL. Con 13 horas el formulario indica el error y deshabilita **Guardar**. En la semilla, intentar un alquiler activo de `BIC-001` produce el conflicto 409.
4. Elige una bicicleta libre y guarda. Busca el código, edita el estado a **Finalizado** con el lápiz y elimina ese registro de prueba con la papelera. El administrador ve también los viajes hechos por clientes. Los registros creados en ventanilla quedan bajo gestión administrativa. El historial personal se vincula a la cuenta JWT que hizo la operación.

## REST y SOAP

La base de la API es `http://127.0.0.1:8080`. Envía el JSON `{"username":"usuario","password":"User123!"}` a `POST /api/auth/login`. Para las peticiones protegidas usa la cabecera HTTP `Authorization: Bearer <token>`.

| Método y ruta | Resultado |
| --- | --- |
| POST /api/auth/login | 200 con token, usuario, rol y vencimiento |
| GET /api/v1/bicicletas | 200 con código, modelo, tarifa por hora y disponibilidad |
| GET /api/v1/alquileres | 200 con los alquileres y el modelo relacionado. USER ve los propios y ADMIN ve todos |
| GET /api/v1/alquileres/{id} | 200 o 404 |
| POST /api/v1/alquileres | 201 con el registro y la cabecera Location |
| PUT /api/v1/alquileres/{id} | 200 con el registro actualizado |
| DELETE /api/v1/alquileres/{id} | 204 para ADMIN, 403 para USER |
| POST /api/v1/mis-alquileres | USER. Recibe `{"bicicletaId":2,"usuarioCedula":"0123456789","horas":2}` y devuelve 201 con el código y la hora asignados |
| PATCH /api/v1/mis-alquileres/{id}/devolver | USER. Finaliza un alquiler propio activo y libera la bicicleta. Devuelve 200, 404 si queda fuera del historial o 409 si ya finalizó |

Ejemplo de cuerpo para crear o editar un alquiler

```json
{
  "codigo": "ALQ-0006",
  "usuarioCedula": "0123456789",
  "fechaInicio": "2026-12-15T10:00:00",
  "horas": 2,
  "estado": "ACTIVO",
  "bicicletaId": 2
}
```

`ApiError` contiene `status`, `mensaje` y `campos`. Los datos inválidos producen 400, la falta de autenticación o un JWT inválido produce 401 y los conflictos de código o disponibilidad producen 409.

El [WSDL](http://127.0.0.1:8080/soap/alquileres?wsdl) es público. La operación **consultarAlquilerPorCodigo** exige JWT en la cabecera HTTP y recibe el XML por POST en `/soap/alquileres` con `Content-Type: text/xml`. Usa [ALQ-0001](pruebas/SOAP-ALQ-0001.xml) para obtener datos reales y [ALQ-9999](pruebas/SOAP-ALQ-9999.xml) para provocar un SOAP Fault de cliente sobre la semilla.

## DBeaver y Postman

En DBeaver, selecciona la conexión PostgreSQL `bicicletas` en `localhost:5432`, esquema `public`. Ejecuta [Consulta-DBeaver.sql](pruebas/Consulta-DBeaver.sql) con **Ctrl+Enter** para ver cada alquiler con el modelo, el estado y el total calculado. Puedes repetir la consulta para refrescar los resultados después de usar la API.

La colección **BiciQuito · Tema 5** tiene variables propias. Solo necesita el backend activo y PostgreSQL. Si ya está importada, ábrela directamente. Para instalarla en otro equipo, importa [Postman.json](pruebas/Postman.json). El archivo incluye las cuentas de demostración. Si personalizas las contraseñas, usa valores locales para `biciClaveUsuario` y `biciClaveAdmin`. La variable `biciUrl` apunta a `http://127.0.0.1:8080`.

| Carpeta | Cómo probarla |
| --- | --- |
| 01 · Login JWT | Permite probar los dos roles, una clave incorrecta y una consulta sin sesión. |
| 02 · Consultas REST | Pulsa **Send** en el listado o en la consulta por ID. La colección obtiene el JWT automáticamente. |
| 03 · SOAP | Consulta el WSDL o pulsa **Send** en los casos XML. `ALQ-0001` devuelve 200. Con la semilla, `ALQ-9999` devuelve el fallo esperado con HTTP 500 y `soap:Client`. La petición sin JWT devuelve 401. |
| 04 · Validaciones 400 y 409 | Comprueba los datos de entrada, la bicicleta ocupada y el código duplicado sobre la semilla original. |
| 05 · CRUD y permisos | Ejecuta en orden desde **Crear alquiler de prueba**. El POST guarda `biciIdPrueba`. El DELETE de usuario recibe 403 y el de administrador recibe 204. El GET final confirma 404. |

Para probar las 28 solicitudes juntas usa **Run** sobre una copia de la semilla sin cambios, con `ALQ-0006` libre y `BIC-002` disponible. La ejecución completa crea, modifica y elimina un alquiler de prueba. También puedes usar `npx.cmd newman run pruebas/Postman.json` desde la raíz.

## Arquitectura y comprobaciones

- El controlador REST y el endpoint SOAP reciben la interfaz `AlquilerService` por constructor. `AlquilerServiceImpl` aplica las reglas dentro de una transacción. `AlquilerRepository` ejecuta SQL parametrizado y devuelve DTO. La cédula se trata como texto para preservar ceros iniciales.
- El servicio excluye el ID actual al editar. El índice único parcial `alquiler_activo_unico` impide dos alquileres activos simultáneos de la misma bicicleta, incluso si dos solicitudes pasan la consulta previa. Los alquileres finalizados quedan fuera del índice.
- Ejecuta `mvn test` en `backend` con el JDK configurado. Las pruebas sustituyen el repositorio y no modifican la base. Compila Angular con `npm.cmd run build` dentro de `frontend`.
- Importa [BiciQuito-soapui-project.xml](pruebas/BiciQuito-soapui-project.xml) como proyecto de SoapUI. Ejecuta el caso completo **Consulta por código con JWT**. El primer paso inicia sesión en el backend local antes de las dos consultas. Si cambias las contraseñas, actualiza las variables de las colecciones.

## Evidencias de entrega

Los requisitos R1–R6 se pueden comprobar con el script de PostgreSQL, los dos paneles y las colecciones REST y SOAP. Para R7, la etiqueta `examen-final` identifica la versión publicada. El commit `base-examen` importa el ZIP original con las claves locales excluidas. La carpeta recibida carecía de historial Git. Las fechas de esta publicación acreditan la importación y los cambios posteriores, y el plazo fijado por el docente requiere evidencia de la fecha de entrega. La declaración de asistencia se encuentra en [IA.md](IA.md).
