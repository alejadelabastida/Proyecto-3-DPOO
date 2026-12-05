# Club Deportivo Séneca – Proyecto 3, Entrega única

## Participantes

1. Alejandra de la Bastida
2. Juan Jose Castro
3. Tomas Rivera

## Proyecto 3 – Interfaz gráfica del administrador (Persona 1)

1. Abra `src/presentacion/VentanaAdministrador.java`, clic derecho > **Run As > Java Application**.
2. Entre con usuario `admin` y clave `admin123` (3 intentos; si entra otro rol, se le avisa y se cierra).
3. El menú lateral tiene: Inicio (resumen y pendientes), Torneos, Equipos y jugadores, Instalaciones, Inventario y sugerencias, Turnos del personal, Competencias oficiales, Consultas y reportes y **Gráfica de ingresos**.
4. La gráfica de barras compara tienda, cafetería y mensualidades en 5 días, sin IVA ni impuesto al consumo. Filtros: fecha inicial, rubros y vista por día o total del rango.
5. Usa los mismos datos de `datos/club.dat`. La primera vez se agregan ventas, mensualidades, sugerencias y solicitudes de turno de ejemplo (`DatosAdministrador`), solo si no existen.

Pruebas nuevas (JUnit 5): `IngresosNetosTest` e `InterfazAdministradorTest`.

Documento de diseño, bocetos, diagramas UML (fuentes `.mmd`) y capturas: `Diagramas y documento/Proyecto 3 - Administrador/`.

## Proyecto 3 – Consola del administrador

1. Abra `src/consola/ConsolaAdministrador.java`, clic derecho > **Run As > Java Application**.
2. Entre con usuario `admin` y clave `admin123`. Si entra un socio o un empleado, el programa le avisa que use la consola de su rol y se cierra.
3. El menú principal tiene seis partes:
   - **Torneos internos**: crear, ver por estado, ver inscritos, asignar entrenador a un equipo, iniciar, registrar resultados, posiciones, finalizar (premios o bonos) e historial.
   - **Equipos y jugadores**: ver equipos, crear equipo, inscribir un socio en un equipo, dar de baja un jugador o un equipo.
   - **Inventario, tienda e instalaciones**: ver inventario (todo o por ubicación), ver instalaciones y si están libres en una fecha y hora, reabastecer la tienda, mover artículos entre Tienda y Bodega, y aprobar o rechazar sugerencias de los empleados.
   - **Turnos del personal**: ver los turnos y aprobar o rechazar solicitudes de cambio (no deja aprobar si quedan menos de 2 entrenadores y 1 fisioterapeuta).
   - **Reportes e historiales**: ventas por rubro (tienda, cafetería y mensualidades), asistencia, resultados, evolución del ranking e historial de reservas, partidos y sesiones, siempre entre dos fechas.
   - **Competencias oficiales**: registrar una competencia (liga o ASCUN), inscribir un equipo con su nómina y ver la tabla de posiciones.
4. Los datos se cargan y se guardan solos en `datos/club.dat`. La primera vez se crean datos de ejemplo (torneos, inventario, instalaciones y turnos).

### Pruebas JUnit del administrador

Clic derecho sobre cada archivo > **Run As > JUnit Test**. Ninguna escribe archivos.
- `GestionTorneosTest`: 15 pruebas de torneos (crear, iniciar, resultados, premios, bonos e historial).
- `AdministracionTest`: 12 pruebas de inventario (reabastecer y mover) y de reportes (ventas con mensualidades, asistencia, resultados y ranking).
- `ReservasPerfilTest`: 6 pruebas de reservas, de que el administrador no puede reservar y de la consulta del perfil.

## Proyecto 3 – Inscripciones y participantes

### Cómo ejecutar
1. Abra `src/presentacion/VentanaParticipante.java`, clic derecho > **Run As > Java Application**.
2. Los datos se cargan y se guardan solos en `datos/club.dat`. La primera vez se crean datos de ejemplo. Para empezar de cero, cierre la ventana y borre la carpeta `datos`.
3. Para salir, cierre la ventana (se guardan los cambios)

### Usuarios de prueba (todos con clave `1234`)
- Socios: `sofia` y `juan` (tenis intermedio), `maria` y `pedro` (pádel avanzado).
- Estudiante: `diana`.
- También puede crear un usuario nuevo con **Registrarme como estudiante** o **Registrarme como persona externa**.
- El administrador y los empleados no entran por esta ventana.

El usuario no se puede repetir y la clave debe tener mínimo 4 caracteres. El login da 3 intentos y no dice cuál dato falló.

### Qué hace cada pestaña
- **Torneos:** ver torneos, inscribirse, inscribir pareja (por el usuario de la pareja), retirarse y ver clasificación y resultados.
- **Academias y reservas (solo socios):** inscribirse en una disciplina, reservar una instalación, programar una práctica y ver convocatorias.
- **Compras (solo socios):** comprar en tienda o cafetería con propina, puntos de fidelidad, código de descuento o bono; ver bonos e historial
- **Gráficas (solo socios):**
  - Líneas: evolución del ELO por semanas. Filtros de disciplina y número de semanas
  - Pastel: victorias, derrotas y empates. Filtros de disciplina y tipo (todas, prácticas o torneos)
- **Perfil:** datos del usuario

### Prueba rápida
1. Entre como `sofia` > pestaña **Torneos** > elija "Copa Tenis…" > **Inscribirme**.
2. En **Gráficas**, cambie la disciplina o las semanas y vea cómo cambia la línea.

### Pruebas JUnit
Clic derecho sobre `src/pruebas/GraficasParticipanteTest.java` > **Run As > JUnit Test** (6 pruebas de los datos de las gráficas).

Interfaz gráfica de empleados (Persona 3)
Cómo ejecutar
1. Abra src/presentacion/VentanaLoginEmpleado.java, clic derecho > Run As > Java Application.
2. Inicie sesión con carlos o laura (entrenadores), o mateo (fisioterapeuta). Todos tienen clave 1234 en los datos de ejemplo.
3. La interfaz utiliza los usuarios y la información del archivo datos/club.dat. Para ejecutarla, abra el proyecto desde la carpeta que contiene src y datos, o desde la raíz del repositorio.
4. Para salir, utilice Cerrar sesión o cierre la ventana. Los cambios se guardan en el mismo archivo del club.
Funcionalidades
- Mis turnos: consultar los días y horarios asignados.
- Solicitudes: consultar las solicitudes enviadas y pedir cambios de turno.
- Sugerencias: enviar sugerencias de productos para la tienda o cafetería y consultar las anteriores.
- Compras: comprar productos de tienda y cafetería, y consultar el código de descuento del empleado.
- Torneos: consultar torneos, participantes, inscripciones e historial; inscribirse y retirarse. Los entrenadores también pueden gestionar la inscripción de equipos.
- Gestión deportiva (solo entrenadores): organizar entrenamientos, registrar asistencia y evaluación, programar partidos internos, definir alineaciones, registrar resultados internos, estadísticas y tarjetas, resultados de competencias y prácticas, y consultar las sesiones del entrenador.
El fisioterapeuta tiene acceso a las cinco primeras secciones, pero no a Gestión deportiva. Los usuarios que no sean empleados no pueden ingresar a esta interfaz.
Prueba rápida
1. Entre con carlos / 1234 y compruebe que aparezcan las seis secciones del menú.
2. Abra Mis turnos y luego Gestión deportiva para revisar sus nueve opciones.
3. Cierre sesión y entre con mateo / 1234; compruebe que no aparezca Gestión deportiva.
4. En Sugerencias, envíe una sugerencia y consulte Ver mis sugerencias para comprobar que quedó registrada.
