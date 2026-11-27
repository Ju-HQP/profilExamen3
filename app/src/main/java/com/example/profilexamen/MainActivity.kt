package com.example.profilexamen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.profilexamen.ui.theme.ProfilExamenTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProfilExamenTheme() {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.surface
                ) { innerPadding ->
                    ProfileContainer(
                        onProjectClick = {
                            // Plus tard : ouvrir le détail du projet
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    // Composable stateful : il possède l'état (recherche, filtre, favoris) et calcule la liste affichée
    @Composable
    fun ProfileContainer(
        modifier: Modifier = Modifier,
        onProjectClick: (ProjectUi) -> Unit,
        viewModel: ProfileUiViewModel = viewModel(),
    ) {
        val uiState by viewModel.uiState.collectAsState()
        ProfileScreen(
            // le fitrage se fait dans le stateflow
            projects = uiState.projects,
            searchQuery = uiState.searchQuery,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            showOnlyFavorites = uiState.showOnlyFavorites,
            onToggleFavoriteFilter = viewModel::onToggleFavoriteFilter,
            favoriteProjectIds = uiState.favoriteProjectIds,
            onFavoriteClick = viewModel::onFavoriteClick,
            onProjectClick = onProjectClick,
            modifier = modifier
        )
    }

    // Écran principal stateless : une seule LazyColumn (fiche de profil, recherche, filtre, compteur, projets)
    @Composable
    fun ProfileScreen(
        projects: List<ProjectUi>,
        searchQuery: String,
        onSearchQueryChange: (String) -> Unit,
        showOnlyFavorites: Boolean,
        onToggleFavoriteFilter: () -> Unit,
        favoriteProjectIds: List<Int>,
        onFavoriteClick: (Int) -> Unit,
        onProjectClick: (ProjectUi) -> Unit,
        modifier: Modifier = Modifier
    ) {
        LazyColumn(
            modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            // padding externe : l'écran place le contenu par rapport aux bords
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ProfileCard(
                    name = "Julien Hédreul",
                    role = "Développeur Angular/React",
                    description = "Étudiant en développement informatique, je pratique le Typescript avec Angular",
                    skills = listOf(
                        "Kotlin",
                        "Jetpack Compose",
                        "Java",
                        "JS",
                        "Angular",
                        "Symfony",
                        "ReactJS",
                        "Git"
                    ),
                    availability = "Disponible pour une alternance de 2 ans",
                    onAvailabilityClick = {
                        // pas de fonctionnement
                    },
                    graduate = "ESGI",
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Text(
                    text = "Projets",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    label = {
                        Text(text = "Rechercher par titre ou techno")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Button(onClick = onToggleFavoriteFilter) {
                    Text(
                        text = if (showOnlyFavorites) {
                            "Afficher tous les projets"
                        } else {
                            "Afficher uniquement les favoris"
                        }
                    )
                }
            }
            item {
                Text(
                    text = if (projects.size == 1) {
                        "1 projet affiché"
                    } else {
                        "${projects.size} projets affichés"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            items(
                items = projects,
                key = { project -> project.id }
            ) { project ->
                ProjectCard(
                    project = project,
                    isFavorite = favoriteProjectIds.contains(project.id),
                    onFavoriteClick = {
                        onFavoriteClick(project.id)
                    },
                    onClick = {
                        onProjectClick(project)
                    }
                )
            }
        }
    }

    // Fiche de profil
    @Composable
    fun ProfileCard(
        name: String,
        role: String,
        description: String,
        skills: List<String>,
        availability: String,
        onAvailabilityClick: () -> Unit, // vide pour l'instant
        graduate: String,
        modifier: Modifier = Modifier,
    ) {
        Surface(modifier = modifier) {
            Column(
                // padding interne
                modifier = Modifier.padding(16.dp)
            ) {
                ProfileHeader(
                    name = name,
                    role = role,
                    graduate = graduate,
                )
                Spacer(modifier = Modifier.height(12.dp))
                DescriptionBlock(
                    description = description, modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.background,
                            shape = MaterialTheme.shapes.small
                        )
                )
                Spacer(modifier = Modifier.height(12.dp))
                SkillsColumn(
                    skills = skills,
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.background,
                            shape = MaterialTheme.shapes.small
                        )
                )
                Spacer(modifier = Modifier.height(12.dp))
                InteractionAvailability(
                    availability = availability,
                    onClick = onAvailabilityClick,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }

    // En-tête du profil
    @Composable
    fun ProfileHeader(
        name: String,
        role: String,
        graduate: String,
        modifier: Modifier = Modifier,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            tonalElevation = 2.dp
        ) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Row(
                    modifier = modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileImage(
                        profileTitle = name
                    )
                    Text(
                        text = name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd),
                    shape = MaterialTheme.shapes.small,
                    tonalElevation = 6.dp
                ) {
                    Text(
                        text = graduate,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        Text(
            text = role,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }

    // Avatar placeholder
    @Composable
    fun ProfileImage(
        profileTitle: String,
        modifier: Modifier = Modifier
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(id = android.R.drawable.ic_menu_gallery),
            contentDescription = "Image de profil de $profileTitle",
            modifier = modifier
        )
    }

    // Bloc de description
    @Composable
    fun DescriptionBlock(description: String, modifier: Modifier = Modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Description",
                style = MaterialTheme.typography.titleMedium,
            )
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = description,
            modifier = Modifier.padding(bottom = 8.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }

    // Carte d'un projet : cliquable, titre + description + techno, étoile favori en haut à droite
    @Composable
    fun ProjectCard(
        project: ProjectUi,
        isFavorite: Boolean,
        onFavoriteClick: () -> Unit,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        var isExpanded by rememberSaveable() {
            mutableStateOf(false)
        }
        Card(
            modifier = modifier
                .fillMaxWidth()
                .clickable(
                    role = Role.Button,
                    onClick = onClick
                )
                .semantics {
                    contentDescription = "Ouvrir le détail du projet ${project.title}"
                },
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            // padding interne de la carte
            Row(modifier = Modifier.padding(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isExpanded) {
                            project.description
                        } else {
                            project.description.take(40) + "..."
                        }
                    )

                    Text(
                        text = if (isExpanded) "Voir moins" else "Voir plus",
                        modifier = Modifier.clickable {
                            isExpanded = !isExpanded
                        },
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(
                    modifier = Modifier.padding(start = 12.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    // étoile pleine si favori, vide sinon
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                        contentDescription = if (isFavorite) {
                            "Retirer ${project.title} des favoris"
                        } else {
                            "Ajouter ${project.title} aux favoris"
                        },
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable(
                                role = Role.Button,
                                onClick = onFavoriteClick
                            )
                            .padding(4.dp)
                            .size(28.dp)
                    )
                    Text(
                        text = project.techno,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }

    // Section compétences : liste horizontale (une LazyColumn dans une LazyColumn ferait planter l'écran)
    @Composable
    fun SkillsColumn(skills: List<String>, modifier: Modifier = Modifier) {
        Column(modifier = modifier) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Compétences",
                    style = MaterialTheme.typography.titleMedium,
                )
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(skills) { skill ->
                    SkillItem(skill = skill)
                }
            }
        }
    }

    // Une compétence
    @Composable
    fun SkillItem(
        skill: String,
        modifier: Modifier = Modifier
    ) {
        Card(
            modifier = modifier,
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Text(
                text = skill,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }

    // Zone de disponibilité + bouton d'action
    @Composable
    fun InteractionAvailability(
        availability: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        OutlinedTextField(
            value = availability,
            onValueChange = {},
            readOnly = true,
            label = {
                Text(text = "Disponibilité", style = MaterialTheme.typography.labelSmall)
            },
        )
        Button(
            onClick = onClick,
            shape = MaterialTheme.shapes.medium,
            modifier = modifier.fillMaxWidth()
        ) {
            Text(
                text = "Télécharger le CV",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }

// PREVIEWS ------------------

    // Default preview
    // Preview 1 : recherche vide, tous les projets, aucun favori
    @Preview(showBackground = true, heightDp = 1500)
    @Composable
    fun ProfileScreenAllProjectsPreview() {
        ProfilExamenTheme() {
            ProfileScreen(
                projects = sampleProjects(),
                searchQuery = "",
                onSearchQueryChange = {},
                showOnlyFavorites = false,
                onToggleFavoriteFilter = {},
                favoriteProjectIds = emptyList(),
                onFavoriteClick = {},
                onProjectClick = {}
            )
        }
    }

    // Preview 2 : recherche active, filtre favoris activé, plusieurs favoris + thème sombre
    @Preview(showBackground = true, heightDp = 1000)
    @Composable
    fun ProfileScreenFavoritesPreview() {
        ProfilExamenTheme(darkTheme = true) {
            ProfileScreen(
                projects = sampleProjects().filter { it.id == 2 || it.id == 4 },
                searchQuery = "o",
                onSearchQueryChange = {},
                showOnlyFavorites = true,
                onToggleFavoriteFilter = {},
                favoriteProjectIds = listOf(2, 4, 5),
                onFavoriteClick = {},
                onProjectClick = {}
            )
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun ProfileJuniorPreview() {
        ProfilExamenTheme() {
            ProfileCard(
                name = "Jean Tanrien",
                role = "Dev junior",
                description = "Étudiant en BUT Info",
                skills = listOf("Kotlin", "Android Studio", "Java/Spring"),
                availability = "Disponible pour un stage",
                onAvailabilityClick = {},
                graduate = "INSA",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun ProfileFullStackPreview() {
        ProfilExamenTheme() {
            ProfileCard(
                name = "Julien Hédreul",
                role = "Développeur Angular/React",
                description = "Étudiant en développement informatique à l'ESGI, je recherche une alternance de 2ans dans le dev web/applicatif. Auriez-vous des contacts ? Si mon profil vous intéresse, je serai heureux de pouvoir échanger avec vous ;)" +
                        "\nMail: hedrjul@gmail.com (tout est vrai)",
                skills = listOf(
                    "Angular",
                    "JavaScript",
                    "React",
                    "MongoDB",
                    "Symfony",
                    "SQL",
                    "Git",
                    "PHP",
                    "Docker"
                ),
                availability = "Disponible dès maintenant",
                onAvailabilityClick = {},
                graduate = "ESGI",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        }
    }
}

class ProfileUiViewModel : ViewModel() {
    private val allProjects: List<ProjectUi> = sampleProjects()

    private val _uiState = MutableStateFlow(
        ProfileUiState(
            projects = allProjects,
        )
    )
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    // liste filtrée : recherche (titre ou techno) + filtre favoris
    private fun filterProjects(searchQuery: String, showOnlyFavorites: Boolean, favoriteProjectIds: List<Int>): List<ProjectUi> {
        return allProjects.filter { project ->
            val matchesSearch =
                project.title.contains(searchQuery, ignoreCase = true) ||
                        project.techno.contains(searchQuery, ignoreCase = true)
            val matchesFavorite =
                !showOnlyFavorites || favoriteProjectIds.contains(project.id)
            matchesSearch && matchesFavorite
        }
    }

    fun onSearchQueryChange(newValue: String) {
        _uiState.update { currentState ->
            currentState.copy(
                searchQuery = newValue,
                projects = filterProjects(
                    searchQuery = newValue,
                    showOnlyFavorites = currentState.showOnlyFavorites,
                    favoriteProjectIds = currentState.favoriteProjectIds
                )
            )
        }
    }

    fun onToggleFavoriteFilter() {
        _uiState.update { currentState ->
            val newShowOnlyFavorites = !currentState.showOnlyFavorites
            currentState.copy(
                showOnlyFavorites = newShowOnlyFavorites,
                projects = filterProjects(
                    searchQuery = currentState.searchQuery,
                    showOnlyFavorites = newShowOnlyFavorites,
                    favoriteProjectIds = currentState.favoriteProjectIds,
                )
            )
        }
    }
// ajout projet en favori
    fun onFavoriteClick(projectId: Int) {
        _uiState.update { currentState ->
            val newFavoriteIds =
                if (currentState.favoriteProjectIds.contains(projectId)) {
                    currentState.favoriteProjectIds - projectId
                } else {
                    currentState.favoriteProjectIds + projectId
                }
            currentState.copy(
                favoriteProjectIds = newFavoriteIds
            )
        }
    }
}


// datas ---------
// ce que l'écran affiche
data class ProfileUiState(
    val projects: List<ProjectUi> = emptyList(),
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val favoriteProjectIds: List<Int> = emptyList()
)
// project schema
data class ProjectUi(
    val id: Int,
    val title: String,
    val description: String,
    val techno: String
)

// 5 projets fictifs
fun sampleProjects(): List<ProjectUi> {
    return listOf(
        ProjectUi(1, "Portfolio", "Site personnel présentant mon parcours, mes expériences et mes passions", "Angular"),
        ProjectUi(
            2,
            "Product Explorer",
            "Catalogue de produits avec recherche centré sur l'expérience utilisateur",
            "Kotlin / Compose"
        ),
        ProjectUi(3, "Gestionnaire de tâches", "API pour organiser des tâches complexes sur un dashboard", "Symfony"),
        ProjectUi(4, "Mini boutique", "Boutique en ligne avec panier et système de paiement en ligne", "ReactJS"),
        ProjectUi(5, "Bot Discord", "Bot qui répond à des commandes simples de gestion de serveur", "JavaScript")
    )
}
