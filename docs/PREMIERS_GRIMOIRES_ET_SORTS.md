# Premiers grimoires et sorts

Document de conception de la **première vague jouable** du mod. Il sert de référence aux agents avant de créer les issues de développement. Les noms des sorts sont des noms de travail en français, inspirés de l'univers de *Black Clover* ; aucun visuel, son ou texte officiel ne doit être repris.

## 1. Objectif de la première vague

Proposer une base simple et complète :

- **3 grimoires** : un commun, un rare, un légendaire.
- **2 sorts par grimoire**, soit **6 sorts** au total.
- **2 ressources** : le mana pour les grimoires classiques, l'anti-magie pour le grimoire noir.
- Pas de création de sorts, pas de pages à collectionner, pas de démons ni de sorts ultimes dans cette première étape.

Le grimoire de démonstration existant (`blackclover:grimoire`) reste un objet de test tant que cette vague n'est pas implémentée.

## 2. Règles communes

### Ressources

| Ressource | Maximum | Régénération | Utilisation |
| --- | --- | --- | --- |
| Mana | 100 | 4 par seconde, après 2 secondes sans lancer de sort | Grimoires à trois et quatre feuilles |
| Anti-magie | 100 | 3 par seconde, après 3 secondes sans sort d'anti-magie | Grimoire noir à cinq feuilles uniquement |

- Un seul grimoire est équipé à la fois.
- Chaque grimoire donne accès directement à ses deux sorts.
- Une ressource ne peut pas descendre sous 0. Un sort ne peut pas être lancé sans assez de ressource ou pendant sa recharge.
- Les dégâts magiques sont réduits par la résistance magique. Les dégâts d'anti-magie sont physiques : ils ignorent la résistance magique et l'anti-magie.
- Les valeurs sont des cibles d'équilibrage pour le MVP. Elles seront ajustées après les premiers tests en jeu.

### Rareté et obtention (cible MVP)

| Grimoire | ID technique | Rareté | Ressource | Obtention prévue |
| --- | --- | --- | --- | --- |
| Grimoire à trois feuilles | `three_leaf_grimoire` | Commun | Mana | Remis au premier éveil (première connexion). Une commande de test permet de le récupérer. |
| Grimoire à quatre feuilles (Vent) | `four_leaf_grimoire` | Rare | Mana | Coffre de donjon ou de bibliothèque, avec une chance faible (environ 10 %). |
| Grimoire noir à cinq feuilles | `black_five_leaf_grimoire` | Légendaire | Anti-magie | Récompense de boss ou coffre très rare (environ 1 à 2 %). Non fabricable. |

## 3. Les grimoires

### Grimoire à trois feuilles

Le grimoire de départ. Il est simple, fiable et sert à découvrir le lancement des sorts.

- **Rareté** : commun.
- **Thème** : mana neutre.
- **Sorts** : Trait de mana, Voile de mana.
- **Rôle** : attaque à distance de base et petite protection.

### Grimoire à quatre feuilles (Vent)

Un grimoire rare spécialisé dans la magie du vent. Il demande de viser et de placer ses sorts.

- **Rareté** : rare.
- **Thème** : vent, mobilité et dégâts de zone légers.
- **Sorts** : Lame de vent, Tourbillon.
- **Rôle** : projectiles perforants et contrôle de zone.

### Grimoire noir à cinq feuilles

Un grimoire légendaire qui utilise l'anti-magie à la place du mana. Il est puissant au corps à corps et contre les ennemis magiques.

- **Rareté** : légendaire.
- **Thème** : anti-magie, coups physiques et dissipation.
- **Sorts** : Tranchant noir, Rugissement noir.
- **Rôle** : combat rapproché, destruction des projectiles magiques et des boucliers.

## 4. Les sorts

| Sort | ID technique | Grimoire | Type | Coût | Incantation | Recharge | Effet (MVP) |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Trait de mana | `mana_bolt` | Trois feuilles | Projectile | 4 mana | 0,4 s | 1,5 s | Projectile droit. 5 dégâts magiques. Portée : 20 blocs. |
| Voile de mana | `mana_veil` | Trois feuilles | Défense | 15 mana | 0,6 s | 12 s | Bouclier de 8 points autour du lanceur pendant 5 secondes. Ne bloque pas les dégâts d'anti-magie. |
| Lame de vent | `wind_blade` | Quatre feuilles (Vent) | Projectile perforant | 10 mana | 0,5 s | 3 s | Traverse jusqu'à 3 cibles. 6 dégâts magiques par cible. Portée : 16 blocs. |
| Tourbillon | `wind_vortex` | Quatre feuilles (Vent) | Zone | 25 mana | 1,0 s | 12 s | Zone de 4 blocs devant le lanceur pendant 4 secondes. 1 dégât magique toutes les 0,5 seconde et léger appel vers le centre. |
| Tranchant noir | `black_slash` | Noir à cinq feuilles | Mêlée | 20 anti-magie | 0,3 s | 4 s | Cône de 4 blocs devant le lanceur. 9 dégâts physiques. Dissipe un effet magique positif ou un bouclier sur la cible touchée. |
| Rugissement noir | `black_roar` | Noir à cinq feuilles | Zone | 45 anti-magie | 1,2 s | 20 s | Onde de choc de 6 blocs autour du lanceur. 7 dégâts physiques et recul. Détruit les projectiles magiques ennemis dans la zone et brise les boucliers magiques. |

## 5. Détails par sort

### Trait de mana

Sort d'attaque de base. Il touche la première cible sur sa trajectoire et disparaît à l'impact. Il ne traverse pas les blocs.

### Voile de mana

Ajoute un bouclier temporaire au lanceur. Le bouclier absorbe les dégâts avant la vie et disparaît à la fin de la durée ou quand il est vide. Un seul voile actif à la fois ; le relancer remplace l'ancien.

### Lame de vent

Projectile rapide qui traverse jusqu'à trois cibles. Chaque cible ne peut être touchée qu'une fois par le même projectile. Le projectile s'arrête au quatrième contact ou sur un bloc.

### Tourbillon

Crée une petite zone devant le lanceur. Les créatures hostiles dans la zone subissent un dégât périodique et sont légèrement tirées vers le centre. La zone ne déplace pas les joueurs. Il ne peut y avoir qu'un tourbillon actif par lanceur.

### Tranchant noir

Frappe les cibles dans un cône court devant le lanceur. Les dégâts sont physiques. Si la cible possède un effet magique positif ou un bouclier magique, le sort en retire un (le plus récent ou le plus puissant, à trancher pendant l'implémentation).

### Rugissement noir

Onde de choc circulaire centrée sur le lanceur. Elle repousse les créatures hostiles, inflige des dégâts physiques et détruit les projectiles magiques ennemis présents dans la zone. Les boucliers magiques des cibles touchées sont brisés.

## 6. Hors périmètre de la première vague

- Grimoires personnalisés et création de sorts.
- Pages de sorts à collectionner et arbres de talents.
- Démons, possessions et transformations.
- Sorts ultimes ou de très grande zone.
- Nouvelles dimensions, nouveaux biomes et nouvelles structures.
- PNJ d'escouades et quêtes scénarisées.

## 7. Critères de réussite de la vague

- [ ] Les 3 grimoires peuvent être obtenus et équipés.
- [ ] Les 6 sorts fonctionnent côté serveur et côté client.
- [ ] Le mana et l'anti-magie s'affichent et se régénèrent correctement.
- [ ] Chaque grimoire et chaque sort a ses traductions `en_us` et `fr_fr`.
- [ ] Aucun asset officiel de l'anime ou du manga n'est utilisé.
- [ ] Les sorts d'anti-magie ignorent la résistance magique et interagissent correctement avec les boucliers et projectiles magiques.
