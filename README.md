# Sistema de Fórmulas Magistrales Dermatológicas

Proyecto para el curso de Desarrollo Web Integrado (Sección 47079, profesora Luz Teresa
Morales Vega) en la UTP.

## Qué hace

Es un sistema para una farmacia que prepara fórmulas magistrales: cremas, lociones y
tratamientos hechos a medida para cada paciente. Con él se puede:

- Registrar pacientes, insumos (los ingredientes) y usuarios del sistema.
- Armar una fórmula eligiendo insumos y cantidades, agregando filas dinámicamente.
- Seguir el estado de cada fórmula (en proceso, en preparación, listo, entregado) y su
  progreso.
- Ver en el dashboard las fórmulas próximas a entregar, ordenadas por orden de llegada,
  con aviso si ya se pasó la fecha.
- Ver reportes (fórmulas por estado, stock de insumos, pacientes) y exportarlos como un
  `.html` descargable.
- Revisar una bitácora de actividad: qué se creó, qué cambió de estado, qué se eliminó,
  quién lo hizo y cuándo.

## Cómo está hecho

Empezó como un proyecto con Servlets y JSP, que es como se vio al inicio del curso.
Después lo actualicé a JSF con Facelets y Managed Beans con CDI (Weld), que es lo último
que se vio en clase. La base de datos es MySQL y se accede con JDBC puro (sin Hibernate
ni JPA), con un DAO por cada tabla.

Corre en Tomcat 9, con Java 11. El historial de commits de este repo sigue ese mismo
orden: primero la base en Servlets/JSP, después la actualización a JSF, después la
bitácora, y al final la limpieza de los archivos que quedaron sin usar.

## Extras que agregué por mi cuenta

Estas cuatro cosas no las pidió el curso, las agregué yo porque le vi sentido al sistema:

- **Fecha de entrega y orden de llegada**: el dashboard muestra las fórmulas ordenadas
  por fecha de creación, y marca en rojo las que ya se pasaron de su fecha de entrega.
- **Bitácora de actividad**: cada vez que se crea una fórmula, cambia de estado o se
  elimina, queda un registro con quién lo hizo y cuándo.
- **Menú separado en dos grupos**: lo que ve el paciente (dashboard, fórmulas,
  pacientes) y lo que es operación interna (insumos, reportes, bitácora, usuarios).
- **Mensajes de error más claros**: si algo falla al guardar o actualizar, se muestra
  la causa real del error en vez de un mensaje genérico.

## Cómo correrlo

1. Crear la base de datos con `database/database.sql` en MySQL (puerto 3306).
2. Revisar el usuario y clave de conexión en `Conexion.java` si el tuyo es distinto.
3. Compilar con `mvn package` y desplegar el `.war` en Tomcat 9.
4. Entrar con el usuario `jairo` y clave `jairo123`.

Nota: las contraseñas están guardadas en texto plano a propósito, porque es un proyecto
académico y no un sistema en producción.
