# Modelo 05 · Liga de fútbol

**Nivel:** avanzado
**Diagrama:** [liga.puml](liga.puml)

## Contexto

Una federación quiere una aplicación para gestionar sus competiciones de fútbol. Cada competición se juega por temporadas y en cada temporada participan unos equipos. Los equipos tienen estadio, entrenador y una plantilla de jugadores. Los partidos enfrentan a un equipo local y a uno visitante, y de cada gol se registra quién lo marcó y quién dio la asistencia.

## Entidades y atributos

### Competicion → tabla `competiciones`

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| nombre | String | Nombre de la competición ("Liga Gallega Juvenil"). Es único. |
| pais | String | País o región donde se disputa. |

### Temporada → tabla `temporadas`
Una edición de la competición.

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| nombre | String | Por ejemplo `"2026-27"`. |
| fechaInicio, fechaFin | LocalDate | Primer y último día de la temporada. |

### Estadio → tabla `estadios`

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| nombre | String | Nombre del campo. |
| ciudad | String | Localidad. |
| capacidad | Integer | Número de espectadores que caben. |

### Equipo → tabla `equipos`

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| nombre | String | Nombre del club. Es único. |
| ciudad | String | Ciudad a la que representa. |
| anioFundacion | Integer | Año en que se fundó. |
| escudoUrl | String | Ruta o URL a la imagen del escudo. |

### Entrenador → tabla `entrenadores`

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| nombre, apellidos | String | Nombre completo. |
| licencia | String | Número de licencia federativa de entrenador. Es único. |

### Jugador → tabla `jugadores`

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| nombre, apellidos | String | Nombre completo. |
| fechaNacimiento | LocalDate | Sirve para las categorías por edad. |
| dorsal | Integer | Número de la camiseta. No debe repetirse dentro del mismo equipo. |
| posicion | Posicion (enum) | `PORTERO`, `DEFENSA`, `CENTROCAMPISTA` o `DELANTERO`. |
| nacionalidad | String | País. |

### Partido → tabla `partidos`

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| jornada | Integer | Número de jornada dentro de la temporada. |
| fechaHora | LocalDateTime | Día y hora del pitido inicial. |
| golesLocal, golesVisitante | Integer | Resultado. **Son null mientras el partido no se ha jugado.** |
| estado | EstadoPartido (enum) | `PROGRAMADO`, `EN_JUEGO`, `FINALIZADO` o `APLAZADO`. |

### Gol → tabla `goles`

| Atributo | Tipo | Significado |
|---|---|---|
| id | Long | Identificador interno. |
| minuto | Integer | Minuto del partido en que se marcó (1–120). |
| dePenalti | boolean | `true` si fue de penalti. |
| enPropiaPuerta | boolean | `true` si fue en propia puerta: el gol cuenta para el equipo rival del goleador. |

## Relaciones

| Relación | Cardinalidad | Anotación JPA sugerida | Lado propietario (FK) |
|---|---|---|---|
| Competicion – Temporada | 1 : N | `@OneToMany` / `@ManyToOne` | Temporada (`competicion_id`) |
| Temporada – Equipo | N : M | `@ManyToMany` + `@JoinTable(name="temporada_equipos")` | Temporada |
| Temporada – Partido | 1 : N | `@OneToMany` / `@ManyToOne` | Partido (`temporada_id`) |
| Equipo – Estadio | N : 1 (varios equipos pueden compartir estadio) | `@ManyToOne` en Equipo | Equipo (`estadio_id`) |
| Equipo – Entrenador | 1 : 1 opcional | `@OneToOne` | Equipo (`entrenador_id`, único) |
| Equipo – Jugador | 1 : N | `@OneToMany(mappedBy)` / `@ManyToOne` | Jugador (`equipo_id`, null si es agente libre) |
| Partido – Equipo (**local**) | N : 1 | `@ManyToOne @JoinColumn(name="local_id")` | Partido |
| Partido – Equipo (**visitante**) | N : 1 | `@ManyToOne @JoinColumn(name="visitante_id")` | Partido |
| Partido – Gol | 1 : N composición | `@OneToMany(cascade=ALL, orphanRemoval=true)` | Gol (`partido_id`) |
| Gol – Jugador (**goleador**) | N : 1 | `@ManyToOne(optional=false)` | Gol (`goleador_id`) |
| Gol – Jugador (**asistente**) | N : 1 opcional | `@ManyToOne` | Gol (`asistente_id`, admite null) |
| Gol – Equipo (beneficiado) | N : 1 | `@ManyToOne` | Gol (`equipo_id`) |

> **Fíjate:**
> - **Varias relaciones hacia la misma entidad:** Partido tiene dos FK hacia Equipo, y Gol dos hacia Jugador. Es obligatorio darles nombres distintos con `@JoinColumn(name=...)`. Si las haces bidireccionales, cada una necesita su propio `mappedBy` (`partidosLocal`, `partidosVisitante`…).
> - Equipo–Estadio parece un 1:1, pero se modela como **N:1** porque en la realidad dos clubes pueden compartir estadio. Debate en clase cuándo conviene un `@OneToOne` y cuándo un `@ManyToOne`.
> - El resultado (`golesLocal`, `golesVisitante`) **se podría calcular** contando los goles. Guardarlo es una *desnormalización*: compara ventajas e inconvenientes.

## Conceptos JPA que se practican

- Varias asociaciones hacia la misma entidad, con `@JoinColumn` explícito
- `@ManyToMany` con una tabla intermedia sin atributos
- Asociaciones opcionales y obligatorias
- Consultas de agregación complejas

## Ejercicios propuestos

1. Implementa el modelo. Añade una restricción única `(equipo_id, dorsal)` en `jugadores`.
2. Genera el calendario de una temporada con 4 equipos (todos contra todos, ida y vuelta).
3. Consulta JPQL: tabla de clasificación (puntos, partidos ganados, empatados y perdidos, goles a favor y en contra). *Pista: haz una consulta para los partidos como local y otra como visitante, y súmalas.*
4. Consulta JPQL: los 10 máximos goleadores de una temporada, **sin contar** los goles en propia puerta.
5. Consulta JPQL: el jugador con más asistencias de cada equipo.
6. Antes de guardar un gol, valida que el goleador pertenece a uno de los dos equipos del partido (`@PrePersist` o en la capa de servicio).
7. **Ampliación:** un jugador cambia de equipo a mitad de temporada. Diseña una entidad `Contrato` (Jugador–Equipo con `fechaInicio`, `fechaFin`, `salario`) que guarde la historia de fichajes y sustituya a la relación directa.
