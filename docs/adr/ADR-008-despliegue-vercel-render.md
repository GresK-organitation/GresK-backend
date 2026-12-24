# ADR-008: La web en Vercel y la API en Render

| Campo        | Valor |
|--------------|-------|
| **Estado**   | Aceptado por defecto; Javier lo confirma al final del refactor |
| **Fecha**    | 2026-12-24 |
| **Afecta a** | Los dos repositorios |

## Contexto

Hace falta un sitio donde publicar GresK para enseñarlo y, después, para los primeros clientes. Lo lleva una persona, sin nadie dedicado a sistemas. La sesión usa una cookie `SameSite=Lax`, así que la web y la API tienen
que compartir dominio.

## Decisión

- **Web en Vercel,** la plataforma de quien hace Next.js.
- **API, antivirus, PostgreSQL y copia diaria en Render,** en Fráncfort, descritos en `render.yaml`. La API, en un plan de pago, porque el gratuito se duerme.
- **Dominio propio:** `<dominio>` para la web y `api.<dominio>` para la API.
- **Publica GitHub Actions, no los proveedores:** solo desde `main`, después de los tests, y con una etiqueta por versión.
- **Las copias, en otro proveedor.** Una copia que se pierde junto con la cuenta no sirve.

## Consecuencias

- Unos 92 $ al mes. El antivirus es una cuarta parte: carga en memoria más de 1 GB de firmas.
- Nada ata el código a estos proveedores. Con las dos imágenes de Docker se puede ir a otro; lo que se pierde son `render.yaml`, `vercel.json` y los dos workflows de despliegue.
- La analítica es Plausible, que no usa cookies y funciona igual en Vercel que en Docker.
- Con una sola instancia, publicar no corta el servicio, pero un fallo de la máquina sí, hasta que Render la reinicia.

## Alternativas descartadas

- **Todo en Render:** más simple, pero la web pierde la caché en el borde y la optimización que Vercel trae para Next.
- **Un servidor propio con Docker Compose:** cuesta la cuarta parte, a cambio de llevar a mano las actualizaciones, los certificados, las copias y las caídas.
- **AWS, Google Cloud o Kubernetes:** demasiado que operar para un monolito y una persona.
