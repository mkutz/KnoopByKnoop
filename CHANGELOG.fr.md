# Modifications

La version française de [CHANGELOG.md](CHANGELOG.md), à partir de la version 1.1.0.

## Unreleased

- Boucle offre désormais plus de choix : si moins de trois boucles ont à peu près la distance souhaitée, d'autres jusqu'à 30 % plus courtes ou plus longues suivent, chacune avec sa distance réelle et l'indication qu'elle est plus longue ou plus courte

## 1.7.0

- Inverser dans le panneau de planification retourne l'itinéraire : une boucle reste une boucle depuis le même départ, parcourue dans l'autre sens, et tout autre itinéraire commence à son ancienne arrivée. Chaque tronçon prend le tracé de son nouveau sens, dans les deux applications et le planificateur web
- Chaque annonce commence désormais après un court instant de silence, pour que les aides auditives et écouteurs Bluetooth qui se réveillent avec le son ne coupent plus les premiers mots. En anglais et en néerlandais, l'avertissement de mauvaise direction demande de faire demi-tour si possible
- Avec une Apple Watch jumelée à l'iPhone (à partir d'iOS 18), la Pile intelligente de la montre affiche désormais la navigation dans une présentation dédiée : près d'un point-nœud, le numéro à suivre avec la flèche du virage et la distance, plus loin le prochain point-nœud, et hors itinéraire la flèche. Aucune app sur la montre n'est nécessaire

## 1.6.0

- L'application utilise désormais environ deux fois moins de mémoire lorsqu'elle affiche un réseau, passe de la randonnée au vélo et navigue, et fonctionne ainsi de façon plus fiable sur les téléphones avec peu de mémoire : la carte ne reçoit que les points-nœuds et les chemins autour de ce que vous voyez, et en zoom arrière un aperçu simplifié du réseau

## 1.5.0

- L'application ne manque plus de mémoire et ne se ferme plus pendant qu'elle prépare les chemins du réseau de randonnée ou de vélo après une mise à jour des données
- Pendant la navigation, continuer après un point-nœud dont les deux panneaux sont assez éloignés, comme le 79 près de Bonn en venant du 80, ne donne plus de faux « Mauvaise direction » suivi de « De retour sur l'itinéraire »
- Pendant la navigation, si vous manquez un point-nœud et rejoignez l'itinéraire après lui, la navigation vous demande après environ 50 m s'il faut le sauter, par exemple « Sauter le 80 ? », avec « Sauter » et « Garder le 80 » à l'écran, et passe au point-nœud suivant sans réponse au bout de 10 secondes, au lieu de vous laisser sans guidage jusqu'au point-nœud manqué ; une étape sautée est annoncée, par exemple « Étape 80 sautée. Prochain point-nœud 79 »
- Sur un téléphone pliable déplié, ou tout écran d'au moins 600 points de large, les étapes s'affichent désormais à côté de la carte aussi en portrait, comme en paysage ; quand l'écran change de taille, par exemple en pliant ou en tournant le téléphone, la carte garde en vue la partie que vous regardiez ; à côté de la carte, les boutons de suppression et les bacs ont maintenant une marge par rapport au bord, et les horaires des bacs et les noms passent sur une deuxième ligne au lieu d'être coupés
- Sur un téléphone en paysage, un pliable déplié ou un autre écran large, les boutons de la carte sont désormais en bas à gauche de la carte et Naviguer ou Arrêter en bas à droite du panneau, à portée des deux pouces ; sur l'écran extérieur de l'iPhone Duo, les boutons de la carte sous la caméra sont désormais au bord
- Sur iPhone, les bacs dans le panneau prennent désormais aussi peu de place que les étapes en dessous, au lieu de laisser une ligne vide sous chacun
- Sur iPhone, toucher Naviguer ne fait plus attendre l'app après la synthèse vocale du téléphone, ce qui pouvait la figer un moment ; la voix des annonces est désormais cherchée à l'avance

## 1.4.0

- Les autoroutes et les routes principales sont désormais grises et blanches sur la carte au lieu d'orange et jaune, pour que l'itinéraire orange ressorte à côté
- Pendant la navigation, la partie de l'itinéraire déjà parcourue est maintenant fine et grise sous votre trace bleue, pour que seul le chemin devant vous soit orange, et le point-nœud que vous traversez passe au-dessus de votre flèche
- Dans les centres-villes, les lieux éloignés de votre itinéraire apparaissent maintenant un niveau de zoom plus tard (points dès le zoom 15, icônes dès 16), pour que le réseau et ses points-nœuds ressortent ; les lieux le long de l'itinéraire s'affichent comme avant, aussi dans le planificateur web
- Pendant la navigation, la carte ne zoome plus que pour les virages délicats : là où l'itinéraire tourne à un point-nœud, aux zigzags, là où l'itinéraire fait demi-tour (comme sous un pont au pied d'une rampe) et aux carrefours déroutants sur le chemin vers l'itinéraire. Elle zoome davantage à mesure que vous approchez, au lieu d'une seule fois. Les points-nœuds où l'on va tout droit et le tronçon après un point-nœud gardent le zoom habituel, et hors itinéraire la carte montre au plus environ 1,5 km
- Les schémas de carrefour pendant la navigation montrent désormais aussi une route principale près du carrefour qui file tout droit sur une longue distance sans point à elle à proximité ; auparavant, une telle route, souvent une autoroute, manquait sur le schéma
- Pendant la navigation, là où l'itinéraire fait demi-tour entre deux points-nœuds, vous entendez maintenant une fois « Dans 100 mètres, faites demi-tour », ou « Après le pont, faites demi-tour » là où il descend d'un pont, et « Faites demi-tour maintenant » juste après un point-nœud

## 1.3.0

- Pendant la navigation, le prochain point-nœud reste désormais au milieu de l'en-tête, avec la distance à sa gauche et le temps estimé en dessous. Le point-nœud suivant n'apparaît qu'à l'approche, sur son panneau ; la barre de progression montre toujours tout l'itinéraire, dans les deux apps
- Sur iPhone, Naviguer et Arrêter sont désormais un seul bouton rond au-dessus de la carte, juste au-dessus du panneau, comme sur Android, pour que l'en-tête ait toute la largeur
- La note après avoir touché un point-nœud s'affiche désormais juste sous ce point-nœud sur la carte au lieu d'au-dessus du panneau, dans les deux apps
- Pendant la navigation, la carte vous garde au-dessus du panneau quand vous le tirez vers le haut pour voir les prochains points-nœuds, dans les deux apps
- Un itinéraire avec le même point-nœud deux fois de suite, venant d'un lien ou d'un fichier d'itinéraire ou de la fin d'une boucle glissée en haut, ne fait plus planter l'app à chaque démarrage ; le point-nœud n'est gardé qu'une fois, dans les deux apps et le planificateur web

## 1.2.0

- Avec seulement un départ, « Boucle » dans le panneau propose jusqu'à trois boucles d'environ 20, 30, 40 ou 60 km à vélo, ou 5, 10, 15 ou 20 km à pied. Elles sont trouvées sur le téléphone, même sans connexion, et celle que vous choisissez se modifie comme tout autre itinéraire, dans les deux apps
- Les lieux sur la carte ressemblent désormais aux points-nœuds : gris loin de l'itinéraire, dans leur couleur près de lui (environ cinq minutes de détour aller-retour) et pleins lorsqu'ils sont sur l'itinéraire ou touchés. Au zoom 14, ce sont de petits points, pour que les points-nœuds ressortent, dans les deux apps et le planificateur web
- Le planificateur web a une nouvelle mise en page : la barre latérale ne montre plus que l'itinéraire, avec la distance de chaque point depuis le départ, la longueur de chaque tronçon et les points-nœuds traversés ; la recherche, le choix vélo/randonnée et la fiche d'un lieu cliqué sont sur la carte. Enregistrer/partager réunit le lien, le fichier d'itinéraire, le GPX et le QR code, et ⌘S/Ctrl+S l'ouvre désormais au lieu de télécharger aussitôt le fichier. Les points glissent à leur place pendant le déplacement
- Toucher un point-nœud, un endroit ou un lieu déjà sur l'itinéraire ouvre maintenant la note pour en faire le départ, une étape ou l'arrivée, ou pour le retirer de l'itinéraire, dans les deux apps et le planificateur web. Pour le départ, l'arrivée en fait une boucle, p. ex. retour à la maison
- Sur Android, « Annuler » ramène maintenant un point de l'itinéraire supprimé en balayant sa ligne dans le panneau ; avant, il était aussitôt supprimé à nouveau
- La première vue du planificateur web commence maintenant par la planification : le panneau s'ouvre sur « Planifier une sortie » et « Chercher un lieu », avec « Ouvrir un fichier d'itinéraire » en dessous, et la note sur la carte dézoomée a les boutons « Zoomer » et « Chercher un lieu »

## 1.1.1

- Un point-nœud sous un pont ou à côté ne compte plus comme passé quand vous roulez sur le pont : le point-nœud suivant est annoncé une fois descendu jusqu'à lui le long de l'itinéraire
- Revenir en arrière après le point-nœud qui vient d'être passé avertit maintenant du mauvais sens, par exemple après avoir fait demi-tour à un bac fermé, au lieu de ne rien dire jusqu'à être hors itinéraire
- Un fichier ou un lien d'itinéraire qui commence ou finit à un drapeau, ouvert app fermée, ne dit plus que l'itinéraire diffère de la liste et n'affiche plus d'abord « Aucun itinéraire » : il s'ouvre une fois les tracés chargés
- Hors itinéraire, le chemin du retour s'arrête maintenant là où il rejoint l'itinéraire plus loin et annonce le virage pour le prendre, au lieu de mener au-delà de l'itinéraire puis le long de celui-ci jusqu'à son point le plus proche
- Les notes de version sur Google Play et dans TestFlight, et « Nouveautés » dans l'App Store, sont maintenant en français, anglais, allemand et néerlandais
- Le planificateur web a des raccourcis clavier, affichés à côté du champ de recherche et d'« Annuler » : Cmd/Ctrl+F pour chercher, Cmd/Ctrl+Z pour annuler, Cmd/Ctrl+Maj+Z pour rétablir (nouveau), Cmd/Ctrl+S et Cmd/Ctrl+O pour les fichiers d'itinéraire, Échap pour fermer ; ? affiche la liste
- Le planificateur web nomme le départ, les étapes et l'arrivée en allemand et en néerlandais comme les apps (« Zwischenstopp » et « Ende », « einde »), tout comme les pages d'aide et la description dans l'App Store
- Le planificateur web affiche une note après un clic qui ajoute un point-nœud, un endroit ou un lieu à l'itinéraire, comme les apps : en faire le départ, une étape ou l'arrivée en un clic

## 1.1.0

- Planifier dans le navigateur sur knoopbyknoop.com/plan : les réseaux vélo et randonnée sur une grande carte, planifiés en cliquant sur les points-nœuds comme dans l'app, avec les lieux, la recherche et les bacs ; emportez l'itinéraire en scannant son code QR, par lien, fichier d'itinéraire ou GPX
- Les liens d'itinéraire (knoopbyknoop.com/route/…) ouvrent l'itinéraire dans l'app, comme un fichier d'itinéraire
- Un fichier d'itinéraire ouvert app fermée s'ouvre aussi quand l'app affichait l'autre réseau en dernier, et un itinéraire ouvert n'est plus en partie caché sous les boutons de la carte
- Nouveau site sur knoopbyknoop.com, en français, anglais, allemand et néerlandais : ce que fait l'app, l'aide, la politique de confidentialité et les conditions d'utilisation
- iPhone : la Dynamic Island ne coupe plus le petit symbole d'angle du départ, d'une étape ou de l'arrivée, et affiche la distance en plus grand, sans changer de largeur pendant le décompte
