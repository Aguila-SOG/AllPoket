# Preguntas frecuentes

??? question "He abierto la aplicación y la pantalla Cartas está vacía. ¿Qué pasa?"
    La primera vez, AllPoket descarga todas las cartas de Internet y tarda unos segundos. Espera un poco: la rejilla se rellena sola. Si aparece el aviso *Error: no se pudieron cargar las cartas*, comprueba tu conexión a Internet y vuelve a abrir la aplicación.

??? question "Algunas cartas aparecen como un marco gris con su nombre. ¿Es un error?"
    No. Esas cartas no tienen imagen en la API de TCGdex, o la imagen todavía se está descargando. El marco gris mantiene la rejilla alineada.

??? question "Ha salido una expansión nueva y no aparecen sus cartas."
    AllPoket guarda las cartas en una caché para no descargarlas cada vez. Para actualizarla, cierra la aplicación, borra la carpeta `.allpoket/cache` de tu usuario y vuelve a abrirla: se descargarán todas las cartas de nuevo (consulta [Instalación](instalacion.md#los-datos)).

??? question "¿Por qué no puedo añadir más cartas a mi mazo?"
    Porque ya tiene 20 cartas, que es el máximo. Quita alguna haciendo clic sobre ella en la parte izquierda del editor.

??? question "¿Por qué no puedo añadir una tercera copia de una carta?"
    Un mazo puede tener como máximo 2 cartas con el mismo nombre, aunque sean de expansiones o rarezas distintas.

??? question "Pulso Guardar y no pasa nada."
    Mira el aviso amarillo de la cabecera: el mazo no tiene nombre o ya existe otro mazo con ese nombre. Las mayúsculas no cuentan: *Darkrai* y *darkrai* se consideran el mismo nombre.

??? question "¿Tengo que guardar antes de cerrar?"
    Solo si estás editando un mazo: pulsa **Guardar** en el editor. Una vez guardado, el mazo queda en el disco al momento y no se pierde al cerrar.

??? question "¿Por qué la papelera está en gris?"
    Porque no tienes ningún mazo que borrar. Crea uno con la ficha **+**.

??? question "¿Cómo salgo del modo borrar sin borrar nada?"
    Pulsa otra vez la papelera. También puedes pulsar un mazo y elegir **Cancelar** en la pregunta de confirmación.

??? question "¿Se puede deshacer el borrado de un mazo?"
    No. Por eso la aplicación pide confirmación antes de borrar.

??? question "¿Cómo hago una copia de seguridad de mis mazos?"
    Copia el fichero `mazos.json` de la carpeta `.allpoket` de tu usuario a otro sitio. Para restaurarla, cierra la aplicación y sustituye el fichero por la copia.

??? question "Aparece el aviso *Error: no se pudieron leer los mazos*."
    El fichero `mazos.json` está dañado o no es un JSON válido (por ejemplo, porque se ha editado a mano). La aplicación arranca con la lista vacía. Restaura tu copia de seguridad, o corrige o borra el fichero, y vuelve a abrirla.

??? question "¿Puedo usar AllPoket sin Internet?"
    Sí, después de la primera vez: las cartas se cargan desde la caché. Solo se verán las imágenes que ya se hayan mostrado alguna vez con conexión.

??? question "¿Cómo abro la ayuda?"
    Pulsa **F1** para abrir el apartado del manual de la pantalla que estás viendo, o el botón circular **?** de abajo a la derecha para elegir cualquier página de la documentación. Se abre en tu navegador y funciona sin Internet.

??? question "Pulso F1 y aparece *No se pudo abrir la ayuda*."
    La aplicación no encuentra la documentación generada. Si estás programando, genera el sitio con `mkdocs build` (o `zensical build`) y vuelve a compilar con Maven, que lo copia dentro de la aplicación (consulta [Arquitectura](arquitectura.md#ayuda-integrada)).

## Glosario

| Término | Significado |
| --- | --- |
| Carta | Carta de Pokémon TCG Pocket: un Pokémon o una carta de entrenador |
| Mazo | Conjunto de hasta 20 cartas que se usa para jugar |
| Expansión | Colección de cartas que salen juntas, por ejemplo A1 *Genes Formidables* |
| PS | Puntos de salud de un Pokémon |
| Tipo | Tipo de energía de un Pokémon: Planta, Fuego, Agua, Rayo, Psíquico, Lucha, Oscura, Metálica, Dragón o Incolora |
| Rareza | Lo difícil que es conseguir la carta: de uno a cuatro diamantes, de una a tres estrellas, brillante o corona |
| Retirada | Energías que hay que descartar para cambiar el Pokémon activo por otro |
| Pokédex | Número del Pokémon en la Pokédex nacional |
| Caché | Copia en el disco de las cartas e imágenes descargadas, para no tener que descargarlas otra vez |
| TCGdex | Web pública de la que AllPoket descarga los datos y las imágenes de las cartas |
| JSON | Formato de texto en el que la aplicación guarda los mazos y la caché |
