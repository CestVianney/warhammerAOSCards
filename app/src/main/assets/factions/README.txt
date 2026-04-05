Structure attendue :
====================

Créez un sous-dossier par faction, puis à l'intérieur :
  - classic/ : pour les fiches d'unités classiques
  - spearhead/ : pour les decks Spearhead (un sous-dossier par deck)

Exemple :
  factions/
    Soulblight Gravelords/
      classic/
        blood_knights.png
        grave_guard.jpg
        vampire_lord.png
      spearhead/
        Deathrattle Tomb Host/
          card1.png
          card2.png
          card3.png
        Legion of Blood/
          card1.png
          card2.png
    Space Marines/
      classic/
        intercessors.png
        aggressors.jpg

Formats supportés : PNG, JPG, JPEG, WEBP, BMP

Le nom du dossier faction = nom affiché dans l'app.
Le nom du dossier spearhead = nom du deck affiché.
Le nom du fichier (sans extension) = nom de l'unité affiché.
  - Les underscores (_) et tirets (-) sont remplacés par des espaces.
  - Chaque mot commence par une majuscule.
  - Ex: "blood_knights.png" -> "Blood Knights"
