# Backend de NutriVida

Esta API conecta la página de NutriVida en React con la base de datos H2. Permite consultar y administrar el catálogo, iniciar sesión por perfil y registrar solicitudes de atención que quedan pendientes de confirmación.

Proyecto de Bárbara Tolorza y Christopher Villa para Desarrollo Fullstack II (DSY1104), Grupo 7. [Ver el proyecto en React](https://github.com/Bartolo18/NutriVida_React)

## Cómo iniciar el backend en Windows

Usamos JDK 21. El proyecto incluye Maven Wrapper. Abre en VS Code la carpeta que contiene `pom.xml` y `mvnw.cmd`. En una terminal de PowerShell ejecuta:

```powershell
.\mvnw.cmd spring-boot:run
```

La primera ejecución necesita internet para descargar las dependencias. Cuando aparezca `Started NutriVidaApplication`, deja esa terminal abierta. El backend atiende en el puerto 8080 y guarda los datos en la carpeta `data` del proyecto. Para detenerlo, presiona **Ctrl + C**.

## Cómo comprobar que funciona

1. Abre [Swagger UI](http://localhost:8080/swagger-ui.html) en el navegador.
2. Despliega **GET /api/v1/productos**, pulsa **Try it out** y luego **Execute**.
3. En **Server response** verás el código **200** y la lista de atenciones en formato JSON.

Para usar la página web, deja el backend en ejecución e inicia el [proyecto React](https://github.com/Bartolo18/NutriVida_React#cómo-abrir-el-proyecto-en-windows) en una segunda terminal.

## Cómo ejecutar las pruebas

En PowerShell, desde la misma carpeta del backend, ejecuta:

```powershell
.\mvnw.cmd test
```

Las cinco pruebas de integración usan una base H2 en memoria. Cubren el catálogo, las solicitudes, los permisos por perfil y la renovación y el cierre de sesión. Al finalizar correctamente, Maven muestra `BUILD SUCCESS`.
