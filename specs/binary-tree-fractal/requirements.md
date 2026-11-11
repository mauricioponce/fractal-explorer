# Requerimientos — Explorador de fractales (árbol binario recursivo)

## Resumen
La app presenta un **listado de fractales**. El primer (y único por ahora) fractal es el
**árbol binario recursivo**. Al seleccionar un elemento se abre una **pantalla de detalle**
con el título centrado, una breve descripción del tipo de fractal, la representación visual
del fractal y, en la parte inferior, controles para el **ángulo**, el **grosor de las
ramas** y la **longitud de las ramas**.

## Supuestos explícitos
- Catálogo estático en memoria (no hay red ni persistencia en esta fase).
- Un solo fractal implementado: `binary-tree`. El diseño deja lugar para añadir más.
- La longitud de rama sigue la **fórmula natural de los árboles**: cada generación escala
  la longitud de la anterior por un factor constante (`childLength = parentLength * ratio`),
  patrón autosemejante. El control de "longitud" ajusta ese ratio.
- Idiomas soportados: español (base) e inglés.

## Historias de usuario y criterios de aceptación

### HU-1 — Ver el catálogo de fractales
Como usuaria, quiero ver la lista de fractales disponibles para elegir cuál explorar.

- **AC-1** — *Given* la app abierta en la pantalla de lista, *when* se cargan los datos,
  *then* se muestra al menos un elemento cuyo título es "Árbol binario recursivo".
- **AC-2** — *Given* la lista con el árbol binario visible, *when* toco ese elemento,
  *then* la app navega a la pantalla de detalle de ese fractal.

### HU-2 — Ver el detalle de un fractal
Como usuaria, quiero ver el detalle del fractal elegido con su nombre, descripción y dibujo.

- **AC-3** — *Given* la pantalla de detalle del árbol binario, *when* se muestra,
  *then* presenta el **título centrado** y una **descripción breve** del tipo de fractal.
- **AC-4** — *Given* la pantalla de detalle, *when* se muestra, *then* se renderiza la
  **representación visual** del fractal en un área de dibujo.
- **AC-8** — *Given* un identificador de fractal inexistente, *when* se abre el detalle,
  *then* la pantalla muestra un **estado de error** legible (sin stack trace).

### HU-3 — Ajustar los parámetros del fractal
Como usuaria, quiero manipular los parámetros para ver cómo cambia el fractal en vivo.

- **AC-5** — *Given* la pantalla de detalle, *when* muevo el control de **ángulo**,
  *then* el dibujo se actualiza reflejando el nuevo ángulo de bifurcación.
- **AC-6** — *Given* la pantalla de detalle, *when* muevo el control de **grosor de las
  ramas**, *then* el dibujo se actualiza con el nuevo grosor base.
- **AC-7** — *Given* la pantalla de detalle, *when* muevo el control de **longitud de las
  ramas**, *then* el dibujo se actualiza con el nuevo factor de longitud por generación.
- **AC-9** — *Given* el generador del árbol binario, *when* produce las ramas, *then* la
  longitud de cada generación es la de la anterior multiplicada por el ratio configurado
  (fórmula natural autosemejante), y cada rama se divide en exactamente **dos** hijas.

## Reglas de negocio
- RB-1 — Los parámetros tienen rangos acotados para que el dibujo sea siempre legible:
  ángulo 10°–60°, grosor 1–12 dp, longitud (ratio) 50%–80%.
- RB-2 — Cambiar un parámetro no afecta a los otros ni reinicia la pantalla.
- RB-3 — El árbol siempre bifurca a izquierda y derecha con el mismo ángulo (simétrico).

## Casos de borde / error
- CB-1 — Identificador de fractal desconocido → `AppError.NotFound` → estado de error en UI.
- CB-2 — Valores de parámetro en los extremos del rango deben seguir produciendo un dibujo
  válido (sin recursión infinita; profundidad acotada).
