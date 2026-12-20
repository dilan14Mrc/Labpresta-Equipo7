# LabPresta – La Presta - Equipo 7

**Escenario C – LabPresta**  
Proyecto IB de la asignatura ISID432 Desarrollo y Mantenimiento de Software  
Escuela Politécnica Nacional (EPN)

## Integrantes del equipo

| Integrante | Rol |
|---|---|
| Ing. Evelyn Mosquera | Product Owner |
| Katherin Maila | Scrum Master y desarrolladora |
| Dilan Simbaña | Desarrollador |
| Justin Pila | Desarrollador |
| Andrea Yapuna | Desarrolladora |


## Descripción del proyecto

LabPresta permite registrar equipos y usuarios, y controlar los préstamos y las devoluciones para conocer en todo momento dónde se encuentra cada equipo.

## Requisitos

- Java JDK 21 o superior.

## Cómo ejecutar la aplicación

1. Verificar que Java 21 o una versión superior esté instalado.
2. Abrir la carpeta `dist`.
3. Comprobar que dentro de `dist` estén el archivo `labpresta-1.0-SNAPSHOT.jar` y los archivos CSV de datos (`equipos.csv`, `usuarios.csv` y `prestamos.csv`).
4. Abrir una terminal en la carpeta `dist`.
5. Ejecutar:

```bash
java -jar labpresta-1.0-SNAPSHOT.jar
```
## Sprint 1 (Proyecto IB)

- **HU-C1 Registrar equipos:** registra equipos con código único, tipo y descripción; inician en estado Disponible y pueden pasar a En mantenimiento.
- **HU-C2 Registrar usuarios:** registra estudiantes y docentes con cédula única y permite buscarlos por cédula o por el inicio del nombre.
- **HU-C3 Prestar y recibir equipos:** presta solo equipos Disponibles calculando la fecha límite según el tipo de usuario, y registra la devolución devolviendo el equipo a Disponible.

## Sprint 2 (Proyecto IIB)

Historias nuevas, desarrolladas con TDD (primero el test, después el código):

- **HU-C4 Préstamos vencidos:** en Préstamos → Ver seguimiento → filtro "Vencidos" se ve el equipo, el usuario, su teléfono y los días de atraso, del más atrasado al menos atrasado.
- **HU-C5 Bloqueo por atrasos:** un usuario con 2 o más devoluciones tardías no puede pedir equipos durante 7 días desde la última; el mensaje indica la fecha en que podrá volver a pedir.
- **DEF-01 (defecto del sprint 1):** la búsqueda de usuarios coincide con el inicio de la cédula o de cada palabra del nombre, sin importar mayúsculas ni tildes.

### Pruebas
En NetBeans: clic derecho en el proyecto → Test (Alt+F6). Los 27 tests de JUnit deben pasar.

### Datos de prueba
Los CSV de `dist` traen 3 préstamos vencidos y a Ana Salazar bloqueada hasta el 24/12/2026 (el bloqueo depende de la fecha real del día).

## Tableros de Trello

- Sprint 1: https://trello.com/b/HLZxh3Bt/labpresta-escenario-c-equipo7
- Sprint 2: https://trello.com/b/7DaQYWFV/labprestasprint-2equipo-7