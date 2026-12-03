# Yandere Companion (Forge 1.20.1, para TLauncher)

Mod para Minecraft Java 1.20.1. Craftea el **Diario Yandere** (libro + tinte rojo + perla de ender), haz clic derecho y elige a tu companera. Ella:

- Te sigue a todos lados y se teletransporta a ti si te alejas.
- Te protege: ataca a todo lo que te dane, a lo que tu ataques y a los monstruos cercanos.
- Entra en **furia** (fuerza y velocidad) cuando tu vida baja del 50%.
- Nunca te ataca, y tu no puedes lastimarla.
- Te dice frases inquietantes en el chat cada cierto tiempo.
- Si abres el diario otra vez y eliges a otra, **cambia de personaje** (una companera por jugador).

Personajes: Yuno Gasai, Zero Two, Rem, Asuna Yuuki, Mai Sakurajima, Kaguya Shinomiya, Kaoruko Waguri, Mint, Sinon, Rias Gremory, Era Yuko, Miku Nakano, Misaki Sensei.

## Instalar en TLauncher

1. Abre TLauncher y en la lista de versiones elige **1.20.1** con **Forge** (marca la casilla de Forge). Inicia una vez para que se instale.
2. Pon el archivo `.jar` del mod en la carpeta `mods` (en TLauncher: Ajustes -> carpeta del juego -> `mods`; si no existe, crea una carpeta llamada `mods`).
3. Inicia el perfil de Forge 1.20.1.

## Compilar el .jar

Necesitas **JDK 17** e internet.

```
gradle wrapper           # solo la primera vez (necesitas Gradle 8.x instalado)
./gradlew build          # en Windows: gradlew.bat build
```

El .jar queda en `build/libs/` (usa el que NO termina en `-sources`). Para probarlo sin TLauncher: `./gradlew runClient`.

## Personajes y skins

Los personajes estan en `YandereCharacter.java`. Cada uno usa una skin de jugador 64x64 (brazos delgados) en:

`src/main/resources/assets/yanderemod/textures/entity/<id>.png`

Las skins incluidas son **placeholders** de colores para probar. Reemplaza cada PNG con la skin que quieras (mismo nombre de archivo). Para anadir mas personajes: agrega una linea al enum y su PNG. Para renombrar uno, cambia el segundo texto de su linea.

## Notas

- El codigo no se pudo compilar en el entorno donde se genero (sin acceso a los repositorios de Forge). Si al compilar sale algun error, mandalo y se corrige.
- Frases personalizables: `assets/yanderemod/lang/*.json`.
