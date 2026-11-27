/* =========================================================================
   MIO · CONTENIDO DEL SITIO
   -------------------------------------------------------------------------
   Edita este archivo para cambiar lo que se ve en la web.
   No hace falta tocar HTML ni CSS. Guarda y recarga la página.

   Para publicar una app nueva: copia un bloque de "apps" y rellénalo.
   Si "url" está vacío ("") se muestra "Próximamente" en vez de un enlace.
   ========================================================================= */

window.MIO_DATA = {
  // Textos principales
  brand: "Mio",
  lead: "En Mio creo apps sencillas que resuelven problemas reales, y comparto todo lo que aprendo en el camino.",
  about: "Mio es mi espacio para crear sin ruido: una mini empresa donde cada app tiene un propósito claro y cada versión aprende de la anterior.",

  // CORREO: cámbialo por el tuyo antes de publicar
  email: "hola@mio.apps",

  // Enlaces sociales. Deja url: "" si aún no tienes el perfil.
  socials: [
    { label: "GitHub", url: "" },
    { label: "X / Twitter", url: "" },
    { label: "LinkedIn", url: "" }
  ],

  // ---------------------------------------------------------------------
  // APPS
  // Por ahora solo las dos que están en Google Play / en prueba cerrada.
  // category sirve para los filtros: Utilidades, Finanzas, Experimentos...
  // status se usa para la etiqueta: Publicada | En prueba cerrada | Idea...
  // ---------------------------------------------------------------------
  apps: [
    {
      name: "Bitácora",
      emoji: "📓",
      category: "Utilidades",
      status: "Publicada",
      description: "Tu bitácora de seguridad en un lugar sencillo y ordenado. Ya disponible en Google Play.",
      tags: ["Android", "Seguridad", "Google Play"],
      url: "https://play.google.com/store/apps/details?id=com.seguridad.bitacor&pcampaignid=web_share"
    },
    {
      name: "Micuentas",
      emoji: "💰",
      category: "Finanzas",
      status: "En prueba cerrada",
      description: "Una forma clara de tener tus cuentas bajo control. Actualmente en fase de prueba cerrada.",
      tags: ["Android", "Finanzas", "Prueba cerrada"],
      url: ""
    }
  ],

  // ---------------------------------------------------------------------
  // BITÁCORA: notas cortas sobre el proceso
  // ---------------------------------------------------------------------
  notes: [
    {
      date: "2026-11-20",
      title: "Empezar pequeño también es avanzar",
      excerpt: "Una app que hace una sola cosa bien vale más que diez funcionalidades a medias. Apunto cómo decidí qué recortar en Bitácora.",
      tag: "Proceso",
      url: ""
    },
    {
      date: "2026-11-12",
      title: "Mi primer prototipo en una tarde",
      excerpt: "Cómo pasé de una idea en una servilleta digital a algo instalable en el móvil en pocas horas.",
      tag: "Aprendizaje",
      url: ""
    },
    {
      date: "2026-11-03",
      title: "Por qué Mio es una mini empresa",
      excerpt: "No busco crecer rápido ni hacer ruido. Busco crear cosas útiles y tener un lugar donde mostrarlas.",
      tag: "Mio",
      url: ""
    }
  ]
};
