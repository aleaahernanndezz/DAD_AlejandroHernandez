/*
 * Tests unitarios del componente ut01login con JUnit 4.
 *
 * QUE ES UN TEST UNITARIO
 *   Un metodo que llama a un metodo del componente con datos conocidos y comprueba
 *   que devuelve lo esperado. Cada test sigue 3 pasos: PREPARAR -> EJECUTAR -> COMPROBAR.
 *   Se prueba la logica (clase MySQL y el estado de UT01Login), no las ventanas.
 *
 * REGLAS PARA QUE NETBEANS LOS EJECUTE
 *   - La clase tiene que acabar en "Test" (MySQLTest). Si se llama TestMySQL no la ejecuta.
 *   - Cada test: public void, sin parametros y con @Test encima.
 *   - Ejecutar: clic derecho en el archivo -> Test File (Ctrl+F6), o el proyecto -> Test (Alt+F6).
 *
 * DESDE LA TERMINAL (con junit, hamcrest y ut01login.jar en la misma carpeta):
 *   javac -cp .:junit-4.13.2.jar:hamcrest-core-1.3.jar:ut01login.jar --module-path $FX --add-modules javafx.controls,javafx.fxml MySQLTest.java
 *   java  -cp .:junit-4.13.2.jar:hamcrest-core-1.3.jar:ut01login.jar --module-path $FX --add-modules javafx.controls,javafx.fxml org.junit.runner.JUnitCore MySQLTest
 *   (con junit-4.10.jar no hace falta hamcrest). Sale "OK (8 tests)" o "FAILURES!!!".
 *
 * Los tests que usan la base de datos real leen login_bd.properties de la carpeta
 * donde se ejecutan (el que guarda la ventana de configuracion). Si no existe o no hay
 * conexion, se saltan (assumeTrue). Probados con la base de datos de ejemplo employees.
 */

// "import static" permite escribir assertEquals(...) en vez de Assert.assertEquals(...)
import static org.junit.Assert.*;               // assertEquals, assertTrue, assertFalse, assertNull, assertNotNull...
import static org.junit.Assume.assumeTrue;      // para saltar un test si no se cumple una condicion

import java.io.File;
import java.io.FileWriter;
import org.junit.After;                         // metodo que se ejecuta DESPUES de cada test
import org.junit.Test;                          // marca un metodo como test
import ut01login.MySQL;                         // clases del componente que se prueban
import ut01login.UT01Login;

public class MySQLTest {

    // Archivo temporal que usan los tests de guardar/cargar (se borra despues de cada test)
    private static final String ARCHIVO_PRUEBA = "config_prueba.properties";

    // Metodo auxiliar (sin @Test, no es un test): crea un objeto MySQL con datos conocidos
    // para no repetir el constructor en cada test. Tambien se podria hacer con @Before.
    private MySQL ejemplo() {
        return new MySQL("localhost:3306", "logins", "chicken", "1234", "users", "user_name", "user_password");
    }

    // @After: se ejecuta despues de CADA test. Borra el archivo de prueba para que
    // un test no deje basura que afecte al siguiente. (@Before seria antes de cada uno;
    // @BeforeClass / @AfterClass, una sola vez y en un metodo static).
    @After
    public void borrarArchivo() {
        new File(ARCHIVO_PRUEBA).delete();
    }

    // ---------------------------------------------------------------------------
    // TEST 1 - getUrlConexion(): caso normal.
    // assertEquals(ESPERADO, REAL): primero lo que deberia salir, luego lo que sale.
    // ---------------------------------------------------------------------------
    @Test
    public void urlConexionCorrecta() {
        // PREPARAR: ejemplo()  |  EJECUTAR: getUrlConexion()  |  COMPROBAR: assertEquals
        assertEquals("jdbc:mysql://localhost:3306/logins", ejemplo().getUrlConexion());
    }

    // ---------------------------------------------------------------------------
    // TEST 2 - datosCompletos(): caso normal, caso limite y caso de error.
    // assertTrue / assertFalse comprueban que el resultado es true / false.
    // ---------------------------------------------------------------------------
    @Test
    public void datosCompletos() {
        // Caso normal: todos los campos rellenos -> true
        assertTrue(ejemplo().datosCompletos());
        // Caso limite: la contraseña de MySQL puede estar vacia (root sin clave) -> true
        assertTrue(new MySQL("localhost:3306", "logins", "root", "", "users", "u", "p").datosCompletos());
        // Caso de error: falta la tabla -> false
        assertFalse(new MySQL("localhost:3306", "logins", "root", "", "", "u", "p").datosCompletos());
    }

    // ---------------------------------------------------------------------------
    // TEST 3 - guardarEnArchivo() + cargarDesdeArchivo(): lo que se guarda se recupera igual.
    // "throws Exception": si salta una excepcion no controlada, el test falla (en rojo).
    // ---------------------------------------------------------------------------
    @Test
    public void guardarYCargarConfiguracion() throws Exception {
        // PREPARAR y EJECUTAR: guardo la configuracion y la vuelvo a leer
        ejemplo().guardarEnArchivo(ARCHIVO_PRUEBA);
        MySQL cargado = MySQL.cargarDesdeArchivo(ARCHIVO_PRUEBA);

        // COMPROBAR: primero que se ha leido algo (no null) y luego campo a campo
        assertNotNull(cargado);
        assertEquals("localhost:3306", cargado.getServidor());
        assertEquals("logins", cargado.getBaseDatos());
        assertEquals("chicken", cargado.getUsuario());
        assertEquals("1234", cargado.getContrasena());
        assertEquals("users", cargado.getTabla());
        assertEquals("user_name", cargado.getColumnaUsuario());
        assertEquals("user_password", cargado.getColumnaContrasena());
    }

    // ---------------------------------------------------------------------------
    // TEST 4 - cargarDesdeArchivo() con un archivo que no existe: caso de error.
    // assertNull comprueba que devuelve null (asi el componente sabe que tiene que
    // abrir la ventana de configuracion).
    // ---------------------------------------------------------------------------
    @Test
    public void archivoInexistenteDevuelveNull() {
        assertNull(MySQL.cargarDesdeArchivo("no_existe.properties"));
    }

    // ---------------------------------------------------------------------------
    // TEST 5 - cargarDesdeArchivo() con un archivo a medias: caso de error.
    // PREPARAR: escribo a mano un archivo con solo 2 de los 7 datos.
    // ---------------------------------------------------------------------------
    @Test
    public void archivoIncompletoDevuelveNull() throws Exception {
        try (FileWriter w = new FileWriter(ARCHIVO_PRUEBA)) {
            w.write("servidor=localhost:3306\nbaseDatos=logins\n");
        }
        assertNull(MySQL.cargarDesdeArchivo(ARCHIVO_PRUEBA));
    }

    // ---------------------------------------------------------------------------
    // TEST 6 - Estado inicial del componente: antes de hacer login nadie esta validado.
    // Prueba la propiedad publica isValidated (a traves de estaValidado()) y usuario.
    // ---------------------------------------------------------------------------
    @Test
    public void alEmpezarNoHayUsuarioValidado() {
        assertFalse(UT01Login.estaValidado());
        assertNull(UT01Login.usuario);
    }

    // ---------------------------------------------------------------------------
    // TEST 7 - comprobarLogin() contra la BD real con un usuario que no existe.
    // assumeTrue: si NO hay configuracion o NO conecta, el test SE SALTA (no falla).
    //   assert -> si no se cumple, el test FALLA.
    //   assume -> si no se cumple, el test SE SALTA.
    // Asi en un PC sin MySQL (el del profesor) no sale en rojo.
    // ---------------------------------------------------------------------------
    @Test
    public void loginIncorrectoContraBaseDeDatos() throws Exception {
        MySQL bd = MySQL.cargarDesdeArchivo();
        assumeTrue(bd != null && bd.probarConexion());

        assertFalse(bd.existeUsuario("usuario_que_no_existe"));
        assertFalse(bd.comprobarLogin("usuario_que_no_existe", "clave"));
    }

    // ---------------------------------------------------------------------------
    // TEST 8 - comprobarLogin() con la BD employees: login correcto y clave incorrecta.
    // Solo se ejecuta si la configuracion apunta a la tabla employees y hay conexion.
    // (usuario = first_name, contraseña = last_name -> Georgi / Facello)
    // ---------------------------------------------------------------------------
    @Test
    public void loginCorrectoConEmployees() throws Exception {
        MySQL bd = MySQL.cargarDesdeArchivo();
        assumeTrue(bd != null && "employees".equals(bd.getTabla()) && bd.probarConexion());

        assertTrue(bd.existeUsuario("Georgi"));               // el usuario existe
        assertTrue(bd.comprobarLogin("Georgi", "Facello"));   // clave correcta -> entra
        assertFalse(bd.comprobarLogin("Georgi", "otra"));     // clave incorrecta -> no entra
    }

    // EJEMPLO EXTRA (por si lo piden): probar que un metodo lanza una excepcion.
    // El test pasa si se lanza esa excepcion y falla si no se lanza.
    //
    // @Test(expected = NumberFormatException.class)
    // public void excepcion() { Integer.parseInt("abc"); }
    //
    // Otros: @Ignore (saltar un test), @Test(timeout = 1000) (falla si tarda mas de 1 s),
    // assertEquals("mensaje si falla", esperado, real), assertEquals(0.1, x, 0.001) con double.
}
