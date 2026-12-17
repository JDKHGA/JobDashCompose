package com.example.composejob.ui

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.composejob.data.AccountRepository
import com.example.composejob.data.BookingRepository
import com.example.composejob.data.BookingStatus
import com.example.composejob.data.ChatRepository
import com.example.composejob.data.Profile
import com.example.composejob.data.Session
import com.example.composejob.data.myId
import com.example.composejob.data.userMessage
import com.example.composejob.ui.account.AboutScreen
import com.example.composejob.ui.account.AccountScreen
import com.example.composejob.ui.account.EditProfileScreen
import com.example.composejob.ui.account.LoginDetailsScreen
import com.example.composejob.ui.account.MyListingsScreen
import com.example.composejob.ui.account.PersonScreen
import com.example.composejob.ui.account.ReportScreen
import com.example.composejob.ui.auth.LoginScreen
import com.example.composejob.ui.auth.NewPasswordScreen
import com.example.composejob.ui.auth.SignUpScreen
import com.example.composejob.ui.auth.WelcomeScreen
import com.example.composejob.ui.chat.ChatScreen
import com.example.composejob.ui.chat.ChatsScreen
import com.example.composejob.ui.components.Message
import com.example.composejob.ui.components.StatusBarText
import com.example.composejob.ui.jobs.JobsScreen
import com.example.composejob.ui.listings.BrowseScreen
import com.example.composejob.ui.listings.EditListingScreen
import com.example.composejob.ui.listings.ListingScreen
import kotlinx.coroutines.flow.map

class AppViewModel : ViewModel() {
    val session = Live(this) { AccountRepository.session() }
}

@Composable
fun App(viewModel: AppViewModel = viewModel()) {
    val load by viewModel.session.state.collectAsStateWithLifecycle()
    StatusBarText()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (val session = load.valueOrNull() ?: Session.Loading) {
            Session.Loading -> Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            Session.LoggedOut -> LoggedOutApp()
            Session.NeedsPassword -> NewPasswordScreen()
            Session.NeedsProfile -> EditProfileScreen(profile = null, onDone = {})
            // Start afresh if a different person logs in
            is Session.Ready -> key(session.profile.id) { LoggedInApp(session.profile) }
            is Session.Failed -> Message(
                title = "Couldn't open JobDash",
                text = session.error.userMessage(),
                icon = Icons.Outlined.CloudOff,
                action = "Try again",
                onAction = viewModel.session::retry
            )
        }
    }
}

@Composable
private fun LoggedOutApp() {
    val nav = rememberNavController()
    // The link was opened while some other screen was showing
    val linkMessage by AccountRepository.linkMessage.collectAsStateWithLifecycle()
    LaunchedEffect(linkMessage) {
        if (linkMessage != null) nav.navigate("login") { launchSingleTop = true }
    }
    ScreenHost(nav, start = "welcome") {
        composable("welcome") {
            WelcomeScreen(
                onSignUp = { nav.navigate("signup") },
                onLogIn = { nav.navigate("login") }
            )
        }
        composable("login") {
            LoginScreen(
                onBack = nav::popBackStack,
                onSignUp = { nav.navigate("signup") { popUpTo("welcome") } }
            )
        }
        composable("signup") {
            SignUpScreen(
                onBack = nav::popBackStack,
                onLogIn = { nav.navigate("login") { popUpTo("welcome") } }
            )
        }
    }
}

/** New screens slide up a little as they fade in. */
@Composable
private fun ScreenHost(
    nav: NavHostController,
    start: String,
    modifier: Modifier = Modifier,
    screens: NavGraphBuilder.() -> Unit
) {
    NavHost(
        nav, start, modifier,
        enterTransition = { fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 24 } },
        exitTransition = { fadeOut(tween(120)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = { fadeOut(tween(160)) + slideOutVertically(tween(200)) { it / 24 } },
        builder = screens
    )
}

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    BROWSE("browse", "Browse", Icons.Outlined.Search),
    JOBS("jobs", "Jobs", Icons.Outlined.WorkOutline),
    CHATS("chats", "Chats", Icons.AutoMirrored.Outlined.Chat),
    ACCOUNT("account", "Account", Icons.Outlined.AccountCircle)
}

class BadgesViewModel : ViewModel() {
    private val me = myId

    /** Requests waiting for this user's answer */
    val requests = Live(this) {
        BookingRepository.watchMine()
            .map { all -> all.count { it.ownerId == me && it.status == BookingStatus.PENDING } }
    }
    val unreadChats = Live(this) {
        ChatRepository.watchMine().map { all -> all.count { it.unread > 0 } }
    }
}

@Composable
private fun LoggedInApp(
    profile: Profile,
    badges: BadgesViewModel = viewModel(key = "badges-${profile.id}")
) {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val requests by badges.requests.state.collectAsStateWithLifecycle()
    val unreadChats by badges.unreadChats.state.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            if (Tab.entries.any { it.route == route }) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    Tab.entries.forEach { tab ->
                        val count = when (tab) {
                            Tab.JOBS -> requests.valueOrNull() ?: 0
                            Tab.CHATS -> unreadChats.valueOrNull() ?: 0
                            else -> 0
                        }
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = { nav.openTab(tab) },
                            icon = { TabIcon(tab.icon, count) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        },
        // Each screen handles the status bar itself
        contentWindowInsets = WindowInsets(0.dp)
    ) { padding ->
        ScreenHost(
            nav,
            start = Tab.BROWSE.route,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding)
        ) {
            composable(Tab.BROWSE.route) {
                BrowseScreen(
                    city = profile.city,
                    onOpen = { nav.navigate("listing/$it") },
                    onPost = { type -> nav.navigate("post?type=$type") }
                )
            }
            composable(Tab.JOBS.route) {
                JobsScreen(
                    onOpenListing = { nav.navigate("listing/$it") },
                    onOpenPerson = { nav.navigate("person/$it") },
                    onChat = { nav.navigate("chat/$it") },
                    onBrowse = { nav.openTab(Tab.BROWSE) }
                )
            }
            composable(Tab.CHATS.route) { ChatsScreen(onOpen = { nav.navigate("chat/$it") }) }
            composable(Tab.ACCOUNT.route) {
                AccountScreen(profile = profile, onOpen = { nav.navigate(it) })
            }

            composable("listing/{id}") { entry ->
                ListingScreen(
                    id = entry.arguments?.getString("id").orEmpty(),
                    onBack = nav::popBackStack,
                    onEdit = { nav.navigate("post?id=$it") },
                    onOpenPerson = { nav.navigate("person/$it") },
                    onChat = { nav.navigate("chat/$it") },
                    onSent = { nav.openTab(Tab.JOBS) },
                    onReport = { nav.navigate("report?about=${Uri.encode(it)}") }
                )
            }
            composable(
                "post?id={id}&type={type}",
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType; nullable = true },
                    navArgument("type") { type = NavType.StringType; nullable = true }
                )
            ) { entry ->
                EditListingScreen(
                    id = entry.arguments?.getString("id"),
                    type = entry.arguments?.getString("type"),
                    city = profile.city,
                    onBack = nav::popBackStack,
                    onSaved = nav::popBackStack
                )
            }
            composable("chat/{id}") { entry ->
                ChatScreen(
                    otherId = entry.arguments?.getString("id").orEmpty(),
                    onBack = nav::popBackStack,
                    onOpenPerson = { nav.navigate("person/$it") }
                )
            }
            composable("person/{id}") { entry ->
                PersonScreen(
                    id = entry.arguments?.getString("id").orEmpty(),
                    onBack = nav::popBackStack,
                    onOpenListing = { nav.navigate("listing/$it") },
                    onChat = { nav.navigate("chat/$it") },
                    onReport = { nav.navigate("report?about=${Uri.encode(it)}") }
                )
            }
            composable("profile") {
                EditProfileScreen(profile, onBack = nav::popBackStack, onDone = nav::popBackStack)
            }
            composable("myListings") {
                MyListingsScreen(
                    onBack = nav::popBackStack,
                    onOpen = { nav.navigate("listing/$it") },
                    onPost = { nav.navigate("post") }
                )
            }
            composable("login") { LoginDetailsScreen(onBack = nav::popBackStack) }
            composable(
                "report?about={about}",
                arguments = listOf(
                    navArgument("about") { type = NavType.StringType; nullable = true }
                )
            ) { entry ->
                ReportScreen(entry.arguments?.getString("about"), onBack = nav::popBackStack)
            }
            composable("about") { AboutScreen(onBack = nav::popBackStack) }
        }
    }
}

@Composable
private fun TabIcon(icon: ImageVector, count: Int) {
    BadgedBox(
        badge = {
            if (count > 0) {
                Badge(Modifier.semantics { contentDescription = "$count new" }) { Text("$count") }
            }
        }
    ) { Icon(icon, contentDescription = null) }
}

private fun NavController.openTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
