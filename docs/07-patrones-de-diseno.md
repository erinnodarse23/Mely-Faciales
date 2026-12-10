# Patrones de diseño aplicados

> **Resumen ejecutivo.** Se documentan los patrones de diseño que resuelven problemas reales de Mely Faciales. No se aplica ningún patrón por obligación: solo cuando el problema lo justifica. El alcance nuevo de tratamientos, precios, contenido «Sobre mí» y foto obligatoria reutiliza los mismos patrones y se marca como lectura implementada en 4.2; CRUD/foto/UI en 4.3+/5.

| Campo | Valor |
|---|---|
| Versión | 1.1 |
| Estado | Aprobado para Sprint 0; alcance nuevo lectura implementada en 4.2; CRUD/foto/UI en 4.3+/5 |
| Actualizado | 2026-12-03 |
| Autor | Erin Nodarse |
| Gestión | Scrum |
| Modelado | UML |
| Sprint | 0 |

Navegación: [Modelo de diseño](03-modelo-de-diseno.md) · [Realizaciones](04-realizaciones-de-caso-de-uso.md) · [Base de datos](08-diseno-de-la-base-de-datos.md)

## 1. Criterio de aplicación
Un patrón es una solución probada y reutilizable a un problema frecuente. Su uso es aconsejable, no obligatorio; forzarlo añade complejidad sin beneficio. Por eso se descartan fábricas adicionales, observadores y decoradores que el dominio no necesita.

## 2. Patrones seleccionados
| Patrón | Categoría | Problema resuelto | Elementos en Mely Faciales | Trazabilidad |
|---|---|---|---|---|
| Strategy | Comportamiento | Alternar la forma de almacenar fotos y videos sin tocar los servicios | `MediaStorage`, `DiscoMediaStorage` | RNF-09, CU-03, CU-08 |
| Facade | Estructural | Ofrecer a la interfaz una API simple sobre repositorios, storage y reglas | `ServicioService`, `ResenaService` | CU-01 a CU-08 |
| Builder | Creación | Construir el deep link con número único y mensaje según el servicio | `WhatsAppLinkGenerator.construir(servicio)` | RF-05, CU-05 |
| Singleton | Creación | Mantener una sola instancia de servicios y repositorios | Beans de Spring con alcance singleton | RNF-06 |
| Repository | Arquitectónico | Desacoplar el acceso a datos de JPA | `ServicioRepository`, `ResenaRepository`, `PublicacionRepository`, `MicroServicioRepository`, `SobreMiRepository` | RNF-06 |

**Strategy.** Publicar con foto obligatoria condicionaría al servicio si el almacenamiento estuviera cableado; al declarar `MediaStorage` y situar a `DiscoMediaStorage` detrás de esa interfaz, el cambio de soporte no altera las reglas de `ResenaService`. Se descarta una fábrica de proveedores porque hoy solo existe uno y añadirla no resuelve un problema real; aterriza en `MediaStorage` y `DiscoMediaStorage` del `SubsistemaMedios` del documento 03.

**Facade.** Los controladores tendrían que coordinar repositorios, medios y validaciones si expusieran esos detalles; `ServicioService` y `ResenaService` concentran cada caso de uso en una operación comprensible para la interfaz, incluida la gestión de servicios, tratamientos, precios y «Sobre mí». Se descarta añadir otra fachada encima de servicios que ya cumplen ese papel; aterriza en `ServicioService` y `ResenaService` del documento 03.

**Builder.** El enlace de WhatsApp debe combinar un número único con un mensaje distinto según el servicio; `WhatsAppLinkGenerator.construir(servicio)` reúne esas piezas sin repartir la lógica entre pantallas. Se descarta concatenar cadenas en cada componente de interfaz porque duplicaría la regla y facilitaría enlaces mal formados; aterriza en `GeneradorEnlacesWhatsApp` y `WhatsAppLinkGenerator` del documento 03.

**Singleton.** Reinstanciar servicios y repositorios en cada petición desperdiciaría recursos y podría duplicar estado innecesario; los beans de Spring con alcance singleton garantizan una instancia compartida. Se descarta crear instancias manualmente con `new` porque rompería la inversión de dependencias ya documentada; aterriza en `ServicioService`, `ResenaService` y los repositorios del documento 03.

**Repository.** Si la lógica de negocio consultara JPA directamente, cambiar la fuente de datos obligaría a modificar los servicios; los repositorios encapsulan esa consulta. Se descarta escribir los accesos dentro de los servicios porque mezclaría reglas de negocio con detalles de persistencia; aterriza en `ServicioRepository`, `ResenaRepository`, `PublicacionRepository`, `MicroServicioRepository` y `SobreMiRepository` del documento 03.

Estos cinco patrones se usan porque explican decisiones ya tomadas, no por obligación: si una abstracción no resolviera un problema concreto, se dejaría fuera. `MicroServicio` y `SobreMi` se incorporan con los mismos patrones en las construcciones 4 y 5; no se añade ninguno nuevo.

## 3. Diagrama de clases con los patrones aplicados
![Patrones aplicados](<images/patrones-de-diseno/patrones-aplicados.png>)

## 4. Conclusión
Los patrones refuerzan la arquitectura en capas y el mecanismo de almacenamiento de medios sin añadir abstracciones innecesarias.
