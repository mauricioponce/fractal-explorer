---
inclusion: always
---

# Convenciones — Fractal Explorer

> Naming, estructura de paquetes, visibilidad y formato. Complementan a la skill
> `module-structure`; ante conflicto, la skill de arquitectura manda.

## Estructura de paquetes (bajo `com.force.fractals`)
```
com.force.fractals/
├── core/
│   ├── di/            # módulo Koin raíz, agrega módulos de feature
│   ├── ui/            # theme + componentes Compose reutilizables
│   ├── common/        # Outcome, AppError, mappers base, extensiones
│   ├── dispatchers/   # DispatcherProvider
│   └── navigation/    # NavHost raíz, rutas de nivel app
└── feature/fractals/
    ├── domain/        # entities, repository (interfaces), use cases
    ├── data/          # dto, mappers, datasources, repository impl
    ├── presentation/  # state, intent, effect, viewmodel, screen
    └── di/            # módulo Koin de la feature
```

## Naming (MUST)
- Paquetes de capa: exactamente `domain`, `data`, `presentation`, `di`.
- Features con nombre de negocio (`fractals`), no técnico.
- Use cases: verbo + sustantivo (`GetFractals`, `GetFractal`), una operación pública.
- Interfaces sin prefijo `I`; implementaciones con sufijo `Impl` (`FractalRepositoryImpl`).
- Composables: pantalla con sufijo `Screen`; componentes por su rol (`FractalCard`).
- MVI por pantalla: `<Name>State`, `<Name>Intent`, `<Name>Effect`, `<Name>ViewModel`.
- Tests: `<Clase>Test`; nombres de método que describen comportamiento (backticks/@DisplayName).

## Visibilidad (MUST)
- `internal` por defecto en `data` y `presentation`.
- `public` solo en: entidades e interfaces de `domain`, el `@Composable` raíz de pantalla,
  el grafo/rutas que `core` necesita, y el módulo Koin de la feature.
- `private` para helpers no reutilizados fuera del archivo.

## Formato y estilo
- Kotlin coding conventions oficiales.
- Un tipo público principal por archivo; nombre de archivo = nombre del tipo.
- Imports explícitos; sin wildcards.

## Internacionalización y recursos (MUST — ver `i18n-resources`)
- Todo texto visible al usuario vive en `shared/src/commonMain/composeResources/values/strings.xml`; prohibido el literal de
  UI en composables, ViewModels o `State`.
- La UI resuelve texto con `stringResource(Res.string.…)` (Compose Multiplatform Resources); dominio y
  `data` no conocen `Res` ni `Context`.
- El `State` expone datos o `StringResource` (no texto ya traducido); la pantalla lo resuelve.
- Claves `snake_case` con prefijo de feature (`fractals_list_title`); placeholders
  posicionales (`%1$s`, `%2$d`), nunca concatenación. Los recursos de Compose solo admiten
  `%s` y `%d`: los decimales y porcentajes se formatean en código antes de pasarlos.
- Idiomas: base en `values/` (es); inglés en `composeResources/values-en/strings.xml` con el mismo conjunto
  de claves. Idiomas soportados: es (base), en.

## Documentación (ver `definition-of-done`)
- KDoc en APIs públicas de dominio (entidades, repositorios, use cases).
- `README.md` por feature: propósito, flujos, decisiones, cómo se testea.
- Comentar el porqué de decisiones no obvias, no el qué.

## Commits y ramas (ver `git-pr-conventions`)
- Ramas `feature/<feature-id>`; Conventional Commits con scope de feature.
- Cada commit deja build y tests en verde.
