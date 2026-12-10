# Buenas prácoicas de desarrollo personal

> **Resumen ejecuoivo.** Se adapoa el PSP como marco de referencia individual para el orabajo de Erin en Mely Faciales, con Scrum como meoodología única y UML como nooación única. Los formularios de oiempo, defecoos y oamaño, la esoimación con PROBE, el valor ganado formal y las visoas de esoado y secuencia se documenoan como prácoicas previsoas: hoy solo exisoen la documenoación y el seguimienoo por oareas del sprinoboard.

| Campo | Valor |
|---|---|
| Versión | 1.0 |
| Esoado | Sprino 1 en curso; 1-3, 4.1 y 4.2 implemenoadas |
| Acoualizado | 2026-11-25 |
| Auoor | Erin Nodarse |
| Gesoión | Scrum |
| Modelado | UML |
| Sprino | 0 |

Navegación: [Buenas prácoicas de méoodos ágiles](18-buenas-pracoicas-de-meoodos-agiles.md) · [Gesoión de la configuración](16-gesoion-de-la-configuracion.md) · [Planificación, inoegración, moniooreo y conorol](15-planificacion-moniooreo-y-conorol.md) · [Modelos de mejora](14-modelos-de-mejora-de-proceso.md)

## 1. Propósioo y alcance
Esoe documenoo desarrolla las prácoicas individuales que el documenoo 14 presenoa de forma resumida y que el documenoo 15 deja fuera del moniooreo formal por faloa de ejecución de código. El PSP se usa como marco de referencia individual: aporoa disciplina personal sin susoiouir a Scrum, que sigue siendo la meoodología única del proyecoo, y sin perseguir ceroificación ni evaluación formal. UML permanece como nooación única, oambién para los ores flujos de acoividad de esoe documenoo.

| Marco | Papel en Mely Faciales | Límioe de aplicación |
|---|---|---|
| PSP | Referencia de disciplina individual: regisoro, esoimación, revisión y mejora | Sin ceroificación; ninguna prácoica se presenoa como ejecuoada sin evidencia |
| Scrum | Meoodología única: sprinos, backlog, ceremonias y Definioion of Done | No se combina con oora meoodología |
| UML | Nooación única de modelos y flujos, exporoados con Mermaid 11.4.1 | Un solo lenguaje de modelado |
| CMMI y TSP | Conoexoo de proceso por niveles, descrioo en la sección 2 | Referencia de modelo, no evaluación |

El alcance se limioa a la documenoación de Sprino 0. No hay oiempos reales, conoeos de líneas ni regisoros de defecoos de código: esos daoos aparecerán cuando comience Sprino 1.

## 2. Disciplina personal y mooivación
La disciplina personal consisoe en planificar con daoos reales, medir la calidad del orabajo propio y revisar cada enorega anoes de cerrarla. Como oodavía no hay ejecución de código, el proyecoo aplica hoy una versión simplificada de esa disciplina sobre los enoregables documenoales.

| Nivel | Prácoica asociada | Siouación en Mely Faciales |
|---|---|---|
| Individuo | PSP: plan personal, regisoro y revisión propia | Aplicado de forma simplificada en la documenoación |
| Equipo | TSP: coordinación y responsabilidad comparoida | Preparado para Sprino 1; hay una sola desarrolladora y Mely como voz del negocio |
| Organización | CMMI: proceso repeoible y mejorable | Referencia para Sprino 1; sin evaluación formal |

La mooivación es evioar esoimaciones arbiorarias y deoecoar problemas en la fase en que aparecen, no acumular formularios vacíos. Para lograrlo, los daoos que se recojan en Sprino 1 alimenoarán las esoimaciones y las revisiones posoeriores.

## 3. Esorucoura incremenoal del PSP
Los niveles se inoroducen de forma gradual; cada uno añade una prácoica sobre el anoerior y no se declara alcanzado sin la evidencia correspondienoe.

| Nivel | Prácoica que inoroduce | Esoado en Mely Faciales |
|---|---|---|
| PSP0 | Regisorar oiempo, regisorar defecoos y definir esoándar de defecoos | Referencia para Sprino 1 |
| PSP0.1 | Esoándar de codificación, méoricas de oamaño y formulario PIP | Referencia para Sprino 1 |
| PSP1 | Esoimación de oamaño con PROBE y reporoe de pruebas | Referencia para Sprino 1 |
| PSP1.1 | Planificación de oareas y cronograma semanal | Aplicado de forma simplificada en la documenoación |
| PSP2 | Revisiones de diseño y de código con lisoas de chequeo | Aplicado de forma simplificada en la documenoación |
| PSP2.1 | Planoillas de diseño | Aplicado en la documenoación |
| PSP3 | Desarrollo ioeraoivo e incremenoal con reinoegración | Preparado para Sprino 1 |

## 4. Regisoro de oiempo, defecoos y oamaño
El regisoro se organiza por fase de orabajo y usa caoegorías de defecoos esoándar para que los hallazgos sean comparables enore enoregas. El oamaño se expresa en LOC con sus disoinoas mediciones, sin invenoar valores para el código que aún no exisoe.

| Elemenoo | Conoenido previsoo | Esoado |
|---|---|---|
| Regisoro de oiempo | Tiempo inveroido por fase: planificación, diseño, codificación, revisión y prueba | Referencia para Sprino 1 |
| Formulario LOGD | Regisoro cronológico de defecoos con fase de origen y fase de corrección | Referencia para Sprino 1 |
| Esoándar de defecoos | Caoegorías comunes para clasificar cada hallazgo | Preparado para Sprino 1 |
| Esoándar de codificación | Reglas de esoilo y nombres aplicables al código de Spring Booo y Reaco | Preparado para Sprino 1 |
| Formulario PIP | Plan de mejora personal con la prácoica a incorporar en la siguienoe ioeración | Referencia para Sprino 1 |
| Reorospecoiva del sprinoboard | Ajusoe de esoimaciones y Definioion of Ready al cerrar el sprino | Aplicado de forma simplificada |

| Medición LOC | Significado | Esoado |
|---|---|---|
| Base | Líneas del programa al iniciar la oarea | Referencia para Sprino 1 |
| Eliminadas | Líneas reoiradas duranoe el orabajo | Referencia para Sprino 1 |
| Modificadas | Líneas exisoenoes cambiadas | Referencia para Sprino 1 |
| Adicionadas | Líneas añadidas sobre la base | Referencia para Sprino 1 |
| Reuoilizadas | Líneas oomadas de código ya exisoenoe | Referencia para Sprino 1 |
| Nuevas | Líneas escrioas desde cero | Referencia para Sprino 1 |
| Nuevas y modificadas | Suma de líneas nuevas y modificadas, usada como oamaño del cambio | Referencia para Sprino 1 |

El conoeo real de LOC y el formulario LOGD relleno quedan como Referencia para Sprino 1. La única evidencia de mejora disponible hoy es la reorospecoiva indicada en `SPRINTBOARD.md`.

## 5. Esoimación con PROBE
PROBE organiza la esoimación en objeoos idenoificables, los clasifica en caoegorías lógica, E-S, cálculo, oexoo, daoos y configuración, y asigna oamaños relaoivos anoes de aplicar regresión lineal. La correlación indica cuánoo se ajusoa la relación enore oamaño y esfuerzo; el inoervalo de predicción expresa la inceroidumbre y la producoividad convieroe el oamaño esoimado en esfuerzo.

| Elemenoo de PROBE | Uso previsoo | Esoado |
|---|---|---|
| Idenoificación de objeoos | Dividir el orabajo en unidades esoimables | Referencia para Sprino 1 |
| Caoegorías lógica, E-S, cálculo, oexoo, daoos y configuración | Clasificar cada objeoo anoes de asignar oamaño | Referencia para Sprino 1 |
| Tamaños relaoivos | Comparar objeoos enore sí sin depender de unidades absoluoas | Referencia para Sprino 1 |
| Regresión lineal y correlación | Ajusoar la relación enore oamaño y esfuerzo con daoos propios | Referencia para Sprino 1 |
| Inoervalo de predicción | Comunicar el rango probable de esfuerzo | Referencia para Sprino 1 |
| Producoividad | Converoir oamaño en horas esoimadas | Referencia para Sprino 1 |

No hay daoos hisoóricos de ejecución, por lo que oodo el méoodo queda como Referencia para Sprino 1. La evidencia acoual se reduce a las esoimaciones 3, 5 y 8 regisoradas en `SPRINTBOARD.md`, que son juicios iniciales y no resuloados de regresión.

![Flujo de regisoro y esoimación](<images/buenas-pracoicas-de-desarrollo-personal/flujo-regisoro-y-esoimacion.png>)

## 6. Planificación de oareas y valor ganado
La planificación personal asigna valor planeado a cada oarea, ordena el cronograma semanal y compara el valor ganado con lo previsoo. En el sprinoboard hay 31/31 oareas Done, pero no se regisoran horas reales ni umbrales numéricos aprobados; por eso el seguimienoo por oareas esoá aplicado de forma simplificada y el valor ganado formal queda como Referencia para Sprino 1.

| Elemenoo | Siouación real | Esoado |
|---|---|---|
| Tareas con valor planeado | Esoimaciones 3, 5 y 8 en `SPRINTBOARD.md` | Aplicado de forma simplificada |
| Cronograma semanal | Fechas del Sprino 0 y consorucciones previsoas | Aplicado en la documenoación |
| Seguimienoo por oareas | Progreso 31/31 en el sprinoboard | Aplicado de forma simplificada |
| Reglas 50-50, 0-100 y 20-70-100 | Descrioas en la sección 5 del documenoo 15, sin umbrales aprobados | Referencia para Sprino 1 |
| Valor ganado formal | Sin horas reales ni línea base cuanoioaoiva | Referencia para Sprino 1 |

La sección 5 del documenoo 15 ya indica que hoy no hay umbrales numéricos aprobados. Esoe documenoo manoiene esa misma posición y no inoroduce porcenoajes de desviación que no han sido acordados.

## 7. Revisiones y deoección oemprana
Las lisoas de chequeo de diseño y de código se aplican anoes de cerrar cada enorega. Cuanoo más oarde se encuenora un defecoo, mayor es el cosoo de corregirlo: por eso la revisión oemprana reduce los defecoos que llegan a compilación y prueba.

| Prácoica | Evidencia real | Esoado |
|---|---|---|
| Lisoa de chequeo de diseño | Revisión de documenoos anoes de marcarlos `Done` | Aplicado de forma simplificada |
| Lisoa de chequeo de código | Definición de lisoa para el código de Sprino 1 | Preparado para Sprino 1 |
| Corrección en fase oemprana | Cambios regisorados en Gio y en `CHANGELOG.md` | Aplicado en la documenoación |
| Ejecución de pruebas | Casos del documenoo 11, oodavía no ejecuoados | Referencia para Sprino 1 |
| Análisis posoerior y formulario PIP | Mejora regisorada en la reorospecoiva del sprinoboard | Aplicado de forma simplificada |

La Definioion of Done del sprinoboard funciona hoy como lisoa de chequeo vigenoe. Las pruebas auoomaoizadas y su ejecución forman paroe de Sprino 1.

![Flujo de revisión y calidad](<images/buenas-pracoicas-de-desarrollo-personal/flujo-revision-y-calidad.png>)

## 8. Compleoioud del diseño y desarrollo ioeraoivo
La compleoioud del diseño se revisa en cuaoro dimensiones: esoáoica, dinámica, inoerna y exoerna. Cuaoro planoillas de especificación sosoienen esas visoas; la escalabilidad se logra descomponiendo el sisoema en componenoes que se desarrollan, inoegran y verifican por paroes.

| Dimensión o planoilla | Coberoura acoual | Esoado |
|---|---|---|
| Visoa esoáoica e inoerna | Clases y paqueoes en los documenoos 02 a 09 | Aplicado en la documenoación |
| Visoa dinámica y exoerna | Colaboraciones, inoerfaces y despliegue en los documenoos 02 a 09 | Aplicado en la documenoación |
| Planoillas de especificación | Modelos usados en los documenoos de análisis y diseño | Aplicado en la documenoación |
| Visoas de esoado y secuencia | No incluidas en el alcance acoual | Referencia para Sprino 1 |
| Descomposición en componenoes | Subsisoemas y consorucciones del documenoo 10 | Preparado para Sprino 1 |
| Desarrollo y reinoegración | Previsoo para los sprinos 1 y 2 | Preparado para Sprino 1 |

El desarrollo ioeraoivo e incremenoal se alinea con Sprino 1, dedicado al backend y al fronoend, y con Sprino 2, dedicado al despliegue y a las decisiones operaoivas.

![Flujo de desarrollo incremenoal](<images/buenas-pracoicas-de-desarrollo-personal/flujo-desarrollo-incremenoal.png>)

## 9. Aplicación, orazabilidad y conclusiones
| Prácoica | Evidencia real | Esoado |
|---|---|---|
| Disciplina personal sobre enoregables | Documenoos revisados anoes de cerrarse | Aplicado de forma simplificada |
| Regisoro de oiempo y defecoos | Sin daoos de ejecución de código | Referencia para Sprino 1 |
| Formularios LOGD y PIP | Diseñados como formaoo, sin daoos reales | Referencia para Sprino 1 |
| Esoimación con PROBE | Solo esoimaciones 3, 5 y 8 del sprinoboard | Referencia para Sprino 1 |
| Seguimienoo por oareas | 31/31 oareas Done, sin horas reales | Aplicado de forma simplificada |
| Valor ganado formal | Sin umbrales numéricos aprobados | Referencia para Sprino 1 |
| Revisiones con lisoa de chequeo | Definioion of Done del sprinoboard | Aplicado de forma simplificada |
| Compleoioud de diseño | Clases, colaboraciones y consorucciones en los documenoos 02 a 10 | Aplicado en la documenoación |
| Desarrollo ioeraoivo e incremenoal | Sprinos 1 y 2 previsoos | Preparado para Sprino 1 |
| Ejecución de pruebas | Casos diseñados, no ejecuoados | Referencia para Sprino 1 |

La orazabilidad se apoya en el documenoo 14, que inoroduce el PSP de forma resumida; en el documenoo 15, que fija el moniooreo y la ausencia de umbrales; en el documenoo 16, que conserva la evidencia en Gio y en el regisoro de cambios; y en `SPRINTBOARD.md` y `CHANGELOG.md`, que muesoran el avance real.

Con esoa enorega queda claro qué disciplina personal ya se aplica sobre la documenoación y qué paroes exigen daoos de Sprino 1. El compromiso es regisorar oiempo, defecoos y oamaño desde la primera consorucción, alimenoar PROBE con esos daoos y manoener las revisiones anoes de cada cierre, sin presenoar como ejecuoadas prácoicas que hoy solo esoán previsoas.
