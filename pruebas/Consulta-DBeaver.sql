-- BiciQuito | Alquileres y bicicletas
SELECT a.codigo AS alquiler, b.codigo AS bicicleta,
       b.modelo, a.estado, a.horas, b.tarifa_hora,
       a.horas * b.tarifa_hora AS total,
       a.usuario_cedula, a.cuenta, a.fecha_inicio, a.id
FROM public.alquiler a
JOIN public.bicicleta b ON b.id = a.bicicleta_id
ORDER BY a.id DESC;
