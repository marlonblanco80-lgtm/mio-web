# Mio · web de tu mini empresa de apps

**Web publicada (GitHub Pages):** https://marlonblanco80-lgtm.github.io/mio-web/  
**Web publicada (Netlify):** https://mio-apps.netlify.app  
**Repositorio:** https://github.com/marlonblanco80-lgtm/mio-web  
**Proyecto en Netlify:** https://app.netlify.com/projects/mio-apps

Web estática, sin dependencias ni instalaciones. Funciona con solo abrir `index.html`.

## Actualizar la web publicada

Edita `data.js`, guarda y sube el cambio:

```powershell
cd C:\Users\marlo\mio-web
git add .
git commit -m "Actualizar contenidos"
git push
```

GitHub Pages se actualiza sola en un par de minutos (o antes).

Netlify también se actualiza automáticamente: al hacer `push` se ejecuta la GitHub Action
`.github/workflows/netlify.yml`, que despliega con los secretos `NETLIFY_AUTH_TOKEN` y
`NETLIFY_SITE_ID` (ya configurados en el repo). Puedes ver cada ejecución en
https://github.com/marlonblanco80-lgtm/mio-web/actions

Deploy manual (si algún día lo necesitas):

```powershell
npx netlify-cli@latest deploy --prod --dir .
```

## Verla en tu ordenador

Abre `index.html` con doble clic. Si prefieres servirla localmente:

```powershell
cd C:\Users\marlo\mio-web
npx serve .
```

## Cambiar los contenidos

Todo está en **`data.js`**. Abre el archivo, edita los textos entre comillas y guarda:

- `email`: tu correo de contacto (.importante cambiarlo antes de publicar).
- `apps`: cada bloque es una tarjeta. Copia uno para añadir una app nueva.
  - `name`, `emoji`, `category`, `status`, `description`, `tags`, `url`.
  - Si `url` está vacío (`""`), la tarjeta muestra «Próximamente».
  - Las categorías crean automáticamente los botones del filtro.
- `notes`: las entradas de la bitácora (`date`, `title`, `excerpt`, `tag`, `url`).
- `socials`: tus enlaces. Con `url: ""` se muestra «pronto».

Los estilos están en `styles.css` y la lógica en `app.js`. Normalmente no necesitas tocarlos.

## Los 3 estilos

En la cabecera hay tres botones:

- **Limpio**: minimalista, blanco y negro.
- **Color**: degradados y tarjetas redondeadas (el que se ve al abrir).
- **Tech**: fondo oscuro con acentos neón.

La elección se guarda en el navegador (`localStorage`).

## Publicarla

### GitHub Pages
1. Crea un repositorio con estos archivos.
2. Sube el contenido (`git add .`, `git commit`, `git push`).
3. En el repo: **Settings → Pages → Source: Deploy from a branch → main / root**.
4. Tu web estará en `https://TU-USUARIO.github.io/NOMBRE-DEL-REPO/`.

### Netlify / Vercel
Arrastra la carpeta `mio-web` a la web del servicio, o conéctala a tu repositorio. Public directory: `.` (la raíz). No hay comando de build.

## Notas

- El formulario abre la app de correo del visitante con el mensaje ya escrito (`mailto:`). Para recibir mensajes sin depender de su correo, conecta luego un servicio como Formspree o Netlify Forms.
- Las imágenes son emoticonas y elementos CSS, así que no hay archivos que subir ni dependencias externas.
- Antes de compartir, revisa `data.js` y reemplaza los datos de ejemplo por los tuyos.
