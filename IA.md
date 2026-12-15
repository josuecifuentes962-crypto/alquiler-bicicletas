# Declaración de asistencia con IA

## 1. Herramientas

El archivo inicial indicaba ChatGPT GPT-6.2 para la primera versión. En esta revisión se utilizó OpenAI Codex, de la familia GPT-6.

## 2. Uso

La primera intervención generó una base de referencia y el SQL. La revisión contrastó el proyecto existente con el tema 5, corrigió el comportamiento de autenticación y validación y ejecutó comprobaciones funcionales.

## 3. Prompts principales

Texto conservado de la declaración inicial

```text
quiero que en esta carpeta hagas el proyecto del tema de alquiler de bicicletas cinco con los requirimientos de del documento quiero que este estructurado en 3 capas y con arquitectura solid con java y angular y jwt con todo lo que te pide el documento.
Y aparte enviame el archivo de la base de datos que quede funcional en el dbeaver.
```

Solicitud de esta revisión

```text
en mi proyecto numero 5 de las bicicletas cumplas con las funciones y requerimientos que se pide en el documento.
Y que use jwt para login
```

Solicitud de configuración local

```text
necesito que conectes la base de datos en dbeaver y en el postman dejame listo todo
```

La separación de los paneles y la publicación también se solicitaron en estos mensajes

```text
necesito un apartado de un usuario donde pueda alquilar y otro en admin
que tenga apartado usuario y admin
```

```text
continua trabajando.
necesito que esta todos los requisitos que pide en el documento puesto en mi proyecto.
necesito que este proyecto subas a git hub y me des el link.
```

## 4. Partes asistidas

SQL, capas Java, DTO, manejo de errores, seguridad JWT, SOAP, interfaz Angular, formulario, pruebas, colecciones, arranque y documentación.

## 5. Cambios sobre la propuesta inicial

Codex sustituyó la clave JWT fija por una clave generada en cada arranque o configurada con JWT_SECRET. También cambió la colección que eliminaba el registro 5 para que use el ID devuelto por el POST de prueba.

**Intervención personal del estudiante** — falta consignar el cambio propio real, si lo hubo. Los cambios anteriores fueron asistidos.

## 6. Verificación realizada por Codex

- PostgreSQL 18 con psql en un esquema de prueba separado. Se crearon cinco filas por tabla. Un segundo alquiler activo y una actualización a 13 horas fueron rechazados por las restricciones de PostgreSQL.
- Maven con JDK 21 ejecutó 15 pruebas sin fallos. Angular compiló con validación estricta de plantillas.
- Newman ejecutó la colección ampliada de Postman con 28 solicitudes REST y SOAP y 65 comprobaciones sin fallos en una copia de la semilla. Se verificaron 201 con Location, 200, 204, 400, 401, 403, 404, 409 y el 500 del SOAP Fault esperado.
- Se verificó la conexión existente en DBeaver y se ejecutó una consulta con JOIN que devolvió cinco filas. En Postman se importó la colección y se comprobó el listado REST y las dos consultas SOAP con códigos existente e inexistente.
- SoapUI 5.8.0 ejecutó el login y las dos consultas con seis comprobaciones correctas.
- En la vista integrada de VS Code se probaron ambos roles, el conflicto por bicicleta ocupada, el alta de ALQ-0098, su edición a FINALIZADO y el diálogo de eliminación. SOAP devolvió ese estado actualizado y el DELETE por REST respondió 204. Las escrituras se hicieron en el esquema temporal, que se retiró al finalizar.
- Con los paneles separados, la cuenta de usuario alquiló una bicicleta de montaña por dos horas a $3,50 por hora. Se verificó el total de $7,00, el código asignado, la devolución y el estado finalizado en el panel administrativo. El backend limitó las consultas REST y SOAP al historial de esa cuenta.
- En PostgreSQL se enviaron a la vez dos altas de bicicletas distintas. Ambas recibieron códigos diferentes y las dos bicicletas volvieron a quedar disponibles tras la devolución.

## 7. Error detectado y corrección

Al consultar un código inexistente, la implementación inicial intentaba crear el fallo con SOAPFactory. La ejecución devolvió un error interno por falta del proveedor SAAJ. Codex cambió el endpoint para lanzar SoapFault de Apache CXF y verificó en SoapUI el mensaje de código inexistente y el fallo de cliente.

## 8. Trabajo sin asistencia

El estudiante eligió explícitamente JWT para el acceso. Queda por declarar personalmente qué decisiones o fragmentos escribió sin asistencia, si corresponde. Las pruebas descritas arriba fueron realizadas por el asistente.
