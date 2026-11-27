# Projet : Profil Examen 2

Titre : profilExamen3

# Description

Le projet a pour but d'afficher une fiche profil d'un utilisateur fictif.
On peut alors lire les informations du profil, à savoir :
- son nom et son prénom (name)
- son métier (role)
- sa decription (description)
- ses compétences (skills)
- sa diponibilité (availability)

- sa liste de projets (projects)
On peut cliquer sur bouton du CV pour (plus tard) télécharger le CV.

# Principaux états de l'appli
- recherche vide -> liste des projets complète
- filtrage par projets favoris uniquement
- recherche textuelle par nom ou techno -> affichage des projets filtrés
- recherche inconnue (ex: "sssdsdfqdf") -> liste de projet vide affichée

# État local

J'utilise remeberSaveable pour afficher la description complète d'un projet, avec un petit bouton Voir plus.
On a une variable isExpanded à true ou false.

# State Hoisting

ProfileScreen() peut être considéré comme stateless car il ne possède ni ne modifie directement son propre état. Toutes les données et méthodes lui sont envoyées en params

Le composant est donc réutilisable

# ViewModel

Mon viewmodel s'appelle 'ProfileUiViewModel'.
Il permet de :
- gérer la recherche de projets par titre ou technos
- gérer le filtrage par favoris
- ajouter/retirer des projets favoris

Il modifie l'état avec MutableStateFlow et transmet les données à l'écran avec Stateflow

# Organisation du code

- ProfileUiViewModel : Gère la logique de l'application, notamment la recherche, le filtre des favoris et l'ajout ou la suppression des favoris.

- ProfileUiState : Regroupe les différents états de l'interface : liste des projets, recherche, filtre des favoris et identifiants des projets favoris.

- ProfileContainer : Fait le lien entre le ViewModel et l'interface. Il récupère les données du ViewModel et les transmet à ProfileScreen.

- ProfileScreen : Gère l'affichage principal de l'application : profil, compétences, recherche, filtre et liste des projets. Il ne gère pas directement les états.

- ProjectCard : Affiche les informations d'un projet (titre, description et technologie) ainsi que son étoile permettant de l'ajouter ou de le retirer des favoris..


# Explications (Exam2)

5. J'ai utilisé LazyColumn pour afficher verticalement la liste des compétences du profil.

6. J'ai créer un thème clair et sombre, en gardant des couleurs sobres, avec la nuance du vert. Le vert change légèrement de nuance sur le thème sombre pour que ce soit plus agréable. J'ai également appliqué un fond à la liste de compétences.

7.  Quelles notions du chapitre Compose UI avez-vous
réutilisées dans cette application ? 
- J'ai utilisé les composant fondamentaux de Compose comme Text, ou Icon.
- J'ai exploité Material Design pour améliorer les couleurs et l'accessibilité de la page, avec les notions de thèmes, formes et typos.
- J'ai utilisé les layouts mis à disposition pour aligner et organiser les éléments dans la page
- J'ai utilisé une liste moderne (LazyColumn)




# Explication courte (Exam1)

1. J'ai crée les composables ProfileScreen (écran principal)
 ProfileCard (fiche profil) contenant les infos des composants :
    - ProfileHeader(Nom et role (métier))
    - Text (Description)
    - Skill Item (une Compétence) qui sera affichés sous forme de liste
    - InteractAvailability (Bouton clickable)

2. ProfileScreen représente l'écran principal

3. J'utilise un padding externe dans le composant parent (le composant Screen) pour placer la fiche profil correctement dans l'écran (il prend toute la largeur et met un padding de 24dp)

4. J'utilise un padding interne de 16dp dans le composant Fiche Profil pour avoir de l'espace tout autour et centrer.
Par ailleurs, j'ai également des padding sous chaque bloc d'infos pour les espacer verticalement

5. Le composant InteractionAvailability reçoit un callback (pour le click), et affiche le texte de disponibilité.

6. Dans InteractionAvailability -> Role.Button et semantics pour le lecteur d'écran avec une description de l'action qui serait faite.

 Il y a aussi un fond gris pour faire comprendre que c'est une zone de click pour l'utilisateur. Le click affichera une pop-up pour copier le numéro de téléphone ou le mail du profil.

7. On instancie les composants séparéments, on peut donc les réexploiter, et changer leurs infos grâce aux paralmètres appliqués. On a juste à changer les paramètres.