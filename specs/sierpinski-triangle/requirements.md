# Requerimientos — Triángulo de Sierpinski (segundo fractal)

## Resumen
Añadir el **triángulo de Sierpinski** al catálogo de fractales existente. Reutiliza la
pantalla de detalle, pero cada fractal expone **solo los controles que tienen sentido para
él** (decisión: controles por tipo). El árbol binario conserva ángulo/grosor/longitud; el
triángulo de Sierpinski expone **profundidad de recursión** y **grosor de línea**.

## Supuestos explícitos
- Mismo catálogo en memoria; se suma una entrada `sierpinski-triangle`.
- Representación como segmentos (los lados de los triángulos), reutilizando el mismo
  renderer (`FractalCanvas`).
- Profundidad acotada para mantener la recursión finita y el dibujo legible. El límite es
  **propio de cada fractal** (Sierpinski 1–7, árbol binario 1–10), no compartido.

## Historias de usuario y criterios de aceptación

### HU-4 — Ver el triángulo de Sierpinski en el catálogo
- **AC-10** — *Given* la lista de fractales, *when* se carga, *then* aparece un elemento
  "Triángulo de Sierpinski" además del árbol binario.
- **AC-11** — *Given* la lista, *when* toco "Triángulo de Sierpinski", *then* se abre su
  detalle con título centrado, descripción y la representación del fractal.

### HU-5 — Controles propios de cada fractal
- **AC-12** — *Given* el detalle del triángulo de Sierpinski, *when* se muestra, *then* los
  controles visibles son **profundidad** y **grosor**, y **no** se muestran ángulo ni
  longitud.
- **AC-13** — *Given* el detalle del árbol binario, *when* se muestra, *then* siguen
  visibles ángulo, grosor y longitud (sin regresiones).
- **AC-14** — *Given* el detalle del triángulo de Sierpinski, *when* muevo el control de
  **profundidad**, *then* el dibujo se recalcula con más/menos subdivisiones.

### HU-6 — Geometría correcta de Sierpinski
- **AC-15** — *Given* el generador de Sierpinski a profundidad N, *then* produce 3^N
  triángulos (3 segmentos cada uno) dentro del lienzo, sin recursión infinita.

## Reglas de negocio
- RB-4 — Cada tipo de fractal declara su lista de controles; la pantalla solo muestra esos.
- RB-5 — Cada fractal define su propio rango y valor por defecto de profundidad
  (Sierpinski 1–7, default 5; árbol 1–10, default 8); ningún límite se comparte entre fractales.

## Casos de borde / error
- CB-3 — Profundidad en el extremo del rango sigue produciendo un dibujo válido y finito.
