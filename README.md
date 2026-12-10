# 🎟️ Sistema de Gestión de Entradas

Aplicación de escritorio en **Java Swing** para gestionar espectáculos, ubicaciones (sectores de un estadio) y la venta de entradas, con control de acceso por rol y persistencia en base de datos **H2**.

Proyecto desarrollado para la materia Laboratorio I (Tema 7).

## ✨ Características

- **Inicio de sesión por email** con dos roles:
  - **Administrador**: acceso completo (espectáculos, ubicaciones, usuarios, ventas y reportes).
  - **Vendedor**: solo puede registrar y consultar ventas de entradas.
- **ABM de Espectáculos**: nombre, fecha (`dd/MM/aaaa`) y lugar/estadio.
- **ABM de Ubicaciones**: cada ubicación pertenece a un espectáculo y tiene precio y capacidad máxima.
- **ABM de Usuarios** (Administrador / Vendedor).
- **Venta de entradas** con reglas de negocio:
  - Descuenta asientos disponibles al vender y los libera al modificar o eliminar una venta.
  - Rechaza ventas que superan la capacidad (`CapacidadExcedidaException`).
  - Valida que la ubicación pertenezca al espectáculo elegido.
  - Calcula el total automáticamente (cantidad × precio).
- **Reporte de ventas por espectáculo** entre dos fechas: entradas vendidas y total recaudado.
- **Administrador inicial automático** en el primer arranque.
- Las tablas se crean (y migran) solas al iniciar la aplicación.

## 🧱 Arquitectura

Arquitectura en capas, con el patrón **DAO** para el acceso a datos:

```
src/
├── SistemaEntradasApp.java            # Punto de entrada (main)
└── com/up/labo1/entradas/
    ├── entidades/   # Modelo: Usuario (abstracta), Administrador, Vendedor,
    │                #         Espectaculo, Ubicacion, Venta
    ├── dao/         # Acceso a datos (interfaces I*DAO + implementaciones JDBC),
    │                #         DBManager (conexión y creación de tablas), DAOException
    ├── service/     # Reglas de negocio y validaciones, excepciones propias,
    │                #         FechaUtil, ResumenVentaEspectaculo
    └── gui/         # Interfaz Swing: PanelManager (navegación y menú por rol)
                     #         y un panel por pantalla (lista / formulario)
```

**Modelo de datos** (H2): `USUARIOS`, `ESPECTACULOS`, `UBICACIONES` (FK a espectáculo) y `VENTAS` (FK a espectáculo, ubicación y usuario).

## 🛠️ Tecnologías

- Java (JDK 17 o superior recomendado)
- Java Swing
- JDBC + [H2 Database](https://www.h2database.com/) 2.5.252
- IntelliJ IDEA (el proyecto incluye la configuración `.idea`)

## 🚀 Cómo ejecutarlo

### Requisitos

- JDK 17 o superior
- El driver de H2 (`h2-2.5.252.jar`), descargable desde [h2database.com](https://www.h2database.com/html/download.html) o desde [Maven Central](https://mvnrepo.com/artifact/com.h2database/h2). Copialo en una carpeta `lib/` dentro del proyecto.

### Desde IntelliJ IDEA

1. Cloná el repositorio y abrilo como proyecto.
2. En *File → Project Structure → Libraries*, agregá el `.jar` de H2 (la ruta guardada en `.idea` es local y puede no coincidir con la tuya).
3. Ejecutá la clase `SistemaEntradasApp`.

### Desde la terminal

```bash
# Compilar
mkdir -p out
javac -cp lib/h2-2.5.252.jar -d out $(find src -name "*.java")

# Ejecutar (Linux / macOS)
java -cp "out:lib/h2-2.5.252.jar" SistemaEntradasApp

# Ejecutar (Windows)
java -cp "out;lib/h2-2.5.252.jar" SistemaEntradasApp
```

## 🔐 Primer ingreso

Al iniciar por primera vez se crea un administrador por defecto:

| Campo | Valor |
|-------|-------|
| Email | `admin@entradas.com` |

Con ese usuario podés cargar espectáculos, ubicaciones y crear vendedores. El login se hace solo con el email (no hay contraseña).

## 💾 Base de datos

La base H2 se guarda en tu carpeta de usuario como `~/test_entradas` (modo `AUTO_SERVER`, usuario `sa`, sin contraseña). Para empezar de cero, cerrá la aplicación y borrá los archivos `test_entradas.*` de esa carpeta. La configuración está en `DBManager.java`.

## 📌 Notas

- Las fechas se ingresan en formato `dd/MM/aaaa`.
- No se puede eliminar un espectáculo que tenga ubicaciones o ventas asociadas.
- Proyecto con fines académicos: el login sin contraseña no está pensado para producción.

## 👤 Autor

<!-- Completá con tu nombre y tu perfil de GitHub -->
**Tu nombre** · [@tu-usuario](https://github.com/tu-usuario)
