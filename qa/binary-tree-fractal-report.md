# Reporte QA — binary-tree-fractal

> Validación funcional razonada contra los criterios de aceptación del PO. En esta fase el
> QA razona y redacta; no ejecuta (ver skill `e2e-maestro`).

## Veredicto por criterio

| AC | Criterio | Veredicto | Evidencia |
|----|----------|-----------|-----------|
| AC-1 | La lista muestra el árbol binario | Cumple | `GetFractals` devuelve el catálogo en memoria; `FractalListScreenTest.showsItems` renderiza el item con `testTag` estable. |
| AC-2 | Tocar un item abre el detalle | Cumple | `FractalListViewModelTest.openEmitsNavigate` emite el Effect; la navegación se cablea en `fractalsGraph`/`AppNavHost`. |
| AC-3 | Detalle: título centrado + descripción | Cumple | `FractalDetailScreen` usa `TextAlign.Center` y `fillMaxWidth`; `FractalDetailScreenTest.showsTitleDescriptionAndCanvas`. |
| AC-4 | Detalle: fractal dibujado | Cumple | `FractalCanvas` pinta los segmentos; `BinaryTreeGeneratorTest` asegura que hay segmentos. |
| AC-5 | Control de ángulo actualiza el dibujo | Cumple | `FractalDetailViewModelTest.angleUpdatesState` (segmentos cambian); slider con acción semántica. |
| AC-6 | Control de grosor actualiza el dibujo | Cumple | `FractalDetailViewModelTest.thicknessUpdatesState`; el canvas usa `branchThicknessDp`. |
| AC-7 | Control de longitud actualiza el dibujo | Cumple | `FractalDetailViewModelTest.lengthUpdatesState` (segmentos cambian). |
| AC-8 | Id inexistente → estado de error | Cumple | `GetFractalTest.notFound`, `FractalDetailViewModelTest.notFoundSetsError`; UI muestra `fractals_error_not_found`. |
| AC-9 | Longitud sigue la fórmula natural | Cumple | `BinaryTreeGeneratorTest.lengthFollowsRatio` (razón por generación = ratio) y `splitsInTwo` (dos hijas por rama). |

## Flujos E2E definidos
- `e2e/fractals/ver-detalle-arbol-binario.yaml` → AC-1, AC-2, AC-3, AC-4.
- `e2e/fractals/ajustar-parametros.yaml` → AC-5, AC-6, AC-7.

## Defectos
Ninguno bloqueante. Observación menor (no bloqueante): la ejecución real de los flows y la
medición de cobertura quedan pendientes de habilitar entorno de build (fase futura).

## Estados de pantalla cubiertos
- Lista: loading, éxito-con-datos, vacío (modelado), error.
- Detalle: loading, éxito-con-contenido, error (id inexistente).
