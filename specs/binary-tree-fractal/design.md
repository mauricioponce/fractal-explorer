# Diseño funcional — Explorador de fractales

> El QUÉ y el PARA QUÉ. El CÓMO técnico (clases, paquetes) lo decide el Dev dentro de las
> reglas del steering.

## Alcance
- Dos pantallas: **Lista de fractales** y **Detalle de fractal**.
- Una sola feature vertical: `fractals`.

## Pantalla: Lista de fractales
### Propósito
Mostrar el catálogo y permitir abrir un fractal.

### Estados
- **Loading**: mientras se obtiene el catálogo (breve; datos en memoria).
- **Éxito (con datos)**: lista de tarjetas, cada una con el nombre del fractal.
- **Vacío**: mensaje "No hay fractales disponibles" (no esperado en esta fase, pero modelado).
- **Error**: mensaje legible si la carga falla.

### Interacciones
- Tap en una tarjeta → navegar al detalle del fractal (AC-2).

## Pantalla: Detalle de fractal
### Propósito
Mostrar el fractal elegido y permitir ajustar sus parámetros en vivo.

### Layout (de arriba a abajo)
1. **Barra superior** con botón de volver.
2. **Título centrado** con el nombre del fractal (AC-3).
3. **Descripción breve** del tipo de fractal (AC-3).
4. **Área de representación** del fractal, que ocupa el espacio disponible (AC-4).
5. **Controles** en la parte inferior (AC-5, AC-6, AC-7):
   - Ángulo (10°–60°).
   - Grosor de las ramas (1–12 dp).
   - Longitud de las ramas (ratio 50%–80%).

### Estados
- **Éxito**: fractal + controles operativos, con valores iniciales por defecto.
- **Error**: si el id no existe (AC-8), se muestra un mensaje legible y no se dibujan
  controles ni fractal.

### Reglas de interacción
- Cada control es un slider con su valor actual visible.
- Mover un slider recalcula el dibujo de inmediato (UDF: intent → nuevo State → recomposición).
- Los parámetros son independientes entre sí (RB-2).

## Modelo del árbol binario (funcional)
- Se parte de un **tronco** vertical desde la base del área de dibujo.
- Cada rama se divide en **dos** hijas: una rotada `+ángulo` y otra `-ángulo` respecto a la
  dirección de la rama padre (RB-3).
- La longitud de cada generación = longitud del padre × ratio (AC-9, fórmula natural).
- El grosor decrece de forma natural por generación a partir del grosor base.
- La recursión se detiene a una **profundidad acotada** o cuando la longitud es despreciable
  (CB-2), evitando recursión infinita.

## Trazabilidad de estados para QA
| Pantalla | Estado | Criterio |
|----------|--------|----------|
| Lista | éxito con datos | AC-1 |
| Lista | navegación | AC-2 |
| Detalle | título+descripción | AC-3 |
| Detalle | fractal dibujado | AC-4 |
| Detalle | error (id inexistente) | AC-8 |
| Detalle | cambio de parámetros | AC-5, AC-6, AC-7 |
