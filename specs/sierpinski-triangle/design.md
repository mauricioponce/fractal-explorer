# Diseño funcional — Triángulo de Sierpinski

> El QUÉ. El CÓMO técnico lo decide el Dev dentro del steering.

## Alcance
Añadir un segundo fractal al catálogo y hacer que los controles de la pantalla de detalle
dependan del tipo de fractal. Sin pantallas nuevas.

## Cambios por capa (funcional)
- **Catálogo**: nueva entrada `sierpinski-triangle` con sus parámetros por defecto.
- **Tipos**: un nuevo tipo de fractal y, por tipo, la lista de controles que expone.
- **Geometría**: un generador que produce los lados de los triángulos tras subdividir
  recursivamente; mismo formato de salida (segmentos) que el árbol, así el renderer no cambia.
- **Detalle**: la pantalla muestra los controles declarados por el fractal cargado.

## Modelo del triángulo de Sierpinski (funcional)
- Se parte de un triángulo equilátero que ocupa el lienzo.
- En cada nivel, el triángulo se reemplaza por sus **tres** sub-triángulos de las esquinas
  (el central se descarta).
- Al llegar a la profundidad elegida, se dibujan los tres lados de cada triángulo resultante.
- El número de triángulos finales es 3^profundidad (finito y acotado).

## Controles por fractal
| Fractal | Controles |
|---------|-----------|
| Árbol binario | ángulo, grosor, longitud, profundidad |
| Triángulo de Sierpinski | profundidad, grosor |

## Estados de pantalla
Sin cambios respecto al detalle existente (loading / contenido / error). Lo nuevo es que el
bloque de controles se construye a partir de la lista declarada por el fractal.

## Trazabilidad para QA
| Pantalla | Estado | Criterio |
|----------|--------|----------|
| Lista | Sierpinski visible | AC-10 |
| Lista | navegación a su detalle | AC-11 |
| Detalle | controles profundidad+grosor, sin ángulo/longitud | AC-12 |
| Detalle (árbol) | sin regresión de controles | AC-13 |
| Detalle | profundidad recalcula | AC-14 |
| Dominio | 3^N triángulos | AC-15 |
