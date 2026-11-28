FarmCull - komplettes Projekt (Fabric 1.21.11, Yarn)

Auf GitHub bauen:
1. Neues Repository anlegen, den INHALT dieses Ordners hochladen (inkl. .github, src, build.gradle ...).
2. Reiter Actions -> obersten Lauf oeffnen -> unten bei Artifacts "farmcull" laden.
3. ZIP entpacken, die .jar in den mods-Ordner (Fabric API wird benoetigt).

Im Spiel: Taste J oeffnet das Menue (oder /farmcull gui).
Befehle: /farmcull pos1 | pos2 | output add | on | off | status | clear

Falls FarmCullKeys.java nicht kompiliert: Datei loeschen und in FarmCullClient
die Zeile FarmCullKeys.register(); entfernen.
Falls BlockEntityRenderManagerMixin Probleme macht: in
src/main/resources/farmcull.mixins.json den Eintrag entfernen.
