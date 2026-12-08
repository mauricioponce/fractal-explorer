# Feature: fractals

Explorador de fractales. Muestra un catálogo y, al seleccionar un elemento, un detalle con
el fractal dibujado y controles en vivo. Fractales disponibles:

- **Árbol binario recursivo**
- **Triángulo de Sierpinski**
- **Alfombra de Sierpinski**
- **Helecho de Barnsley**
- **Curva de Koch**
- **Conjunto de Julia** (relleno, c = −0,835 − 0,2321i)
- **Conjunto de Mandelbrot** (z → z² + c, z₀ = 0)
- **Función de Weierstrass** (f(x) = Σ aⁿ·cos(bⁿπx), a = 0,5, b = 13)

## Flujos
1. **Lista** (`FractalListScreen`): carga el catálogo vía `GetFractals`. Tocar un item emite
   `FractalListEffect.NavigateToDetail`, que la navegación traduce a `FractalDetailRoute(id)`.
2. **Detalle** (`FractalDetailScreen`): carga el fractal por id vía `GetFractal`. Muestra el
   título centrado, una descripción breve, el dibujo del fractal y, abajo, los **controles
   que ese fractal declara**. Cada cambio regenera la geometría con el generador del tipo
   (resuelto por `FractalGeneratorRegistry`).

## Controles por tipo de fractal
Cada `FractalGenerator` declara su lista de controles (`controls`); la pantalla solo
muestra esos sliders.

| Fractal | Controles |
|---------|-----------|
| Árbol binario | ángulo, grosor, longitud, niveles de recursión |
| Triángulo de Sierpinski | profundidad, grosor |
| Alfombra de Sierpinski | profundidad, grosor |
| Helecho de Barnsley | profundidad (nº de puntos), grosor (tamaño del punto) |
| Curva de Koch | profundidad, grosor |
| Conjunto de Julia | profundidad (resolución de la malla), grosor (tamaño del punto) |
| Conjunto de Mandelbrot | profundidad (resolución de la malla), grosor (tamaño del punto) |
| Función de Weierstrass | profundidad (nº de términos de la suma), grosor |

## Arquitectura (Clean + slicing vertical)
```
domain/      Fractal, FractalControl, ControlSpec, FractalParameters, Segment,
             FractalGenerator (+ BinaryTree/Sierpinski/Carpet/BarnsleyFern/Koch/JuliaSet/MandelbrotSet/WeierstrassFunction), FractalGeneratorRegistry,
             FractalRepository (interfaz), GetFractals, GetFractal      ← Kotlin puro
data/        InMemoryFractalCatalogDataSource, FractalRepositoryImpl    ← mapea a AppError
plugin/       FractalPlugin + FractalPlugins (único registro de fractales)
presentation/ MVI (list + detail), FractalCanvas, navegación type-safe
di/          fractalsModule (Koin)
```

## Modelo del árbol binario (fórmula natural)
- El tronco parte de la base central (`0.5, 1.0`) y crece hacia arriba (y decreciente).
- Cada rama se divide en **dos** hijas, rotadas `±ángulo` respecto al padre.
- `childLength = parentLength * lengthRatio` por generación (autosemejanza de los árboles).
- El grosor sigue la **regla de Leonardo da Vinci**: al dividirse en dos, la suma de las áreas
  de sección de las hijas iguala la de la madre, así que `width(n) = width₀ · (1/√2)^n`
  (con un mínimo relativo de 0,08 para que las ramas finas sigan visibles). Es independiente
  de `lengthRatio`.
- Recursión acotada por `recursionDepth` y por una longitud mínima (sin recursión infinita).

## Modelo del triángulo de Sierpinski
- Triángulo equilátero que ocupa el lienzo; en cada nivel se reemplaza por sus **tres**
  sub-triángulos de las esquinas (el central se descarta).
- A la profundidad elegida se dibujan los tres lados de cada triángulo → 3^profundidad
  triángulos (finito y acotado).

## Modelo de la alfombra de Sierpinski
- Un cuadrado se divide en una cuadrícula de 3×3 y se retira el central; se repite en los
  8 restantes.
- Se dibuja el **contorno** del cuadrado exterior y de cada hueco: 4 + 4·(8ⁿ − 1)/7 segmentos.

## Modelo del helecho de Barnsley
- Es un **IFS**: desde (0, 0) se aplica en cada iteración una de 4 transformaciones afines
  elegida al azar (1 % tallo, 85 % hojas sucesivas, 7 % hoja izquierda, 7 % derecha).
- Cada punto visitado se emite como un `Segment` degenerado (inicio = fin); con
  `StrokeCap.Round` el renderer lo pinta como un punto del grosor elegido.
- La profundidad fija el número de puntos (`profundidad × 4000`, máx. 20 000). La semilla
  es fija, así que el resultado es determinista. `depth` del segmento es la banda de altura
  (0–3), lo que da el degradado del tallo a las puntas.

## Modelo de la curva de Koch
- Parte de un segmento horizontal con margen, centrado en vertical (alto máximo √3/6 de la
  base). En cada nivel cada segmento se divide en tres tercios y el central se sustituye por
  los dos lados de un triángulo equilátero que sobresale hacia arriba: 4ⁿ segmentos de
  longitud (1/3)ⁿ, longitud total (4/3)ⁿ y dimensión D = log 4 / log 3 ≈ 1,26186.
- `depth` del segmento es la **banda horizontal** (0–7, de izquierda a derecha) de su punto
  medio: todos los segmentos son del mismo nivel de recursión, así que la banda es lo que
  da el degradado a lo largo de la curva.

## Modelo del conjunto de Julia
- Conjunto relleno de `f(z) = z² + c`, `c = −0,835 − 0,2321 i`: los `z₀` cuya órbita
  `zₙ₊₁ = zₙ² + c` no escapa (|z| > 2). Se evalúa sobre una malla de `60 × profundidad`
  celdas por lado en la ventana `[−1,6; 1,6]²`; cada celda que no escapa en 30 iteraciones
  se emite como un punto (`Segment` degenerado), así que `FractalCanvas` no cambia.
- Para este `c` el conjunto es casi de medida cero (polvo en espiral): con 100 iteraciones no
  sobrevive ninguna celda de una malla de 60 × 60. Con 30 se dibuja una vecindad del conjunto.
- `depth` del segmento es la **banda radial** (0–7) de su distancia al origen del plano
  complejo: da un degradado del centro hacia afuera.
- La malla se calcula desde enteros, por lo que es exactamente simétrica respecto al origen
  (`f(−z) = f(z)`). Determinista y acotada: máx. 300 × 300 celdas × 30 iteraciones.
- La profundidad es resolución, no recursión; el grosor debería acompañarla para que el
  conjunto no se vea punteado.
## Modelo del conjunto de Mandelbrot
- Los `c` cuya órbita `zₙ₊₁ = zₙ² + c`, con `z₀ = 0`, no escapa (|z| > 2). Es el mapa de los
  conjuntos de Julia: en Julia `c` es fijo y varía `z₀`; aquí `z₀` es fijo y varía `c`.
- Misma técnica que Julia: malla de `60 × profundidad` celdas por lado en la ventana
  `[−2; 1] × [−1,5; 1,5]`, 50 iteraciones, un punto (`Segment` degenerado) por celda dentro.
  A diferencia de Julia con `c = −0,835 − 0,2321i`, el conjunto sí tiene área (≈ 17 % de la
  ventana, ≈ 15 000 puntos a profundidad 5), así que se ve relleno.
- `depth` del segmento es la **banda horizontal** (0–7) de la parte real de `c`.
- Malla calculada desde enteros: exactamente simétrica respecto al eje real. Determinista y
  acotada (máx. 300 × 300 celdas × 50 iteraciones).

## Modelo de la función de Weierstrass
- Gráfica de `f(x) = Σₙ aⁿ·cos(bⁿπx)`, `n = 0 … N − 1`, con `a = 0,5` y `b = 13` fijos (`b`
  impar, `ab = 6,5 > 1 + 3π/2 ≈ 5,712`). Con la serie infinita, `f` es continua en todo punto
  y no derivable en ninguno; su gráfico tiene dimensión `D = 2 + log a / log b ≈ 1,72976`.
- La **profundidad** es el número de términos `N` (1–4), no una recursión. Cada término
  oscila 13 veces más rápido y con la mitad de amplitud, así que la longitud de la curva crece
  con cada uno.
- Se dibuja como una polilínea continua de `Segment`s. En x se muestra `[−1, 1]`: como `b` es
  impar, `f` es par y de período 2, así que es un período completo y la curva es simétrica. En
  y, `f` se divide entre su máximo `Σ aⁿ` (valor en `x = 0`) para que el pico toque el margen
  superior; la proporción entre ejes no es la real.
- Segmentos: 8 muestras por período del último término (`8·13^(N−1)`), con mínimo 128 y tope
  20 000. N = 1…4 da 128, 128, 1352 y 17 576 segmentos. Un quinto término pediría ~228 000
  muestras, por eso la profundidad se detiene en 4.
- `depth` del segmento es la **banda de altura** (0–7, de abajo arriba) de su punto medio:
  da el degradado vertical. Determinista, sin aleatoriedad.
- Se fijan `a` y `b` para no añadir controles: un `b` distinto exige otro número de muestras, y
  la condición `ab > 1 + 3π/2` los ata entre sí.
Todos los generadores emiten `Segment`s en coordenadas normalizadas `[0, 1]`, así que el
renderer (`FractalCanvas`) es el mismo. El dominio no conoce píxeles → unit-testable.

## Rendimiento
- **Dibujado**: `FractalCanvas` agrupa los segmentos por profundidad en un `Path` por nivel
  y los construye una sola vez por cambio de segmentos/tamaño (`drawWithCache`). Medido en
  el emulador con 6561 segmentos (Sierpinski prof. 7): ~87 ms/frame con un `drawLine` por
  segmento frente a ~19 ms/frame agrupado (bitmap de software; la proporción es la
  relevante, no la cifra absoluta).
- **Cálculo**: la geometría se genera en `DispatcherProvider.default`, no en main. El valor
  del parámetro se publica al instante (el slider no espera) y los segmentos llegan después;
  un cambio nuevo cancela el cálculo anterior. El grosor no recalcula geometría.

## Cada fractal es dueño de sus controles
No hay rangos ni defaults compartidos. Cada `FractalGenerator` declara su lista de
`ControlSpec` (control, rango, valor por defecto, discreto o no) y es la única fuente de
verdad de ese fractal:

- `FractalParameters` es solo un contenedor de valores: **no conoce rangos**.
- `generator.defaultParameters` sale de los defaults de sus specs.
- `generator.withControl(params, control, value)` aplica el rango **de ese fractal** (y
  ignora un control que no expone).
- La pantalla toma rango y pasos del `ControlSpec`; el ViewModel no conoce ningún límite.
- `Fractal` (catálogo) ya no lleva parámetros por defecto: son del fractal, no del dato.

| Control | Árbol binario | Triángulo de Sierpinski | Alfombra | Helecho | Koch | Weierstrass |
|---------|---------------|-------------------------|----------|---------|------|-------------|
| Ángulo | 0°–360° (28°) | — | — | — | — | — |
| Grosor | 1–12 dp (6) | 1–12 dp (3) | 1–6 dp (2) | 1–6 dp (1,5) | 1–8 dp (2) | 1–6 dp (1,5) |
| Longitud (ratio) | 50%–80% (70%) | — | — | — | — | — |
| Profundidad | 1–10 (8) | 1–7 (5) | 1–5 (4) | 1–5 (3) | 1–7 (4) | 1–4 (3) |
La profundidad difiere porque el coste difiere: el árbol crece como 2ⁿ (máx. 2047
segmentos), Sierpinski como 3ⁿ (máx. 6561), la alfombra como 8ⁿ (máx. 18 725) y el
helecho de forma lineal (máx. 20 000 puntos), Koch como 4ⁿ (máx. 16 384) y Julia como
(60·n)² celdas (máx. 90 000 celdas evaluadas; los puntos dibujados son una fracción:
unos 15 000 en Mandelbrot, muchos menos en Julia). Weierstrass crece como 13ⁿ⁻¹ (máx. 17 576
segmentos con 4 términos).

## Cómo se testea
- **Unit (JVM, JUnit5 + MockK)**: `BinaryTreeGeneratorTest`, `SierpinskiTriangleGeneratorTest`
  (3^N triángulos, bordes, finitud), `SierpinskiCarpetGeneratorTest`,
  `BarnsleyFernGeneratorTest` (nº de puntos, rango [0, 1], determinismo),
  `KochCurveGeneratorTest` (4ⁿ segmentos, continuidad, longitud (4/3)ⁿ, límites),
  `WeierstrassFunctionGeneratorTest` (condición `ab > 1 + 3π/2`, nº de segmentos, continuidad,
  simetría, extremos en los márgenes, longitud creciente con los términos, límites),
  `JuliaSetGeneratorTest` (no vacío, simetría central, disco inscrito, determinismo, bandas),
  `MandelbrotSetGeneratorTest` (área ≈ 17 %, simetría respecto al eje real, origen dentro,
  determinismo, bandas),
  `FractalPluginsTest` (ids únicos, catálogo y textos derivados del plugin),
  `FractalGeneratorControlsTest` (rangos y recortes por fractal), `GetFractal(s)Test`, `FractalRepositoryImplTest`,
  `FractalParametersTest` (rangos, profundidad), `KoinGraphTest` (grafo DI).
- **Flow (Turbine)**: `FractalListViewModelTest`, `FractalDetailViewModelTest` (controles por
  tipo, cambios de parámetro, profundidad).
- **UI (Compose Multiplatform UI Test, `runComposeUiTest`)**: `FractalListScreenTest`,
  `FractalDetailScreenTest`. Corren en JVM (Desktop), no en dispositivo.
- **E2E (Maestro)**: retirados por ahora; se reincorporarán después.

## Añadir otro fractal
Cada fractal es un plugin (`FractalPlugin` = generador + textos). Hay tres pasos:

1. Implementa un `FractalGenerator` (con `id` único y sus propios `ControlSpec`) en
   `domain/geometry`.
2. Añade `fractal_<nombre>_name`, `_description` y `_formula` en `strings.xml` (es + en).
3. Suma un `FractalPlugin` a `FractalPlugins.all` (`plugin/FractalPlugins.kt`).

El catálogo (`InMemoryFractalCatalogDataSource`), el `FractalGeneratorRegistry` y el módulo
Koin se derivan de esa lista, así que no hay que tocarlos. El orden de la lista es el orden
en pantalla. Checklist completo en `.kiro/steering/adding-a-fractal.md`.

## i18n
Todo el texto vive en `composeResources/values/strings.xml` (es, base) y
`composeResources/values-en/strings.xml` (en), accesibles como `Res.string.*`. El `State`
expone `StringResource` (no texto ya traducido); la pantalla resuelve con `stringResource`.
Los recursos de Compose solo admiten `%s` y `%d` (sin `%.1f` ni `%%`), así que los números
llegan ya formateados.
