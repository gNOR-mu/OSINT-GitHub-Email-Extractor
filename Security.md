# ¿Qué hacer si no quiero exponer mi correo electrónico?

Activar los ajustes de seguridad desde la configuración de GitHub para push futuros. Para ello, realiza lo siguiente:

1. Dirígete a los ajustes de tu cuenta de GitHub y entra a la sección **Emails**.
2. Activa **"Keep my email addresses private"**.
3. Activa **"Block command line pushes that expose my email"**.
4. Cambia tu email global de Git con la dirección privada de GitHub (que contiene el formato `ID+username@users.noreply.github.com` provisto en esa misma pantalla):
   ```bash
   git config --global user.email "tu-id+username@users.noreply.github.com"
   ```

> [!NOTE]
> Si tu correo ya ha sido expuesto en commits anteriores, esta configuración no los ocultará retroactivamente. Para purgar tu correo real del historial antiguo, necesitas reescribir la historia de tu repositorio.

---

## ⚠️ Advertencia Crítica: Los riesgos de reescribir la historia

Reescribir el historial de Git no es una operación rutinaria ni trivial. Al alterar datos del pasado, Git recalcula y modifica los identificadores únicos (hashes SHA) de todos los commits modificados y de absolutamente todos los que les siguen.

Debes tener en cuenta estos riesgos antes de proceder:

* **El Efecto Mariposa (Desincronización de equipos):** Si trabajas en un repositorio colaborativo o alguien ha hecho un *fork* de tu código, cambiar la historia romperá las copias locales de todas esas personas. Cuando intenten hacer un push o pull, Git les arrojará errores de conflicto masivos. Tendrás que avisar a tu equipo para que borren sus clones locales y vuelvan a descargar el repositorio desde cero.
* **Pérdida accidental de ramas:** Un mal uso de los comandos de reescritura o la omisión de un paso puede dejar ramas huérfanas o perder parte del historial. Por esto, siempre se debe operar sobre un clon limpio y temporal.
* **La caché de GitHub:** Aunque sobreescribas la historia, los commits originales pueden quedar vivos temporalmente en la caché de GitHub si están asociados a un Pull Request antiguo o eventos del repositorio.

---

## Cómo reescribir el historial paso a paso

Si entiendes los riesgos y decides continuar, la forma recomendada y más segura es utilizar la herramienta moderna `git-filter-repo`.

### 1. Instalar la herramienta
Requiere tener Python instalado en tu sistema. Abre tu terminal y ejecuta:
```bash
pip install git-filter-repo
```

### 2. Clonar una copia especial (Bare clone)
Por seguridad, no operes en tu carpeta de trabajo habitual. Clona una copia completamente nueva y "desnuda" (sin archivos de trabajo, solo el historial de Git):
```bash
git clone --bare https://github.com/tu-usuario/tu-repo.git
cd tu-repo.git
```

### 3. Crear el archivo de mapeo (`.mailmap`)
Dentro de esa nueva carpeta, crea un archivo de texto llamado exactamente `.mailmap`. Este archivo es el diccionario que le dirá a la herramienta qué correo buscar y por cuál cambiarlo. El formato estricto es:
```plaintext
Tu Nombre Correcto <tu-id+username@users.noreply.github.com> <tu-correo-real-expuesto@gmail.com>
```

### 4. Ejecutar la reescritura
Lanza el comando para procesar el historial. Puesto que acabas de añadir un archivo nuevo (`.mailmap`) a un clon limpio, la herramienta por seguridad se negará a funcionar a menos que confirmes la acción explícitamente con `--force`:
```bash
git filter-repo --use-mailmap --force
```
*(Verás que la terminal procesa y reescribe todos los commits en segundos).*

### 5. Forzar la subida al repositorio remoto
El proceso de filtrado desconecta automáticamente el repositorio remoto por seguridad. Debes volver a añadirlo y forzar la subida de toda esta nueva historia (incluyendo las ramas y etiquetas recalculadas):
```bash
git remote add origin https://github.com/tu-usuario/tu-repo.git
git push --force --all
git push --force --tags
```
