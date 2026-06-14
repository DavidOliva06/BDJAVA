# MANUAL DE USUARIO
## Sistema de Gestión EAT 'N GO – Comidas a Domicilio
**Versión:** 1.0  
**Tecnología:** Java SE 24 + Swing + PostgreSQL  
**Fecha:** Junio 2026

---

## 1. DESCRIPCIÓN GENERAL DEL SISTEMA

EAT 'N GO es un sistema de gestión de escritorio desarrollado en Java con interfaz gráfica Swing, conectado a una base de datos PostgreSQL. Permite administrar todas las entidades del negocio de comidas a domicilio mediante formularios de mantenimiento (CRUD) organizados en tres categorías:

- **Catálogos (GZZ):** tablas de referencia general del sistema.
- **Maestros (V1M):** entidades principales del negocio.
- **Transacciones (V1T):** operaciones y movimientos del negocio.

El sistema gestiona un total de **26 módulos** independientes, cada uno con las operaciones de Adicionar, Modificar, Eliminar, Inactivar, Reactivar y Actualizar datos.

---

## 2. REQUISITOS DEL SISTEMA

| Componente | Requisito |
|---|---|
| Sistema Operativo | Windows 10/11 |
| Java | JDK/JRE 8 o superior (probado con Java 24) |
| Base de Datos | PostgreSQL 13 o superior |
| Driver JDBC | postgresql-42.x.x.jar en carpeta `lib/` |
| Memoria RAM | Mínimo 512 MB disponibles |
| Resolución | 1024 × 768 o superior |

---

## 3. ESTRUCTURA DE CARPETAS DEL PROYECTO

```
Java Version-BD/
├── lib/
│   └── postgresql-42.7.11.jar      ← Driver de conexión PostgreSQL
├── src/
│   └── eatngo/
│       ├── Main.java                ← Punto de entrada
│       ├── conexion/
│       │   └── ConexionDB.java      ← Configuración de conexión
│       ├── modelo/                  ← 26 clases POJO
│       ├── dao/                     ← 26 clases de acceso a datos
│       └── vista/                   ← 26 formularios + menú principal
├── out/                             ← Archivos compilados (.class)
├── alter_tables.sql                 ← Script SQL de preparación
└── MANUAL_USUARIO.md
```

---

## 4. CONFIGURACIÓN INICIAL

### 4.1 Preparar la base de datos

Antes de ejecutar el sistema por primera vez, ejecutar el script SQL que agrega la columna de estado a todas las tablas:

```sql
psql -U postgres -d <nombre_base_datos> -f alter_tables.sql
```

Este script añade la columna `EstReg CHAR(1)` con valor por defecto `'A'` a las 26 tablas, necesaria para el manejo de registros activos e inactivos.

### 4.2 Configurar la conexión

Editar el archivo `src/eatngo/conexion/ConexionDB.java` y modificar las constantes:

```java
private static final String HOST     = "localhost";   // IP del servidor
private static final String PORT     = "5432";         // Puerto PostgreSQL
private static final String DATABASE = "eatngo";       // Nombre de la BD
private static final String USER     = "postgres";     // Usuario
private static final String PASSWORD = "postgres";     // Contraseña
```

### 4.3 Compilar y ejecutar

Desde la carpeta raíz del proyecto en PowerShell:

```powershell
# Compilar
javac -cp "lib\postgresql-42.7.11.jar" -d out (Get-ChildItem -Recurse -Filter "*.java" src | Select-Object -ExpandProperty FullName)

# Ejecutar
java -cp "out;lib\postgresql-42.7.11.jar" eatngo.Main
```

---

## 5. PANTALLA PRINCIPAL

Al iniciar el sistema se muestra la ventana principal con el título **"EAT 'N GO – Comidas a Domicilio"**, organizada en tres columnas de botones:

| Columna Izquierda | Columna Central | Columna Derecha |
|---|---|---|
| Catálogos (GZZ) | Maestros (V1M) | Transacciones (V1T) |
| 7 módulos | 8 módulos | 11 módulos |

Cada botón abre el formulario CRUD correspondiente en una ventana independiente. Al pie de la pantalla principal se encuentra el botón **"Salir del Sistema"** que cierra la aplicación.

---

## 6. INTERFAZ DE LOS FORMULARIOS CRUD

Todos los formularios siguen una estructura estándar idéntica:

```
┌─────────────────────────────────────────┐
│  [Formulario de registro - campos]       │
├─────────────────────────────────────────┤
│  [Tabla de datos con registros]          │
├─────────────────────────────────────────┤
│ Adicionar │ Modificar │ Eliminar │Cancelar│
│ Inactivar │ Reactivar │Actualizar│  Salir │
└─────────────────────────────────────────┘
```

### 6.1 Zona de formulario (parte superior)

Contiene los campos de entrada del registro. Los campos con fondo gris son de solo lectura (código autogenerado y estado de registro). Los campos editables aceptan texto, números o selección en listas desplegables (JComboBox).

### 6.2 Zona de tabla (parte central)

Muestra todos los registros de la tabla en la base de datos. Al hacer clic en una fila, los datos se cargan automáticamente en el formulario superior para su visualización o edición.

### 6.3 Zona de botones (parte inferior)

Ocho botones organizados en dos filas de cuatro:

---

## 7. DESCRIPCIÓN DE BOTONES

### ADICIONAR
Inserta un nuevo registro en la base de datos con los datos ingresados en el formulario. El código (PK) es generado automáticamente por la base de datos (SERIAL). No requiere que haya un registro seleccionado en la tabla.

**Pasos:**
1. Completar los campos del formulario.
2. Hacer clic en **Adicionar**.
3. Si los datos son válidos, aparece confirmación y la tabla se actualiza.

### MODIFICAR
Actualiza el registro seleccionado con los nuevos valores del formulario.

**Pasos:**
1. Hacer clic en una fila de la tabla (los datos se cargan en el formulario).
2. Modificar los campos deseados.
3. Hacer clic en **Modificar**.

### ELIMINAR
Elimina físicamente el registro seleccionado de la base de datos. Solicita confirmación antes de proceder. Si el registro tiene dependencias en otras tablas, la operación será rechazada por integridad referencial.

**Pasos:**
1. Seleccionar una fila en la tabla.
2. Hacer clic en **Eliminar**.
3. Confirmar en el diálogo que aparece.

### CANCELAR
Limpia todos los campos del formulario y deselecciona la fila activa en la tabla, sin realizar cambios en la base de datos.

### INACTIVAR
Realiza una eliminación lógica: cambia el campo `EstReg` del registro a `'I'` (Inactivo). El registro permanece en la base de datos pero queda marcado como inactivo.

**Pasos:**
1. Seleccionar una fila en la tabla.
2. Hacer clic en **Inactivar**.

### REACTIVAR
Restaura un registro inactivo: cambia el campo `EstReg` a `'A'` (Activo).

**Pasos:**
1. Seleccionar la fila del registro inactivo.
2. Hacer clic en **Reactivar**.

### ACTUALIZAR
Recarga los datos desde la base de datos y refresca la tabla. Útil cuando otro usuario pudo haber modificado datos en la misma sesión.

### SALIR
Cierra el formulario actual y regresa a la ventana principal.

---

## 8. CAMPOS ESPECIALES

### Estado Registro (EstReg)
- Campo de solo lectura con fondo gris.
- Valores: `A` = Activo, `I` = Inactivo.
- Se asigna automáticamente `'A'` al insertar un nuevo registro.
- Se modifica únicamente con los botones **Inactivar** / **Reactivar**.

### Campos de Fecha y Fecha-Hora
- Formato para fecha: `yyyy-MM-dd` (ejemplo: `2026-06-10`)
- Formato para fecha y hora: `yyyy-MM-dd HH:mm:ss` (ejemplo: `2026-06-10 14:30:00`)
- Si se deja vacío en formularios que lo permiten, se usa la fecha y hora actual del sistema.

### Campos opcionales (nullable)
Algunos campos no son obligatorios. Se identifican con la etiqueta `(opcional)` o `(opc.)` en el formulario. Dejarlos en blanco equivale a guardar `NULL` en la base de datos.

### Listas desplegables con "(Ninguno)" o "(Sin ...)"
En campos de clave foránea opcionales, la primera opción de la lista es `(Ninguno)` o `(Sin cliente)`, etc. Seleccionar esta opción guarda `NULL` en la base de datos.

---

## 9. MÓDULOS DEL SISTEMA

### 9.1 CATÁLOGOS (GZZ) – 7 módulos

#### Tipo Artículo
Clasifica los artículos del menú (ej: bebida, plato principal, postre).  
**Campos:** Código (auto), Descripción, Estado Registro.

#### Tamaño
Define los tamaños disponibles para artículos (ej: pequeño, mediano, grande).  
**Campos:** Código (auto), Descripción, Estado Registro.

#### Canal Pedido
Canales por los que llegan los pedidos (ej: teléfono, app, web).  
**Campos:** Código (auto), Descripción, Estado Registro.

#### Modalidad Pedido
Modalidad de entrega del pedido (ej: domicilio, recogida en tienda).  
**Campos:** Código (auto), Descripción, Estado Registro.

#### Estado Pedido
Estados del ciclo de vida de un pedido (ej: pendiente, en camino, entregado).  
**Campos:** Código (auto), Descripción, Estado Registro.

#### Tipo Movimiento Stock
Tipos de movimiento de inventario (ej: entrada, salida, ajuste).  
**Campos:** Código (auto), Descripción, Estado Registro.

#### Tipo Regla Obsequio
Tipos de reglas para asignar obsequios a clientes (ej: por monto, por cantidad).  
**Campos:** Código (auto), Descripción, Estado Registro.

---

### 9.2 MAESTROS (V1M) – 8 módulos

#### Franquicia
Registra las franquicias o sucursales del negocio.  
**Campos:** Código (auto), Nombre, Dirección, Ciudad, Región, Teléfono, Estado Registro.

#### Almacen
Almacenes asociados a una franquicia para control de inventario.  
**Campos:** Código (auto), Franquicia (lista), Nombre, Estado Registro.  
**Dependencia:** Requiere al menos una Franquicia registrada.

#### Cliente
Registro de clientes del sistema.  
**Campos:** Código (auto), Nombre, Apellido, Teléfono, Email, Dirección, Estado Registro.

#### Ingrediente
Ingredientes usados en la preparación de artículos.  
**Campos:** Código (auto), Nombre, Unidad de Medida, Estado Registro.

#### Artículo
Productos del menú disponibles para pedidos.  
**Campos:** Código (auto), Tipo Artículo (lista), Tamaño (lista, opcional), Nombre, Descripción, Precio Base, Estado Registro.  
**Dependencia:** Requiere Tipo Artículo. Tamaño es opcional.

#### Repartidor
Personal encargado de la entrega de pedidos.  
**Campos:** Código (auto), Nombre, Apellido, Teléfono, Licencia, Estado Registro.

#### Scooter
Vehículos (scooters) asignados a los repartidores.  
**Campos:** Código (auto), Matrícula, Marca, Modelo, Año (opcional), Estado Registro.

#### Obsequio
Premios o regalos que se pueden otorgar a clientes mediante reglas.  
**Campos:** Código (auto), Nombre, Descripción, Stock disponible, Estado Registro.

---

### 9.3 TRANSACCIONES (V1T) – 11 módulos

#### Artículo-Ingrediente
Relaciona artículos con sus ingredientes y define el precio y cantidad de cada ingrediente por artículo. Clave primaria compuesta: Artículo + Ingrediente.  
**Campos:** Artículo (lista), Ingrediente (lista), Precio Ingrediente, Cantidad, Estado Registro.

#### Stock
Controla el nivel de inventario de cada ingrediente en cada almacén. Clave primaria compuesta: Almacén + Ingrediente.  
**Campos:** Almacén (lista), Ingrediente (lista), Stock Actual, Stock Mínimo, Stock Seguridad, Stock Máximo, Estado Registro.

#### Movimiento Stock
Registra cada entrada o salida de ingredientes del almacén.  
**Campos:** Código (auto), Almacén (lista), Ingrediente (lista), Tipo Movimiento (lista), Fecha/Hora, Cantidad, Observación, Estado Registro.

#### Turno Repartidor
Registra los turnos de trabajo de cada repartidor con su scooter asignado.  
**Campos:** Código (auto), Repartidor (lista), Scooter (lista), Fecha, Km Inicio, Km Fin (opcional), Estado Registro.

#### Repostaje
Registra los repostajes de combustible de cada scooter.  
**Campos:** Código (auto), Scooter (lista), Fecha/Hora, Km Odómetro, Litros (opcional), Costo, N° Boleta (opcional), Estado Registro.

#### Pedido Cabecera
Cabecera de un pedido de cliente. Contiene la información general del pedido.  
**Campos:** Código (auto), Franquicia (lista), Cliente (lista, opcional), Canal Pedido (lista), Modalidad (lista), Estado Pedido (lista), Fecha/Hora, Dirección Entrega, Cargo Domicilio, Monto Mínimo, Total, Estado Registro.  
**Nota:** Un pedido puede ser anónimo si no se selecciona cliente.

#### Pedido Detalle
Líneas de detalle de un pedido, una por cada artículo solicitado.  
**Campos:** Código (auto), Pedido Cabecera (lista), Artículo (lista), Cantidad, Precio Unitario, Subtotal, Estado Registro.  
**Dependencia:** Requiere un Pedido Cabecera existente.

#### Pedido Det. Ingrediente
Ingredientes personalizados para cada línea de detalle de pedido. Clave primaria compuesta: Detalle + Ingrediente.  
**Campos:** Pedido Det. (lista), Ingrediente (lista), Precio Ingrediente, Estado Registro.

#### Reparto
Asigna un pedido a un turno de repartidor para su entrega.  
**Campos:** Código (auto), Pedido Cabecera (lista), Turno Repartidor (lista), Fecha/Hora Salida (opcional), Fecha/Hora Entrega (opcional), Km Inicio (opcional), Km Fin (opcional), Estado Registro.

#### Regla Obsequio
Define las condiciones bajo las cuales se otorga un obsequio a un cliente.  
**Campos:** Código (auto), Obsequio (lista), Tipo Regla (lista), Tipo Artículo (lista, opcional), Cantidad Mínima (opcional), Monto Mínimo (opcional), Estado Registro.

#### Obsequio Cliente
Registra la asignación de un obsequio a un cliente específico.  
**Campos:** Código (auto), Cliente (lista), Obsequio (lista), Pedido (lista, opcional), Fecha/Hora, Estado Registro.

---

## 10. FLUJO DE TRABAJO RECOMENDADO

Para un correcto funcionamiento, se recomienda registrar los datos en el siguiente orden (de menor a mayor dependencia):

```
1. CATÁLOGOS
   └── Tipo Artículo → Tamaño → Canal Pedido → Modalidad Pedido
       → Estado Pedido → Tipo Movimiento Stock → Tipo Regla Obsequio

2. MAESTROS
   └── Franquicia → Almacén
   └── Ingrediente
   └── Artículo (depende de Tipo Artículo y Tamaño)
   └── Cliente
   └── Repartidor → Scooter
   └── Obsequio

3. RELACIONES
   └── Artículo-Ingrediente (depende de Artículo e Ingrediente)
   └── Stock (depende de Almacén e Ingrediente)

4. TRANSACCIONES
   └── Turno Repartidor → Repostaje
   └── Pedido Cabecera → Pedido Detalle → Pedido Det. Ingrediente
   └── Reparto (depende de Pedido Cabecera y Turno Repartidor)
   └── Regla Obsequio → Obsequio Cliente
```

---

## 11. MENSAJES DEL SISTEMA

| Mensaje | Significado |
|---|---|
| "Registro agregado." | La inserción fue exitosa. |
| "Registro modificado." | La actualización fue exitosa. |
| "Eliminado." | El registro fue borrado físicamente. |
| "Inactivado." | El registro pasó a estado `I`. |
| "Reactivado." | El registro pasó a estado `A`. |
| "Seleccione un registro." | Se intentó una acción sin fila seleccionada. |
| "Error al agregar (¿ya existe esa combinación?)" | PK duplicada en tablas con clave compuesta. |
| "No se puede eliminar." | Integridad referencial impide el borrado. |
| "Fecha inválida. Use: yyyy-MM-dd HH:mm:ss" | El formato de fecha ingresado es incorrecto. |
| "Valor numérico inválido." | Un campo numérico contiene texto no válido. |
| "... son obligatorios." | Se dejaron vacíos campos requeridos. |

---

## 12. CONSIDERACIONES DE SEGURIDAD Y USO

- El sistema no implementa autenticación de usuarios en esta versión.
- La eliminación física es **irreversible**. Se recomienda usar **Inactivar** en lugar de Eliminar para preservar el historial.
- Los registros inactivos (`EstReg = 'I'`) siguen apareciendo en la tabla para referencia, pero no deben usarse en nuevas transacciones.
- Las listas desplegables (JComboBox) se cargan al abrir cada formulario. Si se agregan registros en otro módulo mientras el formulario está abierto, usar el botón **Actualizar** para refrescar los combos cerrando y reabriendo el formulario.

---

## 13. GLOSARIO

| Término | Definición |
|---|---|
| CRUD | Create, Read, Update, Delete – operaciones básicas de datos |
| EstReg | Estado de Registro: `A` = Activo, `I` = Inactivo |
| FK | Foreign Key – campo que referencia a otra tabla |
| PK | Primary Key – identificador único del registro |
| SERIAL | Tipo de dato PostgreSQL que auto-incrementa el valor |
| JComboBox | Lista desplegable en la interfaz gráfica |
| DAO | Data Access Object – capa de acceso a la base de datos |
| POJO | Plain Old Java Object – clase modelo de datos |
| JDBC | Java Database Connectivity – API de conexión a BD |
| Clave compuesta | PK formada por dos o más columnas combinadas |

---

*Sistema desarrollado con Java SE 24, Swing y PostgreSQL. Arquitectura en capas: modelo / DAO / vista.*
