# Arquitectura

Esta página es para programadores: explica cómo está organizado el código. El detalle de cada clase y método está en la [Referencia API](apidocs/index.html), generada con Javadoc a partir de los comentarios del código.

## Tecnologías

| Tecnología | Versión | Para qué |
| --- | --- | --- |
| Java | 21 | Lenguaje |
| JavaFX (controls, fxml) | 21.0.5 | Interfaz gráfica |
| Gson | 2.11.0 | Leer el JSON de la API y leer y escribir la caché y los mazos |
| `java.net.http.HttpClient` | (del JDK) | Peticiones a la API de TCGdex y descarga de imágenes |
| JUnit | 5.14.4 | Pruebas unitarias (`mvn test`) |
| Maven | 3.8 o superior | Compilar, ejecutar (`mvn javafx:run`) y generar el Javadoc |
| API de [TCGdex](https://tcgdex.dev) | v2 | Datos e imágenes de las cartas |

## Patrón MVVM

La aplicación sigue el patrón **MVVM** (Modelo – Vista – ViewModel). Cada capa está en su propio paquete:

| Paquete | Capa | Responsabilidad |
| --- | --- | --- |
| `es.vereda.allpoket` | Arranque | `App` crea el modelo, los repositorios, el ViewModel y la vista principal, y los conecta. `Launcher` es la clase que se ejecuta desde IntelliJ |
| `es.vereda.allpoket.models` | Modelo | `Card`, `Attack`, `Ability`, `CardSet`: datos de las cartas. `Deck` y `DeckRegistry`: mazos y **sus reglas** |
| `es.vereda.allpoket.repositories` | Acceso a datos | `TcgdexCardRepository` (API), `CachedCardRepository` (caché en disco), `JsonDeckRepository` (fichero de mazos) |
| `es.vereda.allpoket.viewModels` | ViewModel | `AllPoketViewModel`: estado de todas las pantallas en propiedades observables y sus acciones |
| `es.vereda.allpoket.controllers` | Vista | Controladores de los FXML: solo enlazan controles y reenvían acciones |
| `es.vereda.allpoket.views` | Vista | Piezas dibujadas por código: `CardGraphics`, `CardDetailView`, `ImageCache` (caché de imágenes) y `HelpBrowser` (abre la ayuda) |

```mermaid
flowchart LR
    V["Vista<br/>FXML + controlador"] -- "binding de propiedades<br/>y llamadas a métodos" --> VM["AllPoketViewModel"]
    VM -- "reglas de los mazos" --> M["Deck / DeckRegistry<br/>(modelo)"]
    VM -- "loadAll / loadDetail" --> CR["CachedCardRepository"]
    CR -- "si no está en disco" --> T["TcgdexCardRepository"]
    T -- "HTTP + Gson" --> API[("api.tcgdex.net")]
    CR -- "Gson" --> C[("~/.allpoket/cache")]
    VM -- "load / save" --> DR["JsonDeckRepository"]
    DR -- "Gson" --> J[("~/.allpoket/mazos.json")]
    V -. "imágenes" .-> IC["ImageCache"]
    IC -. "descarga una vez" .-> API
```

Reglas que sigue el código:

- La vista **nunca** accede a los repositorios ni modifica el modelo: todo pasa por el ViewModel.
- El ViewModel **no importa nada de `javafx.scene`** (ni `Button`, ni `Label`...). Solo usa propiedades, listas observables y `Task`.
- Las **reglas del juego** (20 cartas, 2 copias, nombre obligatorio y único) están en el modelo (`Deck`, `DeckRegistry`), no en el ViewModel ni en la vista. El ViewModel solo traduce las excepciones a avisos.
- El ViewModel conoce las **interfaces** `CardRepository` y `DeckRepository`, no sus implementaciones. Las elige `App`.

!!! info "Un solo ViewModel"
    A diferencia de una aplicación con un ViewModel por pantalla, aquí hay uno solo compartido. Las pantallas Cartas y el editor de mazos usan la misma búsqueda, el mismo orden y la misma lista de cartas, así que compartirlo evita duplicar ese estado.

## Pantallas: qué vista usa qué ViewModel

| Pantalla | FXML | Vista (controlador) | ViewModel |
| --- | --- | --- | --- |
| Marco de la ventana (cabecera, avisos y botón de ayuda) | `main-view.fxml` | `MainController` (+ `HelpBrowser`) | `AllPoketViewModel` |
| Inicio | `home-view.fxml` | `HomeController` | — (no tiene datos) |
| Cartas | `cards-view.fxml` | `CardsController` (+ `CardDetailView`) | `AllPoketViewModel` |
| Lista de mazos | `deck-list-view.fxml` | `DeckListController` | `AllPoketViewModel` |
| Editor de mazos | `decks-view.fxml` | `DecksController` | `AllPoketViewModel` |
| Confirmación de borrado | — (`Alert` creado por código) | `DeckListController` | — |

Los FXML están en `src/main/resources/es/vereda/allpoket/views/`, los estilos en `styles/main.css` y los iconos de energías y rarezas en `Imgs/`.

## Navegación entre pantallas

```mermaid
flowchart LR
    A([Arranque]) --> I[Inicio]
    I <-- Cartas / Inicio --> C[Cartas]
    I <-- Mazos / Inicio --> L[Lista de mazos]
    C <-- Mazos / Cartas --> L
    L -- "+ o clic en un mazo" --> E[Editor de mazos]
    E -- Guardar o Cancelar --> L
    L -- "papelera + clic en un mazo" --> B{Confirmación}
    B -- Borrar o Cancelar --> L
```

`MainController` carga cada pantalla la primera vez que se abre y después la reutiliza, así se conservan la búsqueda y la posición de la rejilla. Qué vista de **Mazos** se ve (lista o editor) lo decide la propiedad `editingProperty()` del ViewModel.

## Cómo se conectan Vista y ViewModel

`App` registra una **fábrica de controladores** (`createController`). Cuando un FXML necesita su controlador, la fábrica lo crea pasándole el ViewModel en el constructor. En `initialize()` el controlador crea los bindings:

```java title="CardsController.initialize (resumen)"
searchField.textProperty().bindBidirectional(vm.searchFieldProperty());
sortCombo.setItems(vm.getSortOptions());
sortCombo.valueProperty().bindBidirectional(vm.sortOptionProperty());
sortDirectionButton.textProperty().bind(vm.sortArrowBinding());
cardDetailLabel.textProperty().bind(vm.cardDetailProperty());
```

Así, cuando el ViewModel cambia una propiedad, la interfaz se actualiza sola.

### Búsqueda y ordenación

Las cartas pasan por una cadena de listas observables que se recalculan solas:

```mermaid
flowchart LR
    A["cards<br/>(todas)"] --> B["FilteredList<br/>predicado = búsqueda"]
    B --> C["SortedList<br/>comparador = criterio + flecha"]
    C --> D["shownCards<br/>(lo que dibujan las rejillas)"]
```

El predicado del filtro está enlazado a `searchField`, y el comparador a `sortOption` y `sortAscending`. La búsqueda normaliza el texto (minúsculas y sin tildes) y las cartas sin el dato por el que se ordena van siempre al final.

### Tareas en segundo plano

Cargar las cartas y el detalle de una carta puede tardar, así que se hace con un `javafx.concurrent.Task` en un hilo demonio. El resultado se aplica en `setOnSucceeded`, que JavaFX ejecuta en el hilo de la interfaz. Si el usuario pulsa otra carta antes de que llegue el detalle de la anterior, la respuesta antigua se ignora.

## Caché de cartas e imágenes

```mermaid
sequenceDiagram
    participant VM as AllPoketViewModel
    participant C as CachedCardRepository
    participant T as TcgdexCardRepository
    participant API as api.tcgdex.net
    VM->>C: loadAll()
    alt cartas-v3.json existe y está completo
        C-->>VM: cartas desde disco
    else primera vez o caché borrada
        C->>T: loadAll()
        T->>API: GET series/tcgp
        T->>API: GET sets/{id} (en paralelo)
        T->>API: GET cards/{id} (12 a la vez, con reintentos)
        T-->>C: cartas completas
        C->>C: guarda cartas-v3.json
        C-->>VM: cartas
    end
```

- `TcgdexCardRepository` reintenta hasta 5 veces las respuestas 429 y 5xx, esperando 1 s, 2 s, 4 s...
- `CachedCardRepository` escribe primero en un fichero `.tmp` y luego lo mueve, para que nunca quede un fichero a medias.
- `ImageCache` descarga cada imagen una sola vez (8 descargas a la vez como máximo) y la guarda en `~/.allpoket/cache/imagenes`.
- Si cambian los datos que se guardan de cada carta, se cambia el nombre del fichero (`cartas-v3.json`) y todo se descarga de nuevo.

## Ayuda integrada

La documentación de esta web es también la ayuda de la aplicación:

```mermaid
flowchart LR
    MD["docs/*.md<br/>+ docs/apidocs (Javadoc)"] -- "mkdocs build" --> S["site/"]
    S -- "mvn compile<br/>(recurso del pom.xml)" --> C["target/classes/ayuda/"]
    C --> H["HelpBrowser"]
    MC["MainController<br/>botón ? y F1"] -- "open(página#ancla)" --> H
    H -- "HostServices.showDocument" --> N(["Navegador"])
```

- `pom.xml` declara `site/` como recurso con `targetPath` `ayuda`, así que el sitio ya generado viaja dentro de la aplicación y funciona sin Internet. Por eso `site/` se sube al repositorio.
- `MainController` recuerda en `currentHelpPage` el apartado del manual de la pantalla visible (lo fija `show(...)`), y registra **F1** como acelerador de la escena: funciona aunque el foco esté en un campo de texto.
- `HelpBrowser` busca el sitio en el classpath (si la aplicación va en un `.jar`, lo extrae antes a `~/.allpoket/ayuda`) o, si no está, en `./site`.
- Como los navegadores pierden el ancla (`#cartas`) de las direcciones `file:` que les pasa el sistema operativo, abre un HTML intermedio (`~/.allpoket/abrir-ayuda.html`) que redirige a la página con su ancla.
- Mermaid va incluido en `docs/javascripts/mermaid.min.js` (en `extra_javascript` de `mkdocs.yml`) para que los diagramas se vean sin conexión.

| Pantalla | Apartado que abre F1 |
| --- | --- |
| Inicio | `manual-usuario.html#inicio` |
| Cartas | `manual-usuario.html#cartas` |
| Lista de mazos | `manual-usuario.html#mazos-lista-de-mazos` |
| Editor de mazos | `manual-usuario.html#mazos-editor` |

!!! warning "Si cambias un título del manual"
    Las anclas salen de los títulos del manual. Si cambias uno de esos títulos, actualiza también la constante correspondiente de `HelpBrowser`.

## Formato de los ficheros de datos

`~/.allpoket/mazos.json` es una lista de mazos. Cada mazo guarda su nombre y sus cartas completas, con los mismos nombres de campo que los atributos de `Deck` y `Card` (que a su vez son los del JSON de TCGdex):

```json
[
  {
    "name": "Mi mazo de Planta",
    "cards": [
      { "id": "A1-001", "name": "Bulbasaur", "image": "https://assets.tcgdex.net/es/tcgp/A1/001",
        "hp": 70, "category": "Pokémon", "types": ["Planta"], "rarity": "Un Diamante" }
    ]
  }
]
```

!!! warning "No renombres los atributos de Card ni de Deck"
    Gson lee y escribe los atributos por su nombre, y en `Card` además tienen que coincidir con el JSON de la API. Si renombras uno (por ejemplo, `hp` a `ps`), la API dejará de rellenarlo y los datos ya guardados no se cargarán.

## Pruebas

Las pruebas están en `src/test/java` y se ejecutan con:

```bash
mvn test
```

Las reglas del modelo (`Deck`, `DeckRegistry`) no dependen de JavaFX ni de ficheros, así que son las más fáciles de probar.

## Generar esta documentación

```bash
mvn javadoc:javadoc                         # 1. Javadoc -> target/reports/apidocs
# 2. Copiar target/reports/apidocs a docs/apidocs
zensical build                              # 3. Sitio completo -> site/   (o mkdocs build)
mvn compile                                 # 4. Copia site/ dentro de la aplicación (ayuda)
```

Para verlo en local mientras se edita: `zensical serve` (o `mkdocs serve`) y abrir `http://127.0.0.1:8000`.
