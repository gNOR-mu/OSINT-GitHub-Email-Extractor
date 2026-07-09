# OSINT GitHub Email Extractor

Herramienta para la recopilación de información pública y extracción de correos electrónicos expuestos en commits de usuarios de GitHub.

## Aviso Legal y Ético (Disclaimer)

Esta herramienta ha sido desarrollada con fines estrictamente **educativos y de auditoría de seguridad personal**. Su objetivo principal es concienciar sobre la exposición accidental de datos de privacidad en los historiales de control de versiones.

Al utilizar este software, aceptas cumplir con las siguientes condiciones:

1. **Uso Personal y Autorizado:** Esta herramienta debe ser utilizada única y exclusivamente en cuentas de GitHub y repositorios de tu propiedad. 
2. **Autorización Expresa:** Queda estrictamente prohibido utilizar este software para escanear, auditar o extraer información de cuentas de terceros sin poseer una autorización previa, explícita y por escrito por parte de los propietarios legítimos.
3. **Exposición Involuntaria y Tratamiento de Datos:** Debido a la naturaleza colaborativa de Git, el análisis de tus propios repositorios podría exponer involuntariamente correos electrónicos de terceras personas (como coautores, contribuyentes de *open-source* o código proveniente de *forks*). Es tu obligación ética y profesional tratar estos datos con estricta confidencialidad, purgando y eliminando cualquier Información Personal Identificable (PII) de partes no autorizadas de tus registros o reportes generados.
4. **Exención de Responsabilidad:** El código se proporciona "tal cual" (*as is*). El autor se deslinda de toda responsabilidad legal, moral o técnica derivada del mal uso de este software. Eres el único responsable de tus acciones y de cumplir con las políticas de la plataforma.

---
**Nota del desarrollador:**
Al más puro estilo de las viejas comunidades de desarrollo: *No me hago responsable por cuentas de GitHub bloqueadas, límites de API excedidos, computadoras incendiadas, guerras termonucleares o si te despiden porque tu jefe te descubrió usando esta herramienta en horario laboral.* ¡Úsala con responsabilidad y ética profesional!

## Fuentes de información

Se utilizan 2 fuentes principales para la recopilación de información con la api de GitHub (donde `{username}` corresponde al nombre de usuario sin llaves):

* **Recopilación rápida (Por defecto), solo revela una parte del historial de commits:**
  * Busca directamente commits asociados al autor mediante el motor de búsqueda:
    * `https://api.github.com/search/commits?q=author:{username}`

* **Recopilación exhaustiva (Deep Scan / Escaneo Profundo por repositorio y ramas) (Recomendado):**
  * Obtiene el listado de repositorios públicos del usuario:
    * `https://api.github.com/users/{username}/repos?type=owner&sort=updated`
  * Recorre cada repositorio extrayendo la lista completa de sus commits:
    * `https://api.github.com/repos/{username}/{repository}/commits`

---

## Requisitos

- **Java JDK 25** o superior.
- *Nota: No necesitas instalar Maven globalmente ya que el proyecto incluye el **Maven Wrapper (`mvnw`)**.*

---

## Compilación

Para compilar el proyecto y descargar todas las dependencias necesarias:

**En Linux / macOS:**
```bash
./mvnw clean compile
```

**En Windows (PowerShell):**
```powershell
.\mvnw.cmd clean compile
```

**En Windows (Command Prompt):**
```cmd
mvnw.cmd clean compile
```

---

## Uso

Para ejecutar la aplicación directamente usando el Wrapper de Maven (sin necesidad de generar un JAR ejecutable):

**En Linux / macOS:**
```bash
./mvnw exec:java -Dexec.mainClass="Main" -Dexec.args="-u <username> [opciones]"
```

**En Windows (PowerShell):**
```powershell
.\mvnw.cmd exec:java "-Dexec.mainClass=Main" "-Dexec.args=-u <username> [opciones]"
```

**En Windows (Command Prompt):**
```cmd
mvnw.cmd exec:java -Dexec.mainClass="Main" -Dexec.args="-u <username> [opciones]"
```

### Opciones disponibles:

* `-u, --username=<username>`: **(Obligatorio)** El nombre del usuario de GitHub que se desea analizar.
* `-v, --verbose`: **(Opcional)** Activa el modo detallado/debug para ver trazas detalladas en consola y filtrar los logs ruidosos del JDK.
* `-d, --deep`: **(Opcional)** Realiza un escaneo exhaustivo (Deep Scan), buscando uno a uno en todos los repositorios públicos del usuario objetivo en vez de usar la búsqueda simplificada.
* `-h, --help`: Muestra la ayuda en pantalla con la descripción de los comandos.

#### Ejemplos de ejecución (en Windows PowerShell):

* **Escaneo rápido predeterminado:**
  ```powershell
  .\mvnw.cmd exec:java "-Dexec.mainClass=Main" "-Dexec.args=-u TU_USERNAME_EN_GITHUB"
  ```

* **Escaneo rápido con modo detallado:**
  ```powershell
  .\mvnw.cmd exec:java "-Dexec.mainClass=Main" "-Dexec.args=-u TU_USERNAME_EN_GITHUB -v"
  ```

* **Escaneo exhaustivo (Deep Scan) completo:**
  ```powershell
  .\mvnw.cmd exec:java "-Dexec.mainClass=Main" "-Dexec.args=-u TU_USERNAME_EN_GITHUB -d"
  ```

---

### Limitaciones de la API (Rate Limiting)

Por defecto, esta herramienta se conecta a la API de GitHub de forma anónima. Ten en cuenta que GitHub impone un límite estricto de **60 peticiones por hora** para conexiones no autenticadas.

Dado que el "Escaneo Profundo" realiza peticiones sucesivas por cada repositorio público del usuario, **si el objetivo tiene muchos repositorios, la herramienta podría arrojar un error `HTTP 403 Forbidden`** al agotar la cuota.

**Para saltar este límite (Recomendado para Deep Scan):**
Genera un Personal Access Token (PAT) sin permisos especiales en tu cuenta de GitHub y expórtalo como variable de entorno antes de ejecutar la herramienta:

* **En Linux / macOS:**
  ```bash
  export GITHUB_TOKEN="tu_token_aqui"
  ```

* **En Windows (PowerShell):**
  ```powershell
  $env:GITHUB_TOKEN="tu_token_aqui"
  ```

## ¿Qué hacer si no quiero exponer mi correo electrónico?

[Revisa este documento](Security.md)