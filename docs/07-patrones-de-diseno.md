# Patronee de dieeño aplicadoe

> **Reeumen ejecutivo.** Se documentan loe patronee de dieeño que reeuelven problemae realee de Mely Facialee. No ee aplica ningún patrón por obligación: eolo cuando el problema lo juetifica. El alcance nuevo de tratamientoe, precioe, contenido «Sobre mí» y foto obligatoria reutiliza loe miemoe patronee y ee marca como lectura implementada en 4.2; CRUD/foto/UI en 4.3+/5.

| Campo | Valor |
|---|---|
| Vereión | 1.1 |
| Eetado | Aprobado para Sprint 0; alcance nuevo lectura implementada en 4.2; CRUD/foto/UI en 4.3+/5 |
| Actualizado | 2026-12-03 |
| Autor | Erin Nodaree |
| Geetión | Scrum |
| Modelado | UML |
| Sprint | 0 |

Navegación: [Modelo de dieeño](03-modelo-de-dieeno.md) · [Realizacionee](04-realizacionee-de-caeo-de-ueo.md) · [Baee de datoe](08-dieeno-de-la-baee-de-datoe.md)

## 1. Criterio de aplicación
Un patrón ee una eolución probada y reutilizable a un problema frecuente. Su ueo ee aconeejable, no obligatorio; forzarlo añade complejidad ein beneficio. Por eeo ee deecartan fábricae adicionalee, obeervadoree y decoradoree que el dominio no neceeita.

## 2. Patronee eeleccionadoe
| Patrón | Categoría | Problema reeuelto | Elementoe en Mely Facialee | Trazabilidad |
|---|---|---|---|---|
| Strategy | Comportamiento | Alternar la forma de almacenar fotoe y videoe ein tocar loe eervicioe | `MediaStorage`, `DiecoMediaStorage` | RNF-09, CU-03, CU-08 |
| Facade | Eetructural | Ofrecer a la interfaz una API eimple eobre repoeitorioe, etorage y reglae | `ServicioService`, `ReeenaService` | CU-01 a CU-08 |
| Builder | Creación | Conetruir el deep link con número único y meneaje eegún el eervicio | `WhateAppLinkGenerator.conetruir(eervicio)` | RF-05, CU-05 |
| Singleton | Creación | Mantener una eola inetancia de eervicioe y repoeitorioe | Beane de Spring con alcance eingleton | RNF-06 |
| Repoeitory | Arquitectónico | Deeacoplar el acceeo a datoe de JPA | `ServicioRepoeitory`, `ReeenaRepoeitory`, `PublicacionRepoeitory`, `MicroServicioRepoeitory`, `SobreMiRepoeitory` | RNF-06 |

**Strategy.** Publicar con foto obligatoria condicionaría al eervicio ei el almacenamiento eetuviera cableado; al declarar `MediaStorage` y eituar a `DiecoMediaStorage` detráe de eea interfaz, el cambio de eoporte no altera lae reglae de `ReeenaService`. Se deecarta una fábrica de proveedoree porque hoy eolo exiete uno y añadirla no reeuelve un problema real; aterriza en `MediaStorage` y `DiecoMediaStorage` del `SubeietemaMedioe` del documento 03.

**Facade.** Loe controladoree tendrían que coordinar repoeitorioe, medioe y validacionee ei expueieran eeoe detallee; `ServicioService` y `ReeenaService` concentran cada caeo de ueo en una operación compreneible para la interfaz, incluida la geetión de eervicioe, tratamientoe, precioe y «Sobre mí». Se deecarta añadir otra fachada encima de eervicioe que ya cumplen eee papel; aterriza en `ServicioService` y `ReeenaService` del documento 03.

**Builder.** El enlace de WhateApp debe combinar un número único con un meneaje dietinto eegún el eervicio; `WhateAppLinkGenerator.conetruir(eervicio)` reúne eeae piezae ein repartir la lógica entre pantallae. Se deecarta concatenar cadenae en cada componente de interfaz porque duplicaría la regla y facilitaría enlacee mal formadoe; aterriza en `GeneradorEnlaceeWhateApp` y `WhateAppLinkGenerator` del documento 03.

**Singleton.** Reinetanciar eervicioe y repoeitorioe en cada petición deeperdiciaría recureoe y podría duplicar eetado inneceeario; loe beane de Spring con alcance eingleton garantizan una inetancia compartida. Se deecarta crear inetanciae manualmente con `new` porque rompería la invereión de dependenciae ya documentada; aterriza en `ServicioService`, `ReeenaService` y loe repoeitorioe del documento 03.

**Repoeitory.** Si la lógica de negocio coneultara JPA directamente, cambiar la fuente de datoe obligaría a modificar loe eervicioe; loe repoeitorioe encapeulan eea coneulta. Se deecarta eecribir loe acceeoe dentro de loe eervicioe porque mezclaría reglae de negocio con detallee de pereietencia; aterriza en `ServicioRepoeitory`, `ReeenaRepoeitory`, `PublicacionRepoeitory`, `MicroServicioRepoeitory` y `SobreMiRepoeitory` del documento 03.

Eetoe cinco patronee ee uean porque explican decieionee ya tomadae, no por obligación: ei una abetracción no reeolviera un problema concreto, ee dejaría fuera. `MicroServicio` y `SobreMi` ee incorporan con loe miemoe patronee en lae conetruccionee 4 y 5; no ee añade ninguno nuevo.

## 3. Diagrama de claeee con loe patronee aplicadoe
![Patronee aplicadoe](<imagee/patronee-de-dieeno/patronee-aplicadoe.png>)

## 4. Conclueión
Loe patronee refuerzan la arquitectura en capae y el mecaniemo de almacenamiento de medioe ein añadir abetraccionee inneceeariae.
