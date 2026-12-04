# Sistema de Inventarios ACIEL · Módulo JDBC

Módulo de gestión de activos fijos del Sistema de Inventarios ACIEL, implementado
en Java 21 con conexión directa a MySQL 8 mediante JDBC. Forma parte de la
evidencia **GA7-220501096-AA2-EV01 — Codificación de módulos del software**.

El módulo opera sobre la misma base de datos del sistema web
(`sistema_inventarios`) y sobre el mismo modelo de dominio: tipos de activo,
activos, estados y valores. Implementa las operaciones de **inserción, consulta,
actualización y eliminación** con sentencias preparadas y validaciones de negocio.

## Tecnologías

| Elemento | Versión |
|---|---|
| Java | 21 (Temurin 21.0.13.1) |
| MySQL | 8.0.46 |
| Driver | MySQL Connector/J 9.1.0 |
| Versionamiento | Git + GitHub |

## Requisitos

- JDK 21 instalado y `JAVA_HOME` configurado, o `javac` y `java` en el PATH.
- MySQL 8 en ejecución.
- Base de datos `sistema_inventarios` con las tablas `activos` y `tipos_activo`.
- El archivo `lib/mysql-connector-j-9.1.0.jar` incluido en el proyecto.

## Configuración de la conexión

1. Copie el archivo de ejemplo:

   ```powershell
   Copy-Item config/db.properties.example config/db.properties
   ```

2. Edite `config/db.properties` con el usuario y la clave de MySQL:

   ```properties
   db.url=jdbc:mysql://127.0.0.1:3306/sistema_inventarios?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Bogota&characterEncoding=UTF-8
   db.usuario=inventario
   db.clave=SU_CLAVE
   ```

3. Como alternativa, defina las variables de entorno `ACIEL_DB_URL`,
   `ACIEL_DB_USUARIO` y `ACIEL_DB_CLAVE`.

`config/db.properties` está excluido con `.gitignore` para no publicar credenciales.

## Compilación y ejecución

Desde la raíz del proyecto:

```powershell
.\scripts\compilar.ps1
.\scripts\ejecutar.ps1
```

También se puede compilar y ejecutar manualmente:

```powershell
New-Item -ItemType Directory -Force out/classes | Out-Null
$archivos = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp "lib/*" -d out/classes $archivos
java -cp "out/classes;lib/*" co.sena.aciel.inventario.Aplicacion
```

Diagnóstico de la conexión y prueba del CRUD:

```powershell
.\scripts\diagnostico.ps1
.\scripts\prueba.ps1
```

## Estructura

```text
sistema-inventarios-jdbc/
├── config/
│   └── db.properties.example
├── docs/
│   ├── diagrama_clases.png
│   └── diagrama_casos_uso.png
├── lib/
│   └── mysql-connector-j-9.1.0.jar
├── scripts/
│   ├── compilar.ps1
│   ├── diagnostico.ps1
│   ├── ejecutar.ps1
│   └── prueba.ps1
├── sql/
│   ├── consultas_verificacion.sql
│   └── esquema_referencia.sql
└── src/co/sena/aciel/inventario/
    ├── Aplicacion.java
    ├── DiagnosticoBD.java
    ├── PruebaCrud.java
    ├── config/ConexionBD.java
    ├── dao/ActivoDao.java
    ├── dao/TipoActivoDao.java
    ├── dao/jdbc/ActivoDaoJdbc.java
    ├── dao/jdbc/TipoActivoDaoJdbc.java
    ├── excepcion/AccesoDatosException.java
    ├── excepcion/ValidacionException.java
    ├── modelo/Activo.java
    ├── modelo/EstadoActivo.java
    ├── modelo/TipoActivo.java
    ├── servicio/ActivoServicio.java
    └── vista/Consola.java
```

## Funcionalidades

| Operación | Método del servicio | Sentencia SQL |
|---|---|---|
| Insertar | `registrar(Activo)` | `INSERT INTO activos ...` |
| Consultar | `buscarPorId(long)`, `buscarPorSerial(String)`, `listar()` | `SELECT ...` |
| Actualizar | `actualizar(Activo)` | `UPDATE activos ...` |
| Eliminar | `eliminar(long)` | `DELETE FROM activos WHERE id = ?` |

El menú de consola permite ejecutar las cuatro operaciones y filtrar por estado.

## Estándares aplicados

- Paquetes en minúsculas con dominio invertido: `co.sena.aciel.inventario.*`.
- Clases en PascalCase y sustantivos: `ActivoServicio`, `ActivoDaoJdbc`.
- Métodos en camelCase y con verbo: `registrar`, `buscarPorId`, `listarPorEstado`.
- Variables y parámetros en camelCase: `numeroPlaca`, `fechaFinGarantia`.
- Constantes en MAYÚSCULAS con guion bajo: `SQL_INSERTAR`, `SERIAL_PRUEBA`.
- Cuatro espacios de indentación, Javadoc en clases y métodos públicos.
- `PreparedStatement` en todas las sentencias y cierre con try-with-resources.

## Base de datos

El módulo usa las tablas `tipos_activo` y `activos` del esquema
`sistema_inventarios`. El script `sql/esquema_referencia.sql` documenta las
columnas utilizadas; `sql/consultas_verificacion.sql` contiene las consultas de
comprobación.

## Repositorio

- Código: https://github.com/sigilfredolara/sistema-inventarios-jdbc
- Sistema web completo: https://github.com/sigilfredolara/sistema-inventarios-aciel

## Informe de la evidencia

El informe técnico con la explicación del diseño, el código, las pruebas y las capturas
de ejecución se encuentra en:

- `docs/informe/Sigilfredo_lara_GA7-220501096-AA2-EV01.pdf`
- `docs/informe/Sigilfredo_lara_GA7-220501096-AA2-EV01.docx`
- `ENLACE_REPOSITORIO.txt`

## Autor

**Sigilfredo Lara González**  
Programa Análisis y Desarrollo de Software · SENA  
Evidencia GA7-220501096-AA2-EV01
