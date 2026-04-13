# 🅿 Sistema de Gestión de Parqueadero
## Java Swing + Maven + MySQL (XAMPP)

---

## 📋 Requisitos del sistema

| Herramienta | Versión mínima |
|-------------|----------------|
| Java JDK    | 11+            |
| Maven       | 3.6+           |
| XAMPP       | Cualquiera con MySQL 5.7+ |
| IDE (opcional) | IntelliJ IDEA / Eclipse / NetBeans |

---

## 🗄️ Paso 1: Crear la base de datos

1. Inicie **XAMPP** y active los servicios **Apache** y **MySQL**.
2. Abra su navegador en: `http://localhost/phpmyadmin`
3. Haga clic en la pestaña **SQL**.
4. Copie y pegue el contenido del archivo `parqueadero_db.sql`.
5. Haga clic en **Ejecutar / Continuar**.

### Usuarios de acceso inicial:
| Username | Contraseña | Rol            |
|----------|------------|----------------|
| admin    | admin123   | Administrador  |
| cajero   | cajero123  | Cajero/Operador|

---

## ⚙️ Paso 2: Compilar y ejecutar

### Desde la terminal (en la raíz del proyecto):
```bash
# Compilar y empaquetar
mvn clean package -DskipTests

# Ejecutar el JAR generado
java -jar target/SistemaParqueadero-jar-with-dependencies.jar
```

### Desde un IDE:
- Abra el proyecto como proyecto Maven existente.
- Ejecute la clase principal: `com.parqueadero.ui.LoginFrame`

---

## 📁 Estructura del proyecto

```
SistemaParqueadero/
├── src/main/java/com/parqueadero/
│   ├── connection/
│   │   └── Conexion.java         ← Conexión a MySQL
│   ├── model/
│   │   ├── Usuario.java
│   │   ├── Tarifa.java
│   │   ├── Parqueo.java
│   │   └── Configuracion.java
│   ├── dao/
│   │   ├── UsuarioDAO.java       ← CRUD Usuarios
│   │   ├── TarifaDAO.java        ← CRUD Tarifas
│   │   ├── ParqueoDAO.java       ← CRUD Parqueos
│   │   └── ConfiguracionDAO.java
│   ├── util/
│   │   ├── UIUtils.java          ← Estilos y helpers
│   │   ├── Session.java          ← Sesión del usuario
│   │   └── CalculadoraTarifa.java← Motor de cálculo
│   └── ui/
│       ├── LoginFrame.java       ← Pantalla de login
│       ├── MainFrame.java        ← Ventana principal
│       ├── DashboardPanel.java   ← Tablero de ocupación
│       ├── IngresoPanel.java     ← Registrar ingreso
│       ├── SalidaPanel.java      ← Registrar salida + cobro
│       ├── VehiculosActivosPanel.java ← Lista activos
│       ├── HistorialPanel.java   ← Historial con filtros
│       ├── TarifaPanel.java      ← CRUD Tarifas
│       ├── UsuarioPanel.java     ← CRUD Usuarios
│       ├── ReportePanel.java     ← Reporte diario
│       └── ConfiguracionPanel.java ← Config del parqueadero
├── parqueadero_db.sql            ← Script de base de datos
├── pom.xml                       ← Configuración Maven
└── README.md
```

---

## 🔧 Módulos del sistema

| Módulo | Acceso | Descripción |
|--------|--------|-------------|
| Login | Todos | Autenticación por rol |
| Dashboard | Todos | Ocupación en tiempo real |
| Ingreso | Cajero/Admin | Registrar entrada de vehículos |
| Salida | Cajero/Admin | Registrar salida + cálculo automático |
| Activos | Todos | Ver vehículos actualmente parqueados |
| Historial | Todos | Búsqueda con filtros por fecha/placa/tipo |
| Tarifas | Solo Admin | CRUD de tarifas por tipo de vehículo |
| Usuarios | Solo Admin | CRUD de usuarios del sistema |
| Reportes | Solo Admin | Reporte diario de operaciones |
| Configuración | Solo Admin | Nombre y capacidad del parqueadero |

---

## 💲 Regla de cálculo de tarifas

- Los primeros **15 minutos** son gratuitos (período de gracia).
- A partir del minuto 16, se cobra **por hora o fracción completa**.
- Ejemplo: 1h 10min = se cobran **2 horas**.

---

## 🔗 Configuración de conexión

Edite `Conexion.java` si su MySQL usa puerto diferente o contraseña:
```java
private static final String URL      = "jdbc:mysql://localhost:3306/parqueadero...";
private static final String USUARIO  = "root";
private static final String PASSWORD = ""; // Cambie si tiene contraseña en XAMPP
```
