# ROMANLIFE CORE

Mod principal de **ROMANLIFE III** para Minecraft 1.16.5 con Forge 36.2.42.

## Requisitos
- JDK 8
- Gradle 6.8.1 (o el wrapper incluido cuando se añada)
- Minecraft Forge 1.16.5-36.2.42

## Módulos previstos
- `protection`: regiones, propietarios, miembros y reglas.
- `economy`: monedas físicas de oro, plata y bronce (sin recetas ni conversiones).
- `shops`: NPCs comerciales e interfaz de intercambio.
- `ranks`: rangos en TAB, nametags y chat.
- `banners`: banderas y objetos de ROMANLIFE III.

## Compilar
Con JDK 8 configurado:

```bash
gradle build
```

El JAR se generará en `build/libs/`.

Este es el esqueleto inicial del proyecto. Los sistemas de juego se implementarán y probarán por etapas en un servidor Forge dedicado.
