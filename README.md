# Descripción
`ut01login` es un componente software precompilado y empaquetado (Java + JavaFX) que ofrece una ventana de inicio de sesión contra una tabla de usuarios de MySQL, en un servidor local o remoto.

Está dirigido a desarrolladores que necesiten añadir un login sencillo a cualquier aplicación JavaFX de escritorio. Desde la propia ventana se configuran los parámetros de acceso a la base de datos (servidor:puerto, base de datos, usuario, contraseña, tabla, columna de usuario y columna de contraseña). Se guardan en `login_bd.properties`, así que el componente funciona en otro equipo sin modificar el código.

La aplicación comprueba si el usuario se ha validado con la propiedad pública `UT01Login.isValidated` (o el método `UT01Login.estaValidado()`). El nombre del usuario queda en `UT01Login.usuario`.

# Dependencias
Compilado con JDK 25 y JavaFX SDK 25 en Linux Mint, con nivel de código Java 17. Requiere:
- JRE 17 o superior y JavaFX 17 o superior, con los módulos `javafx.controls` y `javafx.fxml`, para compilar y ejecutar.
- El driver JDBC `mysql-connector-j-9.4.0.jar`, incluido en `lib/`. El manifiesto de `ut01login.jar` ya lo añade al classpath, así que `lib/` tiene que estar junto al jar.
- Un servidor MySQL o MariaDB, local o remoto.
- Los paquetes estándar `java.sql`, `java.io` y `java.util`.

# Uso
1. Descarga `ut01login.jar` y la carpeta `lib/`. Añade `ut01login.jar` al classpath o a las librerías del IDE (en NetBeans: *Properties > Libraries > Add JAR/Folder*).
2. En tu clase Main o Launcher importa `ut01login.UT01Login`, muestra el login y escucha `isValidated`:
   ```java
   UT01Login login = new UT01Login();
   login.login();
   UT01Login.isValidated.addListener((obs, antes, ahora) -> {
       if (ahora) {
           UT01Login.login_stage.close();
           // abrir aquí la aplicación
       }
   });
   ```
3. La primera vez se abre la ventana **Configurar BD**. Rellena los datos, pulsa *Probar conexión* y luego *Guardar*. Con la base de datos de ejemplo **employees** de MySQL: base de datos `employees`, tabla `employees`, columna de usuario `first_name` y columna de contraseña `last_name`. Se entra, por ejemplo, con `Georgi` / `Facello`. `schema.sql` crea una tabla propia alternativa.

`EjemploLauncher.java` es un ejemplo completo de integración en una aplicación JavaFX. Al principio del archivo están los comandos para compilarlo y ejecutarlo desde la terminal.

`ut01login.jar` incluye el código fuente de todas las clases. Para extraerlo:
```
jar xf ut01login.jar
```

# Documentación
La documentación Javadoc de las clases y los métodos está en la carpeta [doc](doc/) (abre `doc/index.html`).

# Tests unitarios
Las clases se han probado contra la base de datos de ejemplo employees con **JUnit 4** (junit-4.10.jar, o el JUnit 4.13.2 de NetBeans junto con hamcrest-core-1.3.jar).

El código fuente está en la carpeta [tests](tests/). Los comandos para compilar y ejecutar están en el comentario inicial de `MySQLTest.java`.

IMPORTANTE: los tests que usan la base de datos real leen `login_bd.properties` de la carpeta desde donde se ejecutan. Si no existe o no hay conexión, se saltan.

Autor: Alejandro Hernández García
