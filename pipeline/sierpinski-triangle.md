---
feature: sierpinski-triangle
created: 2026-11-08 03:50
updated: 2026-11-08 04:01
status: done
current_stage: done
package_base: com.force.fractals
---

# Pipeline — sierpinski-triangle

## Objetivo
> Añadir el triángulo de Sierpinski como segundo fractal, con controles propios por tipo
> (opción A): Sierpinski expone profundidad + grosor; el árbol conserva ángulo/grosor/longitud.

## Progreso de la cascada

| Etapa | Agente | Estado | Artefacto | Notas |
|-------|--------|--------|-----------|-------|
| 1 | Arquitecto | n/a | — | Sin cambios de stack; reutiliza el esqueleto existente. |
| 2 | PO | done | `specs/sierpinski-triangle/` | AC-10..AC-15. |
| 3 | Dev (TDD) | done | `feature/fractals/**` (generador, registry, controles por tipo, tests) | |
| 4 | Pair Reviewer | done | revisión embebida | Sin blockers/majors. |
| 5 | QA funcional | done | `e2e/fractals/ver-detalle-sierpinski.yaml` | |
| 6 | PR Reviewer | done | veredicto embebido | Aprobado. |

## Decisión de diseño (confirmada con el usuario)
Opción **A**: controles por tipo de fractal. Se introdujo:
- `FractalGenerator` (interfaz) + `FractalGeneratorRegistry` (resuelve por tipo).
- `FractalControl` + `FractalType.controls` (qué sliders expone cada fractal).
- `recursionDepth` en `FractalParameters` (rango 1–7) + intent `DepthChanged`.

## Mapeo test ↔ criterio AC
| AC | Test(s) |
|----|---------|
| AC-10 | catálogo (`FractalRepositoryImplTest` + lista) / E2E |
| AC-11 | navegación (reutiliza AC-2) / E2E |
| AC-12 | `FractalDetailViewModelTest.sierpinskiLoadsWithOwnControls` |
| AC-13 | `FractalDetailViewModelTest.loadsFractal` (controles del árbol) |
| AC-14 | `FractalDetailViewModelTest.depthUpdatesSierpinski` |
| AC-15 | `SierpinskiTriangleGeneratorTest.triangleCountGrowsAsPowerOfThree` |

## Verificación de build (ejecutada)
| Tarea | Resultado |
|-------|-----------|
| `:app:compileDebugKotlin` | ✅ |
| `:app:testDebugUnitTest` | ✅ 35 tests, 0 fallos (antes 27; +8 por Sierpinski) |
| `:app:compileDebugAndroidTestKotlin` | ✅ |
| `:app:assembleDebug` | ✅ `app-debug.apk` |
| `:app:connectedDebugAndroidTest` (emulador API 36) | ✅ 7/7 tras fijar Espresso 3.7.0 y corregir el fixture de `controls` |

## Corrección de diseño posterior: controles y rangos por fractal
El usuario señaló que compartir la profundidad entre fractales era un acoplamiento incorrecto.
Se reemplazó el `DEPTH_RANGE` global y `FractalType.controls` por `ControlSpec` declarados en
cada `FractalGenerator` (rango, default, discreto). `FractalParameters` ya no conoce rangos y
`Fractal` ya no lleva `defaultParameters`. Árbol: profundidad 1–10 (default 8); Sierpinski: 1–7
(default 5). Verificado: 53 tests unitarios y 7 de UI en verde.

## Historial
- 2026-11-08 03:50 — PO: AC-10..AC-15 definidos.
- 2026-11-08 03:58 — DEV: generador + registry + controles por tipo + tests (TDD).
- 2026-11-08 04:00 — PAIR/QA/PR: sin hallazgos bloqueantes; flow E2E añadido.
- 2026-11-08 04:01 — VERIFICACIÓN: 35 unit tests en verde + APK + androidTest compila → DONE.
