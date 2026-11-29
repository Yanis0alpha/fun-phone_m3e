# Sistema de diseño de Fun Phone

Este documento define el sistema UI/UX de Fun Phone. Es una referencia viva y normativa para
diseñar, implementar y revisar nuevas experiencias en la aplicación. Describe la interfaz actual y
establece los contratos que deben conservar su coherencia, accesibilidad y carácter local-first.

Para requisitos de producto consulta [PRD.md](PRD.md); para gates verificables de accesibilidad,
adaptabilidad y rendimiento consulta [QUALITY_RELEASE_GATES.md](QUALITY_RELEASE_GATES.md).

## 1. Principios de experiencia

### Privacidad visible, no implícita

- Los datos personales permanecen en el dispositivo y la interfaz no debe sugerir sincronización o
  respaldo remoto cuando no existen.
- Las funciones con acceso a contactos, llamadas, calendario, cámara, micrófono o red explican el
  propósito antes de solicitar acceso.
- Las rutas de red de festivos y preview social/web se activan por una acción explícita del usuario;
  sus límites y destinos se documentan en `PRIVACY_DATA_FLOW.md`.
- Ningún estado, texto, captura o log de UI debe revelar contraseñas, notas protegidas, números o
  datos personales innecesarios.

### Claridad antes que densidad

- Cada pantalla debe tener una acción principal reconocible y una jerarquía visual inequívoca.
- Las acciones secundarias se agrupan en barras, menús o superficies consistentes; no compiten con
  la tarea principal.
- Los estados del sistema se expresan con texto y semántica, además de color o iconos.
- La personalización nunca debe reducir legibilidad, contraste, tamaño táctil o comprensión.

### Integración Android predecible

- Los permisos se solicitan en contexto y siempre ofrecen una ruta de recuperación.
- Las acciones de Telecom, Contacts Provider, Calendar y Sharesheet respetan los patrones del
  sistema y no simulan capacidades ausentes.
- Back cierra primero la superficie transitoria o destino secundario actual y solo después abandona
  el flujo principal.

### Accesibilidad como requisito funcional

- TalkBack, texto grande, orientación horizontal y pantallas amplias forman parte del contrato de
  cada flujo, no son mejoras opcionales.
- Toda acción debe seguir siendo comprensible sin color, animación, sonido o vibración.
- Las preferencias de movimiento, fuente, escala y hápticos del usuario se respetan en todas las
  superficies que las consumen.

## 2. Arquitectura de información

La experiencia principal se organiza en hasta cinco pestañas dentro de un `HorizontalPager`. Los flujos
de detalle y herramientas se abren como destinos secundarios administrados por
`NavigationViewModel` y `SecondaryScreen`.

```mermaid
flowchart TD
    Entry[Inicio / onboarding] --> Main[Superficie principal]
    Main --> Favorites[Favoritos]
    Main --> Contacts[Contactos]
    Main --> History[Historial]
    Main --> Tools[Herramientas]
    Favorites --> Identity[Hoja de contacto o número]
    Contacts --> Identity
    History --> Identity
    Identity --> Detail[Detalle de contacto guardado]
    Main --> Dialer[Hoja persistente del marcador]
    Tools --> Productivity[Notas · Gastos · Pomodoro]
    Tools --> Protected[Contraseñas · contenido protegido]
    Tools --> Utilities[QR · Voz · Festivos · Paint]
    Tools --> Games[Juegos]
    Protected --> Auth[Biometría / PIN]
    Main --> Settings[Ajustes]
    Settings --> PhoneStatus[Estado del teléfono]
```

Las superficies del sistema pueden entrar sin recorrer la navegación principal. Deben restaurar el
contexto correcto y ofrecer una salida clara.

El onboarding tiene dos pasos: una bienvenida breve y una configuración guiada. La bienvenida
explica que las herramientas son opcionales y conserva los presets de herramientas (incluido el
modo personalizado) para elegirlas desde el primer uso; la misma selección permanece disponible
en Ajustes. La configuración incluye el acceso de alarmas exactas que necesitan los recordatorios
de cumpleaños, junto con el rol de teléfono, notificaciones y permisos de llamadas. Cada acción se
inicia con una pulsación explícita; si se pospone, la misma capacidad se recupera desde Estado del
teléfono sin ocultar los contactos ni mostrar un diálogo automático al entrar en la pantalla
principal.

Como en Messages M3 Expressive, cuatro siluetas Material **estáticas** enmarcan la bienvenida;
son las mismas que se ven al pasar de la configuración inicial al teléfono. Abajo hay una pareja de acciones: empezar o posponer. Empezar abre la misma
hoja al 90 % de la altura útil; en una ventana baja o con letra grande usa toda la altura útil.
En reposo ocupa el 10 % (normalmente al menos 80 dp); los botones pasan a una columna desplazable
si no caben. La lista y el pie de acciones tienen scroll independiente. Solo tras empezar se puede
arrastrar el asa hacia abajo; plegar, Atrás y girar el teléfono nunca solicitan acceso. Se restaura
el paso lógico, no la posición de un arrastre a medias. En Moderno el vidrio solo muestrea la
geometría de fondo; sin permiso de captura, capacidad de blur o efectos, la hoja es opaca.
Estado del teléfono retoma la misma iconografía y las filas conectadas; el rol de cribado de
llamadas sigue siendo opcional y separado del siguiente requisito.

```mermaid
flowchart LR
    System[Android] -->|tel: / rol de marcador| Dialer[Marcador]
    System -->|llamada entrante o activa| Calls[UI de llamada]
    Widget[Widgets] --> Favorites[Favoritos]
    Widget --> Notes[Notas]
    Shortcuts[Atajos] --> Destination[Destino solicitado]
    Destination --> Main[Estado de navegación compartido]
```

### Contrato de navegación

- `NavigationItem` define Favoritos, Contactos, Historial, Herramientas (opcional) y Ajustes.
  Ocultar Herramientas no quita Ajustes ni cambia la identidad de su página.
- `SecondaryScreen` representa destinos secundarios y debe actualizarse junto con su renderizado y
  sus pruebas cuando se agregue una ruta.
- Las pestañas conservan su posición de scroll y selección al abrir y cerrar destinos secundarios.
- Los deep links, widgets y atajos convergen en el mismo estado de navegación; no deben crear una
  segunda jerarquía paralela.
- Una pantalla secundaria usa `SecondaryTopBar` o un patrón equivalente con acción Back localizada.
- `NavigationViewModel` conserva una pila ligera de rutas secundarias y la dirección de transición.
  La flecha y Back usan `navigateBack`; guardar reemplaza el editor mediante `replaceSecondary`.
  Telecom conserva su cierre especial al destino principal. Se restauran rutas, identificadores y
  offsets; los datos de contactos o notas se vuelven a resolver, sin guardarlos en el estado de navegación.

## 3. Fundamentos visuales

La implementación canónica vive en
`core/designsystem/src/main/java/com/bookverse/contacts/ui/theme/ContactsAppTheme.kt`. Los nombres y valores de
este documento describen esa implementación; el código sigue siendo la fuente de verdad ejecutable.

### Color

Fun Phone ofrece cuatro esquemas de superficie:

| Esquema | Fondo | Superficie | Uso |
| --- | --- | --- | --- |
| Claro | gris azulado muy claro | blanco | experiencia diurna de alto contraste |
| AMOLED | negro | gris carbón | modo oscuro con fondo negro real |
| Gris oscuro | gris profundo | gris elevado | alternativa oscura con separación tonal |
| Dim | gris medio oscuro | gris aclarado | menor contraste luminoso sin perder legibilidad |

El color de acento es personalizable y funciona como semilla, no como color plano de uso universal.
`ContactsAppTheme` deriva roles contrastados y un container suave para que la preferencia permanezca
visible sin competir con el contenido. `MaterialTheme.colorScheme` es la API predeterminada para
fondos, superficies, contenido, contornos y estados.

La jerarquía es neutral-first: cards, headers, iconos decorativos, listas y acciones secundarias
usan roles de superficie; selección e indicadores usan `primaryContainer`/`onPrimaryContainer`; y
`primary`/`onPrimary` se reservan para la acción principal, foco y anclajes pequeños de identidad.
El color semilla exacto solo se usa en el selector y en barras Retro elegidas explícitamente.

Los colores funcionales existentes —aceptar/rechazar/finalizar llamadas, errores, badges y estados
de presupuesto— son tokens semánticos. Un color específico de dominio solo se añade al tema cuando
su significado es estable y reutilizable.

Reglas:

- No introducir `Color(0x...)` en pantallas o componentes si existe un token semántico equivalente.
- Consumir los roles derivados del tema; no recolectar ni propagar la semilla desde cada pantalla.
- No crear containers con `primary.copy(alpha = ...)`; usar `primaryContainer` para selección y
  superficies teñidas.
- Resolver el color de contenido con el par correspondiente (`onPrimary`, `onPrimaryContainer`) o
  una decisión explícita de contraste.
- Combinar error, éxito, alerta o selección con texto, forma, icono o semántica.
- Verificar estados normal, pressed, disabled, selected y focused en claro y en los tres modos
  oscuros.
- Los scrims deben conservar el foco visual y no ocultar información indispensable.

### Tipografía

`ContactsAppTheme` conserva la escala completa de Material 3 y aplica la familia seleccionada a
todos los roles tipográficos. `Fonts.kt` contiene las familias disponibles y es el catálogo
ejecutable.

- Usar roles de `MaterialTheme.typography`; evitar tamaños aislados salvo componentes de identidad
  ya establecidos.
- Mantener una jerarquía consistente: títulos para contexto, body para contenido y labels para
  controles o metadatos.
- La escala configurada por el usuario multiplica la escala del sistema; ninguna pantalla puede
  asumir `fontScale == 1.0`.
- Las fuentes decorativas no justifican truncar acciones, reducir targets ni forzar una sola línea.
- Números críticos —teléfono, temporizadores, puntuaciones— deben priorizar legibilidad y alineación
  sobre ornamentación.

### Espacio, forma y elevación

- Partir de la escala y shapes de Material 3 y del ritmo ya usado por componentes compartidos.
- Usar espaciado consistente entre elementos equivalentes; evitar offsets negativos o valores
  arbitrarios para corregir una pantalla concreta.
- Las superficies elevadas comunican agrupación, selección o modalidad. No añadir sombra solo como
  decoración.
- Respetar edge-to-edge, `WindowInsets` y áreas del sistema. El contenido primario no puede quedar
  bajo barras, cutouts o navegación gestual.
- Preferir layouts fluidos con `weight`, restricciones o grids adaptables frente a anchos y alturas
  fijos.

### Iconografía

- Reutilizar primero Lucide y Material Icons ya incluidos.
- Un icono accionable requiere descripción localizada o semántica equivalente. Los iconos
  puramente decorativos usan `contentDescription = null`.
- No mezclar estilos visuales dentro del mismo grupo de acciones.
- Las acciones críticas no se representan únicamente con un símbolo ambiguo; deben incluir texto,
  tooltip, diálogo o contexto suficiente.

## 4. Componentes y patrones

Antes de crear una variante, revisar `ui/components/` y las implementaciones de pantallas similares.
La duplicación visual debe resolverse ampliando un componente compartido cuando el comportamiento
sea realmente común.

| Patrón | Referencia | Contrato principal |
| --- | --- | --- |
| Barra principal | `MainTopBar` | título, conteo y acciones coherentes con el estilo de acento |
| Barra secundaria | `SecondaryTopBar` | Back localizado, título por estilo y acciones contextuales |
| Acciones de barra | `HeaderButtonGroup` y `ActionPillScope` | targets accesibles y contraste sobre acento/superficie |
| Navegación principal | `MainTabNavigationBar` | hasta cinco destinos, selección visible y labels localizados |
| Feedback breve | `AppSnackbarHost` / `AppSnackbarState` | mensaje accionable, no bloqueante y sin datos sensibles |
| Permisos | `PermissionBanner` / `PermissionRationaleDialog` | propósito, consecuencia y ruta de recuperación |
| Confirmación | `ConfirmDialog` | verbo específico y énfasis correcto para acción destructiva |
| Selección | chips, badges y barras de filtro | estado anunciado y no dependiente solo del color |
| Contenido agrupado | cards, listas y grids compartidos | jerarquía, keys estables y comportamiento con texto grande |
| Autenticación | diálogos biométricos y PIN | no filtrar contenido antes del éxito ni conservarlo visible |

### Barras y acciones

- Usar `MainTabPageScaffold` en las pestañas y `SecondaryTopBar` en destinos con regreso.
- Un solo marco contiene el título, las acciones y, cuando procede, la búsqueda. Moderno toma como
  referencia [Messages-m3 Expressive](https://github.com/Yanis0alpha/Messages-m3/tree/d857e9046f6cb130b6ae0556fd8cf93d64c26628):
  un dock de cristal a ras de los bordes superiores, con dos esquinas inferiores de 32 dp, contorno
  fino y sombra. Los controles interiores respetan los insets y no superan los 840 dp de ancho.
  Minimal y Retro mantienen el marco flotante separado de los bordes.
  Las acciones relacionadas forman un grupo horizontal conectado (huecos de 2 dp) con un target
  de 48 dp por botón; si falta ancho, el grupo permite desplazarse sin borrar el título ni ocultar Atrás.
  Seleccionar contactos o llamadas usa el mismo encabezado compacto con Cancelar, Seleccionar todo y Borrar.
- Retro conserva la semilla como contenedor; Minimal usa un título pequeño y superficie neutra.
  Moderno sitúa la búsqueda o las acciones sobre el título centrado. Las pestañas comparten la misma
  barra incluso durante una selección. La flecha secundaria resuelve primero el teclado y después la búsqueda.
- Limitar las acciones visibles a las más frecuentes. El resto va a overflow o a una superficie
  contextual.
- El título no debe desaparecer para acomodar acciones; con texto grande se permite reflujo,
  reducción de densidad o traslado de acciones.

`MainTabHeaderHost` mantiene un único marco fuera del pager. Cada pestaña aporta su título,
contador y controles mientras está compuesta; solo se muestran y reciben foco los de la pestaña activa.
El alto de las dos filas depende de los insets y la escala de texto, no del contenido de la pestaña.
Cada lista o cuadrícula reserva el alto medido. Los filtros y los avisos de permisos son de la página;
los avisos se desplazan con la lista para no taparla en ventanas bajas. Ni las barras principales ni
las secundarias crecen al tirar de una lista o al cambiar de dirección. El detalle de contacto usa
un título genérico localizado; el nombre pertenece al contenido de identidad, no al encabezado.
Su sección de origen solo aparece cuando hay cuentas visibles. Una lista nula, vacía o compuesta
solo por cuentas excluidas no muestra un selector vacío; el contador y la hoja comparten la misma
lista filtrada y sin duplicados.

### Listas, grids y formularios

- Los elementos lazy usan keys estables cuando representan datos durables.
- Empty, loading y error ocupan la región de contenido y mantienen disponible la navegación.
- Los formularios muestran labels persistentes, errores cercanos al campo y una acción de envío
  inequívoca.
- El teclado, selección de texto y autofill no deben romper acciones nativas esperadas.
- Ajustes presenta categorías plegables, abiertas al inicio, en una cuadrícula adaptativa de
  columnas independientes. Cada grupo vertical tiene esquinas exteriores de 24 dp e interiores
  de 4 dp: primera fila redonda arriba, última abajo, interiores casi planas y fila única redonda.
  La búsqueda conserva las categorías y recalcula las esquinas sólo con las opciones visibles.
- Historial usa la misma geometría de grupos. Las fechas ocupan todo el ancho; las llamadas se
  distribuyen en columnas según el espacio y la escala de texto. Cada columna redondea su propia
  primera y última fila aunque la última línea esté incompleta.
- En Moderno, una sola hoja de siluetas tonales pertenece a la ventana, no a cada pestaña,
  ficha u hoja de identidad. Su geometría no depende del destino ni del desplazamiento. Las fotos y sus iniciales comparten una máscara
  por identidad (gema, trébol o galletas con distintos lóbulos), sin modificar la foto. Son las
  mismas siluetas que recortan las placas de iconos y asoman, más grandes y giradas, por el borde.
  Los contornos son datos vectoriales **oficiales** de [Material Components for Android 1.14.0](https://github.com/material-components/material-components-android/tree/66c334b7946dabf33adfe1a2b7cad6bcaa4ea3ad/lib/java/com/google/android/material/shape/res/drawable),
  no aproximaciones ni llamadas a `MaterialShapes.toShape()` de otra BOM. `MaterialShapePaths`
  conserva los trazados originales (Apache-2.0); `MaterialSilhouette` quita el margen de exportación
  y escala una copia para cada máscara, sin deformar el contorno ni la foto.
  Los estados vacíos usan una de estas placas sobre el título y se pueden desplazar con letra grande.
  El papel puede verse en los márgenes de los editores; no sustituye al lienzo, la cámara,
  las superficies de autenticación ni la interfaz de llamada.
- Los grids deben responder al ancho disponible; el número configurable de columnas nunca puede
  producir targets ilegibles o inaccesibles.

### Diálogos, sheets y feedback

- Un toque en un contacto de la agenda o de favoritos abre `ContactActionSheet`; desde allí se abre
  la ficha completa. Los accesos directos a la ficha y al perfil siguen siendo directos. Historial
  abre la misma hoja para el contacto o número de ese día. La identidad y los botones conectados
  comparten una cápsula; en pantallas estrechas, los botones pasan debajo del nombre sin salir de ella.
  En un teléfono alto se centran el retrato y la identidad; en paisaje se mantiene un encabezado corto.
  El cristal de la cápsula solo toma muestras del fondo geométrico de esa misma hoja, nunca de
  fotos, controles o contenido de la ventana que queda detrás.
  Con varios números se elige uno en la misma hoja; sin número no se habilitan llamadas o chats.
  Tocar una entrada del historial de la hoja permite editar el número antes de marcar.
- Un diálogo se reserva para decisiones bloqueantes, autenticación o confirmación de riesgo.
- Un snackbar comunica resultados recuperables o confirmaciones breves.
- No apilar diálogos. Cerrar o resolver la superficie actual antes de presentar la siguiente.
- Los errores explican qué ocurrió y qué puede hacer la persona; evitar códigos internos como copy
  principal.
- Toda acción destructiva nombra el objeto afectado y distingue claramente cancelar de confirmar.

## 5. Estados de experiencia

Las pantallas con datos asíncronos o durables representan explícitamente los estados aplicables:

| Estado | Comportamiento esperado |
| --- | --- |
| Loading | mantiene estructura estable y evita acciones sobre datos incompletos |
| Empty | explica el estado y ofrece la siguiente acción pertinente |
| Content | prioriza la tarea principal y conserva selección/scroll cuando corresponda |
| Recoverable error | informa, permite reintentar o cambiar configuración y conserva datos válidos |
| Limited mode | explica la capacidad ausente sin convertir el permiso en una pantalla bloqueante |
| Locked | oculta datos protegidos hasta completar biometría o PIN |
| Offline | diferencia contenido cacheado, ausencia de red y función no habilitada |

Los eventos transitorios —navegación, mensajes y solicitudes de permiso— no deben persistirse como
estado durable consumible varias veces. Sigue el contrato de estado y efectos descrito en
`QUALITY_RELEASE_GATES.md`.

## 6. Interacción, movimiento y hápticos

- Las transiciones expresan continuidad entre pestañas, destinos y estados; no retrasan una acción
  crítica ni bloquean input.
- Respetar `AnimationSpeed`, `TransitionType` y las preferencias de vibración disponibles en
  `AppSettingsViewModel`.
- La vibración refuerza una acción, nunca sustituye feedback visual o semántico.
- Acciones irreversibles requieren confirmación o una reversión explícita cuando sea viable.
- Deshabilitar un control debe incluir una razón detectable por el usuario cuando no sea obvia.
- Las llamadas entrantes y activas priorizan legibilidad, targets grandes y respuesta inmediata por
  encima de animaciones decorativas.

## 7. Accesibilidad y layouts adaptables

Los gates completos están en `QUALITY_RELEASE_GATES.md`. Como mínimo, toda pantalla nueva o
modificada debe cumplir:

- targets accionables de al menos 48 dp;
- acción principal usable con escala de fuente del 200 %;
- labels localizados, roles y estados correctos para TalkBack;
- orden de foco equivalente al orden de lectura visual;
- contraste verificable en claro y oscuro;
- información de estado expresada por más de un canal;
- soporte de portrait, landscape y split screen sin perder acciones;
- soporte de anchos compactos, medios de 600–839 dp y expandidos de 840 dp o más;
- ausencia de contenido atrapado bajo system bars o fuera del viewport.

Las capturas de `screenshots/` ilustran la aplicación publicada, pero no son especificaciones
normativas. El código, este sistema de diseño y los gates de calidad prevalecen si una captura queda
desactualizada.

## 8. Localización y contenido

- El baseline de copy es `values/strings.xml` en inglés; español, alemán, francés y portugués deben
  conservar paridad de claves, plurales, arrays y placeholders.
- No hardcodear texto visible en Kotlin.
- Redactar títulos breves, botones con verbos concretos y errores orientados a recuperación.
- Fechas, horas, números, monedas y plurales usan formatters y recursos localizados.
- Diseñar con la traducción más larga: una interfaz válida solo en inglés no está terminada.
- El tono es directo, respetuoso y calmado, especialmente en permisos, fallos, seguridad y llamadas.

## 9. Checklist de contribución UI/UX

### Antes de implementar

- [ ] La necesidad y la acción principal están definidas.
- [ ] Se revisaron componentes y pantallas equivalentes.
- [ ] Se identificaron estados, permisos, contenido protegido y rutas de recuperación.
- [ ] La solución contempla texto grande, TalkBack y anchos compact/medium/expanded.

### Durante la implementación

- [ ] Se usan tokens semánticos, tipografía y componentes compartidos.
- [ ] El estado tiene un único propietario y los efectos transitorios no son durables.
- [ ] Todos los textos y descripciones accionables están localizados.
- [ ] Back, teclado, system bars, selección y rotación mantienen un comportamiento predecible.
- [ ] Los datos sensibles permanecen ocultos antes de autenticar y no aparecen en logs.

### Antes de entregar

- [ ] Se revisaron claro, AMOLED, gris oscuro y dim cuando el cambio usa color o superficies.
- [ ] Se verificaron estados loading, empty, content, error y limited/locked aplicables.
- [ ] La acción principal funciona con TalkBack y texto al 200 %.
- [ ] Se ejecutaron los gates proporcionales de `AGENTS.md` y `QUALITY_RELEASE_GATES.md`.
- [ ] La entrega documenta pruebas realizadas, riesgos y validaciones manuales pendientes.

## 10. Mantenimiento del sistema

- Actualiza este documento en el mismo cambio que introduzca un patrón visual, token o contrato de
  interacción nuevo.
- No registres aquí números de versión de la aplicación o dependencias volátiles; referencia sus
  fuentes ejecutables.
- Una excepción de diseño debe incluir motivo, alcance y criterio para no propagarse como patrón.
- Cuando documentación y comportamiento difieran, verifica primero el código y los gates; corrige
  el documento o la implementación dentro del mismo cambio según cuál represente la decisión
  vigente.

## Upgrade contract — 2026-11-03

Surfaces use neutral container roles across all four themes. AMOLED pairs true black with
`#2C2C2E` cards; dark-gray and Dim preserve increasing luminance without the previous blue cast.
`surfaceContainerLowest/Low/High/Highest`, outlines and content roles are derived together and
covered by contrast checks. User-selected accents and fonts remain intact.

## Contrato Moderno — 2026-11-08

`AccentBarStyle.MODERN` es el valor inicial. `ModernAppearanceMigration` lo activa una sola vez,
en la misma transacción DataStore que su marca local, antes de mostrar la interfaz principal.
La migración conserva las demás preferencias. Elegir un estilo o importar preferencias marca la
migración como aplicada; la elección no se vuelve a sobrescribir. El backup conserva los tres
estilos, la semilla manual, la variante oscura y, desde la versión 4 de la copia, las preferencias
de color del sistema y de cristal. Importar una copia anterior no requiere estos campos.

En Android 12+ **Colores del fondo de pantalla** usa el esquema dinámico completo de Android
(claro u oscuro), incluidos los roles secundarios, terciarios, de superficie y de contraste.
Mientras está activo, se oculta el selector manual sin borrar su semilla. En Android 10–11 se
sigue usando el color manual. El tema Moderno usa `MaterialExpressiveTheme` de Material 3;
Minimal y Retro mantienen `MaterialTheme`. La app elige el tema en el límite de la Activity, no
al componer un destino.

`SharedScreenPaper` pinta el color base y los motivos **una vez por ventana**, detrás del
onboarding, de la navegación y de sus transiciones. Cambiar de pestaña, carpeta o sección no
cambia la semilla, posición, escala ni rotación del papel. `AppScreenScaffold` deja el fondo
transparente sobre ese papel y registra solo el contenido permitido de la página visible. Los
encabezados, la navegación, los menús flotantes y la hoja del marcador nunca son parte de su
propia fuente. El contenido reserva al final la altura medida del dock y del asa. La referencia
visual es la [rama Expressive de Messages](https://github.com/Yanis0alpha/Messages-m3/tree/d857e9046f6cb130b6ae0556fd8cf93d64c26628);
las implementaciones de Haze y Material 3 de Phone están fijadas en `gradle/libs.versions.toml`.

Hay dos materiales regulables por separado:
- **Docks y hojas**: muestran la escena autorizada bajo el control, con un radio de referencia
  de 25 dp. La cabecera principal tiene tinte del 30 %; la navegación y las hojas usan por
  defecto el 60 %. Las hojas modales modernas tienen esquinas de 32 dp y scrim del 18 %.
- **Tarjetas**: las placas de listas, rejillas y paneles pueden tomar una copia filtrada del
  papel, **no de otras filas**. El filtro se prepara a tamaño de ventana y cada placa recorta
  su región. Los huecos muestran el original nítido; los textos, fotos y controles se dibujan
  después del filtro. Durante una transición de panel se usa solo el tinte sobre el fondo fijo.
  Desactivar el desenfoque no desactiva la opacidad de las tarjetas permitidas. Ambos deslizadores
  van del 30 al 95 % en pasos de cinco. La selección y los controles de seguridad siguen siendo sólidos.

Ajustes › Efectos de cristal separa el **modo** (Automático, Activado, Desactivado) del **motor**
(Textura, Android, Haze o Liquid Glass). Textura aplica un filtro separable AGSL; Android, el
`BlurEffect` de plataforma; Haze, su desenfoque; Liquid Glass, un prefiltrado y refracción en
los bordes. Haze es el valor predeterminado. En Android 12, Textura usa el filtro de plataforma
y Liquid Glass usa Haze. Automático reserva refracción para clase de rendimiento multimedia
12 o superior; en gama media permite blur y en gama baja no registra fuentes. Android 10–11,
el ahorro de batería, los dispositivos de poca memoria y las ventanas no visibles no capturan.
Editores protegidos, cámara, pintura, juegos activos y llamadas tampoco registran contenido.
`ProtectedScreenHost` conserva autenticación y `FLAG_SECURE`: volver a bloquear elimina el
contenido sensible de la composición y su capa; la geometría decorativa no contiene datos.

Las pantallas con búsqueda declaran `AppBarSearchAction`: los tres estilos muestran una barra
Material 3 (`DockedSearchBar`) dentro del mismo marco. En Moderno se lee primero la búsqueda y
luego el título centrado; en Minimal y Retro se conserva el orden anterior. Tanto la entrada como el campo
editable muestran una lupa en una galleta tonal de seis lóbulos; no es un segundo botón. El área mínima
es de 56 dp y crece con la fuente. El destino conserva la consulta, el foco y los resultados en su
contenido, sin abrir otro panel ni cambiar la altura del encabezado. En Moderno la búsqueda no recaptura el fondo: sobre el vidrio de la cabecera aplica un tinte del 68 %, o del 78 % al recibir foco. Sin vidrio se mantiene opaca. Los selectores en diálogo conservan
`SearchFieldSurface` y no capturan otras ventanas.
La barra no consume el desplazamiento del contenido. `AppBarStateRegistry` conserva solo offsets
de listas por ruta/carpeta; nunca guarda búsquedas ni campos de formularios. Las pestañas conservan
sus estados al volver desde un detalle. `MainTabPagerSync` coordina el toque en el dock con la ruta y el
indicador. Un arrastre horizontal de la página no cambia de pestaña. Las transiciones conservan sus tipos, invierten la dirección al volver y
respetan la velocidad elegida y la escala de animaciones del sistema.
En Moderno, al tocar otro destino el contenido baja a 0,88× en 180 ms, el pager salta a la página
elegida y crece en 280 ms (a velocidad normal). El papel, la cabecera y el dock inferior no se escalan ni se deslizan. Las carpetas de Notas y
Contraseñas y las secciones de Gastos cambian por sus controles, no por arrastre lateral. El
scroll vertical, la edición, el reordenamiento, las fotos, los meses y los juegos conservan sus gestos.
El título y la sugerencia de búsqueda se escriben por caracteres completos (22 ms por carácter,
14 ms al borrar). La pestaña activa retoma el texto visible de la anterior, incluso si se cambia de
destino antes de terminar. TalkBack siempre recibe la etiqueta entera. Los grupos conectados emplean un muelle sin
rebote, ajustado a la velocidad del usuario. Los iconos de estado vacío entran con opacidad,
rotación (−8°) y escala (0,72×) sobre un muelle suave; el cambio de altura de una fila de Ajustes
usa el muelle sin rebote. La bienvenida conserva su curva enfatizada. La escala Android no se
multiplica dos veces. OFF o escala cero omiten el
movimiento sin quitar las acciones. Los destinos secundarios animan su contenido, no el papel.

Las pestañas principales comparten una `NavigationBar` Material 3 flotante. Moderno usa esquinas
exteriores de 32 dp, sombra y un icono relleno para el destino activo; los demás usan contornos.
El indicador conserva `primaryContainer`/`onPrimaryContainer`. Los grupos conectados ensanchan el
botón pulsado y ceden espacio visual en los vecinos, sin desplazar sus targets. Con movimiento
desactivado, se mantiene el feedback Material sin estiramiento.
En reposo, el asa del marcador queda **debajo** de la barra, por encima de la navegación del
sistema. Ocupa el 10 % de la altura disponible (mínimo táctil de 48 dp). Al tocarla o arrastrarla
hacia arriba, la hoja (`BottomSheetScaffold`) sube **por delante** de las pestañas hasta el 70 %.
La barra conserva su sitio detrás de la hoja; vuelve a ser interactiva al replegarla.
El asa se ensancha desde el centro para revelar cuatro botones conectados: Llamar, WhatsApp,
Borrar y Añadir contacto. La etiqueta se desvanece y el teclado entra justo después de los botones.
El movimiento sigue el arrastre en ambos sentidos; con las animaciones desactivadas se alterna
entre ambos aspectos sin interpolación. Una pulsación larga en Borrar vacía el número. Las acciones permanecen
en el encabezado al desplazar el teclado; en pantallas estrechas el grupo permite desplazamiento
horizontal sin ocultar las etiquetas. La hoja conserva el editor nativo sin selector ni prefijo de país,
pero no muestra ni consulta sugerencias, coincidencias o contactos recientes. El marcador independiente
sí conserva sus resultados. Deslizar hacia abajo o pulsar Atrás repliega la hoja sin cambiar de
pestaña ni borrar el número. La hoja no se superpone a los editores, al onboarding ni a las llamadas.

Cada tecla tiene una cápsula en reposo. Al apoyar el dedo, su perímetro se interpola hasta una
silueta Material propia de la tecla (p. ej., 3: trébol de ocho hojas; 5: sol). Al soltar o cancelar
vuelve desde el punto alcanzado. Un toque más breve que un fotograma recibe un pulso visual sin
diferir la escritura. Los números, las letras y el buzón no se deforman. El rectángulo táctil de
al menos 48 dp no cambia. OFF o escala de sistema cero cambian de estado sin interpolación.
La vibración, el toque, la pulsación larga y el inicio/fin de DTMF no dependen de un frame. El
mismo componente sirve en la hoja, en el marcador independiente y durante una llamada; en esta
última nunca se activa la captura de fondo.

`LiquidGlassSurface` reutiliza el desenfoque de 25 dp para los FAB y el panel independiente, con
reflejos direccionales y sombra discreta. Los reflejos se concentran en dos zonas opuestas; nunca
dibujan un aro uniforme ni un segundo círculo interior. Las cabeceras secundarias usan esquinas
inferiores de 28 dp y el mismo material neutro que las hojas.
El cristal flotante claro usa `surfaceContainerHigh` con menos tinte y una absorción tonal amplia;
la reflexión y el volumen siguen siendo visibles sobre fondos uniformes, incluso blancos. Ese
acabado se aplica también al fallback sólido y mantiene los controles fuera de la capa óptica.
Las listas de Notas, Contraseñas y el inicio de Gastos desplazan contenido por detrás del encabezado.
Los filtros, progreso de operaciones y secciones permanecen fijos en `topBarFooter`.
Al elegir Liquid Glass en un equipo compatible con Android 13+, un shader AGSL refracta únicamente el fondo en los bordes; iconos y nombres quedan
fuera de esa capa. Android 12 conserva blur y reflejos. Las condiciones de fallback mantienen una
superficie sólida y desactivan la refracción. El shader se compila una vez por superficie y sus
uniforms solo cambian con el tamaño/densidad; no existe una animación ambiental permanente.
`ModernFloatingActionButton` se conserva para las acciones de creación de Notas, Contraseñas y Gastos.
El icono permanece nítido fuera de la capa óptica. Los menús flotantes de Notas y Contraseñas se dibujan en `contentOverlay`
de `AppScreenScaffold`, como hermanos del contenido capturado. Nunca forman parte de su propia
fuente de blur. La lista de Contraseñas y los Gastos bloqueados crean esa fuente únicamente dentro
del contenido autenticado; al bloquearse se elimina la composición y su capa óptica. Los editores
protegidos y las demás rutas excluidas conservan la superficie sólida con reflejos, incluso si
heredan una captura de un contenedor superior.
Los grupos Modernos usan esquinas de 24 dp y los controles accionables conservan un mínimo de 48 dp.

Apariencia edita un borrador local con una vista previa conjunta y datos ficticios. Solo Aplicar
escribe sus valores en una transacción; Cancelar descarta el borrador. Se conservan las 27 semillas
y se añaden salvia `#748873`, petróleo `#276C76`, terracota `#B76E56`, malva `#9473A6`, arena
`#AA8C62` y grafito `#62666D`. Los roles y contrastes se siguen derivando en `AccentPalette`.
Las 27 fuentes se agrupan por familia y se destacan Sistema, Inter, Manrope, Roboto y Noto Sans.
Inter y Manrope incluyen fuentes variables locales con pesos 400/500/600/700, procedentes de
Google Fonts (directorios `ofl/inter` y `ofl/manrope`); licencias en `assets/font-licenses`.
La escala tipográfica se aplica una sola vez sobre la de Android, sin recrear la navegación.

La revisión en dispositivo se realiza con Appium MCP o ADB. La evidencia de emulador no sustituye
los gates físicos de fluidez, 60/120 Hz y llamadas. El presupuesto p90 ≤ 24 ms permanece vigente.

Los enlaces telefónicos entregan destino e input en una sola actualización de `NavigationViewModel`,
antes de que termine la carga inicial. Los intents nuevos sustituyen el número incluso si el marcador
ya está abierto. Recrear la Activity no vuelve a aplicar el enlace sobre una edición del usuario.
El número vive solo en memoria del ViewModel; el estado guardado conserva únicamente rutas. Un intent DIAL
sin datos abre el marcador vacío. Ningún enlace inicia una llamada por sí solo.
El marcador usa los caracteres marcables escritos: no antepone un indicativo a un número local, a
un `00…`, a un `+…` ni a un código de servicio. El selector del formulario de contactos no cambia.
La entrada anima solo el tramo añadido o reemplazado, también al pegar, sin posponer la acción,
recrear el campo ni desplazar la selección. Los enlaces dejan el cursor al final.

Main lists, grids and Settings scroll behind the status bar when the Minimal app bar collapses.
A translucent gradient protects the system icons in that state. While the app bar is visible,
its background extends through the status inset. Pinned filters have an opaque background.
Retro fills the status inset with the same accent as the app bar, including when it collapses.
The activity sets the system icon contrast. Font scaling is applied once at the activity theme.

The social modal starts with Facebook home; switching platforms loads their home before a user is
entered. A network home is not a selectable profile. Loading, invalid input, provider failure,
retry and external opening are visible states. Headers stay available while modal content scrolls
at large font scales or in landscape.

Protected destinations use immediate session locking and secure window ownership through animated
transitions. Cancelled authentication cannot execute an old pending action. Restorable vault/note
editor state is encrypted and is exposed only after authenticating again.

## Contrato Arcade de Juegos — 2026-11-18

El catálogo de Juegos usa una metáfora de máquina arcade retro sin salir del sistema: conserva
`AppScreenScaffold`, `SecondaryTopBar` fija, el acento derivado, la fuente y su escala. En
Moderno la cuadrícula se desplaza por detrás del encabezado de cristal.

- Cada juego es una máquina: marquesina en `primaryContainer`/`onPrimaryContainer` con el título en
  mayúsculas y un filo de acento liso, pantalla CRT con bisel negro, scanlines y reflejo
  (`crtScanlines`), y un panel con el récord del juego. La decoración se limita a ese filo, la
  barra corta bajo los títulos de diálogo y las viñetas de sección; no se usan filas de puntos.
  La máquina completa es un único botón con etiqueta de acción localizada; el título conserva su
  forma original para TalkBack.
- El marcador superior resume partidas, juego favorito y juegos probados, y abre el dashboard.
  Recientes es un carrusel de máquinas horizontales con indicador de nivel decorativo.
- La cuadrícula usa columnas adaptables de 156 dp mínimo; marquesinas de dos líneas mantienen la
  misma altura por fila con texto grande, en landscape compacto y en ventanas divididas.
- Los récords muestran la métrica de cada juego (puntuación, tiempo, movimientos o victorias) con
  números localizados y cifras tabulares.
- Instrucciones, configuración y opciones de los juegos comparten `ArcadeDialogHeader`, un panel de
  pantalla desplazable y `ArcadePlayButton` con `primary`/`onPrimary`. La selección usa
  `primaryContainer`; no se crean containers con `primary.copy(alpha = ...)`.
- El negro del bisel y las scanlines pertenecen al arte de las pantallas CRT, que siempre es oscuro;
  no se propagan como color de superficie a otras pantallas.

## Contrato de formularios y herramientas planas — 2026-11-19

El formulario de contacto/perfil y Pomodoro siguen el lenguaje del detalle de contacto: sin cards
por sección ni containers teñidos. Las secciones se separan con `DetailSectionDivider` y
`DetailSectionHeader`; los campos llevan un icono neutro en el gutter de 24 dp (`DetailRow` y sus
medidas) y las acciones de selección son filas `DetailRow` con título y valor.

- El formulario muestra el avatar con un botón de texto Añadir/Cambiar foto y una barra inferior
  fija con Cancelar (contorno) y Guardar (`primary`/`onPrimary`). El error de nombre aparece tras
  editar el campo, no al abrir un formulario vacío.
- `TextField` usa `outline` y `onSurfaceVariant` sin foco y no rellena el estado de error.
- Pomodoro usa un anillo fino (`primary` sobre `outlineVariant`) con cifras tabulares, un indicador
  del ciclo hasta el descanso largo, métricas separadas por un divisor y controles circulares con
  etiqueta visible: Pausar/Reanudar en `primary` y Reiniciar/Saltar en superficie neutra.
