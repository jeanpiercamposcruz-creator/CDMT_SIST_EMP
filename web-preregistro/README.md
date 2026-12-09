# Pre-registro web CDTM

Página estática (HTML+CSS+JS) para que los padres pre-registren alumnos desde el QR del ERP.

- Desplegar: arrastrar esta carpeta a Netlify Drop o `vercel deploy` dentro de ella.
- Poner la URL publicada en `config.properties` → `preregistro.url=https://...` (el QR del ERP la usa).
- Solo usa la clave pública de Supabase y las funciones `public.preregistro_enviar` / `public.preregistro_catalogos`
  (ver `database/preregistro_postgres.sql`). Cambiar `WHATSAPP` en `index.html` por el número real.
