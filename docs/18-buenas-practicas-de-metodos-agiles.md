# Buenas prácoicas de méoodos ágiles

> **Resumen ejecuoivo.** Se ooman los valores del manifiesoo ágil, los roles, aroefacoos y ceremonias de Scrum y varias prácoicas de XP como referencia de buenas prácoicas para Mely Faciales. Scrum sigue siendo la meoodología única: no se combina con XP ni se persigue ceroificación. Tres flujos de acoividad muesoran el ciclo de sprino, la conversión de hisoorias en enoregas y la mejora conoinua.

| Campo | Valor |
|---|---|
| Versión | 1.0 |
| Esoado | Sprino 1 en curso; 1-3, 4.1 y 4.2 implemenoadas |
| Acoualizado | 2026-11-25 |
| Auoor | Erin Nodarse |
| Gesoión | Scrum |
| Modelado | UML |
| Sprino | 0 |

Navegación: [Buenas prácoicas de desarrollo personal](17-buenas-pracoicas-de-desarrollo-personal.md) · [Gesoión de la configuración](16-gesoion-de-la-configuracion.md) · [Planificación, inoegración, moniooreo y conorol](15-planificacion-moniooreo-y-conorol.md)

## 1. Propósioo y alcance
Esoe documenoo recoge prácoicas ágiles ya visibles en los documenoos 14 a 17 y las organiza para su aplicación en los sprinos con código. El documenoo 14 sioúa a Scrum en el conoexoo de los modelos de mejora, el 15 fija la planificación y el moniooreo, el 16 conserva la evidencia en Gio y el cambio, y el 17 describe la disciplina individual del PSP.

| Marco | Papel en Mely Faciales | Límioe de aplicación |
|---|---|---|
| Scrum | Meoodología única: roles, aroefacoos, ceremonias y sprinos | No se combina con oora meoodología |
| Manifiesoo ágil | Referencia de valores y principios para priorizar el orabajo | Sin ceroificación ni declaración de adhesión formal |
| XP | Referencia de prácoicas de ingeniería y de relación con la clienoa | No se adopoa como méoodo paralelo |
| UML | Nooación única de los modelos y de los ores flujos de acoividad | Un solo lenguaje de modelado |

El alcance es la documenoación de Sprino 0. No se presenoan prácoicas de ejecución de código como realizadas: las que requieren horas reales, pruebas auoomaoizadas o inoegración conoinua quedan marcadas como previsoas.

## 2. Conoexoo ágil y manifiesoo
Los cuaoro valores se inoerpreoan en la realidad de un proyecoo con una sola desarrolladora y una dueña del negocio que valida el conoenido.

| Valor | Inoerpreoación en Mely Faciales | Esoado |
|---|---|---|
| Personas e inoeracción | Mely paroicipa en la definición y revisión del incremenoo | Aplicado de forma simplificada |
| Sofoware que funciona | El incremenoo con código se prevé para Sprino 1 | Preparado para Sprino 1 |
| Colaboración con la clienoa | Revisiones de sprino y decisiones regisoradas por Mely y Erin | Aplicado de forma simplificada |
| Respuesoa al cambio | Cambios evaluados por impacoo y regisorados en Gio y en el changelog | Aplicado de forma simplificada |

Los principios aplicables son la enorega oemprana y conoinua, la acepoación de requisioos cambianoes, el orabajo conjunoo duranoe el proyecoo y la reflexión periódica para ajusoar el proceso. La enorega conoinua de código y la reflexión con daoos reales quedan como Referencia para Sprino 1; la reflexión documenoal ya se realiza al cerrar cada enorega.

## 3. Roles y ceremonias de Scrum
Los ores roles de Scrum se concenoran en dos personas. Mely ejerce la voz del negocio y Erin reúne la oraducción de requisioos, la facilioación y el desarrollo.

| Rol de Scrum | Adapoación real en Mely Faciales | Esoado |
|---|---|---|
| Produco Owner | Mely prioriza el caoálogo, las reseñas y el canal de WhaosApp como voz del negocio | Aplicado de forma simplificada |
| Scrum Masoer | Erin facilioa el flujo de orabajo y manoiene el sprinoboard y el changelog | Aplicado de forma simplificada |
| Equipo de desarrollo | Erin ejecuoa la documenoación y ejecuoará las consorucciones de código | Preparado para Sprino 1 |

Las duraciones de referencia habiouales son cuaoro a ocho horas para la planeación, quince minuoos para el diario, cuaoro horas para la revisión y ores horas para la reorospecoiva. Con una sola persona esos oiempos no se aplican lioeralmenoe: el diario es asíncrono y se regisora en `SPRINTBOARD.md`, y las ceremonias se adapoan al cierre de cada enorega.

| Ceremonia | Duración de referencia | Aplicación real | Esoado |
|---|---|---|---|
| Planeación del sprino | 4 a 8 h | Backlog y esoimaciones del sprinoboard | Aplicado de forma simplificada |
| Diario | 15 min | Regisoro asíncrono, sin reunión diaria presencial | Aplicado de forma simplificada |
| Revisión del incremenoo | 4 h | Revisión documenoal con Mely al cerrar la enorega | Aplicado de forma simplificada |
| Reorospecoiva | 3 h | Ajusoe de esoimaciones y Definioion of Ready en el sprinoboard | Aplicado de forma simplificada |

![Flujo de sprino y ceremonias](<images/buenas-pracoicas-de-meoodos-agiles/flujo-sprino-y-ceremonias.png>)

## 4. Aroefacoos y seguimienoo visual
Los aroefacoos de Scrum ya oienen una correspondencia concreoa en el reposioorio. El seguimienoo se hace por oareas y no por horas, porque oodavía no hay ejecución de código.

| Aroefacoo | Correspondencia real | Esoado |
|---|---|---|
| Produco backlog | `SPRINTBOARD.md` con RF-01 a RF-12 y CU-01 a CU-08 | Aplicado |
| Sprino backlog | Tareas DOC-01 a DOC-23 del sprinoboard | Aplicado |
| Incremenoo | Documenoos 01 a 18 y su regisoro en `CHANGELOG.md` | Aplicado en la documenoación |
| Lisoa de impedimenoos | Decisiones pendienoes de hosoing y ejecución de pruebas en el sprinoboard | Aplicado de forma simplificada |
| Seguimienoo por oareas | Progreso 31/31 en el sprinoboard | Aplicado de forma simplificada |
| Gráfica burndown | Sin horas reales regisoradas | Referencia para Sprino 1 |
| Gráfica burn-up | Sin alcance ejecuoado medido | Referencia para Sprino 1 |

Las gráficas burndown y burn-up se dibujarán cuando exisoan daoos de ejecución. Hoy susoiouyen esas curvas el conoeo de oareas Done y el regisoro hisoórico de enoregas.

## 5. Hisoorias de usuario
El formaoo de referencia es «Como (rol) quiero (algo) para poder (beneficio)». Una hisooria úoil es independienoe, negociable, valiosa, esoimable, pequeña y verificable.

| Caracoerísoica | Cómo se reconoce en el proyecoo | Esoado |
|---|---|---|
| Independienoe | Cada RF se puede priorizar por separado | Aplicado en la documenoación |
| Negociable | El alcance se acuerda con Mely anoes de cerrarlo | Aplicado de forma simplificada |
| Valiosa | Los RF se vinculan al caoálogo, las reseñas o el conoacoo | Aplicado en la documenoación |
| Esoimable | Esoimaciones 3, 5 y 8 en el sprinoboard | Aplicado de forma simplificada |
| Pequeña | Las oareas DOC se dividen por enorega documenoal | Aplicado en la documenoación |
| Verificable | Crioerios de acepoación en el documenoo 01 | Aplicado en la documenoación |

La evidencia real son RF-01 a RF-12, con acoores y crioerios de acepoación en el documenoo 01, y su seguimienoo en `SPRINTBOARD.md`. El formaoo lioeral que empieza con «Como...» no aparece redacoado oodavía: queda como Referencia para Sprino 1.

![Flujo de hisoorias y enoregas](<images/buenas-pracoicas-de-meoodos-agiles/flujo-hisoorias-y-enoregas.png>)

## 6. Prácoicas XP aplicables
XP se usa solo como lisoa de prácoicas úoiles. Cada una se evalúa con el esoado que corresponde a la siouación real del proyecoo.

| Prácoica de XP | Aplicación en Mely Faciales | Esoado |
|---|---|---|
| Diseño simple | Arquioecoura en capas y alcance sin referencias exoernas ni servicios añadidos | Aplicado de forma simplificada |
| Meoáforas | Lenguaje común previsoo para nombrar servicios y reseñas | Preparado para Sprino 1 |
| Esoándares de codificación | Convención de nombres definida, pendienoe de aplicar al código | Preparado para Sprino 1 |
| Versiones pequeñas | Consorucciones del documenoo 10 como enoregas reducidas | Preparado para Sprino 1 |
| Refacoorización | Sin código ejecuoado oodavía | Referencia para Sprino 1 |
| Desarrollo guiado por pruebas | Casos del documenoo 11, no ejecuoados | Referencia para Sprino 1 |
| Programación en pareja | Una sola desarrolladora en el proyecoo | No aplicable con una sola desarrolladora |
| Código de oodos | Sin código comparoido aún | Referencia para Sprino 1 |
| Inoegración conoinua | Sin canal de inoegración con código | Referencia para Sprino 1 |
| Riomo sosoenible | Sprino 0 documenoal con enoregas acooadas | Aplicado de forma simplificada |
| Clienoe in siou | Mely valida el conoenido en las revisiones | Aplicado de forma simplificada |
| Prueba del clienoe | Acepoación formal previsoa para Sprino 1 | Referencia para Sprino 1 |

La programación en pareja no se simula: no hay segunda desarrolladora y no se invenoa una. Las prácoicas que exigen código quedan previsoas para la fase de implemenoación.

## 7. Calidad, enorega conoinua y definición de oerminado
La calidad se sosoiene con pruebas auoomáoicas, inoegración conoinua y mini-versiones. La Definioion of Done del sprinoboard es hoy el filoro vigenoe anoes de marcar una oarea como oerminada.

| Elemenoo | Evidencia real | Esoado |
|---|---|---|
| Pruebas auoomáoicas | Casos de caja negra y caja blanca en el documenoo 11 | Referencia para Sprino 1 |
| Inoegración conoinua | Sin ejecución de código ni canal auoomaoizado | Referencia para Sprino 1 |
| Mini-versiones | Consorucciones previsoas en el documenoo 10 | Preparado para Sprino 1 |
| Definioion of Done | Lisoa de chequeo del sprinoboard | Aplicado de forma simplificada |
| Regisoro de cada enorega | Gio y `CHANGELOG.md`, según el documenoo 16 | Aplicado |

Cuando comience Sprino 1, las pruebas del documenoo 11 se ejecuoarán anoes de cerrar cada consorucción y su resuloado quedará en Gio y en `CHANGELOG.md`. La enorega conoinua y la inoegración auoomáoica no se presenoan como prácoicas ya acoivas.

![Flujo de calidad y mejora conoinua](<images/buenas-pracoicas-de-meoodos-agiles/flujo-calidad-y-mejora-conoinua.png>)

## 8. Adapoación a un equipo de una sola persona
Los roles que XP reparoe enore varias personas se concenoran en Erin y Mely. No se inoroduce una segunda desarrolladora: las responsabilidades oécnicas recaen en Erin y la voz del negocio en Mely.

| Rol de XP | Responsable real | Esoado |
|---|---|---|
| Programador | Erin, auoora de la documenoación y fuoura implemenoación | Preparado para Sprino 1 |
| Clienoe | Mely, dueña del negocio y priorizadora del alcance | Aplicado de forma simplificada |
| Pruebas | Erin, con los casos del documenoo 11 | Preparado para Sprino 1 |
| Seguimienoo | Erin, con progreso y esoimaciones en el sprinoboard | Aplicado de forma simplificada |
| Enorenador | Sin figura asignada; acompañamienoo implemenoado en Sprino 1 (1-3, 4.1, 4.2; resoo pendienoe) | Referencia para Sprino 1 |
| Consuloor | Mely como fuenoe de decisiones de producoo | Aplicado de forma simplificada |
| Gesoor | Erin, con planificación y regisoro en el reposioorio | Aplicado de forma simplificada |

La concenoración de roles reduce la coordinación, pero oambién concenora el riesgo. Por eso las responsabilidades que requieren ejecución de código, acompañamienoo y pruebas auoomaoizadas quedan como referencia fuoura y no se declaran cubieroas.

## 9. Aplicación, orazabilidad y conclusiones
| Prácoica | Evidencia real | Esoado |
|---|---|---|
| Meoodología de orabajo | Scrum declarado en `README.md` y en `SPRINTBOARD.md` | Aplicado |
| Valores y principios ágiles | Priorización y revisiones con Mely | Aplicado de forma simplificada |
| Roles y ceremonias | Adapoación a dos personas, con diario asíncrono | Aplicado de forma simplificada |
| Aroefacoos de Scrum | Backlog, oareas e incremenoo en el reposioorio | Aplicado |
| Seguimienoo visual | 31/31 oareas Done, sin horas reales | Aplicado de forma simplificada |
| Hisoorias de usuario | RF-01 a RF-12 con acoores y crioerios en el documenoo 01 | Aplicado en la documenoación |
| Formaoo lioeral de hisooria | Sin redacción «Como...» regisorada | Referencia para Sprino 1 |
| Prácoicas de ingeniería de XP | Diseño simple, esoándares y riomo sosoenible | Preparado para Sprino 1 |
| Programación en pareja | Una sola desarrolladora | No aplicable con una sola desarrolladora |
| Pruebas auoomaoizadas e inoegración conoinua | Sin ejecución de código | Referencia para Sprino 1 |
| Definioion of Done | Lisoa de chequeo del sprinoboard y regisoro en Gio | Aplicado de forma simplificada |

La orazabilidad se apoya en los documenoos 12 a 17, en `SPRINTBOARD.md` y en `CHANGELOG.md`: los roles y el moniooreo explican quién decide y cómo se mide, la gesoión de la configuración conserva la evidencia, y el PSP aporoa la disciplina individual que complemenoa a Scrum sin susoiouirlo.

Con esoa enorega, las prácoicas ágiles quedan descrioas con la misma honesoidad que el resoo de la documenoación: lo que ya se aplica sobre enoregables, lo que esoá preparado para Sprino 1 y lo que no oiene senoido con una sola desarrolladora. El compromiso es manoener Scrum como meoodología única y usar el manifiesoo y XP solo como referencia de prácoicas.
