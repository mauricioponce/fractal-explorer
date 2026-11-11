# Tareas (funcional) — Triángulo de Sierpinski

- [x] T1 — Dominio: `recursionDepth` en `FractalParameters` (rango 1–7) + `withRecursionDepth`.
- [x] T2 — Dominio: nuevo `FractalType.SIERPINSKI_TRIANGLE` y controles por tipo (`FractalControl`).
- [x] T3 — Dominio: `FractalGenerator` (interfaz) + `FractalGeneratorRegistry`; `BinaryTreeGenerator` lo implementa.
- [x] T4 — Dominio: `SierpinskiTriangleGenerator` (3^N triángulos, segmentos, finito) (AC-15).
- [x] T5 — Data: entrada `sierpinski-triangle` en el catálogo (AC-10).
- [x] T6 — Presentación: `controls` en el State + intent `DepthChanged`; detalle renderiza por tipo (AC-12, AC-13).
- [x] T7 — Presentación: slider de profundidad (discreto) cableado a `DepthChanged` (AC-14).
- [x] T8 — i18n: strings es/en (nombre, descripción, control de profundidad; grosor genérico).
- [x] T9 — DI: registrar ambos generadores + registry; VM de detalle usa el registry.
- [x] T10 — Tests: generador Sierpinski, params (depth), VM (controles por tipo + depth), UI.
- [x] T11 — QA/E2E: flow de Sierpinski; pipeline actualizado.
