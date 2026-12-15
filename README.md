# Tema 5 · Alquiler de bicicletas
Proyecto autónomo de referencia: no se recibió el repositorio base. Integrar el módulo en el proyecto base real y reutilizar su login y ApiError antes de entregar.
## Arranque
1. Instalar PostgreSQL, Java 17, Maven, Node 22 y DBeaver. Crear una base vacía `bicicletas` en PostgreSQL. Abrir bd.sql en DBeaver conectado a esa base y ejecutar todo (Alt+X). Solo ejecutar una vez.
2. En backend configurar DB_USER, DB_PASSWORD y DB_URL si difieren de postgres/postgres y localhost:5432/bicicletas. En PowerShell: `$env:DB_PASSWORD="tu_clave"`. Ejecutar `mvn spring-boot:run`.
3. En frontend ejecutar `npm install` y `npm start`. Abrir http://localhost:4200/alquileres.
4. Usuarios locales: admin / Admin123! y usuario / User123!. Cambiar claves y JWT_SECRET para cualquier despliegue real.
## Capas
Controller (HTTP y SOAP) → interfaz AlquilerService (reglas) → Repository (JDBC parametrizado). DTO de entrada validado y salida independiente. La regla está en Service y un índice único parcial evita carreras concurrentes. Inyección por constructor aplica inversión de dependencias entre controller y service; cada clase tiene una responsabilidad.
## Pruebas pendientes de ejecutar
Importar Postman y ejecutar login admin o usuario antes de las peticiones protegidas. GET lista 200; POST válido 201 y Location; PUT 200; DELETE admin 204; código inexistente 404; horas 13 400; bicicleta 1 activa 409; sin token 401; DELETE usuario 403. SOAP: importar WSDL http://localhost:8080/soap/alquileres?wsdl en SoapUI, agregar Authorization: Bearer TOKEN en cabeceras HTTP y consultar ALQ-0001 y ALQ-9999 (Fault). WSDL público, operación protegida. Guardar evidencias reales.
## Git
Trabajar sobre el repositorio base con su commit base-examen existente. Hacer commits reales al integrar SQL, backend y frontend/pruebas; luego git tag examen-final y git push --tags. No se crearon commits ni etiquetas ficticios.
