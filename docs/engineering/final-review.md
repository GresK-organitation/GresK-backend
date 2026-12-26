# Revisión final de la versión 0.1.0-mvp

Estado de GresK a 2026-12-25, tras 23 fases de refactorización, revisado como lo haría alguien de fuera. El detalle de cada fase está en [`refactor-plan.md`](refactor-plan.md).

## Conclusión

El código está en condiciones de enseñarse y de crecer. Los 29 módulos siguen la misma estructura, las reglas de arquitectura se comprueban en cada subida y ninguna está desactivada. Los dos repositorios arrancan desde cero
siguiendo solo sus README.

**No está listo para cobrar a usuarios reales.** El pago es simulado, faltan textos legales y no hay nada desplegado. Lo que falta está abajo, por orden.

## Antes y después

| | Antes | Ahora |
|---|---:|---:|
| **Backend** | | |
| Clases de producción | 2.477 | 3.094 |
| Ficheros de test | 104 | 337 |
| Tests | 459 | 1.984 |
| Cobertura de líneas | 37,1 % | 97,4 % |
| Violaciones de las reglas de arquitectura | 2.934 | 0 |
| Migraciones | 87, y llegaron a 123 | 12 |
| Verificación completa (`./mvnw -B verify`) | sin medir | 8 min |
| **Frontend** | | |
| Ficheros TypeScript | 519 | 520 |
| Ficheros de test | 2 | 32 |
| Tests unitarios y de componentes | sin medir | 901 |
| Recorridos con navegador | 0 | 29 |
| Errores de ESLint | 39 | 0 |
| Errores de tipos | 44 | 0 |
| Ficheros `.tsx` de más de 300 líneas | 48 | 29 |
| Compilación (`npm run build`) | sin medir | 42 s |

«Antes» es la primera medida de cada cosa: el tamaño, antes del 21 de diciembre; los tests, la cobertura y las violaciones, en la fase 2. Los tiempos son de un portátil.

## Qué se ha comprobado

| Comprobación | Resultado |
|---|---|
| Tests del backend, con PostgreSQL de verdad | 1.631 unitarios y 353 de integración, en verde |
| Tests del frontend | 901, en verde |
| Recorridos con navegador contra el backend de esta versión, con revisión de accesibilidad | 29 de 29, sin faltas críticas ni serias |
| Lighthouse en móvil: rendimiento / accesibilidad / buenas prácticas | Landing 90-92 / 100 / 96; Descubre con sesión 91 / 100 / 96. La landing daba lo mismo antes de esta fase en el mismo ordenador |
| Vulnerabilidades en `npm` | 0 |
| Vulnerabilidades altas o críticas en el backend | 0 con parche disponible; 10 sin parche para Spring Boot 3.5, [explicadas una a una](../security.md#dependencias) |
| Secretos (gitleaks) | Ninguno en el código actual. En el historial público del backend hay un `JWT_SECRET` y una contraseña de PostgreSQL antiguos, que gitleaks no señaló: [hay que darlos por filtrados](../security.md) |
| OWASP ZAP, web | 0 fallos y 4 avisos |
| OWASP ZAP, escaneo activo de los 406 endpoints | 0 fallos, 117 comprobaciones superadas y 4 avisos |
| Compilación y 1.631 tests unitarios en un Linux limpio | En verde |
| Arranque desde un clon limpio, sin nada en caché | Funciona, con la demo incluida |
| Pantallas con los datos de la demo | Unas 60 visitadas con sesión de fan, promotora y admin, sin errores del servidor |
| Enlaces de la documentación | 362, ninguno roto |

El escaneo activo se hizo con una sesión de promotora y duró 12 minutos.

### Avisos de ZAP

- **Errores 500 y «desbordamiento».** Eran reales, en dos casos: una subida de fichero mal formada y un filtro con un valor vacío. Corregidos: responden 400.
- **Inyección SQL en los datos de la empresa.** Falso positivo: la pantalla devuelve el nombre que se acaba de guardar, y por eso cambia la respuesta. La consulta va con parámetros.
- **`Cross-Origin-Resource-Policy` y `Cross-Origin-Embedder-Policy`.** No se ponen: la web y la API están en dominios distintos, y la web incrusta Spotify y mapas.
- **Comodín `https:` en imágenes y vídeos.** Los carteles pueden venir de cualquier web. No afecta a los scripts, que tienen una lista cerrada.
- **Una redirección sin `Content-Type` y respuestas que no se guardan en caché.** Sin riesgo.

### Fallos encontrados y corregidos

- La cuenta siempre aparecía como pública en los ajustes, y editar el perfil borraba la ciudad y la descripción.
- Un fan recibía un error al abrir una sala recomendada.
- La portada por defecto no existía.
- Compartir en última hora no hacía nada, y se prometía un precio mejor que el de otras plataformas sin poder saberlo.
- Varias acciones fallaban sin avisar.
- Con el `.env` recién copiado se creaba un administrador sin email, que impedía crear el de verdad.

## Excepciones aceptadas

- **29 ficheros de pantalla pasan de 300 líneas,** hasta 1.020 en el alta de producción. Ningún componente pasa de 300: son varios en el mismo fichero.
- **Diez vulnerabilidades sin parche** en Spring Boot 3.5. GresK no usa lo que las hace peligrosas.

## Deuda técnica conocida

### Antes de abrir a usuarios reales

1. **Cobrar de verdad.** Hay un pago simulado detrás de un puerto. Falta el proveedor, las devoluciones y qué hacer con un cobro que no llega a confirmarse.
2. **Verificar el email, recuperar la contraseña y borrar la cuenta.** No existen. Lo último lo exige el RGPD.
3. **Textos legales y licencia.** Tienen datos sin rellenar, marcados con `[COMPLETAR]`.
4. **Renovar todas las claves** antes de usarlas en producción, empezando por las dos que están en el historial.
5. **Desplegar y probar una restauración** en la base de producción.

### En los próximos meses

6. **Spring Boot 4.** La 3.5 ya no recibe parches públicos para las vulnerabilidades anteriores.
7. **Límites de peticiones y conexiones con Google en memoria.** Obligan a tener una sola instancia.
8. **Ocho módulos leen por SQL tablas de otros.** Está permitido solo para lectura, pero ata sus esquemas.
9. **Facturas según la normativa española** (VeriFactu y retenciones), con la gestoría.

### Cuando toque esa zona

10. La hoja de ruta de una reserva se edita como JSON.
11. El PDF del libro de gira no lleva la hora de los viajes y enseña algunos códigos en inglés.
12. Diario, listas, creadores, registro y administración siguen con el diseño anterior.
13. Una promotora que llama a la API de fans recibe 409 y debería recibir 403. No accede a nada.
14. `eslint-config-next` va por detrás de Next: subirlo saca 42 avisos.
15. Los 29 ficheros largos del frontend.

## Siguientes pasos

| Paso | Qué hay ya | Qué falta |
|---|---|---|
| **Pagos reales** | Puerto de pago, compra idempotente y entradas que no se venden dos veces | Elegir proveedor con reparto a promotoras, confirmar por *webhook* y devolver |
| **App nativa** | API completa y documentada; la web se instala como aplicación | Decidir si hace falta: el motivo sería avisar al móvil y validar entradas sin conexión |
| **Idiomas** | Los errores de la API llevan un código estable | Sacar los textos de las pantallas y traducir. Primero, catalán |
| **Escalado** | Sesión sin estado, trabajos con bloqueo entre instancias, paginación e índices | Límites en Redis, y después una segunda instancia. Los módulos se podrían separar, pero hoy no hace falta |

Primero los pagos: sin ellos no hay negocio que medir. Escalar puede esperar a tener usuarios.
